package dev.villagemind.elyon;
import java.io.PrintWriter;
import net.minecraft.client.model.geom.ModelPart;
public class PoseQA {
 public static void main(String[] args) throws Exception {
   var model=new ElyonModel();
   var state=new ElyonRenderer.State();
   var lookup=model.root().createPartLookup();
   var keys=new java.util.ArrayList<String>();
   for(String line:java.nio.file.Files.readAllLines(java.nio.file.Path.of("src/dev/villagemind/elyon/ElyonMesh.java"))){
      if(line.contains(".addOrReplaceChild(")) keys.add(line.split("\"")[1]);
   }
   String[] names=("idle bow laugh wink sigh salute talk shrug point listen gaze smile shy cry proud angry afraid tired dance spin play sing cast protect flee read write adjust hair clap surprise "+
   "listen_11 gaze_13 afraid_5 dance_blocks dance_bounce smile_cat spin_chirp bow_creator listen_creator_music_box gaze_far spin_flurry shrug_lava_chicken smile_mall dance_mellohi dance_otherside proud_pigstep point_precipice gaze_relic wink_stal dance_strad listen_tears shrug_wait spin_ward listen_aldeia salute_juramento spin_aurora").split(" ");
   int poses=0;
   long start=System.nanoTime();
   try(PrintWriter dump=new PrintWriter("tmp/poses.tsv")){
    for(String name:names)for(int i=0;i<120;i++){
      float t=i/30f;
      state.ageInTicks=t*20;
      state.distanceToCameraSq=i<60?100:i<90?900:2500;
      state.music=new ElyonClient.Pose(true,name,name.equals("play")?i%100+1:0,t,t*1.6f,i%6+1,i%13,i%5*.25f,name.equals("talk")?i%12/12f:0);
      model.setupAnim(state);
      for(String k:keys) {
         ModelPart p=lookup.apply(k);
         if(!Float.isFinite(p.x+p.y+p.z+p.xRot+p.yRot+p.zRot+p.xScale+p.yScale+p.zScale))throw new Error(name+" "+k);
         if(i==32) dump.println(name+"\t"+k+"\t"+p.x+" "+p.y+" "+p.z+" "+p.xRot+" "+p.yRot+" "+p.zRot+" "+p.xScale+" "+p.yScale+" "+p.zScale+" "+(p.visible?1:0));
      }
      poses++;
    }
   }
   System.out.println("OK poses="+poses+" joints="+keys.size()+" elapsed_ms_including_dump="+(System.nanoTime()-start)/1000000);
 }
}
