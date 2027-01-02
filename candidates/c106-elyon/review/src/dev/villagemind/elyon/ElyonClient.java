package dev.villagemind.elyon;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.npc.villager.Villager;
import java.util.*;
import java.nio.file.*;
import java.io.*;
import static dev.villagemind.elyon.Elyon.*;

public final class ElyonClient implements ClientModInitializer {
 public record Pose(boolean active,String motion,int track,float seconds,float beat,int stringNo,int fret,float attack,float jaw){}
 record Finger(int ms,int stringNo,int fret,int force){}
 static final Map<Integer,PlayerState> cast=new HashMap<>();
 static final Map<Integer,Finger[]> cache=new LinkedHashMap<>(8,.75f,true){
  protected boolean removeEldestEntry(Map.Entry<Integer,Finger[]> e){return size()>4;}
 };
 static final int[] lengths={220,155,205,145,137,310,180,185,250,290,145,310};
 static float voiceVolume=.83f,musicVolume=.84f,speed=1;
 static Object level;
 public void onInitializeClient(){
  Properties p=new Properties();
  Path cfg=FabricLoader.getInstance().getConfigDir().resolve("villagemind-elyon.properties");
  try{
   if(!Files.exists(cfg))Files.writeString(cfg,"voice=0.83\nmusic=0.84\nrhythm=1.0\n");
   try(var f=Files.newInputStream(cfg)){p.load(f);}
   voiceVolume=option(p,"voice",.83f,0,1);musicVolume=option(p,"music",.84f,0,1);speed=option(p,"rhythm",1,.6f,1.8f);
  }catch(IOException|IllegalArgumentException ex){System.err.println("VillageMind | Élyon config: "+ex);}
  ClientTickEvents.END_CLIENT_TICK.register(ElyonClient::tick);
 }
 static float option(Properties p,String name,float def,float min,float max){
  float n=Float.parseFloat(p.getProperty(name,""+def));return Float.isFinite(n)?Math.clamp(n,min,max):def;
 }
 static Finger[] loadFingers(int track){
  try(var r=new BufferedReader(new InputStreamReader(ElyonClient.class.getResourceAsStream("/elyon/cues/"+num(track)+".csv")))){
   return r.lines().map(l->{var f=l.split(",");return new Finger(Integer.parseInt(f[0]),Integer.parseInt(f[1]),Integer.parseInt(f[2]),Integer.parseInt(f[3]));}).sorted(Comparator.comparingInt(Finger::ms)).toArray(Finger[]::new);
  }catch(IOException ex){throw new UncheckedIOException(ex);}
 }
 static class Channel extends AbstractTickableSoundInstance{
  final Villager actor; float gain;final long origin;
  Channel(Villager v,int n){
   super(sounds.get("song."+num(n)),SoundSource.RECORDS,v.getRandom());actor=v;gain=musicVolume;volume=gain;
   x=v.getX();y=v.getY()+1;z=v.getZ();origin=net.minecraft.core.BlockPos.containing(x,y,z).asLong();
  }
  public void tick(){
   if(actor.isRemoved()||!actor.isAlive()||actor.isSilent()){stop();return;}
   x=actor.getX();y=actor.getY()+1;z=actor.getZ();volume+=(gain-volume)*.25f;
  }
 }
 static final class PlayerState{
  final Villager v;
  String scene="",speech="",motion="idle",tone;
  int track,units,pause,part,next,voiceIndex,accent,syllable;
  long began,gesture,until,voiceAt;
  float jawMs,elapsed,rate,phraseAt;
  boolean visible; int lastSeen;
  Finger[] score;
  Channel music;
  PlayerState(Villager v){this.v=v;}
  void stop(Minecraft mc){if(music!=null)mc.getSoundManager().stop(music);music=null;}
  void scene(Minecraft mc,String msg,long now){
   if(msg.equals(scene))return;
   scene=msg;var f=msg.split("\\|");motion=f[0];gesture=Long.parseLong(f[1]);until=Long.parseLong(f[4]);
   int n=Integer.parseInt(f[2]);long when=Long.parseLong(f[3]);
   if(n==track&&when==began)return;
   stop(mc);track=n;began=when;
   if(n>0){
    score=cache.computeIfAbsent(n,ElyonClient::loadFingers);
    if(now-when<=30&&musicVolume>0&&mc.player.distanceToSqr(v)<900){
     music=new Channel(v,n);mc.getSoundManager().play(music);phraseAt=elapsed;
    }else phraseAt=elapsed-Math.max(0,now-when)*.05f;
   }
  }
  void talk(String msg,long now){
   if(msg.equals(speech))return;
   speech=msg;var f=msg.split("\\|");
   voiceAt=Long.parseLong(f[0]);if(Math.abs(now-voiceAt)>35)return;
   tone=f[1];voiceIndex=Arrays.asList(voices).indexOf(tone);if(voiceIndex<0){tone="yes";voiceIndex=1;}
   units=Integer.parseInt(f[2]);pause=Integer.parseInt(f[3]);accent=Integer.parseInt(f[4]);
   part=0;next=0;
  }
  boolean voiced(){return syllable>0&&(elapsed-jawMs)*1000*rate<syllable;}
  boolean syllable(Minecraft mc){
   if(part>=units||--next>0||v.isSilent()||voiced())return false;
   int signature=v.getUUID().hashCode();boolean bard=!scene.isEmpty();
   rate=(bard?1.03f:.77f+.006f*(signature&63))*(v.isBaby()?1.28f:1f);
   float pitch=rate*(1+.035f*((part+1)%3-1)+(part==units-1?.085f*accent:0));
   int variant=Math.floorMod((signature>>>7)+part+(int)v.level().getGameTime()/9,3);
   syllable=lengths[voiceIndex];jawMs=elapsed;
   var e=sounds.get("voice."+tone+variant);
   if(voiceVolume>0)mc.getSoundManager().play(new SimpleSoundInstance(e,SoundSource.NEUTRAL,voiceVolume*(visible?.94f:.39f),pitch,v.getRandom(),v.getX(),v.getEyeY(),v.getZ()));
   next=Math.max(2,Math.round((syllable*.019f+(bard?1:1+(signature>>>15&3)))/speed))+((pause&(1<<part))!=0?3:0);
   part++;return true;
  }
  Pose frame(){
   float delta=Math.min(.09f,Math.max(0,(System.nanoTime()-lastNanos)*1e-9f));
   float t=elapsed+delta;
   float sec=track==0?Math.max(0,(v.level().getGameTime()-gesture)*.05f+delta):Math.max(0,t-phraseAt);
   if(music!=null){
    double ms=br.villagemind.client.meter.JukeboxClock.time(music.origin,music.getIdentifier().toString(),Minecraft.getInstance().isPaused());
    if(ms>=0)sec=(float)(ms/1000);
   }
   float beat=sec*(track>0?bpm[track]:92)/60f;
   int string=3,fret=0;float force=0;
   if(track>0&&score!=null&&score.length>0){
    int lo=0,hi=score.length;float ms=sec*1000;
    while(lo<hi){int m=(lo+hi)>>>1;if(score[m].ms<=ms+18)lo=m+1;else hi=m;}
    var n=score[Math.max(0,lo-1)];string=n.stringNo;fret=n.fret;
    force=Math.max(0,1-Math.abs(ms-n.ms)/145f)*n.force/110f;
   }
   float jaw=syllable==0?0:(float)Math.sin(Math.PI*Math.clamp((t-jawMs)*1000*rate/syllable,0,1));
   String body=v.level().getGameTime()>=until?(track>0?"play":"idle"):motion;
   return new Pose(true,body,track,sec,beat,string,fret,force,jaw);
  }
  long lastNanos=System.nanoTime();
 }
 static int counter;
 static void tick(Minecraft mc){
  if(mc.level!=level){cast.values().forEach(st->st.stop(mc));cast.clear();level=mc.level;}
  if(mc.level==null||mc.player==null)return;
  if(mc.isPaused()){long stamp=System.nanoTime();for(var s:cast.values())s.lastNanos=stamp;return;}
  int tick=++counter;long now=mc.level.getGameTime();
  if(tick%4==0)for(var e:mc.level.entitiesForRendering())if(e instanceof Villager v&&v.isAlive()&&mc.player.distanceToSqr(v)<6400){
   if(!data(v).hasAttached(show)&&!data(v).hasAttached(voice))continue;
   var old=cast.get(v.getId());if(old!=null&&old.v!=v){old.stop(mc);cast.remove(v.getId());}
   cast.computeIfAbsent(v.getId(),k->new PlayerState(v)).lastSeen=tick;
  }
  int poly=0;long stamp=System.nanoTime();for(var a:cast.values())if(a.voiced())poly++;
  for(var it=cast.values().iterator();it.hasNext();){
   var s=it.next();var v=s.v;
   if(v.isRemoved()||!v.isAlive()||tick-s.lastSeen>8){s.stop(mc);it.remove();continue;}
   s.elapsed+=Math.clamp((stamp-s.lastNanos)*1e-9f,0,1.5f);s.lastNanos=stamp;
   if((tick+v.getId())%8==0||s.speech.isEmpty()&&s.scene.isEmpty())s.visible=mc.player.hasLineOfSight(v);
   String stage=data(v).getAttached(show);if(stage!=null)s.scene(mc,stage,now);
   String voiceMsg=data(v).getAttached(voice);if(voiceMsg!=null)s.talk(voiceMsg,now);
   if(v.distanceToSqr(mc.player)>=196||now-s.voiceAt>90||v.isSilent())s.part=s.units;
   else if(poly<4&&s.syllable(mc))poly++;
   if(s.music!=null){
    s.music.gain=musicVolume*(s.visible?1:.48f)*(s.units>s.part?.62f:1);
    if(tick%3==0&&s.track>0&&v.distanceToSqr(mc.player)<144&&s.frame().attack()>.53f)
     mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.NOTE,v.getX(),v.getY()+2,v.getZ(),s.frame().fret()/24d,0,0);
   }
  }
 }
 public static Pose pose(int id){var s=cast.get(id);return s==null||s.scene.isEmpty()?null:s.frame();}
}
