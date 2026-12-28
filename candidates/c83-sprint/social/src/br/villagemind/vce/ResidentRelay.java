package br.villagemind.vce;

import br.villagemind.awareness.WorldAwareness;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.entity.EntityTypeTest;
import java.util.*;

/**
 * A bounded conversation, scheduled by the existing SocialWorld scan.
 * The speaker can report only something the VCE ledger says that speaker
 * directly observed. The subject is deliberately never looked up: a spoken
 * report describes historical evidence, not a remotely tracked entity.
 */
public final class ResidentRelay {
    public static final long MAX_AGE=120, REPEAT_GAP=80;
    public static final int RANGE=5, MAX_CANDIDATES=24, MAX_NEIGHBORS=8, MAX_RECENT_STORIES=4;
    private ResidentRelay() {}
    public record Receipt(UUID reporter,UUID receiver,UUID subject,long observedAt,BlockPos position){}
    private record Proposal(Mob receiver,VceLedger.Evidence story,int novelty){}

    /** Explicitly different teams (or one team vs no team) are not presumed friendly. */
    public static boolean compatibleTeams(Mob a,Mob b) {
        if(a.getTeam()==null&&b.getTeam()==null)return true;
        return a.getTeam()!=null&&b.getTeam()!=null&&a.isAlliedTo(b)&&b.isAlliedTo(a);
    }
    private static boolean usable(Mob m,ServerLevel w) {
        if(!ResidentCaution.resident(m)||m.level()!=w||!m.isAlive()||m.isRemoved()||m.isInvisible()
            ||m.isNoAi()||m.isSleeping()||w.getEntity(m.getUUID())!=m)return false;
        String profile=WorldAwareness.profile(m);
        return ("villager".equals(profile)||"dwarf".equals(profile))
            &&w.getWorldBorder().isWithinBounds(m.blockPosition())
            &&w.isPositionEntityTicking(m.blockPosition())
            &&w.getChunkSource().getChunkNow(m.blockPosition().getX()>>4,m.blockPosition().getZ()>>4)!=null;
    }
    private static VceLedger ledger(Mob m) {
        return m instanceof VceMemoryAccess a?a.villagemind$vceLedger():null;
    }

    /** Unknown recipients outrank repeat updates. A direct record cannot be supplanted. */
    private static int novelty(VceLedger.Evidence story,List<VceLedger.Evidence> known) {
        for(var old:known){
            if(!old.subject().equals(story.subject()))continue;
            if(old.origin()==VceLedger.Origin.DIRECT||old.observedAt()>=story.observedAt())return 0;
            if(old.position().equals(story.position())&&story.observedAt()-old.observedAt()<REPEAT_GAP)return 0;
            return 1; // genuinely newer observation (not refreshing an old rumor)
        }
        return 2;
    }
    /**
     * At most one report to one eligible nearby resident per scheduled scan.
     * Only loaded, mutually visible, compatible residents participate.
     * New recipients are preferred to repeats; ties are nearest, then UUID.
     */
    public static Optional<Receipt> share(Mob reporter,ServerLevel w) {
        if(w==null||reporter==null||!w.getServer().isSameThread()||!usable(reporter,w))return Optional.empty();
        var source=ledger(reporter);
        if(source==null)return Optional.empty();
        long now=w.getGameTime();String dimension=w.dimension().identifier().toString();
        var stories=source.snapshot(dimension,now).evidence().stream()
            .filter(e->e.origin()==VceLedger.Origin.DIRECT&&e.risk()==VceLedger.Risk.HOSTILE_TYPE
                &&reporter.getUUID().equals(e.source())&&e.observedAt()<=now&&now-e.observedAt()<=MAX_AGE)
            .sorted(Comparator.comparingLong(VceLedger.Evidence::observedAt).reversed()
                .thenComparing(VceLedger.Evidence::subject))
            .limit(MAX_RECENT_STORIES).toList();
        if(stories.isEmpty())return Optional.empty();
        // Reject a neighborhood crossing unloaded chunk columns before the bounded query.
        if(!VceMemory.loaded(w,reporter.blockPosition().offset(-RANGE,0,-RANGE),
                              reporter.blockPosition().offset(RANGE,0,RANGE)))return Optional.empty();
        // First limit cheap type-filtered candidates; otherwise an expensive
        // world-state predicate can be evaluated against arbitrarily many
        // ineligible neighbors before the native accepted-result cap is hit.
        List<Mob> near=new ArrayList<>(MAX_CANDIDATES);
        w.getEntities(EntityTypeTest.forClass(Mob.class),reporter.getBoundingBox().inflate(RANGE),
            m->m!=reporter&&ResidentCaution.resident(m),near,MAX_CANDIDATES);
        near.removeIf(m->!usable(m,w)||!compatibleTeams(reporter,m)
            ||m.distanceToSqr(reporter)>RANGE*RANGE);
        near.sort(Comparator.<Mob>comparingDouble(reporter::distanceToSqr).thenComparing(Mob::getUUID));
        Proposal best=null;
        for(int i=0;i<Math.min(near.size(),MAX_NEIGHBORS);i++){
            Mob receiver=near.get(i);
            if(!VceMemory.loaded(w,reporter.blockPosition(),receiver.blockPosition())
                ||!reporter.hasLineOfSight(receiver)||!receiver.hasLineOfSight(reporter))continue;
            var prior=ledger(receiver);
            List<VceLedger.Evidence> known=prior==null?List.of():prior.snapshot(dimension,now).evidence();
            for(var story:stories){
                int n=novelty(story,known);
                if(n>0&&(best==null||n>best.novelty()))best=new Proposal(receiver,story,n);
            }
        }
        if(best==null)return Optional.empty();
        Mob receiver=best.receiver();var selected=best.story();
        // Revalidate identities and source ledger directly. No live subject lookup and no
        // permission to target an entity follows from receiving this report.
        if(!usable(reporter,w)||!usable(receiver,w)||!compatibleTeams(reporter,receiver)
            ||reporter.distanceToSqr(receiver)>RANGE*RANGE
            ||!VceMemory.loaded(w,reporter.blockPosition(),receiver.blockPosition())
            ||!reporter.hasLineOfSight(receiver)||!receiver.hasLineOfSight(reporter)
            ||!(receiver instanceof VceMemoryAccess access))return Optional.empty();
        var direct=source.direct(dimension,selected.subject(),now,MAX_AGE);
        if(direct==null||!direct.equals(selected)||!reporter.getUUID().equals(direct.source()))return Optional.empty();
        var target=access.villagemind$vceLedger();
        boolean newLedger=target==null;if(newLedger)target=new VceLedger();
        if(!target.relay(direct,now))return Optional.empty();
        if(newLedger)access.villagemind$setVceLedger(target);
        var p=direct.position();
        return Optional.of(new Receipt(reporter.getUUID(),receiver.getUUID(),direct.subject(),
            direct.observedAt(),new BlockPos(p.x(),p.y(),p.z())));
    }
}
