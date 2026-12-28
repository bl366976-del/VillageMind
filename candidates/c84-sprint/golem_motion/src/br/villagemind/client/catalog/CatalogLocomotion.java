package br.villagemind.client.catalog;

import org.joml.Vector3f;
import java.util.List;

/** Client-only motion score baked for the exact source articulation. No new gameplay. */
public final class CatalogLocomotion {
 private CatalogLocomotion(){}
 public record Weight(String material,float leg,float arm,float stance,float lag,float idle,float sway){}
 // Rounded conservative arcs (radians), duty-cycle, counter-swing lag (cycles).
 public static Weight weight(int id){return switch(id){
  case 8 -> new Weight("brick",.19f,.11f,.66f,.09f,.010f,.018f);
  case 13,14,15,18,27,69,76,83,84,85,91,93 -> new Weight("gem",.22f,.13f,.59f,.06f,.014f,.023f);
  case 19,20,34,36,77,81,92 -> new Weight("glass",.19f,.10f,.62f,.07f,.012f,.020f);
  case 21,32,79,90,98,101 -> new Weight("logic",.20f,.12f,.62f,.04f,.008f,.019f);
  case 22,28,45,75,86,100 -> new Weight("magma",.18f,.12f,.68f,.10f,.014f,.017f);
  case 23,25,65,66,68,71,73,95,96,102 -> new Weight("iron",.20f,.12f,.67f,.10f,.010f,.019f);
  case 24,37,61,62,63,64,67,70,72,80,97,99 -> new Weight("steel",.21f,.12f,.65f,.08f,.009f,.020f);
  case 26,94 -> new Weight("copper",.24f,.16f,.59f,.07f,.015f,.023f);
  case 29 -> new Weight("water",.23f,.15f,.60f,.12f,.020f,.027f);
  case 30,38,41,42,43,44,46,47,48,89 -> new Weight("rock",.16f,.10f,.70f,.12f,.009f,.016f);
  case 31,74,88 -> new Weight("air",.25f,.17f,.57f,.10f,.024f,.025f);
  case 33,35,39,78,82 -> new Weight("gold",.20f,.13f,.64f,.09f,.013f,.020f);
  case 40,87 -> new Weight("ice",.21f,.13f,.63f,.11f,.012f,.021f);
  case 49,50,51,52,53,54,55,56,58 -> new Weight("bark",.25f,.17f,.59f,.13f,.022f,.027f);
  case 57 -> new Weight("reed",.19f,.12f,.60f,.13f,.021f,.023f);
  case 59,60 -> new Weight("fungus",.23f,.16f,.58f,.15f,.024f,.026f);
  default -> throw new IllegalArgumentException("unknown exact catalog id "+id);
 };}
 public enum Duty{GUARD,SCOUT,WORK,HEAL,EXTINGUISH,REPAIR}
 // Exact native policy lookup table, tested against installed CatalogAbilities.policy.
 public static Duty duty(int id){return switch(id){
  case 8,15,18,19,20,23,25,27,30,31,35,37,38,39,42,45,47,48,49,51,54,55,56,57,59,64,66,67,68,69,72,76,80,81,83,91,93,94,95,97,99 -> Duty.GUARD;
  case 13,14,22,24,28,32,33,34,36,40,41,46,50,52,53,58,60,62,73,75,77,79,86,87,88,92,96,100 -> Duty.SCOUT;
  case 21,26,43,44,61,63,65,70,71,74,78,82,85,89,90,98,101 -> Duty.WORK;
  case 29 -> Duty.EXTINGUISH;
  case 84 -> Duty.HEAL;
  case 102 -> Duty.REPAIR;
  default -> throw new IllegalArgumentException("unknown exact catalog id "+id);
 };}
 public static boolean reserved(int id){return id==13||ServiceMotion.supports(id);}
 /** Deliberately explicit, verified load-bearing groups. Nothing inferred from arbitrary names. */
 static CatalogMesh.Kind correct(int id,String name,CatalogMesh.Kind fallback){
  boolean leg=switch(id){
   case 77 -> List.of("limb_-4_-3","limb_-4_3","limb_4_-3","limb_4_3").contains(name);
   case 78 -> List.of("frontL","frontR","rear").contains(name);
   case 82 -> List.of("L","R","back").contains(name);
   case 84 -> List.of("root-4_-3","root-4_3","root4_-3","root4_3").contains(name);
   case 86 -> List.of("forge_leg-6_-4","forge_leg-6_4","forge_leg6_-4","forge_leg6_4").contains(name);
   case 89 -> List.of("basalt_pile-7_-5","basalt_pile-7_5","basalt_pile7_-5","basalt_pile7_5").contains(name);
   case 92 -> List.of("pillarL","pillarR").contains(name);
   case 95 -> List.of("loader_-7_-4.5","loader_-7_4.5","loader_7_-4.5","loader_7_4.5").contains(name);
   default -> false;
  };
  if(leg)return CatalogMesh.Kind.LEG;
  boolean arm=switch(id){
   case 79 -> name.equals("upperArmL")||name.equals("upperArmR");
   case 84 -> name.equals("careArm-1")||name.equals("careArm1");
   case 86 -> name.equals("tongL")||name.equals("tongR");
   case 95 -> name.equals("fork_armL")||name.equals("fork_armR");
   case 99 -> name.equals("shieldArm")||name.equals("constructionArm");
   default -> false;
  };
  return arm?CatalogMesh.Kind.ARM:fallback;
 }
 public record Bone(float side,float phase,float arc){}
 public record Rig(Weight weight,Duty duty,int supports,Bone[] bones){}
 static Rig bake(int id,List<CatalogMesh.Part> parts){
  int legs=(int)parts.stream().filter(x->x.kind()==CatalogMesh.Kind.LEG).count();
  Weight w=weight(id);Bone[] bones=new Bone[parts.size()];
  for(int i=0;i<bones.length;i++){
   CatalogMesh.Part p=parts.get(i);float x=p.pivot().x,z=p.pivot().z;
   float side=x<-.03f?-1:x>.03f?1:0;
   float phase=side<0?0:.5f;
   if(p.kind()==CatalogMesh.Kind.LEG){
    if(legs==4)phase=(side<0)==(z<0)?0:.5f;
    if(legs==3)phase=side==0?2f/3f:side<0?0:1f/3f;
   }
   float arc=legs==4?.76f:legs==3?.81f:1f;
   // Compact platforms and tall load bearing pillars are not human legs.
   if(id==89||id==95)arc*=.74f;
   if(id==92)arc*=.77f;
   bones[i]=new Bone(side,phase,arc);
  }
  return new Rig(w,duty(id),legs,bones);
 }
 static float sin(double t){return (float)Math.sin(t);}
 static float stride(float cycle,float stance){
  float t=cycle-(float)Math.floor(cycle);
  // Long stance pulls the limb rearwards; faster recovery swings it forward.
  return t<stance?(float)Math.cos(Math.PI*t/stance):-(float)Math.cos(Math.PI*(t-stance)/(1-stance));
 }
 static void apply(Rig rig,CatalogMesh.Part part,int index,Vector3f r,float time,float speed,float walk,float yaw,float pitch,float ability){
  Weight w=rig.weight;Bone b=rig.bones[index];
  float mov=Math.clamp(speed,0,1);float a=Math.clamp(ability,0,1);
  // Successful native commits only. Blend locomotion down then recover; no preview of an action before commit.
  float travel=mov*(1f-.54f*a);
  float cycle=walk*.6662f/(float)(Math.PI*2);
  float step=stride(cycle+b.phase,w.stance);
  float delayed=stride(cycle+b.phase-w.lag,w.stance);
  float idle=sin(time*.065f+index*.8f);
  float side=b.side;
  switch(part.kind()){
   case ROOT -> {
    if(rig.supports>0){
     r.x-=travel*w.sway*(.55f+.45f*sin(cycle*Math.PI*4-.4f))+a*.010f;
     r.z+=travel*w.sway*sin(cycle*Math.PI*2-.30f)*(rig.supports==2?1:.36f);
    }
   }
   case LEG -> r.x+=step*travel*w.leg*b.arc;
   case ARM -> {
    r.x-=delayed*travel*w.arm*(rig.supports==0?.28f:1f);
    r.z+=side*idle*w.idle*.48f;
    switch(rig.duty){
     case GUARD -> {r.x+=a*.21f;r.z-=side*a*.035f;}
     case SCOUT -> {r.x+=a*.12f;r.z+=side*a*.065f;}
     case WORK -> {r.x+=a*(side<0?.13f:.24f);r.z+=side*a*.04f;}
     case HEAL -> {r.x+=a*.16f;r.z-=side*a*.025f;}
     case EXTINGUISH -> {r.x+=a*.17f;r.z+=side*a*.055f;}
     case REPAIR -> {r.x+=a*(side<0?.10f:.25f);r.z-=side*a*.03f;}
    }
   }
   case HEAD -> {
    r.y+=yaw*.78f;r.x+=pitch*.72f+idle*w.idle;
    r.x+=travel*w.sway*sin(cycle*Math.PI*4-.7f)*.5f;
    r.x+=a*switch(rig.duty){case GUARD->-.045f;case SCOUT->.07f;case WORK,REPAIR->.10f;case HEAL->.06f;case EXTINGUISH->.08f;};
   }
   case WING -> r.z+=side*(idle*w.idle*1.8f+travel*.045f+a*.09f);
   case TAIL -> r.y+=idle*w.idle*2f+delayed*travel*.06f;
   case ACCENT -> r.z+=idle*w.idle*1.7f;
   default -> {}
  }
 }
}
