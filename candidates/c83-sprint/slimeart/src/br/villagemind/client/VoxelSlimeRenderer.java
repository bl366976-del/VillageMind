package br.villagemind.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractCubeMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import java.util.*;
import org.joml.Matrix4f;

/** Native, species-specific visual motion for the six remastered and fifteen added voxel slimes.
 * All geometry/UV/materials are inherited unchanged. One pure pose sampled from the native
 * interpolated render state drives both solid core and glass/gel layer at the same instant. */
public class VoxelSlimeRenderer<T extends AbstractCubeMob> extends AbstractCubeMobRenderer<T,VoxelSlimeRenderer.State,VoxelSlimeRenderer.ArtModel> {
    public static final class State extends SlimeRenderState {
        /** Legacy fields retained for diagnostic and constructor ABI. */
        public float blink=1,phase;
        public float motionSpeed,verticalVelocity;
        public boolean grounded=true;
        public int seed;
        private String logicalSpecies="";
        private SlimeMotionProfiles.Pose current=new SlimeMotionProfiles.Pose(1,1,1,1,0,0,0);
        private SlimeMotionProfiles.Lean currentLean=SlimeMotionProfiles.Lean.NONE;
        private float contactHeightDelta,contactShearDelta;
        public float contactHeightDelta(){return contactHeightDelta;}
        public float contactShearDelta(){return contactShearDelta;}
        public void updatePose(String id){
            contactHeightDelta=0;contactShearDelta=0;
            logicalSpecies=id;
            current=SlimeMotionProfiles.sample(id,ageInTicks,squish,motionSpeed,verticalVelocity,grounded,seed);
            currentLean=SlimeMotionProfiles.hasElasticBody(id)?
                SlimeMotionProfiles.elasticLean(id,ageInTicks,squish,motionSpeed,verticalVelocity,seed,current,VoxelSlimeGeometry.width(id),VoxelSlimeGeometry.height(id)):
                SlimeMotionProfiles.Lean.NONE;
            blink=current.blink();
            phase=current.secondaryPhase();
        }
        /** Testable native render-state composition, shared by both layers. */
        public void contact(SlimeContactMotion.History history,int tick,float partial,float action){
            SlimeContactMotion.Signal signal=SlimeContactMotion.sample(logicalSpecies,history,tick,partial,seed);
            if(signal.equals(SlimeContactMotion.Signal.ZERO))return;
            SlimeMotionProfiles.Pose old=current;
            current=SlimeContactMotion.compose(current,signal,action);
            contactHeightDelta=current.scaleY()-old.scaleY();
            float width=VoxelSlimeGeometry.width(logicalSpecies),height=VoxelSlimeGeometry.height(logicalSpecies);
            SlimeMotionProfiles.Lean base=SlimeMotionProfiles.elasticLean(logicalSpecies,ageInTicks,squish,motionSpeed,verticalVelocity,seed,current,width,height);
            currentLean=SlimeContactMotion.lean(base,current,signal,action,width,height);
            contactShearDelta=Math.max(Math.abs(currentLean.xByY()-base.xByY()),Math.abs(currentLean.zByY()-base.zByY()));
        }
        public String logicalSpecies(){return logicalSpecies;}
        public SlimeMotionProfiles.Pose pose(){return current;}
        public SlimeMotionProfiles.Lean lean(){return currentLean;}
        /** Pure fallback for synthetic offline ModelPart tests; native extraction always sets id. */
        public SlimeMotionProfiles.Pose poseFor(String id){
            return id.equals(logicalSpecies)?current:
                SlimeMotionProfiles.sample(id,ageInTicks,squish,motionSpeed,verticalVelocity,grounded,seed);
        }
    }
    private final String id;
    private final float width;
    private final Identifier texture;
    public VoxelSlimeRenderer(EntityRendererProvider.Context context,String id){
        super(context,new ArtModel(id,false));
        this.id=id;
        width=VoxelSlimeGeometry.width(id);
        texture=Identifier.fromNamespaceAndPath("villagemind","textures/entity/"+id+".png");
        if(!VoxelSlimeGeometry.design(id).shell().isEmpty())addLayer(new GelLayer(this,id));
    }
    @Override public State createRenderState(){return new State();}
    @Override public Identifier getTextureLocation(State state){return texture;}
    @Override public void extractRenderState(T e,State s,float dt){
        super.extractRenderState(e,s,dt);
        s.seed=e.getId();
        // Native walk animation already interpolates previous/current tick motion; native
        // AbstractCubeMobRenderer has likewise interpolated oSquish and squish in super.
        s.motionSpeed=s.walkAnimationSpeed;
        // Actual entity velocity is a signed physical signal in blocks/tick. The profile
        // consumes it continuously (grounded is context, never a snapping branch).
        s.verticalVelocity=(float)e.getDeltaMovement().y;
        s.grounded=e.onGround();
        s.updatePose(id);
        float action=SlimeActionMotion.sample(e,dt);
        if(e instanceof SlimeContactMotion.Carrier carrier)
            s.contact(carrier.vm$contactHistory(),e.tickCount,dt,action);
        s.current=SlimeActionMotion.compose(id,s.current,action);
        // Fixed type geometry already represents its actual dimensions.
        s.size=1;
    }
    public static float blink(float age,int id){
        double interval=88+Math.floorMod(id,29);
        double phase=(age+Math.floorMod(id*17,97))%interval;
        return phase>=0&&phase<=4?(float)(1-.84*Math.sin(Math.PI*phase/4)):1;
    }
    public static float stretch(String id,float squish){
        float q=Math.clamp(squish,-.85f,1.4f);
        float f=1f/(1f+q/1.5f);
        float amount=switch(id){
            case "stone_slime","obsidian_slime","shell_slime","gold_slime" -> .44f;
            case "bog_slime","bread_slime","pumpkin_slime","sap_slime" -> .57f;
            case "colossus_slime","titan_slime" -> .64f;
            default -> .86f;
        };
        return Math.clamp(1+(f-1)*amount,.80f,1.19f);
    }
    /** Runtime matrix operation and direct QA hook share this exact implementation. */
    public static void applyMotion(State s,PoseStack stack){
        SlimeMotionProfiles.Pose p=s.pose();
        // Exact same affine matrix wraps the body and gel layer. A shear along
        // model Y is a continuous lean (zero at the floor, maximum at the top),
        // with volume unchanged and no separate transforms to tear the gel.
        SlimeMotionProfiles.Lean l=s.lean();
        if(l.xByY()==0f&&l.zByY()==0f){
            stack.scale(p.scaleX(),p.scaleY(),p.scaleZ());
        }else{
            stack.mulPose(new Matrix4f().scaling(p.scaleX(),p.scaleY(),p.scaleZ()).m10(l.xByY()).m12(l.zByY()));
        }
    }
    @Override protected void applySizeAndSquish(State s,PoseStack stack){applyMotion(s,stack);}
    @Override protected float getShadowRadius(State state){return width*.44f;}

