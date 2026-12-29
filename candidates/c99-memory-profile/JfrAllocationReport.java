import jdk.jfr.consumer.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;

/** Offline JFR allocation-sampling analysis, restricted to measured ticks.
 * Sample weights are estimates, never a live-object or retained-heap census. */
public class JfrAllocationReport {
 static class Acc {long samples,weight; void add(long n){samples++;weight+=n;}}
 static void add(Map<String,Acc> m,String k,long n){m.computeIfAbsent(k,s->new Acc()).add(n);}
 static void rows(String heading,Map<String,Acc> m,long weight,int count){
  System.out.println("\n"+heading+"\nweighted_bytes\tsamples\tshare_pct\tname");
  m.entrySet().stream().sorted((a,b)->Long.compare(b.getValue().weight,a.getValue().weight)).limit(count).forEach(e->System.out.printf(Locale.ROOT,"%d\t%d\t%.3f\t%s%n",e.getValue().weight,e.getValue().samples,weight==0?0:100.0*e.getValue().weight/weight,e.getKey()));
 }
 static String method(RecordedFrame f){var m=f.getMethod();return m.getType().getName()+"."+m.getName();}
 public static void main(String[] a)throws Exception{
  if(a.length!=3)throw new IllegalArgumentException("file start end");
  Instant start=Instant.parse(a[1]),end=Instant.parse(a[2]);if(!start.isBefore(end))throw new IllegalArgumentException("window");
  Map<String,Acc> classes=new HashMap<>(), sites=new HashMap<>(), paths=new HashMap<>(), roots=new HashMap<>(), threads=new HashMap<>();long weights=0,events=0,serverWeights=0,serverSamples=0;int gc=0;long gcMaxAfter=0,gcMinAfter=Long.MAX_VALUE,gcMaxBefore=0;
  try(var rec=new RecordingFile(Path.of(a[0]))){while(rec.hasMoreEvents()){
   var e=rec.readEvent();if(e.getStartTime().isBefore(start)||!e.getStartTime().isBefore(end))continue;
   String type=e.getEventType().getName();
   if(type.equals("jdk.GCHeapSummary")){
    long used=e.getLong("heapUsed");String when=e.getString("when");if(when.equalsIgnoreCase("After GC")){gc++;gcMaxAfter=Math.max(gcMaxAfter,used);gcMinAfter=Math.min(gcMinAfter,used);}else gcMaxBefore=Math.max(gcMaxBefore,used);
   }
   if(!type.equals("jdk.ObjectAllocationSample"))continue;
   long w=e.getLong("weight");if(w<0)continue;events++;weights+=w;
   var thread=e.getThread();String name=thread==null?"(unknown)":thread.getJavaName();add(threads,name,w);if(!"Server thread".equals(name))continue;serverSamples++;serverWeights+=w;
   var cl=e.getClass("objectClass");add(classes,cl==null?"(unknown)":cl.getName(),w);
   var st=e.getStackTrace();String top="(no stack)",root="no VillageMind frame",route="(no stack)";
   if(st!=null&&!st.getFrames().isEmpty()){
    top=method(st.getFrames().getFirst());
    for(int i=0;i<st.getFrames().size();i++){String m=method(st.getFrames().get(i));if(m.startsWith("br.villagemind.")){root=m.startsWith("br.villagemind.qa.")?"QA fixture: "+m:"product: "+m;route=root+" <- "+(i==0?"direct allocation":method(st.getFrames().get(i-1)));break;}}
   }
   add(sites,top,w);add(roots,root,w);add(paths,route,w);
  }}
  System.out.println("window_start="+start+"\nwindow_end="+end+"\nseconds="+Duration.between(start,end).toMillis()/1000.0+"\nsampled_events_all="+events+"\nweighted_bytes_all="+weights+"\nserver_sample_events="+serverSamples+"\nweighted_bytes_server="+serverWeights+"\ngc_after_count="+gc+"\ngc_after_min="+(gc==0?0:gcMinAfter)+"\ngc_after_max="+gcMaxAfter+"\ngc_before_max="+gcMaxBefore);
  rows("All threads",threads,weights,12);rows("Server thread allocated classes",classes,serverWeights,30);rows("Server allocation stack tops",sites,serverWeights,30);rows("Nearest VillageMind frame (QA distinct)",roots,serverWeights,40);rows("Nearest VillageMind frame and its called frame",paths,serverWeights,40);
 }
}
