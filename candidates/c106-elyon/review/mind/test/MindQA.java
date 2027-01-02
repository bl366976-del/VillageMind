import dev.villagemind.elyon.ElyonMind;
import dev.villagemind.elyon.ElyonMind.*;
import java.util.*;
import java.util.zip.ZipFile;
public final class MindQA{
 static final UUID A=new UUID(1,2),B=new UUID(2,1);
 static final Set<String> VOICES=Set.of("question","yes","no","surprise","laugh","sad","angry","fear","shy","love","effort","rest");
 static final Set<String> MOVES=Set.of("idle","bow","laugh","wink","sigh","salute","talk","shrug","point","listen","gaze","smile","shy","cry","proud","angry","afraid","tired","dance","spin","play","sing","cast","protect","flee","read","write","adjust","hair","clap","surprise");
 static int checks=0;
 static void test(boolean flag,String why){checks++;if(!flag)throw new AssertionError(why);}
 static void valid(Cue cue){
  test(VOICES.contains(cue.voice()),cue.toString());
  test(MOVES.contains(cue.motion().split("_")[0]),cue.toString());
  test(cue.track()>=0&&cue.track()<=100&&cue.action().equals("perform")== (cue.track()>0),cue.toString());
 }
 static ElyonMind blank(){return ElyonMind.load(null);}
 static ElyonMind cycle(ElyonMind m){
  String saved=m.save();ElyonMind b=ElyonMind.load(saved);
  test(b.readable()&&saved.equals(b.save()),"ciclo instável");return b;
 }
 public static void main(String[] args)throws Exception{
  System.out.println("Java "+System.getProperty("java.runtime.version"));
  ElyonMind e=blank();test(e.traits().equals(ElyonMind.VESPER),"traços");test(e.bond(A).trust()==18,"confiança inicial");
  for(int i=0;i<100;i++)valid(e.react(A,i,"gift"));
  test(e.bond(A).trust()==18&&!e.mutual(A,true,true),"presente comprou afeto");
  for(int i=0;i<10;i++)e.react(A,3000+i*3000,"help");e=cycle(e);
  test(e.bond(A).relation()==Relation.DEEP&&e.bond(B).relation()==Relation.STRANGER,"vazamento de vínculo");
  test(!e.mutual(A,false,true)&&!e.mutual(A,true,false),"consentimento ausente");
  test(e.react(A,31000,"serenade").track()==0,"foi imposta serenata");
  test(e.mutual(A,true,true)&&e.react(A,32000,"serenade").track()==96,"reciprocidade");
  valid(e.react(A,32500,"reject"));
  test(e.bond(A).relation()!=Relation.MUTUAL&&e.react(A,32600,"serenade").track()==0,"consentimento revogado");
  valid(e.react(A,33000,"hit"));test(e.bond(A).relation()==Relation.RUPTURE,"agressão sem efeito");
  for(int i=2;i<100;i++)e.react(new UUID(i,i),34000+i,"talk");
  test(e.bond(A).relation()==Relation.RUPTURE,"amnésia por fila");
  valid(e.react(A,35000,"apology"));test(e.bond(A).relation()==Relation.REPAIR,"pedido");
  e=cycle(e);test(e.react(A,35100,"reconcile").track()==0,"reconciliação instantânea");
  test(e.react(A,37400,"reconcile").track()==94,"reconciliação gradual");
  int before=e.bond(A).trust();e.witness(A,B,false,"hit",37500);
  test(e.bond(A).trust()==before&&!e.diary().getLast().direct()&&e.diary().getLast().source().equals(B),"boato como prova");
  e.visit(Place.SHELTER,"minecraft:overworld",2,3,4,37501);e=cycle(e);
  test(e.locate(Place.SHELTER).orElseThrow().z()==4,"perdeu referência espacial");
  for(Place place:Place.values())e.visit(place,"d".repeat(64),100,1,-1,37900);
  for(int i=0;i<50;i++)e.witness(A,B,false,"a".repeat(64),38000+i);
  test(e.diary().size()==24,"histórico ilimitado");
  e=cycle(e);System.out.println("save.max.tested.chars="+e.save().length());
  String bad=e.save().substring(0,40)+"++";
  ElyonMind broken=ElyonMind.load(bad);test(!broken.readable()&&broken.save().equals(bad),"dado inválido sobrescrito");
  String raw=e.save();char c=raw.charAt(100);
  ElyonMind damaged=ElyonMind.load(raw.substring(0,100)+(c=='A'?'B':'A')+raw.substring(101));test(!damaged.readable(),"CRC");
  test(ElyonMind.load("").readable(),"vazio");
  e=blank();e.react(A,0,"insult");int strength=e.intensity(Emotion.IRRITATION);
  e.think(1800,1200,false,false,false,0,1f);
  test(e.intensity(Emotion.IRRITATION)>0&&e.intensity(Emotion.IRRITATION)<strength,"emoção sem decaimento gradual");
  e=blank();e.think(0,6500,false,false,false,1,1);
  Cue first=e.think(100,6600,false,false,false,1,1);valid(first);test(first.track()==1,"estreia");
  e=cycle(e);test(e.react(null,110,"first").track()==0,"estreia repetida");
  test(e.think(120,6700,true,false,true,2,1).action().equals("flee"),"ameaça não interrompe música");
  test(e.think(180,6700,false,false,false,2,1).action().equals("flee"),"retorno precoce");
  test(e.think(250,6800,false,false,false,2,1).action().equals("rest"),"sem recuperação");
  test(e.think(400,6900,false,true,false,2,1).action().equals("seek_shelter"),"chuva");
  test(e.think(700,16000,false,false,false,2,1).action().equals("rest"),"sono");
  test(e.think(1000,800,false,false,true,2,.1f).action().equals("flee"),"ferimento ignorado");
  e=blank();test(e.think(0,3000,false,false,false,0,1).action().equals("rehearse"),"ensaio");
  test(e.think(11000,11000,false,false,false,0,1).action().equals("diary"),"diário");
  e=blank();
  for(String event:List.of("talk","gift","compliment","joke","insult","reject","apology","help","hit","comfort","skirt","story","pip",
      "solar","festival","tavern","duel","defense","goodbye","collective","serenade","reconcile","encounter","dance","first","ballad",
      "lute","rescue","return","advice","golem","performance_done","magic_done"))valid(blank().react(A,300,event));
  e.react(A,10,"story");e.react(A,100,"story");e.react(A,200,"disc:minecraft:music_disc_13");
  test(e.react(A,300,"story").track()==0,"choque de músicas");e.react(null,301,"disc_end");
  test(e.react(A,400,"story").track()==1,"balada perdida");
  test(e.react(A,410,"pip").motion().equals("wink")&&e.react(A,490,"pip").track()==31,"Pip");
  test(e.react(A,510,"solar").motion().equals("gaze")&&e.react(A,590,"solar").track()==62,"Sol");
  Set<String> songs=new TreeSet<>();
  if(args.length>0){
   try(ZipFile client=new ZipFile(args[0])){
    client.stream().map(z->z.getName()).filter(s->s.startsWith("data/minecraft/jukebox_song/")&&s.endsWith(".json"))
       .map(s->s.substring(s.lastIndexOf('/')+1,s.length()-5)).forEach(songs::add);
   }
   test(songs.equals(ElyonMind.discs()),"registro diverge de "+songs);
  }else songs.addAll(ElyonMind.discs());
  Set<String> openings=new HashSet<>(),closings=new HashSet<>();
  for(String id:songs){
   e=blank();Cue cue=e.react(null,20,"disc:minecraft:music_disc_"+id);valid(cue);openings.add(cue.text());
   test(cue.action().equals("listen")&&cue.track()==0,"sobreposição");
   test(e.react(null,30,"disc:minecraft:"+id).text().isEmpty(),"trigger duplicado");
   Cue end=cycle(e).react(null,500,"disc_end");valid(end);closings.add(end.text());
  }
  test(openings.size()==songs.size()&&closings.size()==songs.size(),"fala genérica");
  System.out.println("discs="+songs+" distinct_openings="+openings.size()+" distinct_closings="+closings.size());
  for(String k:List.of("villagemind:music.juramento_solar","villagemind:music.aldeia_que_respira","villagemind:music.aurora_solar")){
   e=blank();Cue localCue=e.react(null,2,"disc:"+k);valid(localCue);
   test(openings.add(localCue.text()) && cycle(e).currentDisc().equals(k),"disco local "+k);
   test(closings.add(e.react(null,50,"disc_end").text()),"final "+k);
  }
  System.out.println("local_discs=3 total_openings="+openings.size()+" total_closings="+closings.size());
  valid(blank().react(null,1,"disc:testmod:cat"));
  test(!openings.contains(blank().react(null,1,"disc:testmod:cat").text()),"colisão de namespace");
  e=blank();long previous=-9999;int plays=0;
  for(int t=0;t<72000;t+=20){
   Cue c1=e.think(t,t,false,false,false,3,1);
   if(c1.track()>0){test(t-previous>=400,"repetição de apresentação");previous=t;plays++;}
  }
  test(plays>=3,"rotina travada");
  System.out.println("simulated_days=3 intentional_starts_no_player_audio="+plays+" assertions="+checks+" PASS");
 }
}
