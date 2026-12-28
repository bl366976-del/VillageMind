package br.villagemind.client.catalog;
import br.villagemind.catalog.CatalogGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.io.IOException;
import java.util.Locale;

/** Native per-catalog-model renderer. Deferred mesh callback uses copied pose
 * transforms and scalars; no mutable entity or shared render state escapes. */
public final class CatalogGolemRenderer extends EntityRenderer<CatalogGolem,CatalogGolemRenderer.State> {
 public static final class State extends EntityRenderState {
  public float bodyYaw,headYaw,pitch,speed,walk,ability;
  public boolean grounded,hurt;
  public int catalogId,abilitySerial,hybridMode;
  public float echoAge=-1,serviceAge=-1,genericAge=-1;
 }
 private final CatalogMesh mesh;private final Identifier texture;
 private final int echoScanner,serviceAnchorR,serviceAnchorL,serviceBody;
 private final Identifier serviceGlow;
 private static final Identifier ECHO_GLOW=Identifier.fromNamespaceAndPath("villagemind","textures/entity/catalog/golem_013_glow.png");
 private static final Identifier ECHO_WHITE=Identifier.fromNamespaceAndPath("villagemind","textures/entity/catalog/echo_white.png");
 public CatalogGolemRenderer(EntityRendererProvider.Context ctx,int id){
  super(ctx);
  String name=String.format(Locale.ROOT,"golem_%03d",id);
  texture=Identifier.fromNamespaceAndPath("villagemind","textures/entity/catalog/"+name+".png");
  Identifier model=Identifier.fromNamespaceAndPath("villagemind","catalog/"+name+".json");
  try(var in=Minecraft.getInstance().getResourceManager().getResourceOrThrow(model).open()){
    mesh=CatalogMesh.load(in,id);
  }catch(IOException|RuntimeException ex){throw new IllegalStateException("Invalid exact catalogue model "+model,ex);}
  int scanner=-1;
  if(id==13){for(int i=0;i<mesh.parts.size();i++)if(mesh.parts.get(i).sourceName().equals("echo scanner"))scanner=i;
   if(scanner<0)throw new IllegalStateException("Missing #013 scanner articulation");
  }
  echoScanner=scanner;
  int right=-1,left=-1,body=-1;
  if(ServiceMotion.supports(id)){
   for(int i=0;i<mesh.parts.size();i++){
    String part=mesh.parts.get(i).sourceName();
    if(part.equals("mercy staff")||part.equals("water nozzle R")||part.equals("magma paddle")||part.equals("wind tip R")||part.equals("earth scoop R")||part.equals("light lamp R")||part.equals("armR_C22_torch")||part.equals("thunder tip R")||part.equals("shadow tip R")||part.equals("celestial shield")||part.equals("hybrid socket core")||part.equals("void probe R"))right=i;
    if(part.equals("water nozzle L")||part.equals("wind tip L")||part.equals("earth scoop L")||part.equals("light lamp L")||part.equals("armL")&&id==28||part.equals("thunder tip L")||part.equals("shadow tip L")||part.equals("head_C22_halo")&&id==35||part.equals("hybrid fist L")||part.equals("void probe L"))left=i;
    if((id==22&&part.equals("tronco"))||(id==31&&part.equals("torso"))||(id==30&&part.equals("root"))||(id==33&&part.equals("light lantern"))||((id==28||id==32||id==34||id==35||id==36||id==37)&&part.equals("torso")))body=i;
   }
   if(right<0||(id==29||id==31||id==30||id==33||id==28||id==32||id==34||id==35||id==36||id==37)&&left<0||(id==22||id==31||id==30||id==33||id==28||id==32||id==34||id==35||id==36||id==37)&&body<0)throw new IllegalStateException("Missing service articulations "+id);
  }
  serviceAnchorR=right;serviceAnchorL=left;serviceBody=body;
  serviceGlow=ServiceMotion.supports(id)?Identifier.fromNamespaceAndPath("villagemind","textures/entity/catalog/"+name+"_service_glow.png"):null;
  shadowRadius=Math.max(.25f,Math.min(1.9f,Math.max(mesh.maxX-mesh.minX,mesh.maxZ-mesh.minZ)*.34f));
 }
 @Override public State createRenderState(){return new State();}
 @Override public void extractRenderState(CatalogGolem e,State s,float partial){
  super.extractRenderState(e,s,partial);
  s.catalogId=e.catalogId();s.bodyYaw=Mth.rotLerp(partial,e.yBodyRotO,e.yBodyRot);
  s.headYaw=Mth.wrapDegrees(Mth.rotLerp(partial,e.yHeadRotO,e.yHeadRot)-s.bodyYaw);
  s.pitch=e.getViewXRot(partial);s.speed=e.walkAnimation.speed(partial);s.walk=e.walkAnimation.position(partial);
  s.grounded=e.onGround();s.hurt=e.hurtTime>0;s.abilitySerial=e.abilitySerial();
  // Visual accent triggered only while native ability ticks are active.
  int left=e.abilityTicks();float t=Math.clamp((20f-left+partial)/20f,0f,1f);float wave=(float)Math.sin(Math.PI*t);s.ability=left>0&&!ServiceMotion.staged(s.catalogId)?wave*wave:0;
  s.genericAge=GenericDutyVisual.age(s.catalogId,left,s.abilitySerial,partial);
  s.echoAge=EchoMotion.focusAge(s.catalogId,br.villagemind.catalog.ability.AmethystEcho.echoCast(e),left,s.abilitySerial,partial);
  boolean serviceCast=s.catalogId==20?br.villagemind.catalog.ability.ObsidianMercy.mercyCast(e):
      s.catalogId==29?br.villagemind.catalog.ability.WaterIrrigation.waterCast(e):
      s.catalogId==22?br.villagemind.catalog.ability.MagmaForge.magmaCast(e):
      s.catalogId==31?br.villagemind.catalog.ability.WindRescue.windCast(e):
      s.catalogId==30?br.villagemind.catalog.ability.EarthRepair.earthCast(e):
      s.catalogId==33?br.villagemind.catalog.ability.LightPurify.lightCast(e):
      s.catalogId==28?br.villagemind.catalog.ability.FireHearth.fireCast(e):
      s.catalogId==32?br.villagemind.catalog.ability.ThunderPulse.thunderCast(e):
      s.catalogId==34?br.villagemind.catalog.ability.ShadowVeil.shadowCast(e):
      s.catalogId==35?br.villagemind.catalog.ability.CelestialAegis.celestialCast(e):
      s.catalogId==36?br.villagemind.catalog.ability.VoidCage.voidCast(e):s.catalogId==37&&br.villagemind.catalog.ability.HybridConvergence.hybridCast(e);
  boolean released=s.catalogId==28?br.villagemind.catalog.ability.FireHearth.fireReleased(e):
      s.catalogId==32?br.villagemind.catalog.ability.ThunderPulse.thunderReleased(e):
      s.catalogId==34?br.villagemind.catalog.ability.ShadowVeil.shadowReleased(e):
      s.catalogId==35?br.villagemind.catalog.ability.CelestialAegis.celestialReleased(e):
      s.catalogId==36?br.villagemind.catalog.ability.VoidCage.voidReleased(e):s.catalogId==37&&br.villagemind.catalog.ability.HybridConvergence.hybridReleased(e);
  s.hybridMode=s.catalogId==37?br.villagemind.catalog.ability.HybridConvergence.hybridMode(e):0;
  s.serviceAge=ServiceMotion.stagedAge(s.catalogId,serviceCast,released,left,s.abilitySerial,partial);
 }
 @Override protected AABB getBoundingBoxForCulling(CatalogGolem e,float partial){return super.getBoundingBoxForCulling(e,partial).inflate(e.catalogId()==13?1.10:ServiceMotion.supports(e.catalogId())?1.15:.72);}
 @Override public void submit(State s,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera){
  if(!s.isInvisible){
   final CatalogMesh.Frame frame=s.catalogId==13&&s.echoAge>=0?
      mesh.echoPose(s.ageInTicks,s.speed,s.walk,s.headYaw,s.pitch,s.echoAge,s.grounded):
      s.serviceAge>=0?mesh.servicePose(s.ageInTicks,s.speed,s.walk,s.headYaw,s.pitch,s.serviceAge,s.grounded):
      mesh.pose(s.ageInTicks,s.speed,s.walk,s.headYaw,s.pitch,s.ability,s.grounded);
   final int light=s.lightCoords,overlay=OverlayTexture.pack(0f,s.hurt);
   pose.pushPose();
   // Native yaw zero faces SOUTH; original asset north -Z front.
   pose.mulPose(new Matrix4f().rotateY((float)Math.toRadians(180-s.bodyYaw)));
   if(frame.lift()!=0)pose.translate(0,frame.lift(),0);
   collector.submitCustomGeometry(pose,RenderTypes.entityCutout(texture),(p,v)->render(frame,p,v,light,overlay));
   if(s.genericAge>0){
    final var sign=GenericDutyVisual.build(mesh,frame,s.genericAge);
    if(!sign.faces().isEmpty())collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(ECHO_WHITE),(p,v)->GenericDutyVisual.render(sign,p,v));
   }
   if(s.catalogId==13&&s.echoAge>=0){
    // Deferred callback captures immutable scalar and the frame, never the entity.
    final float age=s.echoAge;
    final float glow=EchoMotion.sample(age).pulse();
    if(glow>.01f)collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(ECHO_GLOW),
       (p,v)->EchoVisual.glow(mesh,frame,p,v,glow));
    if(EchoMotion.ring(age,0)>=0||EchoMotion.ring(age,1)>=0){
     final Matrix4f anchor=new Matrix4f(frame.matrices()[echoScanner]);
     collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(ECHO_WHITE),
       (p,v)->EchoVisual.rings(anchor,p,v,age));
    }
   }
   if(serviceGlow!=null&&s.serviceAge>=0){
    final int id=s.catalogId;
    final float age=s.serviceAge;
    final float amount=ServiceMotion.effectStrength(id,age);
    final int mode=s.hybridMode;
    final Identifier glowTexture=id==37&&mode==2?Identifier.fromNamespaceAndPath("villagemind","textures/entity/catalog/golem_037_artisan_glow.png"):serviceGlow;
    if(amount>.008f)collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(glowTexture),
       (p,v)->EchoVisual.glow(mesh,frame,p,v,amount));
    final Matrix4f right=new Matrix4f(frame.matrices()[serviceAnchorR]);
    if(id==20)collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(ECHO_WHITE),
       (p,v)->ServiceVisual.mercy(right,p,v,age));
    else if(id==29){
     final Matrix4f left=new Matrix4f(frame.matrices()[serviceAnchorL]);
     collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(ECHO_WHITE),
       (p,v)->{ServiceVisual.water(right,p,v,age,1);ServiceVisual.water(left,p,v,age,-1);});
    } else if(id==22){
     final Matrix4f body=new Matrix4f(frame.matrices()[serviceBody]);
     collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(ECHO_WHITE),
       (p,v)->ServiceVisual.magma(body,right,p,v,age));
    } else if(id==31){
     final Matrix4f body=new Matrix4f(frame.matrices()[serviceBody]);
     final Matrix4f left=new Matrix4f(frame.matrices()[serviceAnchorL]);
     collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(ECHO_WHITE),
       (p,v)->ServiceVisual.wind(body,right,left,p,v,age));
    } else if(id==30||id==33){
     final Matrix4f body=new Matrix4f(frame.matrices()[serviceBody]);
     final Matrix4f left=new Matrix4f(frame.matrices()[serviceAnchorL]);
     collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(ECHO_WHITE),
       (p,v)->{if(id==30)ServiceVisual.earth(body,right,left,p,v,age);else ServiceVisual.light(body,right,left,p,v,age);});
    } else if(id==28||id==32){
     final Matrix4f body=new Matrix4f(frame.matrices()[serviceBody]);
     final Matrix4f left=new Matrix4f(frame.matrices()[serviceAnchorL]);
     collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(ECHO_WHITE),
       (p,v)->{if(id==28)ServiceVisual.fire(body,right,left,p,v,age);else ServiceVisual.thunder(body,right,left,p,v,age);});
    } else if(id==34||id==35||id==36||id==37){
     final Matrix4f body=new Matrix4f(frame.matrices()[serviceBody]);
     final Matrix4f left=new Matrix4f(frame.matrices()[serviceAnchorL]);
     collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(ECHO_WHITE),
       (p,v)->{if(id==34)ServiceVisual.shadow(body,right,left,p,v,age);else if(id==35)ServiceVisual.celestial(body,right,left,p,v,age);else if(id==36)ServiceVisual.voidCage(body,right,left,p,v,age);else ServiceVisual.hybrid(body,right,left,p,v,age,mode);});

    }
   }
   pose.popPose();
  }
  super.submit(s,pose,collector,camera);
 }
 private void render(CatalogMesh.Frame frame,PoseStack.Pose pose,VertexConsumer out,int light,int overlay){
  var q=new Vector3f();var n=new Vector3f();
  for(int i=0;i<mesh.parts.size();i++){
   Matrix4f matrix=frame.matrices()[i];
   for(var face:mesh.parts.get(i).quads()){
    matrix.transformDirection(face.normal(),n).normalize();
    for(var v:face.vertices()){
      matrix.transformPosition(v.p(),q);
      out.addVertex(pose,q).setColor(255,255,255,255).setUv(v.u(),v.v()).setOverlay(overlay).setLight(light).setNormal(pose,n);
    }
   }
  }
 }
 public int exactModelId(){return mesh.id;}
 public int exactCuboids(){return mesh.cubeCount;}
 public int exactFaces(){return mesh.quadCount;}
 public CatalogMesh exactMesh(){return mesh;}
}
