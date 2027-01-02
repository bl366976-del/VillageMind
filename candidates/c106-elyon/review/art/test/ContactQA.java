package dev.villagemind.elyon;

import java.util.Arrays;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class ContactQA {
 static Matrix4f matrix(ModelPart p){
  return new Matrix4f().translation(p.x,p.y,p.z).rotateZYX(p.zRot,p.yRot,p.xRot).scale(p.xScale,p.yScale,p.zScale);
 }
 static void stats(String name,float[] values){
  Arrays.sort(values);
  System.out.printf(java.util.Locale.ROOT,"%s n=%d p50=%.3f p95=%.3f max=%.3f model_px%n",name,values.length,values[values.length/2],values[values.length*95/100],values[values.length-1]);
 }
 public static void main(String[] args) {
  var model=new ElyonModel();
  var state=new ElyonRenderer.State();
  var lookup=model.root().createPartLookup();
  int total=6*13*32,idx=0;
  float[] right=new float[total],left=new float[total],axis=new float[total];
  for(int course=1;course<=6;course++)for(int fret=0;fret<=12;fret++)for(int sample=0;sample<32;sample++){
   float t=sample/16f;
   state.ageInTicks=t*20;
   state.music=new ElyonClient.Pose(true,"play",1,t,t,course,fret,1,0);
   model.setupAnim(state);
   var local=matrix(lookup.apply("lute")).invert();
   float targetY=-.68f+(course-1)*.255f+.0315f;
   float targetX=12f-16.76f*(1-(float)Math.pow(2,-fret/12f));
   for(String side:new String[]{"r","l"}){
    var digits=new Matrix4f(local).mul(matrix(lookup.apply("hand"+side))).mul(matrix(lookup.apply("fingers"+side)));
    float minimum=Float.POSITIVE_INFINITY;
    for(float x:new float[]{-.53f,0,.53f}){
     Vector3f probe=digits.transformPosition(new Vector3f(x,.37f,0));
     float dx=side.equals("r")?0:probe.x-targetX;
     float dy=probe.y-targetY,dz=probe.z+1.495f;
     minimum=Math.min(minimum,(float)Math.sqrt(dx*dx+dy*dy+dz*dz));
    }
    if(side.equals("r"))right[idx]=minimum;
    else {
     left[idx]=minimum;
     axis[idx]=Math.abs(new Matrix4f(local).mul(matrix(lookup.apply("handl"))).getTranslation(new Vector3f()).x-targetX);
    }
   }
   idx++;
  }
  stats("right_finger_center_to_played_string",right);
  stats("left_finger_center_to_fret_on_played_string",left);
  stats("left_palm_longitudinal_error",axis);
 }
}
