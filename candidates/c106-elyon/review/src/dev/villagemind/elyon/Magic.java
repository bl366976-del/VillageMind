package dev.villagemind.elyon;
import java.util.*;
import net.minecraft.core.particles.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import static dev.villagemind.elyon.Elyon.*;

final class Magic{
 record Score(String title,int cost,int delay,int cooldown,int radius,String gesture,SimpleParticleType dust){}
 static final Score[] scores={
  new Score("Ressonância Restauradora",20,18,240,6,"play",ParticleTypes.HEART),
  new Score("Acorde da Coragem",24,14,280,7,"proud",ParticleTypes.WAX_ON),
  new Score("Dissonância Arcana",18,11,120,6,"cast",ParticleTypes.SONIC_BOOM),
  new Score("Valsa das Ilusões",24,16,260,5,"spin",ParticleTypes.ENCHANT),
  new Score("Sinfonia Protetora",32,20,360,5,"protect",ParticleTypes.END_ROD),
  new Score("Réquiem dos Corações Partidos",50,38,600,8,"sing",ParticleTypes.REVERSE_PORTAL),
  new Score("Último Acorde",70,12,1200,7,"cast",ParticleTypes.TOTEM_OF_UNDYING)
 };
 final Actor a;final Villager v;final long[] bars=new long[9];
 int current=-1; long impact,ward,rest;
 Magic(Actor a){
  this.a=a;v=a.v;bars[0]=100;
  var old=data(v).getAttached(energy);
  if(old!=null&&old.size()==bars.length)for(int i=0;i<bars.length;i++)bars[i]=old.get(i);
  rest=bars[8];
 }
 void save(){bars[8]=rest;data(v).setAttached(energy,Arrays.stream(bars).boxed().toList());}
 boolean busy(){return current>=0||a.time()<rest;}
 boolean begin(int i){
  if(i<0||i>=7||busy()||v.isSleeping()||v.isTrading()||v.isSilent()||a.lute().isEmpty()||a.lute().getDamageValue()>=127)return false;
  Score s=scores[i];long t=a.time();
  if(t<bars[i+1]||bars[0]<s.cost||i==6&&v.getHealth()>v.getMaxHealth()*.35f)return false;
  if((i==2||i==3||i==5||i==6)&&a.threat()==null)return false;
  if(a.track>0){int prev=a.track;a.stop();a.interrupted=prev;}
  current=i;impact=t+s.delay;bars[0]-=s.cost;bars[i+1]=t+s.cooldown;save();
  a.gesture(s.gesture,s.delay+18);
  a.w.playSound(null,v.blockPosition(),sounds.get("spell."+i),SoundSource.NEUTRAL,.8f,1);
  return true;
 }
 void cancel(){if(current>=0){current=-1;rest=a.time()+16;save();}}
 void ring(SimpleParticleType p,double radius,double height,int count){
  for(int j=0;j<count;j++){double q=j*2*Math.PI/count+.09*a.time();a.w.sendParticles(p,v.getX()+Math.cos(q)*radius,v.getY()+height,v.getZ()+Math.sin(q)*radius,1,0,0,0,.005);}
 }
 void tick(){
  long t=a.time();
  if(t%30==0&&t>=rest&&bars[0]<100){bars[0]++;save();}
  if(ward>t&&t%8==0)ring(ParticleTypes.END_ROD,2.4,.85,7);
  if(current<0)return;
  if(v.isSleeping()||v.isTrading()||v.isSilent()||a.lute().isEmpty()){cancel();return;}
  Score s=scores[current];
  if(t<impact){
   if(t%4==0)ring(current==5?ParticleTypes.REVERSE_PORTAL:ParticleTypes.ENCHANT,.5+((impact-t)*.05),1.2,5);
   return;
  }
  int spell=current;current=-1;rest=t+(spell==6?200:25);save();a.m.react(null,t,"magic_done");a.save();
  if(spell==4)ward=t+100;
  ring(spell==2?ParticleTypes.ENCHANTED_HIT:s.dust,1.8,.85,12);
  int count=0;
  for(var target:a.w.getEntitiesOfClass(LivingEntity.class,v.getBoundingBox().inflate(s.radius),e->e.isAlive()&&e.distanceToSqr(v)<=s.radius*s.radius)){
   if(target!=v&&!v.hasLineOfSight(target))continue;
   boolean ally=target instanceof Villager||target instanceof Player&&!target.isSpectator()||target instanceof net.minecraft.world.entity.animal.golem.IronGolem;
   if(ally){
    switch(spell){
     case 0->target.heal(4f);
     case 1->target.addEffect(new MobEffectInstance(MobEffects.STRENGTH,140,0));
     case 4->target.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,100,1));
     case 5->target.heal(2f);
     case 6->target.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,140,1));
    }
   }else if(target instanceof Monster m&&!m.isAlliedTo(v)&&!(target instanceof br.villagemind.SolarOrc)&&!(target instanceof br.villagemind.JesterEntity)){
    if(spell==2||spell==5||spell==6){
     m.hurtServer(a.w,v.damageSources().indirectMagic(v,v),spell==6?10f:spell==5?7f:4f);
     var d=m.position().subtract(v.position()).normalize();m.push(d.x*.6,.22,d.z*.6);
    }
    if(spell==3||spell==5)m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,70,1));
   }else continue;
   if(++count>=16)break;
  }
  if(spell==3){v.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,50,0));ring(ParticleTypes.CLOUD,1.1,1,9);}
  if(spell==6){v.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,200,0));a.gesture("tired",200);}
 }
}
