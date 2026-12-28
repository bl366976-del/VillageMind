package br.villagemind.catalog.ability;
import br.villagemind.catalog.CatalogGolem;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Mason #008: owner-paid repair of exactly one unambiguous one-block cavity in existing brick masonry.
 * Does not erect a wall, infer a blueprint, replace a block, fill a two-block doorway, or spend autonomously.
 * Placement goes through native game mode and Fabric's block-use veto. */
public final class MasonWallRepair{
 public static final int ID=8,COOLDOWN=120;
 private static final Set<UUID> IN_FLIGHT=new HashSet<>();
 private MasonWallRepair(){}
 private static boolean owner(CatalogGolem g,ServerPlayer p,ServerLevel w){
  return g.isOwnedBy(p)&&g.isAlive()&&!g.isNoAi()&&g.mode()!=CatalogGolem.UNBOUND&&g.abilityReady()&&p.level()==w&&p.isAlive()
   &&!p.isSpectator()&&!p.getAbilities().instabuild&&p.getAbilities().mayBuild&&g.distanceToSqr(p)<=16
   &&w.isPositionEntityTicking(g.blockPosition())&&w.isLoaded(p.blockPosition())
   &&w.hasChunksAt(g.blockPosition().offset(-5,-3,-5),g.blockPosition().offset(5,4,5))
   &&w.getWorldBorder().isWithinBounds(g.blockPosition())&&w.getWorldBorder().isWithinBounds(p.blockPosition())
   &&p.mayInteract(w,g.blockPosition())&&p.mayInteract(w,p.blockPosition())&&g.hasLineOfSight(p)&&p.hasLineOfSight(g);
 }
 private static boolean brick(ServerLevel w,BlockPos p){return w.isLoaded(p)&&w.getBlockState(p).is(Blocks.BRICKS);}
 private static boolean passage(ServerLevel w,BlockPos p){return w.isLoaded(p)&&w.getBlockState(p).isAir();}
 private static boolean ray(ServerLevel w,Entity e,BlockPos support,Vec3 hit){
  var r=w.clip(new ClipContext(e.getEyePosition(),hit,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,e));
  return r.getType()==HitResult.Type.MISS||r.getBlockPos().equals(support);
 }
 static BlockPos uniqueHole(CatalogGolem g,ServerPlayer p,ServerLevel w){
  var origin=g.blockPosition();BlockPos only=null;
  for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++)for(int dy=0;dy<=2;dy++){
   if(dx*dx+dz*dz>9)continue;BlockPos q=origin.offset(dx,dy,dz);BlockPos support=q.below();
   if(!passage(w,q)||!w.isPositionEntityTicking(q)||!w.getWorldBorder().isWithinBounds(q)||!brick(w,support)||!brick(w,q.above()))continue;
   boolean xWall=brick(w,q.west())&&brick(w,q.east())&&passage(w,q.north())&&passage(w,q.south());
   boolean zWall=brick(w,q.north())&&brick(w,q.south())&&passage(w,q.east())&&passage(w,q.west());
   if(xWall==zWall)continue; // Exactly one plane: no ambiguous corner, doorway, or solid wall.
   if(!p.mayInteract(w,q)||!p.mayInteract(w,support)||!p.mayUseItemAt(q,Direction.UP,p.getMainHandItem()))continue;
   if(!w.getEntities((Entity)null,new AABB(q),e->e.isAlive()).isEmpty())continue;
   Vec3 hit=new Vec3(q.getX()+.5,q.getY(),q.getZ()+.5);
   if(g.getEyePosition().distanceToSqr(hit)>12.25||p.getEyePosition().distanceToSqr(hit)>p.blockInteractionRange()*p.blockInteractionRange())continue;
   if(!ray(w,g,support,hit)||!ray(w,p,support,hit))continue;
   if(only!=null)return null; // Do not guess among multiple visible holes.
   only=q.immutable();
  }
  return only;
 }
 public static InteractionResult use(CatalogGolem g,ServerPlayer p,InteractionHand hand){
  if(g.catalogId()!=ID||hand!=InteractionHand.MAIN_HAND||!p.getMainHandItem().is(Items.BRICKS)||!p.getOffhandItem().is(Items.BRICK))return InteractionResult.PASS;
  if(!(g.level() instanceof ServerLevel w)||!owner(g,p,w)||!IN_FLIGHT.add(g.getUUID()))return InteractionResult.CONSUME;
  try{
   BlockPos spot=uniqueHole(g,p,w);
   if(spot==null){p.sendSystemMessage(Component.translatable("villagemind.mason.patch.none"));return InteractionResult.CONSUME;}
   var stack=p.getMainHandItem();int count=stack.getCount();var hit=new BlockHitResult(new Vec3(spot.getX()+.5,spot.getY(),spot.getZ()+.5),Direction.UP,spot.below(),false);
   var r=p.gameMode.useItemOn(p,w,stack,hand,hit);
   if(!r.consumesAction()||!w.getBlockState(spot).is(Blocks.BRICKS)||p.getMainHandItem().getCount()!=count-1)return InteractionResult.CONSUME;
   g.commitAbility(COOLDOWN);p.sendSystemMessage(Component.translatable("villagemind.mason.patch.success"));
   if(Boolean.getBoolean("villagemind.mason.trace"))System.out.println("VM_MASON_PATCH actual="+spot+" debited="+count+"->"+p.getMainHandItem().getCount()+" serial="+g.abilitySerial());
   return InteractionResult.SUCCESS_SERVER;
  }finally{IN_FLIGHT.remove(g.getUUID());}
 }
}
