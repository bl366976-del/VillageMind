package br.villagemind.illager;

import br.villagemind.social.SocialDecision;
import br.villagemind.vce.VceMemory;
import java.util.WeakHashMap;
import java.util.Comparator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.core.BlockPos;

/** Candidate selection is evidence-bounded: remember only a target the
 * receiver itself actually saw; never use a memory as permission to pursue.
 * Native targeting, combat and movement continue to own the actual actions.
 * No attack, block/world modification, or new target outside the existing
 * C79 social relay capability is introduced. */
public final class IllagerTactics {
    private IllagerTactics(){}
    private static final int RADIUS=8, MAX_SCAN=12, MAX_PER_TICK=24;
    private static final int MAX_OBSERVATIONS_PER_TICK=24;
    private static final long FAMILIARITY_TICKS=400;
    private static final String RELAY_ACTION="illager_relay_target";
    private static final WeakHashMap<AbstractIllager, Memory> MEMORY=new WeakHashMap<>();
    private static final WeakHashMap<ServerLevel,Budget> BUDGET=new WeakHashMap<>();
    private static final TargetingConditions TARGET=TargetingConditions.forCombat().range(12);
    private static final class Memory {
        SocialDecision.Emotion emotion=SocialDecision.Emotion.NEUTRAL;
        SocialDecision.Goal goal=SocialDecision.Goal.IDLE;
        long last=Long.MIN_VALUE, lastRelay=Long.MIN_VALUE;
    }
    /** Active-target observation is separately budgeted so busy combatants
     * cannot exhaust the idle social relay budget. */
    private static final class Budget{long tick=Long.MIN_VALUE;int uses,observations;}
    private record Candidate(AbstractIllager observer,LivingEntity victim){}
    private static boolean loaded(ServerLevel w,BlockPos a,BlockPos b){
        for(int x=(Math.min(a.getX(),b.getX())-1)>>4;x<=(Math.max(a.getX(),b.getX())+1)>>4;x++)
            for(int z=(Math.min(a.getZ(),b.getZ())-1)>>4;z<=(Math.max(a.getZ(),b.getZ())+1)>>4;z++)
                if(w.getChunkSource().getChunkNow(x,z)==null)return false;
        return true;
    }
    private static boolean usable(ServerLevel w,AbstractIllager a){
        return a.level()==w&&a.isAlive()&&!a.isRemoved()&&!a.isNoAi()&&w.isPositionEntityTicking(a.blockPosition());
    }
    private static boolean valid(ServerLevel w,AbstractIllager a,LivingEntity t){
        if(t==null||t.level()!=w||!t.isAlive()||t.isRemoved()||t.isInvisible()||a.isAlliedTo(t)||!a.canAttack(t))return false;
        if(!((t instanceof Player p&&!p.isCreative()&&!p.isSpectator())||
            (t instanceof Villager v&&!v.isBaby())||t instanceof IronGolem))return false;
        return w.isPositionEntityTicking(t.blockPosition())&&w.getWorldBorder().isWithinBounds(t.blockPosition())
            &&a.distanceToSqr(t)<=144&&loaded(w,a.blockPosition(),t.blockPosition())&&TARGET.test(w,a,t)&&a.hasLineOfSight(t);
    }
    private static boolean ally(ServerLevel w,AbstractIllager receiver,AbstractIllager observer){
        return receiver!=observer&&usable(w,observer)&&receiver.isAlliedTo(observer)
            &&observer.isAlliedTo(receiver)&&receiver.getCurrentRaid()==observer.getCurrentRaid()
            &&receiver.distanceToSqr(observer)<=RADIUS*RADIUS
            &&loaded(w,receiver.blockPosition(),observer.blockPosition())&&receiver.hasLineOfSight(observer)&&observer.hasLineOfSight(receiver);
    }
    /** All candidates entering this score have passed present direct sight by
     * receiver and allied reporter. A familiar target adds limited utility
     * only; it cannot produce a candidate. Role preferences affect selection
     * of a *current visible target*, not weapon mechanics or navigation. */
    private static double priority(ServerLevel w,AbstractIllager a,Candidate c){
        double distance=Math.sqrt(a.distanceToSqr(c.victim));
        double ideal=a.getType()==EntityTypes.PILLAGER?8:
            a.getType()==EntityTypes.EVOKER?6:0;
        double roleUtility=12-Math.min(12,Math.abs(distance-ideal)*1.5);
        double familiar=VceMemory.recent(a,c.victim.getUUID(),w,FAMILIARITY_TICKS)?32:0;
        int retryPenalty=VceMemory.failurePenalty(a,w,RELAY_ACTION,c.victim.blockPosition());
        return 20+familiar+roleUtility-Math.sqrt(a.distanceToSqr(c.observer))*.25-retryPenalty;
    }
    private static Candidate choose(ServerLevel w,AbstractIllager receiver){
        if(!loaded(w,receiver.blockPosition().offset(-RADIUS,0,-RADIUS),receiver.blockPosition().offset(RADIUS,0,RADIUS)))return null;
        // Preserve the pre-existing bounded observer scan. Evaluate at most
        // MAX_SCAN nearest, then choose a present candidate by utility.
        return w.getEntitiesOfClass(AbstractIllager.class,receiver.getBoundingBox().inflate(RADIUS),a->a!=receiver&&a.getTarget()!=null&&a.isAlive())
            .stream().sorted(Comparator.<AbstractIllager>comparingDouble(receiver::distanceToSqr).thenComparing(a->a.getUUID()))
            .limit(MAX_SCAN).filter(a->ally(w,receiver,a)).map(a->new Candidate(a,a.getTarget()))
            .filter(c->valid(w,c.observer,c.victim)&&valid(w,receiver,c.victim))
            .map(c->new Scored(c,priority(w,receiver,c))).filter(s->s.score>0)
            .sorted(Comparator.<Scored>comparingDouble(s->s.score).reversed()
                .thenComparing(s->s.candidate.victim.getUUID()).thenComparing(s->s.candidate.observer.getUUID()))
            .map(Scored::candidate).findFirst().orElse(null);
    }
    private record Scored(Candidate candidate,double score){}
    /** Called from native Mob.serverAiStep after vanilla target selection. */
    public static void tick(AbstractIllager receiver,ServerLevel w){
        if(!usable(w,receiver))return;
        if(Math.floorMod(w.getGameTime()+receiver.getId(),20)!=0)return;
        Budget b=BUDGET.computeIfAbsent(w,k->new Budget());
        long now=w.getGameTime();
        if(b.tick!=now){b.tick=now;b.uses=0;b.observations=0;}
        // Learn only by observing an actual native target when visible. Never
        // replace, clear, pursue or renew a current target through the VCE.
        LivingEntity current=receiver.getTarget();
        if(current!=null||receiver.getTargetUnchecked()!=null){
            if(current!=null&&b.observations<MAX_OBSERVATIONS_PER_TICK){
                b.observations++;
                if(valid(w,receiver,current))VceMemory.observe(receiver,current,w,12);
            }
            return;
        }
        if(b.uses>=MAX_PER_TICK)return;b.uses++;
        Memory m=MEMORY.computeIfAbsent(receiver,k->new Memory());
        if(m.last!=Long.MIN_VALUE&&(now<m.last||now-m.last>60)){m.emotion=SocialDecision.Emotion.NEUTRAL;m.goal=SocialDecision.Goal.IDLE;m.lastRelay=Long.MIN_VALUE;}
        m.last=now;
        if(m.lastRelay!=Long.MIN_VALUE&&now-m.lastRelay<100)return;
        Candidate c=choose(w,receiver);
        int urgency=receiver.getHealth()/receiver.getMaxHealth()<.4f?70:0;
        int opportunity=c==null?0:90;
        int courage=70+Math.floorMod(receiver.getUUID().hashCode(),21);
        SocialDecision.Decision decision=SocialDecision.select(
            new SocialDecision.Input(urgency,opportunity,0,0,0,c!=null,false,false,false),
            new SocialDecision.Traits(courage,25,75,65),m.emotion,m.goal);
        m.emotion=decision.emotion();m.goal=decision.goal();
        if(c!=null&&decision.goal()==SocialDecision.Goal.HELP&&receiver.getTargetUnchecked()==null
            &&ally(w,receiver,c.observer)&&c.observer.getTarget()==c.victim
            &&valid(w,c.observer,c.victim)&&valid(w,receiver,c.victim)){
            // Real direct observation immediately precedes assignment. Relay
            // knowledge cannot substitute for it. A failed/native-rejected
            // assignment affects only this action and exact location.
            if(!VceMemory.observe(receiver,c.victim,w,12))return;
            receiver.setTarget(c.victim);
            boolean accepted=receiver.getTarget()==c.victim;
            VceMemory.noteOutcome(receiver,w,RELAY_ACTION,c.victim.blockPosition(),accepted);
            if(accepted)m.lastRelay=now;
        }
    }
}
