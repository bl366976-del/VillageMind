package br.villagemind;

import br.villagemind.vce.VceLedger;
import br.villagemind.vce.VceMemory;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** A bounded route experience only for the native lighting maintenance job. */
public final class LightingLearning {
    private LightingLearning() {}
    public static final String ACTION="work.light.approach";

    public static final class Attempt {
        private final Route route;
        private final BlockPos at;
        private final long since;
        private Attempt(Route route,BlockPos at,long since){this.route=route;this.at=at;this.since=since;}
    }
    private static boolean eligible(ServerPlayer p,Villager v,Object rawShop,Object rawJob){
        ServerLevel w=p.level();
        return rawShop instanceof Workshop shop && rawJob instanceof Job job
            && job.order.action()==Order.Action.LIGHT && !job.done && p.getUUID().equals(job.owner)
            && shop.owns(p) && p.isAlive() && !p.isSpectator() && p.getAbilities().mayBuild
            && VillageMind.options.work() && VillageMind.options.build() && VillageMind.options.autonomy()
            && w.getServer().isSameThread() && v.level()==w && w.getEntity(v.getUUID())==v
            && w.isPositionEntityTicking(v.blockPosition()) && v.isAlive() && !v.isRemoved() && !v.isNoAi();
    }
    private static BlockPos cell(Object rawShop,int ix){
        if(!(rawShop instanceof Workshop shop)||ix<0||ix>=81)return null;
        BlockPos center=shop.pos(Workshop.Mark.ILUMINACAO);
        return center==null?null:Lighting.cell(center,ix);
    }
    /** Capture the real existing route only at the approach to the final lighting cell. */
    public static Attempt begin(Object rawJob,ServerPlayer p,Villager v,Object rawShop,int ix,long now){
        if(!eligible(p,v,rawShop,rawJob))return null;
        var j=(Job)rawJob;
        var at=cell(rawShop,ix);
        if(at==null || !at.equals(j.route.goal) || j.route.failed
            || j.route.since<0 || now<j.route.since || now-j.route.since<60
            || !VceMemory.loaded(p.level(),v.blockPosition(),at))return null;
        return new Attempt(j.route,at,j.route.since);
    }
    /** Invoked at exactly the native route-based skip, immediately before releasing it. */
    public static void skipped(Object rawJob,ServerPlayer p,Villager v,Object rawShop,int ix,long now,Attempt a){
        if(a==null || !eligible(p,v,rawShop,rawJob))return;
        var j=(Job)rawJob;
        var at=cell(rawShop,ix);
        var w=p.level();
        if(at==null||!at.equals(a.at)||j.route!=a.route||now<a.since
            || !VceMemory.loaded(w,v.blockPosition(),at)
            || !Lighting.open(p,v,(Workshop)rawShop,at)||Route.reach(v,at))return;
        // Native timeout clears the goal itself. A pre-call same-goal route + its original
        // timestamp are required; a free-floating failed flag or cancellation is insufficient.
        boolean timedOut=j.route.failed && now-a.since>=300;
        boolean noWaypoint=!j.route.failed && at.equals(j.route.goal)
            && j.route.waypoint==null && j.route.since==a.since && now-a.since>=60;
        if(timedOut||noWaypoint)VceMemory.noteOutcome(v,w,ACTION,at,false);
    }
    public static List<VceLedger.Experience> history(Object j,ServerPlayer p,Villager v,Object shop){
        if(!eligible(p,v,shop,j))return List.of();
        long now=p.level().getGameTime();
        return VceMemory.snapshot(v,p.level()).outcomes().stream()
            .filter(e->e.actionKey().equals(ACTION)&&e.penalty(now)>0).toList();
    }
    /** Native open() already accepted the candidate before the cost expression. */
    public static double cost(double distance,Vec3 pos,ServerPlayer p,Villager v,List<VceLedger.Experience> history){
        if(history.isEmpty()||!Double.isFinite(distance)||distance<0)return distance;
        var w=p.level();
        var at=BlockPos.containing(pos);
        long now=w.getGameTime();
        for(var e:history){
            var c=e.context();
            if(c.x()!=at.getX()||c.y()!=at.getY()||c.z()!=at.getZ())continue;
            if(!VceMemory.loaded(w,v.blockPosition(),at)||Route.reach(v,at))return distance;
            // Native score weights this distance term by .3. Bias at most 4 total points,
            // below a one-light-level difference (15) and native unreachable surcharge (5).
            return distance+Math.min(4,e.penalty(now)*.16)/.3;
        }
        return distance;
    }
    public static int prePurchase(Villager v){return v.getInventory().countItem(Items.TORCH);}
    /** On exact native placed++ after actual torch debit; clear only an existing failure. */
    public static void placed(Object rawJob,ServerPlayer p,Villager v,Object rawShop,int ix,int before){
        if(before<=0 || !eligible(p,v,rawShop,rawJob))return;
        var at=cell(rawShop,ix);
        var w=p.level();
        if(at==null||!VceMemory.loaded(w,v.blockPosition(),at)
            ||v.getInventory().countItem(Items.TORCH)!=before-1||!w.getBlockState(at).is(Blocks.TORCH)
            ||VceMemory.failurePenalty(v,w,ACTION,at)<=0)return;
        VceMemory.noteOutcome(v,w,ACTION,at,true);
    }
}
