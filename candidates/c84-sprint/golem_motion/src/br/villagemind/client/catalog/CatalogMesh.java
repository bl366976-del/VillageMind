package br.villagemind.client.catalog;

import com.google.gson.*;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;

/** Exact source cuboids/UVs. Coordinates are BBModel absolute pixels, +Y up,
 * front -Z. Static source cuboid and group rotations are honored. Rendering
 * uses native custom-geometry submission, not a generic substitute model.
 * Only the interim gait/accessory motion is procedural. */
public final class CatalogMesh {
 public static final float PIXEL=1f/16f;
 public enum Kind { ROOT,LEG,ARM,HEAD,WING,TAIL,ACCENT,FIXED }
 public record Vertex(Vector3f p,float u,float v){}
 public record Quad(Vertex[] vertices,Vector3f normal){}
 public record Part(String id,String sourceName,int parent,Vector3f pivot,Vector3f rotation,Kind kind,List<Quad> quads,List<Vector3f> bounds){}
 public record Frame(Matrix4f[] matrices,float lift,float minY,float maxY){}
 private record Raw(String id,String name,String parent,Vector3f pivot,Vector3f rotation,List<Quad> quads,List<Vector3f> bounds,int cubes){}
 public final int id,textureWidth,textureHeight,cubeCount,quadCount;
 public final List<Part> parts;
 public final CatalogLocomotion.Rig locomotion;
 public final float minX,minY,minZ,maxX,maxY,maxZ;
 private CatalogMesh(int id,int w,int h,int cubes,List<Part> parts){
  this.id=id;textureWidth=w;textureHeight=h;cubeCount=cubes;this.parts=List.copyOf(parts);
  locomotion=CatalogLocomotion.bake(id,this.parts);
  int quads=0;float ax=Float.POSITIVE_INFINITY,ay=ax,az=ax,bx=Float.NEGATIVE_INFINITY,by=bx,bz=bx;
  Matrix4f[] mm=matrices(0,0,0,0,0,0,false);
  Vector3f q=new Vector3f();
  for(int p=0;p<parts.size();p++){
   var part=parts.get(p);quads+=part.quads().size();
   for(var v:part.bounds()){mm[p].transformPosition(v,q);ax=Math.min(ax,q.x);ay=Math.min(ay,q.y);az=Math.min(az,q.z);bx=Math.max(bx,q.x);by=Math.max(by,q.y);bz=Math.max(bz,q.z);}
  }
  req(quads>0&&Float.isFinite(ax)&&Float.isFinite(ay)&&Float.isFinite(az)&&Float.isFinite(bx)&&Float.isFinite(by)&&Float.isFinite(bz),"empty/nonfinite geometry");
  minX=ax;minY=ay;minZ=az;maxX=bx;maxY=by;maxZ=bz;quadCount=quads;
 }
 static void req(boolean b,String m){if(!b)throw new IllegalArgumentException(m);}
 static Vector3f vec(JsonElement j){
  JsonArray a=j.getAsJsonArray();req(a.size()==3,"expected 3 coordinates");
  var v=new Vector3f(a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat());
  req(Float.isFinite(v.x)&&Float.isFinite(v.y)&&Float.isFinite(v.z),"nonfinite coordinate");
  return v;
 }
 static Vector3f coordinate(JsonElement j,float cx,float gy,float cz){return vec(j).sub(cx,gy,cz).mul(PIXEL);}
 static Vector3f angles(JsonObject o,String key){
  if(!o.has(key)||o.get(key).isJsonNull())return new Vector3f();
  return vec(o.get(key)).mul((float)Math.PI/180f);
 }
 static Matrix4f around(Vector3f center,Vector3f r){
  return new Matrix4f().translate(center).rotateZYX(r.z,r.y,r.x).translate(-center.x,-center.y,-center.z);
 }
 static String normalize(String s){
  return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}+","").toLowerCase(Locale.ROOT);
 }
 static Kind kind(String raw,boolean root){
  String s=normalize(raw);
  if(root||s.equals("root"))return Kind.ROOT;
  if(s.contains("_c22_"))return Kind.FIXED; // original add-ons inherit parent
  if(s.matches("^(perna|leg|anca|hip|pata|thigh|coxa|canela|shin|foot|pe\\b|pad|sapata|apoio|root upper|ankle|tarsus).*"))return Kind.LEG;
  if(s.matches("^(braco|arm|ombro|shoulder|fore|hand|claw|garra|mao).*"))return Kind.ARM;
  if(s.matches("^(cabeca|head|cranio|neck|rosto|mascara).*"))return Kind.HEAD;
  if(s.matches("^(asa|wing|barbatana|fin).*"))return Kind.WING;
  if(s.matches("^(cauda|tail).*"))return Kind.TAIL;
  if(s.matches("^(antena|antenna|tentaculo|tentacle|rotor).*"))return Kind.ACCENT;
  return Kind.FIXED;
 }
 static Vector3f point(float x,float y,float z){return new Vector3f(x,y,z);}
 /** TL,TR,BR,BL viewed from outside (UV rectangle); emit TL,BL,BR,TR CCW. */
 static Vector3f[] corners(String face,Vector3f lo,Vector3f hi){
  float x=lo.x,X=hi.x,y=lo.y,Y=hi.y,z=lo.z,Z=hi.z;
  return switch(face){
   case "north"->new Vector3f[]{point(X,Y,z),point(x,Y,z),point(x,y,z),point(X,y,z)};
   case "south"->new Vector3f[]{point(x,Y,Z),point(X,Y,Z),point(X,y,Z),point(x,y,Z)};
   case "east"->new Vector3f[]{point(X,Y,Z),point(X,Y,z),point(X,y,z),point(X,y,Z)};
   case "west"->new Vector3f[]{point(x,Y,z),point(x,Y,Z),point(x,y,Z),point(x,y,z)};
   case "up"->new Vector3f[]{point(x,Y,z),point(X,Y,z),point(X,Y,Z),point(x,Y,Z)};
   case "down"->new Vector3f[]{point(x,y,Z),point(X,y,Z),point(X,y,z),point(x,y,z)};
   default->throw new IllegalArgumentException("unknown BBModel face "+face);
  };
 }
 static Vector3f normal(String f){return switch(f){
  case "north"->point(0,0,-1);case "south"->point(0,0,1);
  case "east"->point(1,0,0);case "west"->point(-1,0,0);
  case "up"->point(0,1,0);case "down"->point(0,-1,0);
  default->throw new IllegalArgumentException("invalid face "+f);
 };}
 static final String[] FACES={"north","south","east","west","up","down"};
 static final int[] WINDING={0,3,2,1};
 public static CatalogMesh load(InputStream in,int expectedId)throws IOException {
  JsonObject j;
  try(var r=new InputStreamReader(in,StandardCharsets.UTF_8)){j=JsonParser.parseReader(r).getAsJsonObject();}
  int id=j.get("id").getAsInt(),w=j.get("textureWidth").getAsInt(),h=j.get("textureHeight").getAsInt();
  req(id==expectedId&&w>0&&h>0&&w<=4096&&h<=4096,"catalog id/texture dimensions");
  float gx=j.get("centerX").getAsFloat(),gy=j.get("groundY").getAsFloat(),gz=j.get("centerZ").getAsFloat();
  req(Float.isFinite(gx)&&Float.isFinite(gy)&&Float.isFinite(gz),"invalid origin");
  Map<String,Raw> raw=new LinkedHashMap<>();int total=0;
  for(JsonElement p:j.getAsJsonArray("parts")){
   JsonObject o=p.getAsJsonObject();String key=o.get("name").getAsString();
   String name=o.has("sourceName")?o.get("sourceName").getAsString():key;
   String parent=o.has("parent")&&!o.get("parent").isJsonNull()?o.get("parent").getAsString():null;
   Vector3f pivot=coordinate(o.get("pivot"),gx,gy,gz),rot=angles(o,"rotation");
   List<Quad> quads=new ArrayList<>();List<Vector3f> pts=new ArrayList<>();int cubes=0;
   for(JsonElement ce:o.getAsJsonArray("cubes")){
    JsonObject c=ce.getAsJsonObject();Vector3f lo=coordinate(c.get("from"),gx,gy,gz),hi=coordinate(c.get("to"),gx,gy,gz);
    req(lo.x<hi.x&&lo.y<hi.y&&lo.z<hi.z,"degenerate or inverted cuboid "+id+" "+key);
    Matrix4f matrix=around(coordinate(c.get("origin"),gx,gy,gz),angles(c,"rotation"));
    for(float xx:new float[]{lo.x,hi.x})for(float yy:new float[]{lo.y,hi.y})for(float zz:new float[]{lo.z,hi.z})pts.add(matrix.transformPosition(point(xx,yy,zz)));
    JsonObject fs=c.getAsJsonObject("faces");
    for(String face:FACES){
     req(fs.has(face)&&!fs.get(face).isJsonNull(),"missing face "+id+" "+key+" "+face);
     JsonObject f=fs.getAsJsonObject(face);JsonArray uv=f.getAsJsonArray("uv");req(uv.size()==4,"bad face rectangle");
     float u0=uv.get(0).getAsFloat(),v0=uv.get(1).getAsFloat(),u1=uv.get(2).getAsFloat(),v1=uv.get(3).getAsFloat();
     req(Float.isFinite(u0)&&Float.isFinite(v0)&&Float.isFinite(u1)&&Float.isFinite(v1)
       &&Math.min(u0,u1)>=0&&Math.min(v0,v1)>=0&&Math.max(u0,u1)<=w&&Math.max(v0,v1)<=h&&u0!=u1&&v0!=v1,"UV out of bounds/zero");
     int rotDegrees=f.has("rotation")?f.get("rotation").getAsInt():0;req(rotDegrees%90==0,"unsupported source UV rotation");
     int turn=Math.floorMod(rotDegrees/90,4);
     float[][] tex={{u0/w,v0/h},{u1/w,v0/h},{u1/w,v1/h},{u0/w,v1/h}};
     Vector3f[] verts=corners(face,lo,hi);Vertex[] vv=new Vertex[4];
     for(int k=0;k<4;k++){
      int corner=WINDING[k],t=Math.floorMod(corner-turn,4);
      vv[k]=new Vertex(matrix.transformPosition(verts[corner]),tex[t][0],tex[t][1]);
     }
     var n=matrix.transformDirection(normal(face)).normalize();quads.add(new Quad(vv,n));
    }
    cubes++;total++;
   }
   req(raw.putIfAbsent(key,new Raw(key,name,parent,pivot,rot,List.copyOf(quads),List.copyOf(pts),cubes))==null,"duplicate part id "+key);
  }
  req(!raw.isEmpty()&&raw.size()<=512&&total>0&&total<=512,"bounded catalog mesh");
  List<Part> parts=new ArrayList<>();Map<String,Integer> indexes=new HashMap<>();Set<String> visiting=new HashSet<>();
  for(String key:raw.keySet())append(id,key,raw,parts,indexes,visiting);
  req(parts.size()==raw.size(),"source part count");
  return new CatalogMesh(id,w,h,total,parts);
 }
 static int append(int id,String key,Map<String,Raw> raw,List<Part> parts,Map<String,Integer> ix,Set<String> visiting){
  if(ix.containsKey(key))return ix.get(key);
  Raw r=raw.get(key);req(r!=null&&visiting.add(key),"missing/cyclic part parent "+key);
  int parent=r.parent()==null?-1:append(id,r.parent(),raw,parts,ix,visiting);
  Kind k=kind(r.name(),parent<0);
  if(!CatalogLocomotion.reserved(id))k=CatalogLocomotion.correct(id,r.name(),k);
  // Only proximal articulated groups drive gait; child distal pieces inherit.
  if(k!=Kind.ROOT&&k!=Kind.FIXED){
   for(int t=parent;t>=0;t=parts.get(t).parent())if(parts.get(t).kind()==k){k=Kind.FIXED;break;}
  }
  int i=parts.size();parts.add(new Part(r.id(),r.name(),parent,r.pivot(),r.rotation(),k,r.quads(),r.bounds()));ix.put(key,i);visiting.remove(key);return i;
 }
 static float clamp(float v,float a,float b){return Math.max(a,Math.min(b,v));}
 Matrix4f[] matrices(float time,float speed,float walk,float headYaw,float pitch,float ability,boolean anim){
  return matrices(time,speed,walk,headYaw,pitch,ability,anim,-1,-1);
 }
 private Matrix4f[] matrices(float time,float speed,float walk,float headYaw,float pitch,float ability,boolean anim,float echoAge,float serviceAge){
  Matrix4f[] ms=new Matrix4f[parts.size()];float movement=clamp(speed,0,1);
  float yaw=clamp(headYaw,-22,22)*(float)Math.PI/180f,p = clamp(pitch,-14,14)*(float)Math.PI/180f;
  for(int i=0;i<parts.size();i++){
   Part part=parts.get(i);var r=new Vector3f(part.rotation());
   if(anim&&!CatalogLocomotion.reserved(id)){
    CatalogLocomotion.apply(locomotion,part,i,r,time,movement,walk,yaw,p,ability);
   } else if(anim){
    float side=part.pivot().x<-.03f?-1:part.pivot().x>.03f?1:0;
    String name=normalize(part.sourceName());
    if(side==0){if(name.endsWith("l")||name.endsWith("-1"))side=-1;else if(name.endsWith("r")||name.endsWith("1"))side=1;}
    float rear=(part.pivot().z>.11f&&name.matches(".*(front|rear|leg_|legc|pata|anca|hip).*"))?-1:1;
    float phase=(float)Math.sin(walk*.6662f+(side*rear<0?Math.PI:0));
    float amp=movement*phase*(side==0?.55f:1f);float idle=(float)Math.sin(time*.065f+i*.8f);
    switch(part.kind()){
      case LEG -> r.x+=amp*.19f;
      case ARM -> {r.x-=amp*.14f;r.x-=ability*.20f;r.z+=side*ability*.055f;}
      case HEAD -> {r.y+=yaw*.78f;r.x+=p*.72f+idle*.017f-ability*.08f;}
      case WING -> {r.z+=side*(idle*.035f+movement*.06f+ability*.17f);}
      case TAIL -> r.y+=idle*.045f+amp*.06f;
      case ACCENT -> r.z+=idle*.035f;
      default -> {}
    }
   }
   // #013 only: use the native successful ability window rather than a
   // client timer. Preserve exact neutral geometry and all other catalog rigs.
   if(anim&&id==13&&echoAge>=0){
    var phase=EchoMotion.sample(echoAge);float raise=phase.raise(), listen=phase.listen();
    switch(part.sourceName()){
     case "braço R" -> {r.x+=raise*1.02f+phase.recoil()*.100f;r.z+=raise*.31f;}
     case "braço L" -> {r.x+=raise*.29f;r.z-=raise*.13f;}
     case "cabeça" -> {r.x+=listen*.090f;r.z+=listen*.124f;r.y-=listen*.12f;}
     case "echo fork L" -> {r.z+=listen*.13f;r.x+=phase.pulse()*.052f;}
     case "echo fork R" -> {r.z-=listen*.15f;r.x+=phase.pulse()*.058f;}
     case "echo scanner" -> {r.x-=listen*.16f;r.z-=phase.recoil()*.045f;}
     default -> {}
    }
   }
   if(anim&&ServiceMotion.supports(id))ServiceMotion.articulate(id,part,r,time,walk,movement,serviceAge);
   Matrix4f local=around(part.pivot(),r);
   ms[i]=part.parent()<0?local:new Matrix4f(ms[part.parent()]).mul(local);
  }
  return ms;
 }
 public Frame pose(float time,float speed,float walk,float headYaw,float pitch,float ability,boolean ground){
  return frame(matrices(time,speed,walk,headYaw,pitch,ability,true),ground);
 }
 /** Synchronized successful cast, not any generic movement or cooldown. */
 public Frame echoPose(float time,float speed,float walk,float headYaw,float pitch,float age,boolean ground){
  if(id!=13)throw new IllegalStateException("Echo rig is exclusive to #013");
  return frame(matrices(time,speed,walk,headYaw,pitch,0,true,age,-1),ground);
 }
 /** The two service rigs use only the native committed special marker. */
 public Frame servicePose(float time,float speed,float walk,float headYaw,float pitch,float age,boolean ground){
  if(!ServiceMotion.supports(id))throw new IllegalStateException("Service rig only for #020, #022, #028–#036");
  return frame(matrices(time,speed,walk,headYaw,pitch,0,true,-1,age),ground);
 }
 private Frame frame(Matrix4f[] ms,boolean ground){
  float lo=Float.POSITIVE_INFINITY,hi=Float.NEGATIVE_INFINITY;Vector3f q=new Vector3f();
  for(int i=0;i<parts.size();i++)for(Vector3f v:parts.get(i).bounds()){ms[i].transformPosition(v,q);lo=Math.min(lo,q.y);hi=Math.max(hi,q.y);}
  req(Float.isFinite(lo)&&Float.isFinite(hi),"nonfinite frame");
  // Preserve source ground; only correct small gait shifts, don't resize.
  float lift=ground?minY-lo:0;
  return new Frame(ms,lift,lo+lift,hi+lift);
 }
}
