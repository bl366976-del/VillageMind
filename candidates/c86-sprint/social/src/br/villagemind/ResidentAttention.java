package br.villagemind;

import br.villagemind.awareness.WorldAwareness;
import br.villagemind.dwarf.DwarfEntity;
import br.villagemind.social.SocialDecision;
import br.villagemind.vce.ResidentRelay;
import br.villagemind.vce.VceMemory;
import java.util.*;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.entity.EntityTypeTest;

/** Local concern for a currently visible, wounded resident. No treatment,
 * ownership, inventory, movement, attack, or friendship reward is granted. */
public final class ResidentAttention {
    public static final int MAX_CANDIDATES=16, MAX_VISIBILITY_CHECKS=8;
    public static final double RANGE=4.0;
    private ResidentAttention() {}
    public record Opportunity(Mob peer,int urgency) {}

    // Read the character's actual existing persisted traits, not a new
    // independently randomized personality. A missing/corrupt journal falls
    // back without migration, repair, or a new attachment created by sensing.
    private static Journal journal(Villager v) {
        String raw=Journal.target(v).getAttached(Journal.DATA);
        if(raw==null)return null;
        try{return Journal.parse(raw);}catch(RuntimeException invalid){return null;}
    }
    /** One read-only journal parse per already scheduled scan, reused by
     * personality, candidate ranking and immediate action revalidation. */
    public static final class Context {
        private final UUID owner;
        private final Journal journal;
        private final SocialDecision.Traits traits;
        private Context(UUID id,Journal j,SocialDecision.Traits t){owner=id;journal=j;traits=t;}
        public SocialDecision.Traits traits(){return traits;}
    }
    public static Context context(Mob actor,SocialDecision.Traits fallback) {
        if(!(actor instanceof Villager v)||VillageMind.options==null||!VillageMind.options.social())
            return new Context(actor==null?null:actor.getUUID(),null,fallback);
        Journal j=journal(v);if(j==null)return new Context(actor.getUUID(),null,fallback);
        var t=j.traits(v.getUUID());
        return new Context(actor.getUUID(),j,new SocialDecision.Traits(t.courage()-(v.isBaby()?15:0),
            t.empathy()+(v.isBaby()?10:0),t.discipline()-(v.isBaby()?20:0),t.social()));
    }
    private static boolean resident(Mob m) {
        String role=WorldAwareness.profile(m);
        return m instanceof Villager&&"villager".equals(role)
            ||m instanceof DwarfEntity&&"dwarf".equals(role);
    }
    private static boolean local(Mob m,ServerLevel w) {
        return resident(m)&&m.level()==w&&m.isAlive()&&!m.isRemoved()&&!m.isInvisible()
            &&!m.isNoAi()&&!m.isSleeping()&&!m.isPassenger()
            &&w.getWorldBorder().isWithinBounds(m.blockPosition())
            &&w.isPositionEntityTicking(m.blockPosition())
            &&w.getChunkSource().getChunkNow(m.blockPosition().getX()>>4,m.blockPosition().getZ()>>4)!=null
            &&w.getEntity(m.getUUID())==m;
    }
    private static boolean enabled(ServerLevel w) {
        return w!=null&&w.getServer().isSameThread()&&VillageMind.options!=null
            &&VillageMind.options.autonomy()&&VillageMind.options.social();
    }
    private static boolean available(Mob actor,ServerLevel w) {
        if(!enabled(w)||!local(actor,w)||actor.isBaby()||actor.isOnFire()
            ||actor.getHealth()<actor.getMaxHealth()*.65f||actor.getTarget()!=null
            ||!actor.getNavigation().isDone())return false;
        if(actor instanceof Villager v) {
            VillageMind state=VillageMind.worlds.get(w.getServer());
            if(state==null||state.active.containsKey(v)||Job.busy(v)
                ||Journal.target(v).hasAttached(Job.KEY)
                ||!state.community.status(v).isEmpty()
                ||Gesture.active(Gesture.read(v),w.getGameTime())!=Gesture.IDLE)return false;
            var brain=v.getBrain();
            return (brain.isActive(Activity.IDLE)||brain.isActive(Activity.MEET))
                &&!brain.hasMemoryValue(MemoryModuleType.WALK_TARGET)
                &&!brain.hasMemoryValue(MemoryModuleType.INTERACTION_TARGET);
        }
        // No dwarf movement, courtship or work state is changed. A look is
        // allowed only while the native resident is already stationary.
        return true;
    }
    private static int knownTie(Journal j,Mob peer) {
        if(j==null)return 0;
        var bond=j.bonds.get(peer.getUUID());
        if(bond!=null&&(bond.fear>=40||bond.resentment>=40))return -1;
        return j.kin(peer.getUUID())?8:bond!=null&&bond.friend()?5:0;
    }
    private static boolean visiblePeer(Mob actor,Mob peer,ServerLevel w) {
        return actor!=peer&&local(peer,w)&&actor.distanceToSqr(peer)<=RANGE*RANGE
            &&ResidentRelay.compatibleTeams(actor,peer)
            &&VceMemory.loaded(w,actor.blockPosition(),peer.blockPosition())
            &&actor.hasLineOfSight(peer)&&peer.hasLineOfSight(actor);
    }
    private static int perceivedUrgency(Mob peer) {
        float max=peer.getMaxHealth();
        if(!Float.isFinite(max)||max<=0||!Float.isFinite(peer.getHealth()))return 0;
        float missing=1-peer.getHealth()/max;
        if(missing<.30f||max-peer.getHealth()<4)return 0;
        // Conservative visible wound proxy, never a claim of medical diagnosis.
        // Stay below the emergency-help hard gate: self-preservation retains priority.
        return Math.min(80,42+Math.round(missing*40));
    }
    /** One bounded local sensory pass. An inaccessible wounded actor is
     * not observed; candidate health is read only after the actual LOS gate. */
    public static Optional<Opportunity> find(Mob actor,ServerLevel w,Predicate<UUID> unaddressed,Context context) {
        if(actor==null||unaddressed==null||context==null||!actor.getUUID().equals(context.owner)||!available(actor,w))return Optional.empty();
        if(!VceMemory.loaded(w,actor.blockPosition().offset(-4,0,-4),
                              actor.blockPosition().offset(4,0,4)))return Optional.empty();
        Journal j=context.journal;
        var peers=new ArrayList<Mob>(MAX_CANDIDATES);
        w.getEntities(EntityTypeTest.forClass(Mob.class),actor.getBoundingBox().inflate(RANGE),
            m->m!=actor&&(m instanceof Villager||m instanceof DwarfEntity),peers,MAX_CANDIDATES);
        peers.removeIf(m->!m.isAlive()||m.isInvisible()||m.isNoAi()
            ||actor.distanceToSqr(m)>RANGE*RANGE||!unaddressed.test(m.getUUID()));
        peers.sort(Comparator.<Mob>comparingDouble(actor::distanceToSqr).thenComparing(Mob::getUUID));
        Opportunity best=null;double bestScore=0;
        for(int i=0;i<Math.min(peers.size(),MAX_VISIBILITY_CHECKS);i++) {
            Mob peer=peers.get(i);
            if(!visiblePeer(actor,peer,w))continue;
            int severity=perceivedUrgency(peer),tie=knownTie(j,peer);
            if(severity==0||tie<0)continue;
            int urgency=Math.min(84,severity+tie);
            double score=urgency-actor.distanceTo(peer);
            if(best==null||score>bestScore){best=new Opportunity(peer,urgency);bestScore=score;}
        }
        return Optional.ofNullable(best);
    }
    /** Real local attention/pose only. The target is never instructed, moved or
     * healed. Existing Community food/care and other work transactions remain owners. */
    public static boolean attend(Mob actor,Mob peer,ServerLevel w,Context context) {
        if(actor==null||peer==null||context==null||!actor.getUUID().equals(context.owner)||!available(actor,w)||!visiblePeer(actor,peer,w)
            ||perceivedUrgency(peer)==0||knownTie(context.journal,peer)<0)return false;
        actor.getLookControl().setLookAt(peer,30,30);
        if(actor instanceof Villager v)Gesture.show(v,Gesture.SPEAK);
        return true;
    }
}
