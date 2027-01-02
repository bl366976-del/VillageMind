package dev.villagemind.elyon;
import br.villagemind.vce.VceMemory;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.*;

/** Uses existing C105 arena and fixture helpers, from VillageMind/MusicQA. */
public final class VesperQA {
 static final String ARENA="vmc100story:arena";
 static final BlockPos BOX=new BlockPos(9,2,6);
 static void floor(GameTestHelper h){for(int x=1;x<=27;x++)for(int z=1;z<=15;z++){h.setBlock(x,0,z,Blocks.STONE);h.setBlock(x,1,z,Blocks.STONE);}h.setBlock(BOX,Blocks.JUKEBOX);}
 static ServerPlayer p(GameTestHelper h,int x,int z,GameType mode){
  UUID u=UUID.randomUUID();var profile=new com.mojang.authlib.GameProfile(u,"Ely_"+u.toString().substring(0,8));var cookie=net.minecraft.server.network.CommonListenerCookie.createInitial(profile,false);var w=h.getLevel();var p=new ServerPlayer(w.getServer(),w,profile,cookie.clientInformation());var c=new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);new io.netty.channel.embedded.EmbeddedChannel(c);w.getServer().getPlayerList().placeNewPlayer(c,p,cookie);p.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());p.setGameMode(mode);p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(x,2,z))));p.move(MoverType.PLAYER,new Vec3(0,-.1,0));p.setDeltaMovement(Vec3.ZERO);p.setHealth(20);return p;
 }
 static JukeboxBlockEntity box(GameTestHelper h){return (JukeboxBlockEntity)h.getLevel().getBlockEntity(h.absolutePos(BOX));}
 static void click(GameTestHelper h,ServerPlayer p){var at=h.absolutePos(BOX);var hit=new BlockHitResult(Vec3.atCenterOf(at).add(0,.5,0),Direction.UP,at,false);p.gameMode.useItemOn(p,h.getLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,hit);}
 private record Scene(ServerPlayer player,Villager villager){}
 private static Scene scene(GameTestHelper h){
  floor(h);var p=p(h,9,8,GameType.SURVIVAL);
  var v=h.spawnEntity(EntityTypes.VILLAGER,new BlockPos(12,2,8)).spawnReason(EntitySpawnReason.COMMAND).spawn();
  // VceMemory.canObserve rejects NoAI. Keep perception on and only anchor walking.
  v.setNoAi(false);
  v.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0);
  v.setAge(0);v.setCustomName(Component.literal("Élyon Vesper"));
  var pair=new Scene(p,v);give(pair,new ItemStack(Elyon.LUTE));
  h.assertTrue(Elyon.actors.containsKey(v)&&p.getMainHandItem().isEmpty(),"Fabric callback must transfer lute to adult");
  h.assertTrue(v.getInventory().countItem(Elyon.LUTE)==1,"one physical lute only");
  return pair;
 }
 private static void give(Scene s, ItemStack stack){
  var p=s.player();p.setItemInHand(InteractionHand.MAIN_HAND,stack);
  UseEntityCallback.EVENT.invoker().interact(p,p.level(),InteractionHand.MAIN_HAND,s.villager(),new EntityHitResult(s.villager()));
 }
 private static Villager reload(GameTestHelper h,Villager before){
  var w=h.getLevel();var out=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,w.registryAccess());
  before.saveWithoutId(out);var after=EntityTypes.VILLAGER.create(w,EntitySpawnReason.LOAD);
  after.load(TagValueInput.create(ProblemReporter.DISCARDING,w.registryAccess(),out.buildResult()));
  before.discard();h.assertTrue(w.addFreshEntity(after),"same UUID villager re-added");
  h.assertTrue(!Elyon.actors.containsKey(before)&&Elyon.actors.containsKey(after),"unload/load actor lifecycle");
  return after;
 }
 private static boolean contract(Villager v,GameTestHelper h){
  return VceMemory.snapshot(v,h.getLevel()).outcomes().stream().anyMatch(o->o.actionKey().equals("elyon_contract")&&o.success());
 }
 @GameTest(structure=ARENA,padding=40,maxTicks=90)
 public void paidContractDamageAndMemory(GameTestHelper h){
  Scene s=scene(h);var v=s.villager();var p=s.player();var w=h.getLevel();var a=Elyon.actors.get(v);
  h.runAtTickTime(5,()->{
   h.assertTrue(VceMemory.recent(v,p.getUUID(),w,240),"encounter missing in shared VCE");
   give(s,new ItemStack(Items.EMERALD,2));
   h.assertTrue(p.getMainHandItem().getCount()==1&&v.getInventory().countItem(Items.EMERALD)==1,"contract conserved payment");
   h.assertTrue(a.track>=1&&a.track<=100&&a.lute().getDamageValue()==1&&contract(v,h),"music, wear and VCE contract");
   h.assertTrue(!a.play(101)&&!a.play(0),"invalid track rejected");
  });
  h.runAtTickTime(28,()->{
   give(s,new ItemStack(Items.EMERALD,1));
   h.assertTrue(p.getMainHandItem().getCount()==1&&v.getInventory().countItem(Items.EMERALD)==1,"do not charge twice");
   int track=a.track;
   h.assertTrue(v.hurtServer(w,v.damageSources().playerAttack(p),1.0f),"actual damage applied");
   h.assertTrue(track!=0&&a.track==0&&a.interrupted==track&&!a.canPlay(),"immediate threat interruption");
   h.assertTrue(a.m.bond(p.getUUID()).relation()==ElyonMind.Relation.RUPTURE,"aggressor remembered");
  });
  h.runAtTickTime(31,()->{
   var expected=a.m.bond(p.getUUID());Villager after=reload(h,v);var b=Elyon.actors.get(after);
   h.assertTrue(after.getUUID().equals(v.getUUID())&&b.m.readable()&&expected.equals(b.m.bond(p.getUUID())),"persistent individual memory");
   h.assertTrue(contract(after,h),"shared ledger after reload");
   h.assertTrue(after.getInventory().countItem(Items.EMERALD)==1&&b.lute().getDamageValue()==1,"persistent payment and wear");
   h.assertTrue(b.m.locate(ElyonMind.Place.STAGE).isPresent(),"stage location persisted");
   System.out.println("ELYON_QA_CONTRACT payment=1 duplicateRejected=true damageStopped=true sameUUID=true sharedVce=true stage=true");h.succeed();
  });
 }
 @GameTest(structure=ARENA,padding=40,maxTicks=150)
 public void spellDelayCooldownAndRepair(GameTestHelper h){
  Scene s=scene(h);var v=s.villager();var a=Elyon.actors.get(v);
  h.runAtTickTime(3,()->{
   h.assertTrue(a.play(100)&&a.lute().getDamageValue()==1,"last track by ID");a.stop();give(s,new ItemStack(Items.STRING));
   h.assertTrue(s.player().getMainHandItem().isEmpty()&&a.lute().getDamageValue()==0,"physical string repair");
   v.setHealth(10.0f);
   h.assertTrue(!a.magic.begin(6)&&!a.magic.begin(2),"emergency and targeting gates");
   h.assertTrue(a.magic.begin(0)&&a.magic.bars[0]<=80&&!a.magic.begin(1),"cost and exclusion");
  });
  h.runAtTickTime(12,()->h.assertTrue(v.getHealth()==10f,"no healing before impact"));
  h.runAtTickTime(25,()->h.assertTrue(v.getHealth()>=14f,"healing applied after impact"));
  h.runAtTickTime(57,()->{
   h.assertTrue(!a.magic.busy()&&!a.magic.begin(0),"cooldown beyond wind-down");
   var b=Elyon.actors.get(reload(h,v));h.assertTrue(!b.magic.begin(0)&&b.magic.bars[0]<100,"cooldown/energy after reload");
   System.out.println("ELYON_QA_MAGIC repair=true delayedHeal=true cooldown=true reload=true");h.succeed();
  });
 }
 @GameTest(structure=ARENA,padding=40,maxTicks=960)
 public void jukeboxRegistryAndEject(GameTestHelper h){
  Scene s=scene(h);var p=s.player();var v=s.villager();var a=Elyon.actors.get(v);
  var box=box(h);
  var ids=h.getLevel().registryAccess().lookupOrThrow(Registries.JUKEBOX_SONG).listElements()
      .map(x->x.value().soundEvent().unwrapKey().map(k->k.identifier().toString()).orElse(""))
      .filter(x->x.startsWith("minecraft:music_disc.")).map(x->x.replace("music_disc.","music_disc_")).distinct().sorted().toList();
  var moves=new HashSet<String>();
  h.assertTrue(ids.size()==ElyonMind.discs().size(),"runtime discs versus catalogue");
  for(int i=0;i<ids.size();i++){
   int t=i*36+4;String id=ids.get(i);
   h.runAtTickTime(t,()->{
    if(t==4)h.assertTrue(a.play(1),"start before jukebox");
    var item=BuiltInRegistries.ITEM.get(Identifier.parse(id)).orElseThrow().value();
    p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item));click(h,p);
    h.assertTrue(box.getSongPlayer().isPlaying()&&box.getTheItem().is(item),"native jukebox "+id);
   });
   h.runAtTickTime(t+14,()->{
    h.assertTrue(a.disc.equals(id)&&a.track==0&&!a.canPlay(),"priority "+id+" actual="+a.disc);
    h.assertTrue(moves.add(a.motion)&&Elyon.data(v).hasAttached(Elyon.voice),"distinct response "+id+" motion="+a.motion);
    p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);click(h,p);
    h.assertTrue(!box.getSongPlayer().isPlaying(),"native ejection "+id);
   });
   h.runAtTickTime(t+30,()->h.assertTrue(a.disc.isEmpty(),"listener still active "+id));
  }
  h.runAtTickTime(36*ids.size()+5,()->{
   h.assertTrue(moves.size()==ids.size(),"catalogue coverage");
   System.out.println("ELYON_QA_DISCS inserted="+ids.size()+" distinctMotionIds="+moves.size()+" ejected=true");h.succeed();
  });
 }
}
