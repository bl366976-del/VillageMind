package br.villagemind.vce;

import java.util.UUID;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;

/** Offline, server-thread evidence adapter. All consumers retain existing action gates. */
public final class VceMemory {
    private VceMemory(){}
    private static final VceLedger.Snapshot EMPTY=new VceLedger.Snapshot(List.of(),List.of(),0,0,0);
    private static final double MAX_RANGE=32d;
    private static String dimension(ServerLevel world) { return world.dimension().identifier().toString(); }
    private static VceLedger.Position pos(BlockPos p) {return new VceLedger.Position(p.getX(),p.getY(),p.getZ());}
    private static boolean usable(LivingEntity e,ServerLevel w) {
        return e!=null && e.level()==w && e.isAlive() && !e.isRemoved()
            && w.getEntity(e.getUUID())==e
            && w.getChunkSource().getChunkNow(e.blockPosition().getX()>>4,e.blockPosition().getZ()>>4)!=null
            && w.isPositionEntityTicking(e.blockPosition())
            && w.getWorldBorder().isWithinBounds(e.blockPosition());
    }
    /** Check the horizontal bounding rectangle before vanilla LOS can consult terrain. */
    public static boolean loaded(ServerLevel w,BlockPos a,BlockPos b) {
        if(w==null || a==null || b==null || Math.abs((long)a.getX()-b.getX())>128
            || Math.abs((long)a.getZ()-b.getZ())>128)return false;
        for(int x=(Math.min(a.getX(),b.getX())-1)>>4;x<=(Math.max(a.getX(),b.getX())+1)>>4;x++)
            for(int z=(Math.min(a.getZ(),b.getZ())-1)>>4;z<=(Math.max(a.getZ(),b.getZ())+1)>>4;z++)
                if(w.getChunkSource().getChunkNow(x,z)==null)return false;
        return true;
    }
    private static boolean thread(ServerLevel w) { return w!=null && w.getServer().isSameThread(); }
    private static boolean canObserve(Mob observer,LivingEntity subject,ServerLevel w,double maxRange) {
        return thread(w) && observer!=subject && Double.isFinite(maxRange) && maxRange>0
            && maxRange<=MAX_RANGE && usable(observer,w) && !observer.isNoAi()
            && usable(subject,w) && !subject.isInvisible() && !subject.isSpectator()
            && observer.distanceToSqr(subject)<=maxRange*maxRange
            && loaded(w,observer.blockPosition(),subject.blockPosition()) && observer.hasLineOfSight(subject);
    }
    private static VceLedger ledger(Mob mob,boolean create) {
        if(!(mob instanceof VceMemoryAccess a))return null;
        var v=a.villagemind$vceLedger();
        if(v==null&&create){v=new VceLedger();a.villagemind$setVceLedger(v);}
        return v;
    }
    public static boolean observe(Mob observer,LivingEntity subject,ServerLevel world,double maxRange) {
        if(!canObserve(observer,subject,world,maxRange))return false;
        var m=ledger(observer,true);
        if(m==null)return false;
        m.observe(dimension(world),subject.getUUID(),observer.getUUID(),pos(subject.blockPosition()),
            subject instanceof Enemy ? VceLedger.Risk.HOSTILE_TYPE : VceLedger.Risk.UNKNOWN,world.getGameTime());
        return true;
    }
    /** Only actual direct observation (not hearsay) can qualify as recent. */
    public static boolean recent(Mob observer, UUID subject,ServerLevel world,long maxAge) {
        if(!thread(world)||!usable(observer,world)||observer.isNoAi())return false;
        var m=ledger(observer,false);
        return m!=null && m.direct(dimension(world),subject,world.getGameTime(),maxAge)!=null;
    }
    /** No action permission follows. Same-side visible reporter only, no third-hop propagation. */
    public static boolean relay(Mob receiver,Mob reporter,LivingEntity subject,ServerLevel world,double maxRange) {
        if(subject==null||receiver==subject||reporter==subject||!canObserve(receiver,reporter,world,maxRange)
           ||reporter.isNoAi()||!receiver.isAlliedTo(reporter)||!reporter.isAlliedTo(receiver)
           ||subject.level()!=world)return false;
        var m=ledger(reporter,false);
        if(m==null)return false;
        var e=m.direct(dimension(world),subject.getUUID(),world.getGameTime(),VceLedger.RELAY_TTL-1);
        if(e==null||!e.source().equals(reporter.getUUID()))return false;
        var r=ledger(receiver,true);
        return r!=null&&r.relay(e,world.getGameTime());
    }
    /** Call only on a concluded concrete attempt, not canceled/temporarily unloaded work. */
    public static void noteOutcome(Mob observer,ServerLevel world,String actionKey,BlockPos context,boolean success) {
        if(!thread(world)||!usable(observer,world)||observer.isNoAi()||!VceLedger.validAction(actionKey)
            || context==null|| !world.getWorldBorder().isWithinBounds(context)
            || !world.isPositionEntityTicking(context)
            || !loaded(world,observer.blockPosition(),context))return;
        var m=ledger(observer,true);
        if(m!=null)m.outcome(dimension(world),actionKey,pos(context),success,world.getGameTime());
    }
    public static int failurePenalty(Mob observer,ServerLevel world,String actionKey,BlockPos context) {
        if(!thread(world)||!usable(observer,world)||context==null||!VceLedger.validAction(actionKey))return 0;
        var m=ledger(observer,false);
        return m==null?0:m.penalty(dimension(world),actionKey,pos(context),world.getGameTime());
    }
    public static VceLedger.Snapshot snapshot(Mob observer,ServerLevel world) {
        if(!thread(world)||observer==null||observer.level()!=world)return EMPTY;
        var m=ledger(observer,false);
        return m==null?EMPTY:m.snapshot(dimension(world),world.getGameTime());
    }
    public static int entries(Mob observer) {
        var m=observer==null?null:ledger(observer,false);
        return m==null?0:m.size();
    }
}
