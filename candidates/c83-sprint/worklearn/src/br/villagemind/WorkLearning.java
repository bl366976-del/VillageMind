package br.villagemind;

import br.villagemind.core.RouteExperience;
import br.villagemind.vce.VceMemory;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;

/**
 * Procedural learning only for the already retryable, fixed stock marker route.
 * The original Job/Route scheduler, all terrain and stock mutation, reach tests,
 * permission checks and retry limits remain authoritative.
 */
public final class WorkLearning {
    private WorkLearning(){}
    public interface RouteAccess { Scope vm$workScope(); void vm$setWorkScope(Scope scope); }
    public static final class JobState {
        boolean hauling,processingWait;
        UUID actor;
        BlockPos origin,destination;
        Container bag,reachedContainer;
        boolean transferConfirmed;
        Scope reached;
        Pending pending;
    }
    public static final class Scope {
        final JobState state;
        final UUID actor;
        final BlockPos goal;
        final Workshop.Mark mark;
        final long now;
        final int retries;
        boolean active=true;
        Scope(JobState state,Villager v,BlockPos goal,Workshop.Mark mark,long now,int retries){
            this.state=state;actor=v.getUUID();this.goal=goal.immutable();this.mark=mark;this.now=now;this.retries=retries;
        }
        boolean matches(Villager v,BlockPos at){return active&&state.hauling&&actor.equals(v.getUUID())&&goal.equals(at);}
    }
    private record Pending(UUID actor,BlockPos goal,Workshop.Mark mark,long at,int retries) {}
    private static String markKey(Workshop.Mark mark){return mark==Workshop.Mark.ORIGEM?"work.stock.origin":"work.stock.dest";}
    private static boolean eligible(Job j) {
        return !j.done && !j.waitingForEntityTick && j.crew==null && j.order.amount()>0
            && (j.order.action()==Order.Action.FETCH||j.order.action()==Order.Action.STORE)
            && j.canRetryRoute() && !j.order.field() && !j.returning;
    }
    private static boolean live(Villager v,ServerLevel w) {
        return w.getServer().isSameThread()&&v.level()==w&&v.isAlive()&&!v.isRemoved()
            && w.getEntity(v.getUUID())==v&&w.isPositionEntityTicking(v.blockPosition())
            && w.getChunkSource().getChunkNow(v.blockPosition().getX()>>4,v.blockPosition().getZ()>>4)!=null
            && w.getWorldBorder().isWithinBounds(v.blockPosition())&&!Job.busy(v);
    }
    private static boolean allowed(Job j,ServerPlayer p,Villager v,Workshop shop,ServerLevel w) {
        return eligible(j)&&live(v,w)&&p!=null&&j.owner.equals(p.getUUID())&&p.level()==w
            &&p.isAlive()&&!p.isSpectator()&&p.getAbilities().mayBuild&&v.closerThan(p,VillageMind.options.range())
            &&VillageMind.options.work()&&VillageMind.options.autonomy()&&shop.owns(p)
            && w.getGameRules().get(GameRules.MOB_GRIEFING);
    }
    private static boolean ready(ServerLevel w,Villager v,BlockPos at){
        return at!=null&&w.getWorldBorder().isWithinBounds(at)&&w.isPositionEntityTicking(at)
            &&VceMemory.loaded(w,v.blockPosition(),at);
    }
    private static boolean realStockMarker(ServerLevel w,ServerPlayer p,BlockPos at){
        if(!(w.getBlockEntity(at) instanceof RandomizableContainerBlockEntity bin)
            ||bin.getLootTable()!=null||!bin.canOpen(p))return false;
        var block=w.getBlockState(at);
        return block.getBlock() instanceof Counter||block.is(Blocks.BARREL)
            ||block.is(Blocks.CHEST)&&block.getValue(ChestBlock.TYPE)==ChestType.SINGLE;
    }
    // Actual Job.haul entry, after native Job.step authorization. No allocation for unrelated work.
    public static JobState beginHaul(Object raw,JobState state,ServerPlayer p,Villager v,Object rawShop){
        Job j=(Job)raw;Workshop shop=(Workshop)rawShop;
        if(!(v.level() instanceof ServerLevel w)||!allowed(j,p,v,shop,w)){
            if(state!=null){state.hauling=false;state.pending=null;state.reached=null;state.bag=null;state.reachedContainer=null;state.transferConfirmed=false;}
            return state;
        }
        if(state==null)state=new JobState();
        state.hauling=true;state.actor=v.getUUID();state.origin=shop.pos(Workshop.Mark.ORIGEM);
        state.destination=j.order.action()==Order.Action.STORE?shop.pos(Workshop.Mark.DESTINO):null;
        state.bag=v.getInventory();state.reachedContainer=null;state.transferConfirmed=false;
        state.reached=null;
        // A moved marker cannot reuse an in-flight observation under the old authorization.
        if(state.pending!=null&&!state.pending.goal.equals(state.pending.mark==Workshop.Mark.ORIGEM?state.origin:state.destination))
            state.pending=null;
        return state;
    }
    // Actual native approach call inside haul; bind the exact static stock marker only.
    public static void beginApproach(Object raw,JobState state,Villager v,BlockPos at,long now,boolean building){
        Job j=(Job)raw;
        if(state==null||!state.hauling||building||!(v.level() instanceof ServerLevel w)||!eligible(j)
            || !state.actor.equals(v.getUUID())||!live(v,w)||!ready(w,v,at))return;
        Workshop.Mark mark=at.equals(state.origin)?Workshop.Mark.ORIGEM:at.equals(state.destination)?Workshop.Mark.DESTINO:null;
        if(mark==null)return;
        if((Object)j.route instanceof RouteAccess access){
            access.vm$setWorkScope(new Scope(state,v,at,mark,now,j.routeRetries));
        }
    }
    public static void endApproach(Object raw,JobState state,Villager v,BlockPos at,boolean reached){
        Job j=(Job)raw;
        if(state==null||!((Object)j.route instanceof RouteAccess access))return;
        Scope scope=access.vm$workScope();
        if(scope==null||!scope.matches(v,at))return;
        if(reached && v.level() instanceof ServerLevel w && ready(w,v,scope.goal)){
            state.reached=scope;
            state.reachedContainer=w.getBlockEntity(scope.goal) instanceof Container c?c:null;
        }
        scope.active=false;
    }
    // Observe the native timeout before release clears its own goal/stalled set.
    public static void beforeRouteRelease(Object raw,Scope scope,Villager v){
        Route r=(Route)raw;
        if(scope==null||!scope.actor.equals(v.getUUID()))return;
        if(scope.active&&scope.state.hauling&&r.failed&&scope.goal.equals(r.goal)
            &&scope.now>=r.since&&scope.now-r.since>=300){
            scope.state.pending=new Pending(scope.actor,scope.goal,scope.mark,scope.now,scope.retries);
        }else if(!scope.active&&!scope.state.processingWait&&scope.state.pending!=null){
            // Sleep/panic/permission loss/scheduler suspension may release in between ticks.
            // Such interruptions are not learned as a failed physical route.
            scope.state.pending=null;
        }
    }
    public static void beginWait(Object raw,JobState state){
        if(state!=null)state.processingWait=true;
    }
    /** Runs after native waitForRoute has accepted a retry or classified exhaustion. */
    public static void endWait(Object raw,JobState state,Villager v,long now,boolean waiting){
        if(state==null)return;state.processingWait=false;
        var pending=state.pending;state.pending=null;
        if(pending==null||!waiting||!(v.level() instanceof ServerLevel w)||!pending.actor.equals(v.getUUID())
            || now<pending.at||now-pending.at>100||!live(v,w))return;
        Job j=(Job)raw;
        boolean retry=!j.done&&j.routeRetries==pending.retries+1&&j.retryRouteAt>now;
        boolean terminal=j.done&&RouteExperience.classify(j.success&&j.delivered==j.order.amount(),j.routeExhausted,j.routeRetries)==RouteExperience.Outcome.BLOCKED;
        if(!retry&&!terminal)return;
        // Native Job.step already checked global authority. Confirm current marked block and
        // the same local WorkPermission gate used by the real stock container before learning.
        var p=w.getServer().getPlayerList().getPlayer(j.owner);var shop=Workshop.get(v);
        if(p==null||!j.owner.equals(p.getUUID())||!shop.owns(p)||!p.isAlive()||p.isSpectator()
            || !p.getAbilities().mayBuild||p.level()!=w||!v.closerThan(p,VillageMind.options.range())
            || !VillageMind.options.autonomy()||!VillageMind.options.work()
            ||!w.getGameRules().get(GameRules.MOB_GRIEFING)||!pending.goal.equals(shop.pos(pending.mark))
            ||!ready(w,v,pending.goal)||!shop.permits(p,v,pending.mark,pending.goal)
            ||!realStockMarker(w,p,pending.goal))return;
        String marker=markKey(pending.mark);
        int previous=VceMemory.failurePenalty(v,w,marker,pending.goal);
        if(terminal){
            VceMemory.noteOutcome(v,w,marker,pending.goal,false);
        }else if(previous>=10){
            // Modest extra wait after a previously exhausted attempt at this same marker.
            // Keep original retry count, deadline, and 40/80 base wait; extra <=80 ticks.
            long extra=Math.min(80L,((previous+24L)/25L)*20L);
            long available=j.expires-j.retryRouteAt;
            if(available>0)j.retryRouteAt+=Math.min(extra,available);
        }
    }
    /** Wrap the exact synchronous native Stock.move return; a mere inventory delta is not proof. */
    public static int stockMove(JobState state,Container from,Container to,Item item,int count){
        int moved=Stock.move(from,to,item,count);
        if(moved>0&&state!=null&&state.hauling&&state.reached!=null&&state.reachedContainer!=null&&state.bag!=null){
            if(state.reached.mark==Workshop.Mark.ORIGEM&&from==state.reachedContainer&&to==state.bag
                ||state.reached.mark==Workshop.Mark.DESTINO&&from==state.bag&&to==state.reachedContainer)
                state.transferConfirmed=true;
        }
        return moved;
    }
    // Called after actual Stock.move, never while a route is merely close to the target.
    public static void endHaul(Object raw,JobState state,Villager v){
        if(state==null)return;
        state.hauling=false;
        var reached=state.reached;
        boolean transferred=state.transferConfirmed;
        state.reached=null;state.bag=null;state.reachedContainer=null;state.transferConfirmed=false;
        if(!transferred||reached==null||!(v.level() instanceof ServerLevel w)||!live(v,w))return;
        Job j=(Job)raw;
        if(!ready(w,v,reached.goal))return;
        String marker=markKey(reached.mark);
        if(j.routeRetries>0||VceMemory.failurePenalty(v,w,marker,reached.goal)>0)
            VceMemory.noteOutcome(v,w,marker,reached.goal,true);
    }
}
