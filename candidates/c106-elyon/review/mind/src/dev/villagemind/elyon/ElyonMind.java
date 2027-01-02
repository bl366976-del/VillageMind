package dev.villagemind.elyon;
import java.io.*;
import java.util.*;
import java.util.zip.CRC32;

/** Um controlador por aldeão adulto, executado na thread de servidor. */
public final class ElyonMind {
 public record Cue(String text,String voice,String motion,int track,String action){}
 public record Traits(int charisma,int sarcasm,int creativity,int vanity,int empathy,int pride,int bravery,int trust,int romanticOpenness,int sensitivity,int drama,int independence,int curiosity){
  public Traits{for(int t:new int[]{charisma,sarcasm,creativity,vanity,empathy,pride,bravery,trust,romanticOpenness,sensitivity,drama,independence,curiosity})if(t<0||t>100)throw new IllegalArgumentException();}
 }
 public static final Traits VESPER=new Traits(98,95,97,90,85,92,75,18,12,94,96,95,83);
 public enum Emotion{HAPPINESS,SADNESS,SHAME,PRIDE,IRRITATION,JEALOUSY,ADMIRATION,CURIOSITY,FEAR,ANXIETY,TRUST,AFFECTION,DISAPPOINTMENT,NOSTALGIA,LONELINESS,ENTHUSIASM,EMBARRASSMENT,GRATITUDE}
 public enum Relation{STRANGER,ACQUAINTANCE,FRIEND,CLOSE,DEEP,MUTUAL,RUPTURE,REPAIR}
 public enum Place{HOME,TAVERN,STAGE,SHOP,SHELTER}
 public record Landmark(String dimension,int x,int y,int z,long visited){}
 public record Episode(long tick,UUID subject,UUID source,boolean direct,String event){}
 public record Bond(int trust,int familiarity,Relation relation){}
 public static final String DIARY="Corações que Não Deveriam Importar";
 private static final long NEVER=-1_000_000;
 private static final Cue QUIET=new Cue("","rest","idle",0,"idle");
 private static final Set<String> STAGE=Set.of("first","ballad","story","pip","solar","serenade","festival","duel","collective","tavern","golem","dance");
 private static final Set<String> CROWD=Set.of("festival","duel","collective","tavern","golem","dance");
 private static final Set<String> EVENTS=Set.of("talk","gift","compliment","joke","insult","reject","apology","help","hit","comfort","skirt","story","pip","solar","festival","tavern","duel","defense","goodbye","collective","serenade","reconcile","encounter","dance","first","ballad","lute","rescue","return","advice","golem","performance_done","magic_done");
 private static final class Contact{
  int trust,talks,phase; boolean consent; long positive=NEVER,lastTalk=NEVER,injury=NEVER;
  Contact(int t){trust=t;}
  Relation status(){
   if(phase==2)return Relation.RUPTURE;
   if(phase==1)return Relation.REPAIR;
   if(consent&&trust>=82)return Relation.MUTUAL;
   if(trust>=82)return Relation.DEEP;
   if(trust>=65)return Relation.CLOSE;
   if(trust>=46)return Relation.FRIEND;
   return talks>0?Relation.ACQUAINTANCE:Relation.STRANGER;
  }
 }
 private final LinkedHashMap<UUID,Contact> people=new LinkedHashMap<>();
 private final ArrayDeque<Episode> episodes=new ArrayDeque<>();
 private final EnumMap<Place,Landmark> places=new EnumMap<>(Place.class);
 private final double[] affect=new double[Emotion.values().length];
 private final int[] specialties=new int[5];
 private Traits traits=VESPER;
 private int story,performances,lastTrack,previousTrack,flags,verse,turn;
 private long clock=-1,nextShow=NEVER,nextThought=NEVER,audienceSince=-1,lastDanger=NEVER,lastWritten=NEVER,lastPractice=NEVER,lastSpeech=NEVER,discStart=NEVER;
 private boolean threatened;
 private double fatigue,company,inspiration=48;
 private String disc="",preserved;
 private ElyonMind(){}
 public Traits traits(){return traits;}
 public void configure(Traits profile){traits=Objects.requireNonNull(profile);}
 public int intensity(Emotion e){return (int)Math.round(affect[e.ordinal()]);}
 public double fatigue(){return fatigue;}
 public int[] skills(){return specialties.clone();}
 public List<Episode> diary(){return List.copyOf(episodes);}
 public Optional<Landmark> locate(Place place){return Optional.ofNullable(places.get(place));}
 public boolean readable(){return preserved==null;}
 public static Set<String> discs(){return ElyonDiscs.keys();}
 public String currentDisc(){return ElyonDiscs.source(disc);}
 private static final java.util.regex.Pattern ID=java.util.regex.Pattern.compile("[a-z0-9_./:-]{1,64}");
 private static boolean validId(String s){return s!=null&&ID.matcher(s).matches();}
 public void visit(Place place,String dimension,int x,int y,int z,long tick){
  if(validId(dimension))places.put(place,new Landmark(dimension,x,y,z,tick));
 }
 public void witness(UUID subject,UUID source,boolean direct,String event,long tick){
  if(!validId(event)||(!direct&&source==null))return;
  if(episodes.size()>=24)episodes.removeFirst();
  episodes.addLast(new Episode(tick,subject,source,direct,event));
 }
 public Bond bond(UUID who){
  Contact c=people.get(who);return c==null?new Bond(traits.trust,0,Relation.STRANGER):new Bond(c.trust,c.talks,c.status());
 }
 public boolean mutual(UUID who,boolean bothAdults,boolean bothAgreed){
  Contact c=people.get(who);if(c==null)return false;
  c.consent=bothAdults&&bothAgreed&&c.trust>=82&&c.phase==0&&traits.romanticOpenness>0;
  return c.consent;
 }
 private Contact contact(UUID id){
  if(id==null)return new Contact(traits.trust);
  Contact c=people.remove(id);
  if(c==null){
   if(people.size()>=32){
    UUID victim=null;int priority=Integer.MAX_VALUE;
    for(var entry:people.entrySet()){
     Contact old=entry.getValue();int score=old.phase!=0?200:old.consent?150:old.trust;
     if(score<priority){victim=entry.getKey();priority=score;}
    }
    if(priority>=200)return new Contact(traits.trust);
    people.remove(victim);
   }
   c=new Contact(traits.trust);
  }
  people.put(id,c);return c;
 }
 private static double bound(double x){return Math.max(0,Math.min(100,x));}
 private void feel(Emotion e,int delta){int i=e.ordinal();affect[i]=bound(affect[i]+delta);}
 private void advance(long now){
  if(clock>=0&&now>clock){
   double dt=Math.min(240000L,now-clock),slow=Math.exp(-dt/9600),fast=Math.exp(-dt/1050);
   for(Emotion e:Emotion.values())affect[e.ordinal()]*=switch(e){
    case TRUST,AFFECTION,NOSTALGIA,DISAPPOINTMENT,GRATITUDE,LONELINESS -> slow;
    default -> fast;
   };
   company=bound(company-dt/330);inspiration=bound(inspiration+dt*traits.creativity/72000);
  }
  clock=Math.max(clock,now);
 }
 private void reward(Contact c,long now,int amount){
  if(now-c.positive<2400||c.phase!=0)return;
  c.positive=now;c.trust=Math.min(100,c.trust+amount);feel(Emotion.TRUST,amount);
 }
 private boolean first(int bit){int m=1<<bit;boolean b=(flags&m)==0;flags|=m;return b;}
 private String choose(String a,String b,String c){return switch(Math.floorMod(turn++,3)){case 0->a;case 1->b;default->c;};}
 private Cue line(String text,String voice,String move){return new Cue(text,voice,move,0,"social");}
 private Cue song(long now,int track,String text,String voice,String move){
  if(!disc.isEmpty()||threatened)return line(text,voice,"listen");
  previousTrack=lastTrack;lastTrack=track;nextShow=now+1800;
  return new Cue(text,voice,move,track,"perform");
 }
 private Cue story(long now){
  feel(Emotion.NOSTALGIA,28);
  switch(story){
   case 0:story=1;feel(Emotion.SHAME,21);
    return line("No festival, eu levei uma carta. Ele a leu em voz alta. A praça riu antes de eu chegar ao último verso.","sad","sigh");
   case 1:story=2;feel(Emotion.PRIDE,36);
    return line("Ajeitei a saia, respirei e pensei… Passei a vida inteira tentando ser a escolha de alguém. Que desperdício de talento. A partir de hoje, sou eu quem escolhe.","yes","adjust");
   case 2:story=3;feel(Emotion.HAPPINESS,20);
    return song(now,1,"A risada deles tinha um ritmo. Roubei o compasso. Nasceu assim A Balada dos Idiotas que Me Perderam.","laugh","proud");
   case 3:story=4;return line("Antes, eu implorava por um lugar no coração dos outros. Hoje, eles imploram por um lugar na minha plateia.","laugh","bow");
   default:return line("Faltava uma coisa naquela história. Aprender que posso escolher a companhia também.","shy","smile");
  }
 }
 public Cue react(UUID who,long now,String event){
  if(event==null||event.isEmpty()||event.length()>160||!readable())return QUIET;
  advance(now);
  if(event.startsWith("disc:")){
   if(threatened)return QUIET;
   String key=ElyonDiscs.key(event.substring(5));var r=ElyonDiscs.response(key);
   if(disc.equals(key)&&now-discStart<7200)return new Cue("","rest",r.move(),0,"listen");
   disc=key;discStart=now;nextShow=now+600;feel(Emotion.CURIOSITY,30);
   witness(who,null,true,"disc:"+key,now);return new Cue(r.opening(),r.voice(),r.move(),0,"listen");
  }
  if(event.equals("disc_end")){
   if(disc.isEmpty())return QUIET;
   var r=ElyonDiscs.response(disc);disc="";nextShow=now+500;
   return line(r.closing(),"yes",r.coda());
  }
  if(!EVENTS.contains(event))return QUIET;
  if(STAGE.contains(event)&&(!disc.isEmpty()||threatened))return QUIET;
  if(CROWD.contains(event))for(var past:episodes)if(past.direct&&past.event.equals(event)&&now-past.tick<600)return QUIET;
  if(event.equals("performance_done")){
   if(threatened||!disc.isEmpty())return QUIET;
   performances=Math.min(1000000,performances+1);specialties[1]=Math.min(100,specialties[1]+1);inspiration=bound(inspiration-13);
   nextShow=now+1050;return line("Obrigado por ficarem até a nota que quase não se ouve.","yes","bow");
  }
  Contact c=contact(who);witness(who,null,true,event,now);
  lastSpeech=now;nextThought=now+160;nextShow=Math.max(nextShow,now+420);
  if(who!=null)company=bound(company+8);
  switch(event){
   case "hit","insult" -> {
    boolean harm=event.equals("hit");c.trust=Math.max(0,c.trust-(harm?34:16));c.phase=2;c.injury=now;c.consent=false;
    feel(Emotion.IRRITATION,42);feel(Emotion.DISAPPOINTMENT,traits.sensitivity/3);
    if(harm){feel(Emotion.FEAR,36);return new Cue(who==null?"Ai! Preciso me afastar.":"Pare. Eu vou sair daqui.","fear","flee",0,"flee");}
    return line("Se um pedaço de tecido ameaça sua masculinidade, talvez o tecido não seja o problema.","angry","angry");
   }
   case "apology","reconcile" -> {
    if(c.phase==2){c.phase=1;c.injury=now;return line("Eu ouvi o pedido. Agora me dê um pouco de tempo.","sad","listen");}
    if(c.phase==1){
     if(!disc.isEmpty()||threatened||now-c.injury<2400)return line("Ainda estou pensando. Respeite esse silêncio.","no","sigh");
     c.phase=0;c.positive=now;feel(Emotion.GRATITUDE,22);return song(now,94,"Podemos começar de novo. Uma linha de cada vez.","shy","bow");
    }
    return line("Estamos em paz. Guarde o discurso para a próxima peça.","yes","smile");
   }
   case "reject" -> {
    c.consent=false;feel(Emotion.SADNESS,traits.sensitivity/3);feel(Emotion.EMBARRASSMENT,20);
    return line(choose("Obrigado por dizer. Prefiro uma resposta sincera a um bis por pena.","Então guardo a flor. Pode ficar com a canção.","Entendi. Boa noite, de coração."),"shy","bow");
   }
   case "comfort","help","rescue" -> {
    reward(c,now,event.equals("rescue")?12:7);feel(Emotion.GRATITUDE,traits.empathy/3);feel(Emotion.ANXIETY,-18);feel(Emotion.AFFECTION,10);
    return line(c.phase!=0?"Agradeço o gesto. Ainda preciso de espaço.":choose("Você ficou. Eu tinha ensaiado o que dizer se fosse embora.","Geralmente resolvo isso sozinho. Hoje foi bom ter ajuda.","Vou deixar um lugar ao meu lado, se quiser."),"shy","smile");
   }
  }
  if(c.phase!=0)return line(c.phase==2?"Não vou tocar para você hoje.":"Ainda preciso de um pouco de distância.","no","sigh");
  switch(event){
   case "encounter","return","talk" -> {
    boolean newFriend=c.talks==0;long gap=now-c.lastTalk;
    if(!newFriend&&gap>=2400)reward(c,now,4);
    c.lastTalk=now;c.talks=Math.min(65535,c.talks+1);feel(Emotion.CURIOSITY,traits.curiosity/5);
    if(newFriend)return line("Élyon Vesper, bardo dos corações partidos. Se veio pedir uma serenata, comece pelo seu nome.","question","salute");
    if(c.trust>=46&&gap>24000)return line("Guardei o lugar perto da janela. Fazia tempo, hein?","love","smile");
    if(c.trust>=65&&story<4&&gap>=1200&&disc.isEmpty()&&!threatened)return story(now);
    if(c.trust>=46)return line(choose("Escrevi um refrão e deixei sua parte em branco. Quer tentar?","Sabe o que é raro? Alguém com quem o silêncio não pesa.","Ainda tenho medo de precisar dos outros. Mas hoje quis que você viesse."),"shy","smile");
    if(intensity(Emotion.SADNESS)>20)return line("Hoje a minha melhor companhia é uma página em branco.","sad","sigh");
    return line(choose("Finalmente alguém nesta vila desenvolveu bom gosto.","Se eu te der a primeira nota, que história me conta?","Meu coração está fechado para reformas. Tente novamente em três estações."),"yes","talk");
   }
   case "gift" -> {feel(Emotion.GRATITUDE,15);return line(choose("Suborno emocional? Que deselegante… Tem mais?","Que gentileza. E não, isso não compra um sim.","Antes que pergunte, presentes não reservam meu coração."),"laugh","wink");}
   case "compliment" -> {feel(Emotion.PRIDE,traits.vanity/4);feel(Emotion.EMBARRASSMENT,14);return line(choose("Eu sei. Mas gostei de ouvir.","A costureira merece metade desse elogio.","Repare no bordado. Só brilha quando eu giro."),"shy","hair");}
   case "joke" -> {feel(Emotion.HAPPINESS,22);return line(traits.sarcasm>75?"Vou rir baixinho, para proteger a sua reputação.":"Essa eu não esperava.","laugh","laugh");}
   case "skirt" -> {return line(choose("Porque fica maravilhosa em mim.","Eu já usava saia antes de escrever a primeira serenata.","Dá uma volta comigo e me diz se uma calça faria esse arco."),"yes","adjust");}
   case "story","ballad" -> {return story(now);}
   case "serenade" -> {
    if(!c.consent)return line("Uma canção de amizade, talvez? Não prometo mais que isso.","question","shy");
    feel(Emotion.AFFECTION,28);return song(now,96,"Esta parte eu não ensaiei. Posso cantar mesmo assim?","love","sing");
   }
   case "pip" -> {
    if(first(0))return line("Bela máscara! Perdeu o rosto?","laugh","wink");
    if(first(1))return song(now,31,"Pip, escolha uma nota. Qualquer uma. Não, a nota de cobrança não!","laugh","bow");
    return line("Se ele cair, segurem os guizos. O resto quica.","laugh","clap");
   }
   case "solar" -> {
    feel(Emotion.ADMIRATION,35);
    if(first(2))return line("Dois metros de músculos, um machado gigantesco e nenhuma noção de moda. Fascinante.","surprise","gaze");
    if(first(3))return song(now,62,"Alteza, marque o tempo. Com o pé, por favor. Gosto deste piso.","yes","point");
    return line("Olhe o sol no fio do machado. Devia existir uma nota dessa cor.","yes","gaze");
   }
   case "golem" -> {return song(now,34,"Um passo por vez, grandão. Temos poucas tábuas.","laugh","dance");}
   case "first" -> {if(!first(4))return line("O bis fica para outra noite.","yes","bow");return song(now,1,"Aos que perderam alguém… e principalmente aos que me perderam.","yes","bow");}
   case "festival" -> {return first(5)?song(now,23,"Hoje escolho a praça inteira. Todo mundo na roda!","yes","spin"):song(now,29,"A quem dança do próprio jeito!","laugh","dance");}
   case "tavern" -> {return song(now,25,"Os copos ficam na mesa. Preciso dessas mãos para o refrão.","yes","clap");}
   case "duel" -> {return song(now,92,"Quatro compassos meus. Depois você me contradiz.","question","point");}
   case "defense" -> {return line("Atrás da muralha! Os pequenos primeiro.","effort","protect");}
   case "goodbye" -> {return line(c.trust>=46?"Quando o caminho parecer comprido, cante aquela nossa parte.":"Boa estrada. E cuide dos seus sapatos.","shy","salute");}
   case "collective" -> {return song(now,98,"Comecem baixinho. Quero ouvir em que instante viramos uma só voz.","yes","sing");}
   case "magic_done" -> {specialties[4]=Math.min(100,specialties[4]+1);return QUIET;}
   case "dance" -> {specialties[2]=Math.min(100,specialties[2]+1);return line("Com licença, preciso de espaço para a bainha.","laugh","dance");}
   case "lute" -> {return line("Seis cordas, uma rosa de prata e um temperamento pior que o meu.","yes","proud");}
   case "advice" -> {return line("Não permita que a incapacidade de alguém de amar você determine o seu valor.","love","listen");}
   default -> {return QUIET;}
  }
 }
 public Cue think(long now,int dayTime,boolean danger,boolean raining,boolean playing,int listeners,float healthRatio){
  if(!readable())return QUIET;
  long elapsed=clock<0?0:Math.min(2400,Math.max(0,now-clock));advance(now);
  int hour=Math.floorMod(dayTime,24000);boolean night=hour>=13000&&hour<23000;
  boolean weak=Float.isFinite(healthRatio)&&healthRatio<.28f;
  fatigue=bound(fatigue+elapsed*(night&&!playing?-.012:playing?.008:.0025));
  if(danger||weak){
   boolean alarm=!threatened;threatened=true;lastDanger=now;audienceSince=-1;nextShow=Math.max(nextShow,now+600);
   if(alarm){feel(Emotion.FEAR,95-traits.bravery/2);feel(Emotion.ANXIETY,38);witness(null,null,true,danger?"danger":"injury",now);}
   return new Cue(alarm?(weak?"Preciso de abrigo!":"Saiam da praça! Por aqui!"):"","fear","flee",0,"flee");
  }
  if(threatened){
   if(now-lastDanger<100)return new Cue("","fear","afraid",0,"flee");
   threatened=false;feel(Emotion.FEAR,-20);
   return new Cue(listeners>0?"Todo mundo aqui? Esperem… preciso respirar.":"","rest","sigh",0,"rest");
  }
  if(listeners<=0)audienceSince=-1;else if(audienceSince<0)audienceSince=now;
  if(!disc.isEmpty()){if(now-discStart>12000){disc="";nextShow=now+500;}else return QUIET;}
  if(playing){nextShow=Math.max(nextShow,now+600);return QUIET;}
  if(now<nextThought)return QUIET;nextThought=now+100;
  if(raining){feel(Emotion.NOSTALGIA,2);return new Cue("","rest","sigh",0,"seek_shelter");}
  if(night||fatigue>82){fatigue=bound(fatigue-3);return new Cue("","rest","tired",0,"rest");}
  if(listeners>0&&now>=nextShow&&now-audienceSince>=100&&now-lastSpeech>=100){
   if((flags&16)==0)return react(null,now,"first");
   double play=.35*traits.charisma+.22*traits.drama+.25*inspiration+.25*intensity(Emotion.ENTHUSIASM)+Math.min(12,listeners*3)-.55*fatigue-.38*intensity(Emotion.FEAR)-.2*intensity(Emotion.IRRITATION);
   if(play>31){
    int group=hour>=11500?8:intensity(Emotion.GRATITUDE)>=16?9:intensity(Emotion.SADNESS)>20?4:listeners>=4?2:hour<5000?1:Math.floorMod(verse+5,10);
    int number=group*10+1+Math.floorMod(7*verse+++(int)(now/24000),10);
    while(number==lastTrack||number==previousTrack)number=group*10+1+number%10;
    feel(Emotion.ENTHUSIASM,20);company=bound(company+20);
    return song(now,number,switch(group){
     case 8->"Uma última, bem baixinho. Já acenderam as janelas.";
     case 9->"Hoje ouçam com carinho. Eu escrevi pensando em quem ficou.";
     case 4->"Esta não pede aplausos.";
     case 2->"A roda começa aqui. Eu marco o primeiro passo.";
     default->"Tenho uma nova. Se gostarem, me ensinem o refrão de volta.";
    },"yes","play");
   }
  }
  if(listeners<=0){
   if(company<8)feel(Emotion.LONELINESS,1);
   if(now-lastWritten>=6000&&(hour>10000||intensity(Emotion.SADNESS)>15)){
    lastWritten=now;specialties[3]=Math.min(100,specialties[3]+1);witness(null,null,true,"diary",now);nextThought=now+500;
    return new Cue("","rest","write",0,"diary");
   }
   if(now-lastPractice>=3000&&inspiration>30){
    lastPractice=now;inspiration=bound(inspiration-22);nextThought=now+340;specialties[0]=Math.min(100,specialties[0]+1);
    return new Cue("","rest","play",0,"rehearse");
   }
  }
  return QUIET;
 }
 private static void id(DataOutputStream out,UUID v)throws IOException{
  out.writeBoolean(v!=null);if(v!=null){out.writeLong(v.getMostSignificantBits());out.writeLong(v.getLeastSignificantBits());}
 }
 private static UUID id(DataInputStream in)throws IOException{return in.readBoolean()?new UUID(in.readLong(),in.readLong()):null;}
 private static int small(DataInputStream in,int max)throws IOException{int v=in.readUnsignedByte();if(v>max)throw new IOException();return v;}
 private static int value(double d){return (int)Math.round(bound(d)*100);}
 private static double fixed(DataInputStream in)throws IOException{int v=in.readUnsignedShort();if(v>10000)throw new IOException();return v/100d;}
 public String save(){
  if(preserved!=null)return preserved;
  try{
   ByteArrayOutputStream bytes=new ByteArrayOutputStream();
   DataOutputStream out=new DataOutputStream(bytes);out.writeInt(0x45564D01);
   for(int t:new int[]{traits.charisma,traits.sarcasm,traits.creativity,traits.vanity,traits.empathy,traits.pride,traits.bravery,traits.trust,traits.romanticOpenness,traits.sensitivity,traits.drama,traits.independence,traits.curiosity})out.writeByte(t);
   for(double d:affect)out.writeShort(value(d));
   out.writeShort(value(fatigue));out.writeShort(value(company));out.writeShort(value(inspiration));
   for(int skill:specialties)out.writeByte(skill);
   out.writeByte(story);out.writeInt(performances);out.writeByte(lastTrack);out.writeByte(previousTrack);
   out.writeInt(flags);out.writeInt(verse);out.writeInt(turn);
   for(long t:new long[]{clock,nextShow,nextThought,audienceSince,lastDanger,lastWritten,lastPractice,lastSpeech,discStart})out.writeLong(t);
   out.writeBoolean(threatened);out.writeUTF(disc);out.writeByte(people.size());
   for(var item:people.entrySet()){
    id(out,item.getKey());Contact c=item.getValue();out.writeByte(c.trust);out.writeShort(c.talks);out.writeByte(c.phase);
    out.writeBoolean(c.consent);out.writeLong(c.positive);out.writeLong(c.lastTalk);out.writeLong(c.injury);
   }
   out.writeByte(episodes.size());
   for(Episode e:episodes){out.writeLong(e.tick);id(out,e.subject);id(out,e.source);out.writeBoolean(e.direct);out.writeUTF(e.event);}
   out.writeByte(places.size());
   for(var entry:places.entrySet()){
    Landmark p=entry.getValue();out.writeByte(entry.getKey().ordinal());out.writeUTF(p.dimension);
    out.writeInt(p.x);out.writeInt(p.y);out.writeInt(p.z);out.writeLong(p.visited);
   }
   CRC32 crc=new CRC32();crc.update(bytes.toByteArray());out.writeInt((int)crc.getValue());
   return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes.toByteArray());
  }catch(IOException impossible){throw new UncheckedIOException(impossible);}
 }
 public static ElyonMind load(String data){
  if(data==null||data.isEmpty())return new ElyonMind();
  try{
   if(data.length()>8192)throw new IOException();
   byte[] raw=Base64.getUrlDecoder().decode(data);if(raw.length<8)throw new IOException();
   CRC32 crc=new CRC32();crc.update(raw,0,raw.length-4);var in=new DataInputStream(new ByteArrayInputStream(raw));
   if(in.readInt()!=0x45564D01)throw new IOException();
   ElyonMind m=new ElyonMind();
   m.traits=new Traits(small(in,100),small(in,100),small(in,100),small(in,100),small(in,100),small(in,100),small(in,100),small(in,100),small(in,100),small(in,100),small(in,100),small(in,100),small(in,100));
   for(int i=0;i<m.affect.length;i++)m.affect[i]=fixed(in);
   m.fatigue=fixed(in);m.company=fixed(in);m.inspiration=fixed(in);
   for(int i=0;i<m.specialties.length;i++)m.specialties[i]=small(in,100);
   m.story=small(in,4);m.performances=in.readInt();m.lastTrack=small(in,100);m.previousTrack=small(in,100);
   m.flags=in.readInt();m.verse=in.readInt();m.turn=in.readInt();
   m.clock=in.readLong();m.nextShow=in.readLong();m.nextThought=in.readLong();m.audienceSince=in.readLong();m.lastDanger=in.readLong();m.lastWritten=in.readLong();m.lastPractice=in.readLong();m.lastSpeech=in.readLong();m.discStart=in.readLong();
   m.threatened=in.readBoolean();m.disc=in.readUTF();
   if(!m.disc.isEmpty()&&!ElyonDiscs.key(m.disc).equals(m.disc))throw new IOException();
   int n=small(in,32);
   for(int i=0;i<n;i++){
    UUID who=id(in);if(who==null)throw new IOException();
    Contact c=new Contact(small(in,100));c.talks=in.readUnsignedShort();c.phase=small(in,2);
    c.consent=in.readBoolean();c.positive=in.readLong();c.lastTalk=in.readLong();c.injury=in.readLong();m.people.put(who,c);
   }
   n=small(in,24);
   for(int i=0;i<n;i++){
    long when=in.readLong();UUID subject=id(in),source=id(in);boolean direct=in.readBoolean();String key=in.readUTF();
    if(!validId(key)||(!direct&&source==null))throw new IOException();m.witness(subject,source,direct,key,when);
   }
   n=small(in,Place.values().length);
   for(int i=0;i<n;i++){
    var spot=Place.values()[small(in,Place.values().length-1)];String dimension=in.readUTF();
    if(!validId(dimension))throw new IOException();m.visit(spot,dimension,in.readInt(),in.readInt(),in.readInt(),in.readLong());
   }
   if(in.readInt()!=(int)crc.getValue()||in.available()!=0)throw new IOException();return m;
  }catch(IllegalArgumentException|IOException invalid){ElyonMind inert=new ElyonMind();inert.preserved=data;return inert;}
 }
}
