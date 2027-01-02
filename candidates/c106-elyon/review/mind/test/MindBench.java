import dev.villagemind.elyon.ElyonMind;
import java.lang.management.ManagementFactory;
import java.util.Arrays;
import java.util.UUID;

/** Microbenchmark apenas do controlador e da serialização, sem mundo, VCE, rede ou renderizador. */
public final class MindBench {
 static volatile long sink;
 static final UUID PLAYER=new UUID(7,11);
 static void run(int population,int samples,boolean report){
  var field=new ElyonMind[population];int[] ends=new int[population];
  for(int i=0;i<population;i++){field[i]=ElyonMind.load(null);field[i].react(PLAYER,0,"encounter");}
  var thread=ManagementFactory.getThreadMXBean();
  var bean=thread instanceof com.sun.management.ThreadMXBean extended&&extended.isThreadAllocatedMemorySupported()?extended:null;
  long[] wall=new long[samples];
  long bytes=bean!=null?bean.getCurrentThreadAllocatedBytes():0;
  long cpu=thread.isCurrentThreadCpuTimeSupported()?thread.getCurrentThreadCpuTime():0;
  long count=0;
  for(int i=0;i<samples;i++){
   int t=i*20;long t0=System.nanoTime();
   for(int j=0;j<population;j++){
    var m=field[j];if((j+i)%113==0)m.react(PLAYER,t,"talk");
    var cue=m.think(t,t+j*130,(i+j)%601==0,(i+j)%271==0,t<ends[j],(i+j)%7,1f);
    if(cue.track()>0)ends[j]=t+1190;
    if(cue.action().equals("flee"))ends[j]=t;
    if(t>=ends[j]||cue.track()>0)count+=m.save().length();
    count+=cue.text().length()+cue.track();
   }
   wall[i]=System.nanoTime()-t0;
  }
  sink+=count;
  long cost=cpu>0?thread.getCurrentThreadCpuTime()-cpu:0;
  long allocated=bean!=null?bean.getCurrentThreadAllocatedBytes()-bytes:0;
  Arrays.sort(wall);
  if(report)System.out.printf(java.util.Locale.ROOT,
     "n=%d rounds=%d p50_us=%.2f p95_us=%.2f p99_us=%.2f mean_CPU_us_per_actor=%.3f estimated_bytes_per_actor=%.1f%n",
     population,samples,wall[samples/2]/1000d,wall[samples*95/100]/1000d,wall[samples*99/100]/1000d,
     cost/1000d/samples/population,allocated/(double)samples/population);
 }
 public static void main(String[] args){
  System.out.println("Java "+System.getProperty("java.runtime.version")+" | one batch per simulated second, without sleep, audio, game or network");
  run(8,1500,false);for(int n:new int[]{1,16,64})run(n,1400,true);System.out.println("checksum="+sink);
 }
}
