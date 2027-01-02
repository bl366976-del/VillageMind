package br.villagemind.client;
import br.villagemind.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import java.lang.reflect.*;

public final class ClientSolarDemo implements FabricClientGameTest {
 public static volatile boolean capture;
 public record Shot(Vec3 start,Vec3 dest,Vec3 aimStart,Vec3 aimDest,long began,double duration){
  double t(){double a=Math.max(0,Math.min(1,(System.nanoTime()-began)/1e9/duration));return a*a*(3-2*a);}
  public Vec3 position(){return start.lerp(dest,t());}
  public Vec3 aim(){return aimStart.lerp(aimDest,t());}
 }
 public static volatile Shot cinematic;
 static Vec3 at(double x,double yy,double z){return new Vec3(x,y+yy,z);}
 static void shot(Vec3 start,Vec3 end,Vec3 aim0,Vec3 aim1,double sec){
  cinematic=new Shot(start,end,aim0,aim1,System.nanoTime(),sec);
 }
 static void fixedShot(Vec3 pos,Vec3 aim){shot(pos,pos,aim,aim,1);}

 static int y;
 static net.minecraft.world.entity.npc.villager.Villager bard;
 static ServerPlayer p(MinecraftServer s){return s.getPlayerList().getPlayers().getFirst();}
 static void cmd(MinecraftServer s,String c){s.getCommands().performPrefixedCommand(s.createCommandSourceStack(),c);}
 static void ask(MinecraftServer s,String c){s.getCommands().performPrefixedCommand(p(s).createCommandSourceStack(),"elyon "+c);}
 static void block(MinecraftServer s,int x,int h,int z,String mat){cmd(s,"setblock "+x+" "+(y+h)+" "+z+" "+mat);}
 static void init(MinecraftServer s){
  var w=s.overworld();var pl=p(s);y=pl.blockPosition().getY();
  cmd(s,"difficulty normal");cmd(s,"weather clear");cmd(s,"time set 12100");
  w.getGameRules().set(GameRules.ADVANCE_TIME,false,s);w.getGameRules().set(GameRules.ADVANCE_WEATHER,false,s);w.getGameRules().set(GameRules.SPAWN_MOBS,false,s);
  pl.setGameMode(GameType.CREATIVE);
  cmd(s,"fill -8 "+y+" -9 8 "+(y+10)+" 10 air");
  cmd(s,"fill -8 "+(y-1)+" -9 8 "+(y-1)+" 10 stone_bricks");
  cmd(s,"fill -5 "+(y-1)+" -4 5 "+(y-1)+" 4 spruce_planks");
  cmd(s,"fill -4 "+(y-1)+" -2 4 "+(y-1)+" 2 dark_oak_planks");
  for(int x=-5;x<=5;x++)for(int z=-4;z<=4;z++){
   if(Math.abs(x)==5||Math.abs(z)==4){block(s,x,0,z,"spruce_fence");if(x%3==0&&z==-4)block(s,x,1,z,"lantern");}
   if(Math.abs(x)==5&&Math.abs(z)==4){for(int h=0;h<5;h++)block(s,x,h,z,"spruce_log");block(s,x,5,z,"lantern");}
   if((x==2||x==-1)&&z==-2){block(s,x,0,z,"chiseled_stone_bricks");block(s,x,1,z,"lantern");}
  }
  for(int x=-4;x<5;x++){
   block(s,x,4,-4,"dark_oak_log[axis=x]");
   if(x%2==0){block(s,x,3,-4,"purple_banner");block(s,x,2,-4,"lantern[hanging=true]");}
  }
  cmd(s,"tp "+pl.getGameProfile().name()+" 0.5 "+y+" 3.45 180 9");
  cmd(s,"summon minecraft:villager 0.5 "+y+" 0.5 {Rotation:[0.0f,0.0f],PersistenceRequired:1b,NoAI:1b}");
  bard=w.getEntitiesOfClass(net.minecraft.world.entity.npc.villager.Villager.class,new AABB(-4,y,-4,4,y+4,4)).getFirst();
  bard.setAge(0);
 }
 static void invite(MinecraftServer s){
  var w=s.overworld();var pl=p(s);
  bard.setCustomName(net.minecraft.network.chat.Component.literal("Élyon Vesper"));
  var item=BuiltInRegistries.ITEM.get(Identifier.parse("villagemind:elyon_lute")).orElseThrow().value();
  pl.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item));
  net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker().interact(pl,w,InteractionHand.MAIN_HAND,bard,new EntityHitResult(bard));
  if(bard.getInventory().countItem(item)!=1)throw new AssertionError("lute transfer");
  pl.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
  cmd(s,"tp "+pl.getGameProfile().name()+" -3.4 "+y+" 3.2 -125 6");
  ask(s,"tocar 1");
 }
 static void mark(String msg){System.out.println("ELYON_MARK "+System.nanoTime()+" "+msg);}
 static void stats(MinecraftServer s){
  var ticks=s.getTickTimesNanos().clone();Arrays.sort(ticks);
  System.out.println("ELYON_PERF "+s.getTickCount()+" "+s.getAverageTickTimeNanos()+" "+Arrays.toString(ticks)+" heap "+(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())+" gc "+java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(x->x.getCollectionTime()).sum());
 }
 @Override public void runTest(ClientGameTestContext c){
  c.getInput().resizeWindow(768,432);
  c.runOnClient(m->{m.options.applyGraphicsPreset(net.minecraft.client.GraphicsPreset.FAST);m.options.renderDistance().set(2);m.options.simulationDistance().set(5);m.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);m.options.biomeBlendRadius().set(0);m.options.enableVsync().set(false);m.options.framerateLimit().set(60);m.options.gamma().set(0.9);m.options.fov().set(56);});
  try(var world=c.worldBuilder().create()){
   world.getServer().runOnServer(ClientSolarDemo::init);c.waitTicks(15);
   c.runOnClient(m->{m.setScreenAndShow(null);if(!m.gui.hud.isHidden())m.gui.hud.toggle();});c.waitTicks(4);
   String scenes=System.getProperty("vm.scenes","ALL");
   var server=world.getServer();c.waitTicks(22);
   if(!scenes.equals("BASE"))server.runOnServer(ClientSolarDemo::invite);
   capture=true;mark("SONG");
   shot(at(-.35,1.26,3.04),at(.8,1.35,2.95),at(.5,1.02,.5),at(.5,1.09,.5),7.0);
   c.waitTicks(110);server.runOnServer(ClientSolarDemo::stats);
   if(!scenes.equals("BASE")){
    mark("REJECT");server.runOnServer(s->ask(s,"parar"));c.waitTicks(18);
    shot(at(1.05,1.58,2.4),at(.68,1.55,2.1),at(.5,1.30,.5),at(.5,1.34,.5),3);
    server.runOnServer(s->ask(s,"reject"));c.waitTicks(46);
    mark("DANCE");shot(at(.6,1.1,3.35),at(-.52,1.45,3.2),at(.5,1,.5),at(.5,1,.5),3);
    server.runOnServer(s->ask(s,"dance"));c.waitTicks(55);
    mark("MAGIC");server.runOnServer(s->ask(s,"magia 5"));c.waitTicks(56);
    mark("PIP");shot(at(1.1,1.38,4.2),at(1.8,1.35,4.08),at(1.36,1,.5),at(1.4,1,.5),4);
    server.runOnServer(s->cmd(s,"summon villagemind:masked_jester 2.4 "+y+" 0.6 {NoAI:1b,Rotation:[80f,0f]}"));
    c.waitTicks(90);
    mark("SOLAR");shot(at(-.65,2.4,6.45),at(.38,2.18,5.94),at(-.24,2.07,.2),at(-.38,2.06,.2),6);
    server.runOnServer(s->cmd(s,"summon villagemind:solar_orc -1.7 "+y+" 0.5 {NoAI:1b,Rotation:[-60f,0f]}"));c.waitTicks(88);
    mark("AUTO");shot(at(.82,1.6,3.54),at(.35,1.4,3.61),at(.5,1.12,.5),at(.5,1.06,.5),4);
    server.runOnServer(s->bard.setNoAi(false));c.waitTicks(85);
   }
   mark("END");capture=false;cinematic=null;c.waitTicks(14);
  }finally{capture=false;}
 }
}
