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
 public static Geometry build(CatalogMesh mesh,CatalogMesh.Frame frame,float age){
  Bounds b=bounds(mesh,frame);List<Face> out=new ArrayList<>();
  if(CatalogLocomotion.reserved(mesh.id)||!Float.isFinite(age)||age<=0||age>=20)return new Geometry(b,List.of());
  float gather=smooth(age/4.4f),fade=1-smooth((age-13f)/7f),pulse=gather*fade;
  float travel=smooth((age-3f)/10f);
  float x=(b.minX+b.maxX)*.5f, h=b.maxY-b.minY,cy=b.minY+h*.60f;
  // Geometry remains compact even for very tall or broad catalog models.
  float rx=Math.clamp((b.maxX-b.minX)*.29f,.18f,.56f),ry=Math.clamp(h*.17f,.16f,.42f);
  float z=b.minZ-.045f-.085f*travel;
  Tint t=tint(mesh.locomotion.weight().material());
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
    // Open focus brackets and moving broken arcs, deliberately no crosshair or line to target.
    float yy=b.minY+h*.77f;
    float a=rx*(1.05f-.40f*travel),v=ry*(.90f-.25f*travel);
    for(int side:new int[]{-1,1}){
     float xx=x+side*a;
     strip(out,xx,yy-v,z,xx,yy+v,.020f,t,pulse);
     strip(out,xx,yy-v,z,xx-side*a*.40f,yy-v,.020f,t,pulse);
     strip(out,xx,yy+v,z,xx-side*a*.40f,yy+v,.020f,t,pulse);
     arc(out,x,yy,z-.022f,rx*.62f,ry*.58f,.040f,age*.11+side*Math.PI,age*.11+side*Math.PI+1.42,7,t,pulse*.88f);
    }
   }
   case WORK, REPAIR -> {
    // Two counter-rotating open actuator teeth; repair additionally joins broken seam.
    for(int side:new int[]{-1,1}){
     float xx=x+side*rx*.58f;
     float gear=Math.min(rx,ry)*.58f;
     for(int k=0;k<5;k++){
      double a=k*2*Math.PI/5+side*age*.15,b0=a+.62;
      arc(out,xx,cy,z,gear,gear,.042f,a,b0,2,t,pulse*.78f);
      var tip=polar(xx,cy,z-.02f,gear+.036f,gear+.036f,a+.31);
      diamond(out,tip.x,tip.y,tip.z,.022f,.035f,t,pulse*.86f);
     }
    }
    if(mesh.locomotion.duty()==CatalogLocomotion.Duty.REPAIR){
     float shift=rx*.32f*(1-travel);
     strip(out,x-shift,cy-ry*.36f,z-.027f,x-shift,cy+ry*.36f,.018f,t,pulse);
     strip(out,x+shift,cy-ry*.36f,z-.027f,x+shift,cy+ry*.36f,.018f,t,pulse);
    }
   }
   case HEAL -> {
    // Four angular petals unfold around a small center; not a recipient halo.
    for(int k=0;k<4;k++){
     double a=k*Math.PI/2+Math.PI/4;
     float xx=x+rx*.66f*cos(a),yy=cy+ry*.73f*sin(a);
     diamond(out,xx,yy,z,.035f+.037f*travel,.05f+.045f*travel,t,pulse);
     strip(out,x,cy,z,xx,yy,.018f,t,pulse*.78f);
    }
    arc(out,x,cy,z-.013f,rx*.54f,ry*.54f,.035f,age*.09,age*.09+Math.PI*1.70,16,t,pulse*.74f);
   }
   // Existing native water rig is reserved, no new generic effect.
   case EXTINGUISH -> {}
  }
  // Material-specific accents use shapes rather than a second recolor of the duty glyph.
  String material=mesh.locomotion.weight().material();
  float mAlpha=pulse*(.60f+.30f*travel);
  for(int side:new int[]{-1,1})for(int k=0;k<3;k++){
   float q=k/2f;
   float xx=x+side*rx*(1.00f+.12f*travel),yy=cy+ry*(q-.5f)*1.40f;
   switch(material){
    case "gem","glass","gold" -> diamond(out,xx,yy,z-.015f,.021f+.013f*travel,.039f+.018f*travel,t,mAlpha);
    case "iron","steel","logic","copper" -> strip(out,xx-side*.028f,yy-.015f,z-.015f,xx+side*.040f,yy+.015f,.017f,t,mAlpha);
    case "bark","reed","fungus" -> {
     float tip=xx+side*.053f;
     quad(out,p(xx,yy-.026f,z),p(xx-side*.018f,yy+.016f,z),p(tip,yy+.032f,z-.012f),p(xx+side*.025f,yy-.015f,z),t.base,mAlpha*.78f);
    }
    case "air","water","ice" -> arc(out,xx,yy,z-.015f,.077f,.065f,.023f,side>0?-.80:2.34,side>0?.80:3.94,5,t,mAlpha);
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
