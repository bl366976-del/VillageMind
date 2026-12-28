package br.villagemind.illager;

import br.villagemind.social.SocialDecision;
import br.villagemind.vce.VceMemory;
import br.villagemind.vce.VceLedger;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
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
    private static final int RECENT_HIT_TICKS=80;
    private static final String RELAY_ACTION="illager_relay_target", SUPPORT_ACTION="illager_ally_support";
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
        return receiver!=observer&&usable(w,observer)&&!observer.isInvisible()&&!receiver.isInvisible()&&receiver.isAlliedTo(observer)
            &&observer.isAlliedTo(receiver)&&receiver.getCurrentRaid()==observer.getCurrentRaid()
            &&receiver.distanceToSqr(observer)<=RADIUS*RADIUS
            &&loaded(w,receiver.blockPosition(),observer.blockPosition())&&receiver.hasLineOfSight(observer)&&observer.hasLineOfSight(receiver);
    }
    /** Shared ledger evidence has a bounded, decaying DIRECT confidence rather
     * than treating old and fresh sightings as equally useful. Compute once
     * per idle decision; all candidates still require present direct sight. */
    private static Map<UUID,Double> familiarity(ServerLevel w,AbstractIllager a){
        long now=w.getGameTime();
        Map<UUID,Double> scores=new HashMap<>();
        for(var e:VceMemory.snapshot(a,w).evidence()){
            long age=now-e.observedAt();
            if(e.origin()!=VceLedger.Origin.DIRECT||!a.getUUID().equals(e.source())
                ||age<0||age>=FAMILIARITY_TICKS)continue;
            double utility=32d*(1d-(double)age/FAMILIARITY_TICKS)*e.confidence(now)/100d;
            scores.merge(e.subject(),utility,Math::max);
        }
        return scores;
    }
    /**
     * A present, visible allied observer can report an urgent case: its
     * current, visible native target is also the actual, recent native
     * damage source, and the ally remains wounded. Historical sight alone,
     * low health alone, or another attacker's last hit do not establish this
     * report. This evidence only changes an already-authorized C79 relay's
     * utility, never creates or pursues a hidden target. No damage/actions
     * are synthesized by this module.
     */
    private static double supportUtility(AbstractIllager receiver,Candidate c){
        AbstractIllager ally=c.observer;
        float ratio=ally.getHealth()/ally.getMaxHealth();
        if(!Float.isFinite(ratio)||ratio>=.65f||ratio<=0||ally.isInvisible())return 0;
        long age=(long)ally.tickCount-ally.getLastHurtByMobTimestamp();
        var damage=ally.getLastDamageSource(RECENT_HIT_TICKS);
        if(age<0||age>RECENT_HIT_TICKS||damage==null
            ||damage.getEntity()!=c.victim||ally.getLastHurtByMob()!=c.victim)return 0;
        double urgency=8+30*(.65-ratio);
        boolean melee=receiver.getType()==EntityTypes.VINDICATOR;
        boolean ranged=receiver.getType()==EntityTypes.PILLAGER;
        boolean magic=receiver.getType()==EntityTypes.EVOKER;
        boolean allyMelee=ally.getType()==EntityTypes.VINDICATOR;
        boolean allyBackline=ally.getType()==EntityTypes.PILLAGER||ally.getType()==EntityTypes.EVOKER;
        // Opposite roles complement a genuine current request; magic role
        // instead differentiates strongly by injury severity.
        if((melee&&allyBackline)||(ranged&&allyMelee))urgency+=26;
        if(magic)urgency+=50*(.65-ratio);
        // Recent damage is a report with finite utility, not eternal threat.
        return urgency*(1d-(double)age/(RECENT_HIT_TICKS+1));
    }
    private static Scored priority(ServerLevel w,AbstractIllager a,Candidate c,Map<UUID,Double> familiarity){
        double distance=Math.sqrt(a.distanceToSqr(c.victim));
        double ideal=a.getType()==EntityTypes.PILLAGER?8:
            a.getType()==EntityTypes.EVOKER?6:0;
        double roleUtility=12-Math.min(12,Math.abs(distance-ideal)*1.5);
        double familiar=familiarity.getOrDefault(c.victim.getUUID(),0d);
        int retryPenalty=VceMemory.failurePenalty(a,w,RELAY_ACTION,c.victim.blockPosition());
        double support=supportUtility(a,c);
        if(support>0){
            int supportPenalty=VceMemory.failurePenalty(a,w,SUPPORT_ACTION,c.observer.blockPosition());
            support=Math.max(0,support-supportPenalty);
        }
        return new Scored(c,20+familiar+roleUtility-Math.sqrt(a.distanceToSqr(c.observer))*.25-retryPenalty+support,support>0);
    }
    private static Scored choose(ServerLevel w,AbstractIllager receiver){
        if(!loaded(w,receiver.blockPosition().offset(-RADIUS,0,-RADIUS),receiver.blockPosition().offset(RADIUS,0,RADIUS)))return null;
        Map<UUID,Double> familiarity=familiarity(w,receiver);
        // Preserve pre-existing bounded observer scan; present ally and
        // attacker visibility are hard predicates before any scoring.
        return w.getEntitiesOfClass(AbstractIllager.class,receiver.getBoundingBox().inflate(RADIUS),a->a!=receiver&&a.getTarget()!=null&&a.isAlive())
            .stream().sorted(Comparator.<AbstractIllager>comparingDouble(receiver::distanceToSqr).thenComparing(a->a.getUUID()))
            .limit(MAX_SCAN).filter(a->ally(w,receiver,a)).map(a->new Candidate(a,a.getTarget()))
            .filter(c->valid(w,c.observer,c.victim)&&valid(w,receiver,c.victim))
            .map(c->priority(w,receiver,c,familiarity)).filter(s->s.score>0)
            .sorted(Comparator.<Scored>comparingDouble(s->s.score).reversed()
                .thenComparing(s->s.candidate.victim.getUUID()).thenComparing(s->s.candidate.observer.getUUID()))
            .findFirst().orElse(null);
    }
    private record Scored(Candidate candidate,double score,boolean support){}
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
        Scored selected=choose(w,receiver);
        Candidate c=selected==null?null:selected.candidate;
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
            // For an urgent report, keep direct evidence of the actually
            // visible ally as well. If the report no longer qualifies, this
            // becomes an ordinary already-validated relay. Record one
            // assignment outcome only; not a claim of damage or combat win.
            boolean support=selected.support&&supportUtility(receiver,c)>0
                &&VceMemory.observe(receiver,c.observer,w,RADIUS);
            receiver.setTarget(c.victim);
            boolean accepted=receiver.getTarget()==c.victim;
            VceMemory.noteOutcome(receiver,w,support?SUPPORT_ACTION:RELAY_ACTION,
                support?c.observer.blockPosition():c.victim.blockPosition(),accepted);
            if(accepted)m.lastRelay=now;
        }
    }
}
