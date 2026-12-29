import jdk.jfr.consumer.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
/** Samples-only CPU profile: not exact method-time measurement, no extrapolation. */
public class N500CpuReport {
 static void add(Map<String,Long> m,String k){m.merge(k,1L,Long::sum);}
 static String method(RecordedFrame f){var m=f.getMethod();return m.getType().getName()+"."+m.getName();}
 static void print(String h,Map<String,Long> m,long total,int cap){System.out.println("\n"+h+"\nobservations\tshare_pct\tname");m.entrySet().stream().sorted((a,b)->Long.compare(b.getValue(),a.getValue())).limit(cap).forEach(e->System.out.printf(Locale.ROOT,"%d\t%.3f\t%s%n",e.getValue(),100.0*e.getValue()/Math.max(1,total),e.getKey()));}
 public static void main(String[] args)throws Exception{
  if(args.length!=3)throw new IllegalArgumentException("jfr start end");Instant start=Instant.parse(args[1]),end=Instant.parse(args[2]);if(!start.isBefore(end))throw new IllegalArgumentException("window");
  long samples=0,server=0;Map<String,Long> threads=new HashMap<>(),top=new HashMap<>(),inclusive=new HashMap<>(),nearest=new HashMap<>();
  try(var file=new RecordingFile(Path.of(args[0]))){while(file.hasMoreEvents()){
   var e=file.readEvent();if(e.getStartTime().isBefore(start)||!e.getStartTime().isBefore(end)||!e.getEventType().getName().equals("jdk.ExecutionSample"))continue;
   samples++;var t=e.getThread("sampledThread");String thread=t==null?"unknown":t.getJavaName();add(threads,thread);if(!"Server thread".equals(thread))continue;server++;
   var s=e.getStackTrace();if(s==null||s.getFrames().isEmpty())continue;
   add(top,method(s.getFrames().getFirst()));Set<String> seen=new HashSet<>();String root="no VillageMind frame";
   for(var f:s.getFrames()){String m=method(f);if(seen.add(m))add(inclusive,m);if(root.equals("no VillageMind frame")&&m.startsWith("br.villagemind."))root=m.startsWith("br.villagemind.qa.")?"QA fixture: "+m:"product: "+m;}add(nearest,root);
  }}
  System.out.println("window_start="+start+"\nwindow_end="+end+"\nseconds="+Duration.between(start,end).toMillis()/1000.0+"\nsampled_events="+samples+"\nserver_samples="+server);print("Threads",threads,samples,15);print("Server top frame",top,server,40);print("Server inclusive (one count per method per stack; overlapping)",inclusive,server,60);print("Nearest VillageMind frame",nearest,server,40);
 }
}