    public static final class ArtModel extends EntityModel<State> {
        private final ModelPart body;
        private final String id;
        private final List<String> secondary;
        public ArtModel(String id,boolean shell){
            super(VoxelSlimeGeometry.root(id,shell));
            this.id=id;
            VoxelSlimeGeometry.Design d=VoxelSlimeGeometry.design(id);
            body=root.getChild("body");
            secondary=(shell?d.shell():d.core()).stream().filter(VoxelSlimeGeometry.Part::secondary).map(VoxelSlimeGeometry.Part::name).toList();
        }
        @Override public void setupAnim(State s){
            super.setupAnim(s);
            SlimeMotionProfiles.Pose pose=s.poseFor(id);
            eyes("eye_left",pose.blink());eyes("eye_right",pose.blink());
            for(String group:secondary){
                ModelPart part=body.getChild(group);
                // These stepped accessories sit exactly on a flat base. Stretch along
                // anchored y only, so their whole attachment plane remains coincident;
                // rotation would lift one corner and bury the opposite one.
                part.xRot=0;part.yRot=0;part.zRot=0;
                part.yScale=secondaryStretch(id,group,pose);
            }
        }
        /** All secondary groups have exact original neutral geometry and an authored
         * stable base/side seat. Signed phase combination provides distinct material
         * motion and per-accessory lead/lag; local y-scale never changes the seat plane. */
        public static float secondaryStretch(String id,String group,SlimeMotionProfiles.Pose p){
            float change;
            switch(id){
                case "electric_slime" -> change=.64f*p.secondaryX()+.22f*p.secondaryZ();
                case "pumpkin_slime" -> change=.48f*p.secondaryX()-.38f*p.secondaryZ();
                case "shell_slime" -> {
                    // Opposite feelers lead/lag the same deterministic continuous
                    // material motion, without separate mutable animation counters.
                    float side=group.endsWith("_left")?-1f:1f;
                    change=.36f*p.secondaryX()+side*.54f*p.secondaryZ();
                }
                case "mushroom_slime" -> change=.80f*p.secondaryX()+.30f*p.secondaryZ(); // soft cap recoil
                case "stone_slime" -> change=.23f*p.secondaryX()+.14f*p.secondaryZ(); // rigid crest
                case "ember_slime" -> change=.84f*p.secondaryX()+.32f*p.secondaryZ(); // flame flicker
                case "bog_slime" -> {
                    float side=group.endsWith("_left")?-1f:group.endsWith("_right")?1f:0f;
                    change=.44f*p.secondaryX()+side*.72f*p.secondaryZ();
                }
                case "colossus_slime" -> change=.44f*p.secondaryX()-.17f*p.secondaryZ(); // core pulse
                case "cactus_slime" -> change=.56f*p.secondaryZ()+.38f*p.secondaryX(); // blossom spring
                case "coral_slime" -> change=.70f*p.secondaryX()-.28f*p.secondaryZ(); // branching tide
                case "crystal_bloom_slime" -> change=.32f*p.secondaryX()+.17f*p.secondaryZ(); // crystal restraint
                case "obsidian_slime" -> {
                    float side=group.endsWith("_left")?-1f:group.endsWith("_right")?1f:0f;
                    change=.20f*p.secondaryX()+side*.32f*p.secondaryZ(); // plate sequence
                }
                case "snow_slime" -> change=.66f*p.secondaryX()-.28f*p.secondaryZ();
                case "bread_slime" -> change=.7f*p.secondaryX()+(group.endsWith("_left")?-1f:1f)*.45f*p.secondaryZ();
                case "ink_slime" -> change=.73f*p.secondaryX()+.47f*p.secondaryZ();
                case "lunar_slime" -> change=.29f*p.secondaryX()+.58f*p.secondaryZ();
                case "gold_slime" -> change=.33f*p.secondaryX()-.21f*p.secondaryZ();
                case "wind_slime" -> change=.85f*p.secondaryX()+.4f*p.secondaryZ();
                case "titan_slime" -> change=.22f*(1-p.scaleY())+.42f*p.secondaryX()+(group.endsWith("_left")?-1f:1f)*.30f*p.secondaryZ();
                default -> {
                    float offset=Math.floorMod(group.hashCode(),37)*.1698158f;
                    change=.60f*((float)Math.cos(offset)*p.secondaryX()+(float)Math.sin(offset)*p.secondaryZ());
                }
            }
            return 1+Math.clamp(change,-.06f,.06f);
        }
        private void eyes(String n,float b){
            if(body.hasChild(n))body.getChild(n).yScale=Math.clamp(b,.16f,1f);
        }
    }
    private static final class GelLayer extends RenderLayer<State,ArtModel>{
        private final VoxelSlimeRenderer<?> renderer;private final ArtModel gel;
        GelLayer(VoxelSlimeRenderer<?> renderer,String id){super(renderer);this.renderer=renderer;gel=new ArtModel(id,true);}
        @Override public void submit(PoseStack matrices,SubmitNodeCollector collector,int light,State s,float a,float b){
            boolean outline=s.appearsGlowing()&&s.isInvisible;
            if(s.isInvisible&&!outline)return;
            Identifier texture=renderer.getTextureLocation(s);
            collector.order(1).submitModel(gel,s,matrices,outline?RenderTypes.outline(texture):RenderTypes.entityTranslucent(texture),light,LivingEntityRenderer.getOverlayCoords(s,0),s.outlineColor);
        }
    }
}
