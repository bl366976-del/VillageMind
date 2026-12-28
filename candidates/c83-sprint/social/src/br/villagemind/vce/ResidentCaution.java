package br.villagemind.vce;

import br.villagemind.awareness.EnvironmentContext;
import br.villagemind.awareness.WorldAwareness;
import br.villagemind.dwarf.DwarfEntity;
import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

/**
 * A local, temporary caution map for humanoid residents. The source is the
 * existing scheduled visual perception, not an unseen entity position. A
 * remembered hostile is a risk near the last observed cell, not a moving
 * attack target. No navigation is injected and no chunk is requested.
 */
public final class ResidentCaution {
    public static final long CAUTION_TICKS=160;
    public static final int RADIUS=8;
    public static final int DEFER_VISIT=45;
    private ResidentCaution() {}
    public static boolean resident(Mob npc) {
        return npc instanceof Villager || npc instanceof DwarfEntity;
    }

    /** At most one additional bounded UUID resolution per existing awareness scan. */
    public static void observe(Mob npc, ServerLevel world, EnvironmentContext.Fact hostile) {
        if (!resident(npc) || hostile==null || hostile.category()!=EnvironmentContext.Category.HOSTILE
            || npc.level()!=world || npc.isNoAi()) return;
        BlockPos at=hostile.position();
        if (at==null || !VceMemory.loaded(world,npc.blockPosition(),at)
            || !world.isPositionEntityTicking(at)) return;
        var candidates=new ArrayList<Monster>(8);
        world.getEntities(EntityTypeTest.forClass(Monster.class),new AABB(at).inflate(.5),
            m->m.isAlive()&&!m.isInvisible()&&at.equals(m.blockPosition())
                 &&!npc.isAlliedTo(m)&&!"companion".equals(WorldAwareness.profile(m))
                 &&!"golem".equals(WorldAwareness.profile(m)),candidates,8);
        candidates.sort(Comparator.<Monster>comparingDouble(npc::distanceToSqr).thenComparing(Mob::getUUID));
        for(Monster candidate:candidates) {
            if (VceMemory.observe(npc,candidate,world,EnvironmentContext.ENTITY_RADIUS)) return;
        }
    }

    /**
     * Called from SocialWorld's already validated, accepted damage event:
     * a resident physically witnessed both attacker and victim (or was the
     * victim). This captures even a vanishing threat between scheduled scans;
     * the core adapter verifies the attacker's living entity and direct LOS.
     * Position is the actual attacker cell, not the incident/victim location.
     */
    public static void observeWitnessedThreat(Mob npc, Monster attacker, ServerLevel world) {
        if(!resident(npc)||attacker==null||npc.isAlliedTo(attacker)
            ||"companion".equals(WorldAwareness.profile(attacker))
            ||"golem".equals(WorldAwareness.profile(attacker)))return;
        VceMemory.observe(npc,attacker,world,8.0);
    }

    /** Risk for a known cell only. Temporal and spatial decay, no rumor promotion.
     * Uses a snapshot of bounded VCE evidence; does not re-query an unseen enemy.
     */
    public static int riskAt(Mob npc, ServerLevel world, BlockPos at) {
        if (!resident(npc) || at==null || npc.level()!=world || npc.isNoAi()) return 0;
        long now=world.getGameTime();
        int best=0;
        for(var evidence:VceMemory.snapshot(npc,world).evidence()) {
            if (evidence.origin()!=VceLedger.Origin.DIRECT || evidence.risk()!=VceLedger.Risk.HOSTILE_TYPE
                || !npc.getUUID().equals(evidence.source()) || evidence.observedAt()>now) continue;
            long age=now-evidence.observedAt();
            if (age<0 || age>=CAUTION_TICKS) continue;
            var p=evidence.position();
            double dx=(double)at.getX()-p.x(),dy=(double)at.getY()-p.y(),dz=(double)at.getZ()-p.z();
            double d2=dx*dx+dy*dy+dz*dz;
            if (d2>RADIUS*RADIUS) continue;
            // Near the last cell, 90 at sighting, ~68 after two seconds, zero at eight seconds.
            int temporal=(int)(90*(CAUTION_TICKS-age)/CAUTION_TICKS);
            int spatial=(int)Math.round(Math.sqrt(d2)*2);
            best=Math.max(best,Math.max(0,temporal-spatial));
        }
        return best;
    }

    /**
     * A firsthand report received from another resident is a suspicion, not
     * direct danger. Confidence comes from the bounded relay ledger, which
     * decays from the original observation tick. This signal is only consumed
     * by elective social destination scoring; it cannot arbitrate combat,
     * trigger hard direct-danger gates or cancel an accepted visit.
     */
    public static int suspicionAt(Mob npc, ServerLevel world, BlockPos at) {
        if (!resident(npc) || at==null || npc.level()!=world || npc.isNoAi()) return 0;
        long now=world.getGameTime();int best=0;
        for(var evidence:VceMemory.snapshot(npc,world).evidence()) {
            if(evidence.origin()!=VceLedger.Origin.RELAY || evidence.risk()!=VceLedger.Risk.HOSTILE_TYPE
                || npc.getUUID().equals(evidence.source()) || evidence.observedAt()>now)continue;
            var q=evidence.position();
            double dx=(double)at.getX()-q.x(),dy=(double)at.getY()-q.y(),dz=(double)at.getZ()-q.z();
            double d2=dx*dx+dy*dy+dz*dz;
            if(d2>RADIUS*RADIUS)continue;
            // Never exceeds 30 (against direct danger's 90), and fades from the
            // original sighting, not the time when the receiver heard it.
            int temporal=evidence.confidence(now)*2/3;
            int spatial=(int)Math.round(Math.sqrt(d2)*2);
            best=Math.max(best,Math.max(0,temporal-spatial));
        }
        return best;
    }
}
