package br.villagemind.mobai.mixin;
import br.villagemind.combat.SlimeDefense;
import br.villagemind.vce.VceMemory;
import java.util.Comparator;
import java.util.function.ToDoubleFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
/** Bounded perception and retention for every registered companion-slime combat profile. */
@Mixin(SlimeDefense.class)
abstract class SlimePerceptionMixin {
 @Shadow @Final private AbstractCubeMob slime;
 @Shadow private Player player;
 @Shadow private Mob threat;
 @Shadow private void cancel(){}
 @Shadow private void haltMovement(){}
 @Shadow public abstract boolean canContinueToUse();
 @Shadow public abstract void stop();
 @Unique private int vm$lastObservation;
 @Unique private boolean vm$tracked;
 @Unique private long vm$lastMemory=Long.MIN_VALUE;
 /** Species' physical reach modulates one bounded distance-equivalent preference.
  * Native eligibility is filtered first, and no action can be authorized by memory. */
 @Unique private long vm$familiarityAge(){
  var profile=SlimeDefense.profile(slime);
  return profile==null?120:Math.max(120,Math.min(220,100L+Math.round(30f*profile.reach())));
 }
 @Unique private double vm$familiarityBias(){
  var profile=SlimeDefense.profile(slime);
  return profile==null?.5:Math.max(.4,Math.min(.85,.45+.15*profile.reach()));
 }
 @Redirect(method="canUse",at=@At(value="INVOKE",target="Ljava/util/Comparator;comparingDouble(Ljava/util/function/ToDoubleFunction;)Ljava/util/Comparator;"))
 private Comparator<Mob> vm$rank(ToDoubleFunction<Mob> original){
  return Comparator.comparingDouble(m->{
   double distance=Math.sqrt(Math.max(0,original.applyAsDouble(m)));
   // A fresh firsthand memory may break a close tie, but it must be currently
   // visible; owner cue or remembered self-hit do not become direct evidence.
   if(slime.level() instanceof ServerLevel w &&
       VceMemory.recent(slime,m.getUUID(),w,vm$familiarityAge()) &&
       !m.isInvisible() && vm$ray(slime,m))
    return Math.max(0,distance-vm$familiarityBias());
   return distance;
  });
 }
 @Unique private void vm$remember(boolean force){
  if(!(slime.level() instanceof ServerLevel w)||threat==null)return;
  long now=w.getGameTime();
  if(force||vm$lastMemory==Long.MIN_VALUE||now<vm$lastMemory||now-vm$lastMemory>=20){
   vm$lastMemory=now;
   VceMemory.observe(slime,threat,w,12);
  }
 }
 @Unique private boolean vm$ray(LivingEntity a,LivingEntity b){
  if(!(a.level() instanceof ServerLevel w)||b.level()!=w)return false;
  var p=a.blockPosition();var q=b.blockPosition();
  for(int x=(Math.min(p.getX(),q.getX())-1)>>4;x<=(Math.max(p.getX(),q.getX())+1)>>4;x++)
   for(int z=(Math.min(p.getZ(),q.getZ())-1)>>4;z<=(Math.max(p.getZ(),q.getZ())+1)>>4;z++)
    if(w.getChunkSource().getChunkNow(x,z)==null)return false;
  return a.hasLineOfSight(b);
 }
 @Unique private boolean vm$observed(Mob m){
  if(m==null||!m.isAlive()||m.isInvisible())return false;
  return vm$ray(slime,m)||(player!=null&&slime.distanceToSqr(player)<=36&&vm$ray(slime,player)&&vm$ray(player,m));
 }
 @Unique private boolean vm$selfHit(Mob m){
  int elapsed=slime.tickCount-slime.getLastHurtByMobTimestamp();
  return m!=null&&slime.getLastHurtByMob()==m&&elapsed>=0&&elapsed<=20;
 }
 @Inject(method="lambda$canUse$0",at=@At("RETURN"),cancellable=true)
 private void vm$filter(Mob m,CallbackInfoReturnable<Boolean> ci){
  if(ci.getReturnValue()&&!vm$observed(m)&&!vm$selfHit(m))ci.setReturnValue(false);
 }
 @Inject(method="start",at=@At("TAIL"))
 private void vm$begin(CallbackInfo ci){vm$tracked=true;vm$lastObservation=slime.tickCount;vm$remember(true);}
 @Inject(method="canContinueToUse",at=@At("RETURN"),cancellable=true)
 private void vm$retain(CallbackInfoReturnable<Boolean> ci){
  if(!ci.getReturnValue())return;
  if(vm$observed(threat)){vm$lastObservation=slime.tickCount;vm$tracked=true;vm$remember(false);}
  if(!vm$tracked||slime.tickCount-vm$lastObservation>=40)ci.setReturnValue(false);
 }
 @Inject(method="tick",at=@At("HEAD"),cancellable=true)
 private void vm$hold(CallbackInfo ci){
  if(vm$tracked&&!canContinueToUse()){stop();ci.cancel();return;}
  if(vm$tracked&&!vm$observed(threat)){
   cancel();haltMovement();ci.cancel();
  }
 }
 @Inject(method="stop",at=@At("TAIL"))
 private void vm$forget(CallbackInfo ci){vm$tracked=false;}
}
