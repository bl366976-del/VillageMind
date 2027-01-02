package dev.villagemind.elyon;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.Villager;

public final class ElyonRenderer extends MobRenderer<Villager,ElyonRenderer.State,ElyonModel> {
    private static volatile ElyonRenderer renderer;
    public static void reload(EntityRendererProvider.Context context){ renderer=new ElyonRenderer(context); }
    public static ElyonRenderer current(){ return renderer; }
    public static boolean matches(Villager v){
        if(renderer==null || v.isBaby()) return false;
        ElyonClient.Pose p=ElyonClient.pose(v.getId());
        return p!=null && p.active();
    }
    public static final class State extends LivingEntityRenderState {
        ElyonClient.Pose music;
        boolean airborne;
        boolean gala;
    }
    private static Identifier texture(String file) {
        return Identifier.fromNamespaceAndPath("villagemind","textures/entity/elyon/"+file+".png");
    }
    private static final Identifier DAY=texture("vesper"), GALA=texture("gala");
    private ElyonRenderer(EntityRendererProvider.Context c){ super(c,new ElyonModel(),.39f); }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(Villager v,State s,float interpolation) {
        super.extractRenderState(v,s,interpolation);
        s.music=ElyonClient.pose(v.getId());s.airborne=!v.onGround();
        s.gala=s.music!=null && (s.music.track()>=21 && s.music.track()<=30 || s.music.track()>=91);
    }
    @Override public Identifier getTextureLocation(State state){return state.gala?GALA:DAY;}
}
