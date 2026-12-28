package br.villagemind.social;

import br.villagemind.vce.VceMemory;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.*;

/** A village-born iron golem can sound an existing nearby bell, without taking over combat or navigation. */
public final class GolemAlarm {
    public static final int MAX_CHECKS_PER_TICK=4, ACTOR_GAP=200, REGION_GAP=200, INCIDENT_AGE=80;
    private static final int MAX_REGIONS=64;
    private static final String BELL_EXPERIENCE="golem_alarm_bell";
    private static final double FAMILIARITY_BIAS=.30;
    private static final Map<ServerLevel,Budget> budgets=new WeakHashMap<>();
    private static final class Budget{
        long tick=Long.MIN_VALUE; int checks;
        final LinkedHashMap<BlockPos,Long> rings=new LinkedHashMap<>();
    }
    public interface Carrier {State vmAlarm();}
    public record Snapshot(long rings,long lastRing,long incidentTick,BlockPos bell,boolean firsthand){}
    public static final class State {
        long nextCheck=Long.MIN_VALUE,rings=0,lastRing=-1,incidentTick=-1;
        BlockPos bell=null; boolean firsthand=false;
    }
    private GolemAlarm(){}
    public static boolean supported(Mob mob){return mob.getClass()==IronGolem.class;}
    public static Snapshot snapshot(Mob mob){
        if(!supported(mob)||!(mob instanceof Carrier c))return new Snapshot(0,-1,-1,null,false);
        State s=c.vmAlarm();return new Snapshot(s.rings,s.lastRing,s.incidentTick,s.bell,s.firsthand);
    }
    public static int checksThisTick(ServerLevel world){
        Budget b=budgets.get(world);return b!=null&&b.tick==world.getGameTime()?b.checks:0;
    }
    private static boolean loaded(ServerLevel w,BlockPos p){
        return w.getChunkSource().getChunkNow(p.getX()>>4,p.getZ()>>4)!=null;
    }
    private static boolean resident(ServerLevel w,Vec3 a,Vec3 b){
        int x0=(int)Math.floor(Math.min(a.x,b.x))>>4,x1=(int)Math.floor(Math.max(a.x,b.x))>>4;
        int z0=(int)Math.floor(Math.min(a.z,b.z))>>4,z1=(int)Math.floor(Math.max(a.z,b.z))>>4;
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)if(w.getChunkSource().getChunkNow(x,z)==null)return false;
        return true;
    }
    private static boolean active(ServerLevel w,LivingEntity mob){
        return mob.level()==w&&mob.isAlive()&&!mob.isInvisible()&&!mob.isRemoved()
            &&loaded(w,mob.blockPosition())&&w.isPositionEntityTicking(mob.blockPosition());
    }
    private static boolean nearHuman(ServerLevel w,IronGolem g){
        for(ServerPlayer p:w.players())if(p.isAlive()&&!p.isSpectator()&&p.distanceToSqr(g)<=576)return true;
        return false;
    }
    private static boolean still(ServerLevel w,IronGolem g){
        Vec3 v=g.getDeltaMovement();
        if(v.horizontalDistanceSqr()>.0036||v.y<-.09||v.y>.02)return false;
        AABB b=g.getBoundingBox();
        AABB support=new AABB(b.minX+.005,b.minY-.03,b.minZ+.005,b.maxX-.005,b.minY,b.maxZ-.005);
        // Collision lookup already uses getChunk(FULL,false); additionally require the
        // collision iterator's one-cell halo to be resident, so an unloaded border
        // cannot be mistaken for physical floor.
        if(!resident(w,new Vec3(support.minX-1,support.minY,support.minZ-1),
                  new Vec3(support.maxX+1,support.maxY,support.maxZ+1)))return false;
        return w.getBlockCollisions(g,support).iterator().hasNext();
    }
    private static boolean ready(ServerLevel w,IronGolem g){
        return active(w,g)&&!g.isPlayerCreated()&&!g.isNoAi()&&!g.isInWater()&&!g.isInLava()
            &&!g.isPassenger()&&!g.isVehicle()&&g.getTarget()==null&&g.getNavigation().isDone()
            &&g.getAttackAnimationTick()==0&&g.getOfferFlowerTick()==0&&g.hurtTime==0
            &&g.getPersistentAngerTarget()==null&&g.getPersistentAngerEndTime()<=w.getGameTime()
            &&resident(w,g.getEyePosition(),g.position())&&still(w,g);
    }
    private static boolean corroborated(ServerLevel w,IronGolem g,SocialWorld.Incident i,long now){
        if(!i.dimension().equals(w.dimension().identifier().toString())||i.observedTick()>now
            ||now-i.observedTick()>INCIDENT_AGE||g.distanceToSqr(Vec3.atCenterOf(i.position()))>64)return false;
        Entity aa=w.getEntity(i.attacker()),vv=w.getEntity(i.victim());
        if(!(aa instanceof Monster a)||!(vv instanceof LivingEntity v)||!active(w,a)||!active(w,v)
            ||g.distanceToSqr(a)>64||g.distanceToSqr(v)>64||a.distanceToSqr(v)>16
            ||!resident(w,g.getEyePosition(),a.getEyePosition())||!resident(w,g.getEyePosition(),v.getEyePosition())
            ||!g.hasLineOfSight(a)||!g.hasLineOfSight(v))return false;
        if(i.firsthand())return i.source().equals(g.getUUID())&&(now-i.observedTick()<=40||a.getTarget()==v);
        // A one-hop report is not actionable on its own. Require actual current
        // observed monster targeting the actual original victim, plus valid provenance.
        Entity ss=w.getEntity(i.source());
        return i.heardTick()>=i.observedTick()&&i.heardTick()<=now
            &&ss instanceof Mob source&&active(w,source)&&g.distanceToSqr(source)<=64
            &&a.getTarget()==v;
    }
    private record Bell(BlockPos pos, BellBlock block,Direction direction,double distance){}
    private static Bell bell(ServerLevel w,IronGolem g,Budget b,long now){
        BlockPos origin=g.blockPosition(); Vec3 eye=g.getEyePosition(); Bell best=null;
        // A confirmed previous ring is useful only as a close tie-break among
        // bells freshly checked below. Memory cannot revive a missing, obstructed,
        // powered, cooling or out-of-reach bell, nor grant an alarm on its own.
        Set<BlockPos> reliable=new HashSet<>();
        for(var e:VceMemory.snapshot(g,w).outcomes())
            if(e.success()&&BELL_EXPERIENCE.equals(e.actionKey()))
                reliable.add(new BlockPos(e.context().x(),e.context().y(),e.context().z()));
        double bestScore=Double.POSITIVE_INFINITY;
        for(int y=0;y<=2;y++)for(int z=-2;z<=2;z++)for(int x=-2;x<=2;x++){
            BlockPos p=origin.offset(x,y,z);
            if(!loaded(w,p)||!w.getWorldBorder().isWithinBounds(p))continue;
            BlockState state=w.getBlockState(p);
            if(!(state.getBlock() instanceof BellBlock block)||state.getValue(BellBlock.POWERED)
                ||!(w.getBlockEntity(p) instanceof BellBlockEntity be)||be.shaking)continue;
            Vec3 point=Vec3.atCenterOf(p);
            double distance=eye.distanceToSqr(point);
            if(distance>5.29||g.getBoundingBox().distanceToSqr(point)>1.44||!resident(w,eye,point))continue;
            Vec3 toward=point.subtract(eye);
            // A nearby bell cannot be struck behind the actor or through a wall.
            if(g.getLookAngle().normalize().dot(toward.normalize())<.10)continue;
            BlockHitResult hit=w.clip(new ClipContext(eye,point,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,g));
            if(hit.getType()!=HitResult.Type.BLOCK||!hit.getBlockPos().equals(p))continue;
            boolean cooling=false;
            for(var e:b.rings.entrySet())if(now-e.getValue()<REGION_GAP&&e.getKey().distSqr(p)<=32*32){cooling=true;break;}
            if(cooling)continue;
            double score=Math.sqrt(distance)-(reliable.contains(p)?FAMILIARITY_BIAS:0)
                +.30*VceMemory.failurePenalty(g,w,BELL_EXPERIENCE,p)/100d;
            if(best==null||score<bestScore){
                best=new Bell(p.immutable(),block,state.getValue(BellBlock.FACING),distance);
                bestScore=score;
            }
        }
        return best;
    }
    public static void tick(Mob mob,State st){
        if(!supported(mob)||!(mob.level() instanceof ServerLevel w))return;
        IronGolem g=(IronGolem)mob; long now=w.getGameTime();
        if(st.nextCheck==Long.MIN_VALUE)st.nextCheck=now+Math.floorMod(mob.getUUID().hashCode(),8);
        if(now<st.nextCheck)return;
        st.nextCheck=now+8;
        if(st.lastRing>=0&&now-st.lastRing<ACTOR_GAP)return;
        var social=SocialWorld.snapshot(g); if(social.incidents().isEmpty()||!nearHuman(w,g))return;
        Budget b=budgets.computeIfAbsent(w,k->new Budget());
        if(b.tick!=now){b.tick=now;b.checks=0;}
        if(b.checks>=MAX_CHECKS_PER_TICK){st.nextCheck=now+1+Math.floorMod(g.getUUID().hashCode(),4);return;}
        b.checks++;
        if(!ready(w,g))return; // physical collision checks consume the shared budget too.
        SocialWorld.Incident selected=null;
        for(var i:social.incidents())if(i.observedTick()>st.incidentTick&&corroborated(w,g,i,now)
             &&(selected==null||i.observedTick()>selected.observedTick()||i.observedTick()==selected.observedTick()&&i.firsthand()&&!selected.firsthand()))selected=i;
        if(selected==null)return;
        // Existing corroboration has already checked live hostile/victim, current LOS,
        // locality and firsthand provenance. The shared memory applies its own gates too.
        if(w.getEntity(selected.attacker()) instanceof Monster attacker)
            VceMemory.observe(g,attacker,w,8);
        Bell available=bell(w,g,b,now);if(available==null)return;
        // Native bell method emits genuine block event, vanilla sound and game event.
        // No addFreshEntity, teleport, target mutation or direct brain writes.
        boolean rang=available.block().attemptToRing(g,w,available.pos(),available.direction());
        // Only the actual vanilla result, never a hypothetical plan or a blocked
        // search, is stored as outcome. A successful retry resets failure penalty.
        VceMemory.noteOutcome(g,w,BELL_EXPERIENCE,available.pos(),rang);
        if(!rang)return;
        st.rings=Math.min(1_000_000_000L,st.rings+1);st.lastRing=now;st.incidentTick=selected.observedTick();
        st.bell=available.pos();st.firsthand=selected.firsthand();
        b.rings.put(available.pos(),now);
        while(b.rings.size()>MAX_REGIONS)b.rings.remove(b.rings.keySet().iterator().next());
    }
    public static void save(State s,ValueOutput out){
        if(s.rings==0)return;var child=out.child("VMGolemAlarm");
        child.putLong("rings",s.rings);child.putLong("last",s.lastRing);child.putLong("incident",s.incidentTick);
        if(s.bell!=null)child.putLong("bell",s.bell.asLong());child.putBoolean("firsthand",s.firsthand);
    }
    public static void load(State s,ValueInput in){
        s.nextCheck=Long.MIN_VALUE;s.rings=0;s.lastRing=s.incidentTick=-1;s.bell=null;s.firsthand=false;
        var data=in.child("VMGolemAlarm");if(data.isEmpty())return;
        var v=data.get();long rings=v.getLongOr("rings",0),last=v.getLongOr("last",-1),incident=v.getLongOr("incident",-1);
        if(rings<=0||last<0||incident<0||incident>last||v.getLong("bell").isEmpty())return;
        s.rings=Math.min(1_000_000_000L,rings);s.lastRing=last;s.incidentTick=incident;s.bell=BlockPos.of(v.getLongOr("bell",0));s.firsthand=v.getBooleanOr("firsthand",false);
    }
}
