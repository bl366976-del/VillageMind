package br.villagemind.client.catalog;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Vector3f;
import java.util.*;

/** Readable actor-local signs of the existing paid native commit. Not a target,
 * projectile, barrier, gameplay radius, or new ability. All coordinates derive
 * from actual model pose extents; no geometry/texture replacement. */
public final class GenericDutyVisual {
 private GenericDutyVisual(){}
 public record Point(float x,float y,float z){}
 public record Face(Point a,Point b,Point c,Point d,int color,float alpha){}
 public record Bounds(float minX,float maxX,float minY,float maxY,float minZ,float maxZ){}
 public record Geometry(Bounds source,List<Face> faces){}
 record Tint(int base,int edge){}
 static float smooth(float x){x=Math.clamp(x,0,1);return x*x*(3-2*x);}
 static float sin(double x){return (float)Math.sin(x);}
 static float cos(double x){return (float)Math.cos(x);}
 public static float age(int id,int left,int serial,float partial){
  return !CatalogLocomotion.reserved(id)&&left>0&&left<=20&&serial>0&&Float.isFinite(partial)?Math.clamp(20-left+partial,0,20):-1;
 }
 public static Bounds bounds(CatalogMesh mesh,CatalogMesh.Frame frame){
  float ax=Float.POSITIVE_INFINITY,ay=ax,az=ax,bx=Float.NEGATIVE_INFINITY,by=bx,bz=bx;
  Vector3f q=new Vector3f();
  for(int i=0;i<mesh.parts.size();i++)for(var p:mesh.parts.get(i).bounds()){
   frame.matrices()[i].transformPosition(p,q);
   ax=Math.min(ax,q.x);bx=Math.max(bx,q.x);ay=Math.min(ay,q.y);by=Math.max(by,q.y);az=Math.min(az,q.z);bz=Math.max(bz,q.z);
  }
  return new Bounds(ax,bx,ay,by,az,bz);
 }
 static Tint tint(String m){return switch(m){
  case "brick","rock" -> new Tint(0xd0a378,0xffecd0);
  case "gem" -> new Tint(0x8c90eb,0xe6ecff);
  case "glass" -> new Tint(0x9ddde7,0xe9feff);
  case "logic","copper" -> new Tint(0xe39b52,0xffe5ad);
  case "magma" -> new Tint(0xf07a2b,0xffdc76);
  case "iron","steel" -> new Tint(0x89b1ca,0xe0f4ff);
  case "gold" -> new Tint(0xdca63a,0xffedab);
  case "water","ice","air" -> new Tint(0x75cde7,0xe0fbff);
  case "bark","reed","fungus" -> new Tint(0x8dbb65,0xe4ffc1);
  default -> throw new IllegalArgumentException(m);
 };}
 static Point p(float x,float y,float z){return new Point(x,y,z);}
 static Point polar(float x,float y,float z,float rx,float ry,double theta){return p(x+rx*cos(theta),y+ry*sin(theta),z);}
 static void quad(List<Face> out,Point a,Point b,Point c,Point d,int color,float alpha){
  if(alpha<=.002f)return;
  var n=new Vector3f(b.x-a.x,b.y-a.y,b.z-a.z).cross(c.x-a.x,c.y-a.y,c.z-a.z);
  if(n.lengthSquared()<1e-12f||!n.isFinite())return;
  out.add(new Face(a,b,c,d,color,Math.clamp(alpha,0,1)));
 }
 static void arc(List<Face> out,float cx,float cy,float z,float rx,float ry,float thick,double start,double end,int steps,Tint t,float alpha){
  for(int i=0;i<steps;i++){
   double a=start+(end-start)*i/steps,b=start+(end-start)*(i+1)/steps;
   quad(out,polar(cx,cy,z,rx-thick,ry-thick,a),polar(cx,cy,z,rx-thick,ry-thick,b),polar(cx,cy,z,rx,ry,b),polar(cx,cy,z,rx,ry,a),t.base,alpha*.72f);
   quad(out,polar(cx,cy,z-.004f,rx-.012f,ry-.012f,a),polar(cx,cy,z-.004f,rx-.012f,ry-.012f,b),polar(cx,cy,z-.004f,rx,ry,b),polar(cx,cy,z-.004f,rx,ry,a),t.edge,alpha*.94f);
  }
 }
 static void diamond(List<Face> out,float x,float y,float z,float w,float h,Tint t,float a){
  quad(out,p(x,y-h,z),p(x-w,y,z),p(x,y+h,z),p(x+w,y,z),t.base,a*.78f);
  quad(out,p(x,y-h,z-.004f),p(x-w*.44f,y,z-.004f),p(x,y+h,z-.004f),p(x+w*.44f,y,z-.004f),t.edge,a*.90f);
 }
 static void strip(List<Face> out,float x,float y,float z,float x1,float y1,float w,Tint t,float a){
  float dx=x1-x,dy=y1-y,d=(float)Math.hypot(dx,dy);if(d<.0001)return;
  float nx=-dy/d*w,ny=dx/d*w;
  quad(out,p(x+nx,y+ny,z),p(x-nx,y-ny,z),p(x1-nx,y1-ny,z),p(x1+nx,y1+ny,z),t.base,a*.76f);
  nx*=.32f;ny*=.32f;
  quad(out,p(x+nx,y+ny,z-.004f),p(x-nx,y-ny,z-.004f),p(x1-nx,y1-ny,z-.004f),p(x1+nx,y1+ny,z-.004f),t.edge,a*.96f);
 }
 /** Broad faceted ribbon with independent outer highlight. Partial bands leave silhouette readable.
  * A shallow local depth slope lets the panel stay visible at a three-quarter camera. */
 static Point angled(float cx,float cy,float z,float rx,float ry,double theta,float tilt){
  float dx=rx*cos(theta);return p(cx+dx,cy+ry*sin(theta),z+dx*tilt);
 }
 static void band(List<Face> out,float cx,float cy,float z,float rx,float ry,float thick,double start,double end,int steps,float tilt,Tint t,float alpha){
  float innerX=Math.max(.025f,rx-thick),innerY=Math.max(.025f,ry-thick);
  float rim=Math.min(.028f,thick*.32f);
  for(int i=0;i<steps;i++){
   double a=start+(end-start)*i/steps,b=start+(end-start)*(i+1)/steps;
   quad(out,angled(cx,cy,z,innerX,innerY,a,tilt),angled(cx,cy,z,innerX,innerY,b,tilt),angled(cx,cy,z,rx,ry,b,tilt),angled(cx,cy,z,rx,ry,a,tilt),t.base,alpha*.84f);
   quad(out,angled(cx,cy,z-.006f,rx-rim,ry-rim,a,tilt),angled(cx,cy,z-.006f,rx-rim,ry-rim,b,tilt),angled(cx,cy,z-.006f,rx,ry,b,tilt),angled(cx,cy,z-.006f,rx,ry,a,tilt),t.edge,alpha);
  }
 }
 /** Sculpted petal/fin: filled blade and visible luminous vein, not an outline box. */
 static void blade(List<Face> out,float cx,float cy,float z,float dx,float dy,float w,float len,float tilt,Tint t,float a){
  float n=(float)Math.hypot(dx,dy);if(n<.0001f)return;dx/=n;dy/=n;
  float nx=-dy*w,ny=dx*w;
  Point root=p(cx-dx*len*.24f,cy-dy*len*.24f,z);
  Point left=p(cx+nx,cy+ny,z+.027f*tilt);
  Point tip=p(cx+dx*len,cy+dy*len,z-.038f);
  Point right=p(cx-nx,cy-ny,z-.027f*tilt);
  quad(out,root,left,tip,right,t.base,a*.79f);
  quad(out,p(root.x,root.y,root.z-.005f),p(cx+nx*.27f,cy+ny*.27f,z-.007f),p(tip.x,tip.y,tip.z-.005f),p(cx-nx*.27f,cy-ny*.27f,z-.007f),t.edge,a*.96f);
 }
 public static Geometry build(CatalogMesh mesh,CatalogMesh.Frame frame,float age){
  Bounds b=bounds(mesh,frame);List<Face> out=new ArrayList<>();
  if(CatalogLocomotion.reserved(mesh.id)||!Float.isFinite(age)||age<=0||age>=20)return new Geometry(b,List.of());
  float gather=smooth(age/4.4f),fade=1-smooth((age-13f)/7f),pulse=gather*fade;
  float travel=smooth((age-3f)/10f);
  float x=(b.minX+b.maxX)*.5f, h=b.maxY-b.minY,cy=b.minY+h*.60f;
  // Geometry remains compact even for very tall or broad catalog models.
  float rx=Math.clamp((b.maxX-b.minX)*.29f,.18f,.56f),ry=Math.clamp(h*.17f,.16f,.42f);
  boolean guard=mesh.locomotion.duty()==CatalogLocomotion.Duty.GUARD;
  if(!guard){
   rx=Math.clamp((b.maxX-b.minX)*.40f,.28f,.78f);
   ry=Math.clamp(h*.24f,.25f,.57f);
  }
  // Enough depth for the shallow angled panel, all still actor-local.
  float z=b.minZ-(guard?.045f:.108f)-.085f*travel;
  Tint t=tint(mesh.locomotion.weight().material());
  if(!guard){
   // Existing material variants plus stronger source-specific contrast on the
   // emerald scout, redstone worker and vital crystal healer seen natively.
   t=switch(mesh.id){
    case 14 -> new Tint(0x57e4c1,0xe9ffe8);
    case 21 -> new Tint(0xf1a04f,0xffedbc);
    case 84 -> new Tint(0x79d69b,0xf1ffd8);
    default -> t;
   };
  }
  switch(mesh.locomotion.duty()){
   case GUARD -> {
    // Open paired shield fins, never a solid screen or fake physical wall.
    for(int side:new int[]{-1,1}){
     float sx=x+side*rx*(.56f+.21f*travel);
     float a=sx-side*rx*.22f, c=sx+side*rx*.48f;
     quad(out,p(a,cy-ry*.50f,z),p(a,cy+ry*.57f,z),p(c,cy+ry*.33f,z-.028f),p(c,cy-ry*.24f,z-.028f),t.base,pulse*.50f);
     strip(out,a,cy-ry*.50f,z-.038f,c,cy-ry*.24f,.023f,t,pulse);
     strip(out,a,cy+ry*.57f,z-.038f,c,cy+ry*.33f,.023f,t,pulse);
     strip(out,c,cy-ry*.24f,z-.038f,c,cy+ry*.33f,.022f,t,pulse);
    }
    arc(out,x,cy,z-.014f,rx*.94f,ry*.96f,.052f,Math.PI*.24,Math.PI*.76,8,t,pulse*.80f);
   }
   case SCOUT -> {
    // Three separated, broad scanner petals around the source's face/chest;
    // center remains open and no line or icon pretends to identify the target.
    float yy=b.minY+h*.71f;
    float ar=rx*(.95f+.15f*travel),vr=ry*.85f;
    float open=.13f*sin(age*.24f);
    // Split the crown arc to leave the central eye/forehead region readable.
    band(out,x,yy,z-.025f,ar,vr,.080f,.43+open,1.23+open,5,0,t,pulse*.95f);
    band(out,x,yy,z-.025f,ar,vr,.080f,1.91+open,2.71+open,5,0,t,pulse*.95f);
    for(int side:new int[]{-1,1}){
     double middle=side>0?-.18:Math.PI+.18;
     band(out,x,yy,z-.021f,ar*.97f,vr*.91f,.105f,middle-.54,middle+.54,6,side*.085f,t,pulse);
     float xx=x+side*ar*.85f;
     // Filled tapered fins progress outward and up, bright core at peak,
     // but their translucent faces preserve the actor silhouette behind them.
     blade(out,xx,yy-vr*.16f,z-.028f,side,.62f,.064f,.135f+.072f*travel,side,t,pulse*.96f);
     blade(out,xx,yy+vr*.27f,z-.040f,side,.85f,.049f,.105f+.05f*travel,-side,t,pulse*.80f);
    }
   }
   case WORK, REPAIR -> {
    // Large asymmetric counterrotating source actuators next to the torso.
    // Broad toothed bands, translucent readable faces, no actual machine UI.
    for(int side:new int[]{-1,1}){
     float xx=x+side*rx*.58f,yy=cy+side*ry*.07f;
     float gear=Math.min(rx,ry)*(.68f+.10f*travel);
     for(int k=0;k<5;k++){
      double a=k*2*Math.PI/5+side*age*.115,b0=a+.82;
      band(out,xx,yy,z-.018f,gear,gear,.083f,a,b0,2,side*.13f,t,pulse*.94f);
      float theta=(float)(a+.43);
      float dx=cos(theta),dy=sin(theta);
      blade(out,xx+gear*dx,yy+gear*dy,z-.033f,dx,dy,.045f,.052f+.024f*travel,side,t,pulse*.94f);
     }
    }
    if(mesh.locomotion.duty()==CatalogLocomotion.Duty.REPAIR){
     float shift=rx*.32f*(1-travel)+.025f;
     strip(out,x-shift,cy-ry*.45f,z-.041f,x-shift,cy+ry*.45f,.040f,t,pulse);
     strip(out,x+shift,cy-ry*.45f,z-.041f,x+shift,cy+ry*.45f,.040f,t,pulse);
    }
   }
   case HEAL -> {
    // Four jade leaf petals and a pale seed. Large open relief, not a target halo
    // or a thin overlapping cage. The two lower leaves emerge after the top pair.
    for(int k=0;k<4;k++){
     double a=k*Math.PI/2+Math.PI/4;
     float dx=cos(a),dy=sin(a);
     float r=.42f+.19f*travel;
     float xx=x+rx*r*dx,yy=cy+ry*r*dy;
     float pwr=pulse*(k%2==0?1f:smooth((age-1.2f)/3.7f));
     blade(out,xx,yy,z-.023f,dx,dy,.085f+.025f*travel,.14f+.045f*travel,(k%2==0?1:-1),t,pwr);
    }
    band(out,x,cy,z-.031f,rx*.47f,ry*.49f,.067f,age*.045,age*.045+Math.PI*1.58,12,0,t,pulse*.88f);
    diamond(out,x,cy,z-.062f,.071f,.104f,t,pulse*.91f);
   }
   // Existing native water rig is reserved, no new generic effect.
   case EXTINGUISH -> {}
  }
  // Material-specific accents use shapes rather than a second recolor of the duty glyph.
  String material=mesh.locomotion.weight().material();
  float mAlpha=pulse*(guard?(.60f+.30f*travel):(.70f+.22f*travel));
  for(int side:new int[]{-1,1})for(int k=0;k<3;k++){
   float q=k/2f;
   float xx=x+side*rx*(guard?(1.00f+.12f*travel):(.91f+.12f*travel)),yy=cy+ry*(q-.5f)*1.40f;
   switch(material){
    case "gem","glass","gold" -> diamond(out,xx,yy,z-.015f,(guard?.021f:.033f)+.013f*travel,(guard?.039f:.060f)+.018f*travel,t,mAlpha);
    case "iron","steel","logic","copper" -> strip(out,xx-side*.028f,yy-.015f,z-.015f,xx+side*.040f,yy+.015f,guard?.017f:.025f,t,mAlpha);
    case "bark","reed","fungus" -> {
     float tip=xx+side*.053f;
     quad(out,p(xx,yy-.026f,z),p(xx-side*.018f,yy+.016f,z),p(tip,yy+.032f,z-.012f),p(xx+side*.025f,yy-.015f,z),t.base,mAlpha*.78f);
    }
    case "air","water","ice" -> arc(out,xx,yy,z-.015f,.077f,.065f,.023f,side>0?-.80:2.34,side>0?.80:3.94,guard?5:3,t,mAlpha);
    default -> {
     // Short mineral cinders settle with gravity; never thrown toward target.
     float yy2=yy+.05f*sin(age*.15+k)-.04f*travel;
     quad(out,p(xx-.024f,yy2-.025f,z),p(xx-.031f,yy2+.012f,z),p(xx+.014f,yy2+.025f,z-.008f),p(xx+.031f,yy2-.019f,z),t.base,mAlpha*.72f);
    }
   }
  }
  return new Geometry(b,List.copyOf(out));
 }
 public static void render(Geometry geometry,PoseStack.Pose pose,VertexConsumer out){
  for(Face f:geometry.faces){
   Vector3f n=new Vector3f(f.b.x-f.a.x,f.b.y-f.a.y,f.b.z-f.a.z).cross(f.c.x-f.a.x,f.c.y-f.a.y,f.c.z-f.a.z).normalize();
   if(!n.isFinite())continue;
   point(f.a,n,f,pose,out);point(f.b,n,f,pose,out);point(f.c,n,f,pose,out);point(f.d,n,f,pose,out);
   n.negate();point(f.d,n,f,pose,out);point(f.c,n,f,pose,out);point(f.b,n,f,pose,out);point(f.a,n,f,pose,out);
  }
 }
 static void point(Point p,Vector3f n,Face f,PoseStack.Pose pose,VertexConsumer out){
  out.addVertex(pose,new Vector3f(p.x,p.y,p.z)).setColor(f.color>>16&255,f.color>>8&255,f.color&255,Math.clamp(Math.round(f.alpha*255),0,255)).setUv(.5f,.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(pose,n);
 }
}
