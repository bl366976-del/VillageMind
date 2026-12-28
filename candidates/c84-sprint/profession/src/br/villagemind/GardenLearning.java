package br.villagemind;

import br.villagemind.vce.VceLedger;
import br.villagemind.vce.VceMemory;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** A small, decaying preference for personally reaped plots; never authorizes an action. */
public final class GardenLearning {
    private GardenLearning() {}
    private static final long TTL=1200;
    private static String key(Block crop){
        if(crop==Blocks.WHEAT)return "work.garden.wheat";
        if(crop==Blocks.CARROTS)return "work.garden.carrot";
        if(crop==Blocks.POTATOES)return "work.garden.potato";
        if(crop==Blocks.BEETROOTS)return "work.garden.beetroot";
        return null;
    }
    /** Capture the originally present crop without extending native perception. */
    public static String attempt(ServerPlayer p,Villager v,BlockPos at){
        ServerLevel w=p.level();
        return v.level()==w && VceMemory.loaded(w,v.blockPosition(),at) ? key(w.getBlockState(at).getBlock()) : null;
    }
    /** Called at the exact native successful harvest counter increment after positive cargo commit. */
    public static void committed(ServerPlayer p,Villager v,BlockPos at,String originalCrop){
        ServerLevel w=p.level();
        if(v.level()!=w || !VceMemory.loaded(w,v.blockPosition(),at))return;
        var state=w.getBlockState(at);
        var action=key(state.getBlock());
        if(action!=null && action.equals(originalCrop) && state.equals(state.getBlock().defaultBlockState()))
            VceMemory.noteOutcome(v,w,action,at,true);
    }
    /** One immutable snapshot per native target selection, not per candidate. */
    public static List<VceLedger.Experience> practice(ServerPlayer p,Villager v,Object raw){
        ServerLevel w=p.level();
        if(!(raw instanceof Workshop shop) || !shop.owns(p)||v.level()!=w
            || !w.getServer().isSameThread()||w.getEntity(v.getUUID())!=v
            || !w.isPositionEntityTicking(v.blockPosition())||v.isRemoved()
            || !p.isAlive()||p.isSpectator()||!p.getAbilities().mayBuild
            || !v.isAlive()||v.isNoAi()||!VillageMind.options.work()
            || !VillageMind.options.harvest()||!VillageMind.options.autonomy())return List.of();
        long now=w.getGameTime();
        return VceMemory.snapshot(v,w).outcomes().stream()
            .filter(e->e.success() && e.actionKey().startsWith("work.garden.")
                 && e.attemptedAt()<=now && now-e.attemptedAt()<TTL)
            .toList();
    }
    /** Called only after the original native mature/permission gate accepted this plot. */
    public static double cost(double original,Vec3 center,ServerPlayer p,Villager v,
                              List<VceLedger.Experience> practice){
        if(practice.isEmpty()||!Double.isFinite(original)||original<0)return original;
        ServerLevel w=p.level();
        BlockPos at=BlockPos.containing(center);
        if(!VceMemory.loaded(w,v.blockPosition(),at))return original;
        String action=key(w.getBlockState(at).getBlock());
        if(action==null)return original;
        long now=w.getGameTime();
        for(var e:practice){
            var pos=e.context();
            if(pos.x()!=at.getX()||pos.y()!=at.getY()||pos.z()!=at.getZ()
                ||!e.actionKey().equals(action))continue;
            long age=now-e.attemptedAt();
            // Reach must still be true NOW; memory never cancels native +40 inaccessible cost.
            if(age<0||age>=TTL||!Route.reach(v,at))return original;
            // At most 0.5 squared blocks and only for a genuinely revalidated current crop.
            return Math.max(0,original-0.5*(TTL-age)/TTL);
        }
        return original;
    }
}
