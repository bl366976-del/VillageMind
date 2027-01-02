package dev.villagemind.elyon;
import br.villagemind.vce.VceMemory;
import com.mojang.brigadier.arguments.*;
import com.mojang.serialization.Codec;
import java.io.*;
import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.memory.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.phys.Vec3;
import static java.nio.charset.StandardCharsets.UTF_8;

public final class Elyon implements ModInitializer {
 static final Map<Villager,Actor> actors=new IdentityHashMap<>();
 public static Item LUTE;
 static AttachmentType<String> brain,show,voice;
 static AttachmentType<List<Long>> energy;
 static final int[] duration=new int[101], bpm=new int[101];
 static final String[] titles=new String[101];
 static final String[] voices="question yes no surprise laugh sad angry fear shy love effort rest".split(" ");
 static final Set<String> spoken=Set.of("villagemind:solar_orc");
 static final Map<String,SoundEvent> sounds=new HashMap<>();
 static String num(int n){return Integer.toString(n+1000).substring(1);}
 static Identifier id(String path){return Identifier.fromNamespaceAndPath("villagemind",path);}
 static AttachmentTarget data(Villager v){return (AttachmentTarget)(Object)v;}
 static AttachmentType<String> channel(String name){
  return AttachmentRegistry.<String>builder().syncWith(ByteBufCodecs.STRING_UTF8,AttachmentSyncPredicate.all()).buildAndRegister(id(name));
 }
 static void sound(String key){var i=id("elyon."+key);sounds.put(key,Registry.register(BuiltInRegistries.SOUND_EVENT,i,SoundEvent.createVariableRangeEvent(i)));}
 @Override public void onInitialize(){
  brain=AttachmentRegistry.createPersistent(id("elyon_memory"),Codec.STRING);
  energy=AttachmentRegistry.createPersistent(id("elyon_magic"),Codec.LONG.listOf());
  show=channel("elyon_pose");voice=channel("village_syllables");
  var key=ResourceKey.create(Registries.ITEM,id("elyon_lute"));
  LUTE=Registry.register(BuiltInRegistries.ITEM,key,new Item(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.RARE).durability(128)));
  try(var r=new BufferedReader(new InputStreamReader(Elyon.class.getResourceAsStream("/elyon/tracks.tsv"),UTF_8))){
   for(String line:r.lines().toList()){
    var f=line.split("\t");int i=Integer.parseInt(f[0]);titles[i]=f[1];bpm[i]=Integer.parseInt(f[2]);duration[i]=(Integer.parseInt(f[4])+49)/50;
    sound("song."+num(i));
   }
  }catch(IOException e){throw new UncheckedIOException(e);}
  for(String v:voices)for(int j=0;j<3;j++)sound("voice."+v+j);
  for(int j=0;j<7;j++)sound("spell."+j);
  sound("tune");
  ServerEntityEvents.ENTITY_LOAD.register((e,w)->{if(e instanceof Villager v&&data(v).hasAttached(brain))activate(v,w);});
  ServerEntityEvents.ENTITY_UNLOAD.register((e,w)->{if(e instanceof Villager v)actors.remove(v);});
  ServerLifecycleEvents.SERVER_STOPPED.register(s->actors.clear());
  ServerTickEvents.END_LEVEL_TICK.register(w->{
   if(actors.isEmpty())return;
   for(Actor a:List.copyOf(actors.values()))if(a.w==w&&a.v.isAlive()&&w.isPositionEntityTicking(a.v.blockPosition()))a.tick();
  });
  ServerLivingEntityEvents.AFTER_DAMAGE.register((e,src,base,taken,blocked)->{
   if(e instanceof Villager v&&actors.containsKey(v)&&!blocked&&taken>0)actors.get(v).hit(src.getEntity());
  });
  UseEntityCallback.EVENT.register((p,w,h,e,hit)->{
   if(h!=InteractionHand.MAIN_HAND||p.isSpectator()||!(e instanceof Villager v)||v.isBaby())return InteractionResult.PASS;
   var held=p.getItemInHand(h);
   boolean bard=data(v).hasAttached(show);
   boolean join=held.is(LUTE)&&nameMatches(v)&&!bard;
   if(!join&&!(bard&&(held.is(Items.EMERALD)||held.is(Items.STRING)||held.is(Items.POPPY)||held.is(Items.WRITABLE_BOOK))))return InteractionResult.PASS;
   if(p instanceof ServerPlayer player&&w instanceof ServerLevel level&&p.distanceToSqr(e)<=36&&p.hasLineOfSight(v)){
    if(join)bind(v,level,player);
    else if(actors.containsKey(v))actors.get(v).offer(player,held);
   }
   return InteractionResult.SUCCESS;
  });
  CommandRegistrationCallback.EVENT.register((d,reg,env)->{
   var root=Commands.literal("elyon").executes(c->handle(c.getSource().getPlayerOrException(),"talk",0));
   for(String e:"talk compliment joke insult reject apology comfort skirt story goodbye serenade reconcile dance ballad lute parar diario".split(" "))
    root.then(Commands.literal(e).executes(c->handle(c.getSource().getPlayerOrException(),e,0)));
   var play=Commands.literal("tocar");var spells=Commands.literal("magia");
   for(int i=1;i<=100;i++){
    final int n=i;
    play.then(Commands.literal(""+n).executes(c->handle(c.getSource().getPlayerOrException(),"song",n)));
    if(n<=7)spells.then(Commands.literal(""+n).executes(c->handle(c.getSource().getPlayerOrException(),"spell",n)));
   }
   root.then(play);root.then(spells);
   d.register(root);
  });
 }
 static boolean nameMatches(Villager v){
  if(v.getCustomName()==null)return false;
  String s=v.getCustomName().getString().strip();
  return s.equalsIgnoreCase("Élyon Vesper")||s.equalsIgnoreCase("Elyon Vesper");
 }
 public static boolean bind(Villager v,ServerLevel w,ServerPlayer p){
  if(v.isBaby()||!nameMatches(v)||data(v).hasAttached(brain)||!p.getMainHandItem().is(LUTE)||p.isSpectator()||p.distanceToSqr(v)>36||!p.hasLineOfSight(v))return false;
  var item=p.getMainHandItem();
  if(!v.getInventory().canAddItem(item)||!v.getInventory().addItem(item.copyWithCount(1)).isEmpty())return false;
  item.consume(1,p);v.setPersistenceRequired();var a=activate(v,w);a.respond(p,"encounter");return true;
 }
 static Actor activate(Villager v,ServerLevel w){
  Actor a=new Actor(v,w);actors.put(v,a);a.save();a.sync();return a;
 }
 static int handle(ServerPlayer p,String event,int n){
  if(p.isSpectator())return 0;
  Actor a=actors.values().stream().filter(x->x.w==p.level()&&x.v.isAlive()&&x.v.distanceToSqr(p)<49&&p.hasLineOfSight(x.v)).min(Comparator.comparingDouble(x->x.v.distanceToSqr(p))).orElse(null);
  if(a==null){p.sendSystemMessage(Component.literal("Aproxime-se de Élyon. Para convidá-lo, nomeie um aldeão adulto Élyon Vesper e entregue o Alaúde da Rosa Prateada."));return 0;}
  if(a.v.isSleeping()||a.v.isTrading()||a.magic.busy()||a.time()<a.nextTalk)return 0;
  a.nextTalk=a.time()+14;
  if(event.equals("parar")){a.stop();a.gesture("bow",40);return 1;}
  if(event.equals("spell")){if(!a.magic.begin(n-1)){p.sendSystemMessage(Component.literal("Ainda não. Preciso de fôlego, de um alvo válido ou de tempo para recuperar o acorde."));return 0;}return 1;}
  if(a.threat()!=null)return 0;
  if(event.equals("song")){
   if(a.refuses(p))return 0;
   return a.play(n)?1:0;
  }
  if(event.equals("diario")){var b=a.m.bond(p.getUUID());p.sendSystemMessage(Component.literal(ElyonMind.DIARY+" • "+b.relation()+" • confiança "+b.trust()));a.gesture("read",50);return 1;}
  if((event.equals("story")||event.equals("ballad"))&&(!a.canPlay()||a.track!=0||a.time()<a.nextShow))return 0;
  if(event.equals("dance"))a.stop();
  a.respond(p,event);return 1;
 }
 public static String answer(ServerPlayer p,Villager v,String prompt){
  Actor a=actors.get(v);
  if(a==null||prompt==null||v.isSleeping()||a.time()<a.nextTalk||a.magic.busy()||p.distanceToSqr(v)>64||!p.hasLineOfSight(v))return null;
  String normalized=java.text.Normalizer.normalize(prompt.toLowerCase(Locale.ROOT),java.text.Normalizer.Form.NFD).replaceAll("[^a-z0-9 ]","").strip();
  String tag=switch(normalized){
   case "por que voce usa saia","por que usa saia","por que a saia"->"skirt";
   case "como virou bardo","conte sua historia","e depois","o que aconteceu no festival"->"story";
   case "que alaude bonito","voce toca bem","gostei da musica","bela saia"->"compliment";
   case "me desculpe","desculpa elyon"->"apology";
   case "me da um conselho","preciso de um conselho"->"advice";
   case "nao quero uma serenata","nao gosto de voce"->"reject";
   case "danca comigo","vamos dancar"->"dance";
   case "ate a proxima","ate logo elyon"->"goodbye";
   case "como se chama seu instrumento","mostre seu alaude"->"lute";
   case "me cante uma serenata","toque uma serenata"->"serenade";
   case "oi elyon","ola elyon","quem e voce"->"talk";
   default->null;
  };
  if(tag==null||a.time()<a.hazard)return null;
  if(tag.equals("story")&&(!a.canPlay()||a.track!=0||a.time()<a.nextShow))return "Espere a última nota. Essa lembrança precisa de espaço.";
  a.nextTalk=a.time()+20;
  VceMemory.observe(v,p,a.w,8);
  var c=a.m.react(p.getUUID(),a.time(),tag);a.save();
  if(c.text().isBlank())return null;
  if(c.track()>0&&a.track==0)a.play(c.track());
  if(a.track==0)a.gesture(c.motion(),52);
  speak(v,c.voice(),c.text());return c.text();
 }
 public static void speak(Villager v,String mood,String line){
  if(line==null||line.isBlank()||v.isSilent()||v.isRemoved()||!(v.level() instanceof ServerLevel w))return;
  int units=Math.clamp((line.length()+11)/12,1,6),pause=0;
  for(int j=0;j<line.length();j++)if(",;.…!?".indexOf(line.charAt(j))>=0)pause|=1<<(j*units/line.length());
  data(v).setAttached(voice,w.getGameTime()+"|"+mood+"|"+units+"|"+pause+"|"+(line.strip().endsWith("?")?1:0));
 }
 static class Actor {
  final Villager v; final ServerLevel w;final ElyonMind m;final Magic magic;
  String motion="idle",disc="";int track;long start,gestureStart,until,nextTalk,nextShow,hazard,nextNpc,nextOffer;
  int interrupted;long pipAt,solarAt,festivalAt;
  Actor(Villager v,ServerLevel w){this.v=v;this.w=w;m=ElyonMind.load(data(v).getAttached(brain));magic=new Magic(this);gestureStart=time();}
  long time(){return w.getGameTime();}
  void save(){String s=m.save();if(!Objects.equals(s,data(v).getAttached(brain)))data(v).setAttached(brain,s);}
  void sync(){data(v).setAttached(show,motion+"|"+gestureStart+"|"+track+"|"+start+"|"+until);}
  void gesture(String s,int ticks){motion=s;gestureStart=time();until=time()+ticks;sync();}
  void line(String line,String tone){
   if(line==null||line.isBlank())return;
   speak(v,tone,line);
   for(ServerPlayer p:w.players())if(p.distanceToSqr(v)<144&&p.hasLineOfSight(v))p.sendSystemMessage(Component.literal("§bÉlyon §7» §f"+line));
  }
  void respond(ServerPlayer p,String e){
   if(p!=null){VceMemory.observe(v,p,w,8);v.getLookControl().setLookAt(p,40,30);}
   cue(m.react(p==null?null:p.getUUID(),time(),e));save();
  }
  void cue(ElyonMind.Cue c){
   if(!c.text().isBlank())line(c.text(),c.voice());
   if(c.track()>0&&track==0&&time()>=nextShow&&play(c.track()))return;
   if(!c.motion().isBlank()&&!c.motion().equals("idle"))gesture(c.motion(),disc.isEmpty()?52:12000);
  }
  ItemStack lute(){
   var inv=v.getInventory();
   for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(LUTE))return inv.getItem(i);
   return ItemStack.EMPTY;
  }
  boolean canPlay(){
   var l=lute();if(l.isEmpty()||l.getDamageValue()>=127||v.isSleeping()||v.isTrading()||magic.busy()||time()<hazard||!disc.isEmpty()||v.isSilent())return false;
   for(Actor a:actors.values())if(a!=this&&a.track>0&&a.w==w&&a.v.distanceToSqr(v)<1600)return false;
   return true;
  }
  boolean play(int n){
   if(n<1||n>100||!canPlay()||threat()!=null||track!=0)return false;
   track=n;start=time();interrupted=0;
   var l=lute();l.setDamageValue(l.getDamageValue()+1);v.getInventory().setChanged();
   v.getNavigation().stop();v.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
   var p=v.blockPosition();m.visit(ElyonMind.Place.STAGE,w.dimension().identifier().toString(),p.getX(),p.getY(),p.getZ(),time());
   for(ServerPlayer listener:w.players())if(listener.distanceToSqr(v)<324)listener.sendSystemMessage(Component.literal("§d♫ "+titles[n]+" §7· Alaúde e encantamento da Rosa Prateada"));
   gesture("play",duration[n]);save();return true;
  }
  void stop(){track=0;interrupted=0;start=0;nextShow=time()+300;gesture("idle",0);}
  void hit(Entity who){
   int prev=track;stop();interrupted=prev;hazard=time()+120;magic.cancel();
   if(who!=null)cue(m.react(who.getUUID(),time(),"hit"));gesture("afraid",36);save();
  }
  boolean refuses(ServerPlayer p){
   var r=m.bond(p.getUUID()).relation();
   if(r!=ElyonMind.Relation.REPAIR&&r!=ElyonMind.Relation.RUPTURE)return false;
   p.sendSystemMessage(Component.literal("Élyon » Preciso de espaço. Vamos conversar outro dia."));return true;
  }
  void offer(ServerPlayer p,ItemStack held){
   if(time()<nextOffer||v.isTrading()||v.isSleeping()||magic.busy()||threat()!=null)return;
   nextOffer=time()+20;
   if(held.is(Items.WRITABLE_BOOK)){if(canPlay()&&track==0&&time()>=nextShow)respond(p,"story");return;}
   if(held.is(Items.STRING)){
    var l=lute();if(l.isEmpty()||l.getDamageValue()==0)return;
    l.setDamageValue(Math.max(0,l.getDamageValue()-32));held.consume(1,p);v.getInventory().setChanged();
    w.playSound(null,v.blockPosition(),sounds.get("tune"),SoundSource.NEUTRAL,.65f,1f);gesture("play",36);return;
   }
   if(held.is(Items.EMERALD)){
    var pay=held.copyWithCount(1);
    if(refuses(p)||track!=0||!canPlay()||!v.getInventory().canAddItem(pay))return;
    if(play(1+v.getRandom().nextInt(100))){
     v.getInventory().addItem(pay);held.consume(1,p);VceMemory.noteOutcome(v,w,"elyon_contract",v.blockPosition(),true);
    }
   }else if(held.is(Items.POPPY)){
    var gift=held.copyWithCount(1);if(v.getInventory().canAddItem(gift)){v.getInventory().addItem(gift);held.consume(1,p);respond(p,"gift");}
   }
  }
  Monster threat(){
   return w.getEntitiesOfClass(Monster.class,v.getBoundingBox().inflate(9),e->e.isAlive()&&e.distanceToSqr(v)<=81&&v.hasLineOfSight(e)&&!e.isAlliedTo(v)&&!((Entity)e instanceof br.villagemind.SolarOrc)&&!((Entity)e instanceof br.villagemind.JesterEntity)).stream().min(Comparator.comparingDouble(v::distanceToSqr)).orElse(null);
  }
  String hear(){
   BlockPos p=v.blockPosition();double best=144;String key="";
   for(int x=(p.getX()-12)>>4;x<=(p.getX()+12)>>4;x++)for(int z=(p.getZ()-12)>>4;z<=(p.getZ()+12)>>4;z++){
    var chunk=w.getChunkSource().getChunkNow(x,z);if(chunk==null)continue;
    for(var be:chunk.getBlockEntities().values())if(be instanceof JukeboxBlockEntity j&&!j.isRemoved()){
     double d=v.distanceToSqr(Vec3.atCenterOf(j.getBlockPos()));var s=j.getSongPlayer();
     if(d<best&&s.isPlaying()&&s.getSong()!=null){key=s.getSong().soundEvent().unwrapKey().map(k->k.identifier().toString().replace("minecraft:music_disc.","minecraft:music_disc_")).orElse("mod:unknown");best=d;}
    }
   }return key;
  }
  void tick(){
   long t=time();if(v.isBaby()||!m.readable())return;
   magic.tick();
   if(track!=0&&(v.isSleeping()||v.isTrading()||v.isSilent()||t-start>=duration[track])){
    boolean done=t-start>=duration[track];stop();if(done){cue(m.react(null,t,"performance_done"));save();}gesture("bow",36);
   }
   if((t+v.getId())%5!=0||v.isSleeping()||v.isTrading())return;
   Monster danger=threat();
   int day=(int)Math.floorMod(w.getOverworldClockTime(),24000L);
   if(danger!=null){
    if(track>0){int prev=track;stop();interrupted=prev;}
    hazard=t+80;
    if(!magic.busy()&&(!motion.equals("flee")||t>=until)){cue(m.think(t,day,true,false,false,0,v.getHealth()/v.getMaxHealth()));gesture("flee",30);save();}
    if(!magic.busy()&&(t+v.getId())%20==0){
     if(v.getHealth()<6)magic.begin(6);else if(danger.distanceToSqr(v)<16)magic.begin(2);else magic.begin(4);
    }
    return;
   }
   if(magic.busy()||t<hazard)return;
   if((t+v.getId())%10==0){
    String now=hear();
    if(disc.isEmpty()&&now.isEmpty()&&!m.currentDisc().isEmpty()){m.react(null,t,"disc_end");save();}
    if(!disc.equals(now)){if(track>0)stop();disc=now;respond(null,disc.isEmpty()?"disc_end":"disc:"+disc);return;}
   }
   if(!disc.isEmpty()||(t+v.getId())%20!=0)return;
   if(interrupted!=0&&t>=nextShow&&play(interrupted))return;
   var listeners=w.players().stream().filter(p->!p.isSpectator()&&p.distanceToSqr(v)<144&&v.hasLineOfSight(p)).toList();
   if(track>0){
    m.think(t,day,false,false,true,listeners.size(),v.getHealth()/v.getMaxHealth());if(t%100<20)save();
    if(!listeners.isEmpty())v.getLookControl().setLookAt(listeners.getFirst(),25,20);
    if(v.getNavigation().isInProgress()){v.getNavigation().stop();v.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);}
    return;
   }
   if(t<until)return;
   if(t>=nextNpc&&!listeners.isEmpty()){
    nextNpc=t+40;
    for(var e:w.getEntities(v,v.getBoundingBox().inflate(7),e->e instanceof br.villagemind.JesterEntity||e instanceof br.villagemind.SolarOrc)){
     if(e instanceof LivingEntity l&&v.hasLineOfSight(l)){
      boolean pip=e instanceof br.villagemind.JesterEntity;
      if(t<(pip?pipAt:solarAt))continue;
      if(pip)pipAt=t+1800;else solarAt=t+1800;
      VceMemory.observe(v,l,w,8);v.getLookControl().setLookAt(l,28,20);
      m.witness(l.getUUID(),null,true,pip?"meet_pip":"meet_solar",t);
      respond(null,pip?"pip":"solar");return;
     }
    }
   }
   boolean rain=w.isRainingAt(v.blockPosition());
   if(t>=festivalAt&&!rain&&!listeners.isEmpty()&&t>nextShow&&canPlay()&&w.isBrightOutside()){
    festivalAt=t+260;
    var crowd=w.getEntitiesOfClass(Villager.class,v.getBoundingBox().inflate(7),other->other!=v&&!other.isSleeping()&&other.isAlive()&&v.hasLineOfSight(other));
    if(crowd.size()>=4){respond(null,crowd.size()>=7?"collective":"festival");festivalAt=t+12000;return;}
   }
   var c=m.think(t,day,false,rain,false,canPlay()&&t>=nextShow?listeners.size():0,v.getHealth()/v.getMaxHealth());
   if(c.action().equals("seek_shelter")||c.action().equals("rest")){
    v.getBrain().getMemory(MemoryModuleType.HOME).ifPresent(home->{
     if(home.dimension().equals(w.dimension())&&home.pos().closerThan(v.blockPosition(),24)&&v.getNavigation().isDone()&&w.isPositionEntityTicking(home.pos()))
       v.getBrain().setMemory(MemoryModuleType.WALK_TARGET,new WalkTarget(home.pos(),.55f,1));
    });
   }
   if(!c.action().equals("idle")||!c.text().isBlank())cue(c);save();
  }
 }
}
