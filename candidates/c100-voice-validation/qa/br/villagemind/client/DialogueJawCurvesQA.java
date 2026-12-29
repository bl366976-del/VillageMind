package br.villagemind.client;
import java.nio.file.*;
import java.io.*;
public final class DialogueJawCurvesQA {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  DialogueJawCurves library;
  try(var reader=Files.newBufferedReader(Path.of(args[0]))){library=DialogueJawCurves.read(reader);}
  check(library.size()==66); int clips=0, poses=0;
  for(String id:library.ids()){
   byte[] audio=Files.readAllBytes(Path.of(args[1],id+".ogg"));
   var c=library.bind(id,audio).orElseThrow();
   check(c.sample(-1)==-1&&c.sample(Double.NaN)==-1&&c.sample(Double.POSITIVE_INFINITY)==-1&&c.sample(c.durationSeconds())==-1);
   for(double time=0;time<c.durationSeconds();time+=1d/240){float v=c.sample(time);check(Float.isFinite(v)&&v>=0&&v<=1);poses++;}
   audio[audio.length/2]^=1;check(library.bind(id,audio).isEmpty());clips++;
  }
  check(library.bind("not_present",new byte[0]).isEmpty());
  for(String invalid:new String[]{"{}","{\"schema\":\"wrong\",\"frame_ms\":50,\"clips\":{}}"}){
   try{DialogueJawCurves.read(new StringReader(invalid));throw new AssertionError("accepted invalid manifest");}catch(IOException expected){}
  }
  System.out.println("PASS "+clips+" exact clip bindings, "+poses+" finite bounded 240Hz samples, 66 wrong-hash rejections, bounds, unknown key, invalid manifests");
 }
}
