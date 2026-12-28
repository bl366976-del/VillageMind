package br.villagemind.vce.fauna;
import br.villagemind.vce.VceMemory;
import br.villagemind.vce.VceLedger;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Ordinary adult pig explores a presently visible wild fungal clue.
 * This is non-destructive investigation, NOT mushroom consumption, inventory
 * theft, crop harvesting, item production or a new native food definition.
 * Native path, LOOK and priorities remain authoritative. */
public final class PigForageGoal extends Goal {
    public static final String ACTION="pig_forage", ROUTE="pig_forage_route";
    private static final int SCAN_INTERVAL=60,FOLLOW_RANGE=8,NAV_RADIUS=17,MAX_PATH_NODES=24,
        MAX_SCANS=6,MAX_PATHS=4,MAX_ACTIVE=20,ATTEMPT_TIMEOUT=100,RETRY_COOLDOWN=80,
        REVISIT_TTL=600,INSPECT_TICKS=12;
    private static final double SPEED=.92;
    private static final WeakHashMap<ServerLevel,Budget> BUDGET=new WeakHashMap<>();
    private static final class Budget {
        long tick=Long.MIN_VALUE; int scans,paths;
        final WeakHashMap<PigForageGoal,Long> active=new WeakHashMap<>();
    }
    private record Destination(BlockPos clue,BlockPos pos,double score){}
    private final Pig pig;
    private long nextScan=Long.MIN_VALUE,startedAt,lastRouteCheck;
    private Vec3 origin;
    private BlockPos destination,clue;
    private Path ownPath;
    private boolean active,inspecting;
    private int inspectionTicks;
    public PigForageGoal(Pig pig){this.pig=pig;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
    private static Budget budget(ServerLevel w){
        Budget b=BUDGET.computeIfAbsent(w,k->new Budget());
        long now=w.getGameTime();
        if(now!=b.tick){b.tick=now;b.scans=b.paths=0;
          b.active.entrySet().removeIf(e->now<e.getValue()||now-e.getValue()>ATTEMPT_TIMEOUT+INSPECT_TICKS+5);}
        return b;
    }
    private boolean rangeLoaded(ServerLevel w,BlockPos p,int radius){
        return VceMemory.loaded(w,p.offset(-radius,0,-radius),p.offset(radius,0,radius));
    }
    private boolean permitted(ServerLevel w){
        return w!=null&&w.getServer().isSameThread()&&pig.level()==w
            &&pig.getType()==EntityTypes.PIG&&pig.isAlive()&&!pig.isRemoved()
            &&!pig.isNoAi()&&!pig.isBaby()&&!pig.isLeashed()&&!pig.isInLove()&&!pig.isPanicking()
            &&!pig.isPassenger()&&!pig.isVehicle()&&pig.getControllingPassenger()==null
            &&pig.getItemBySlot(EquipmentSlot.SADDLE).isEmpty()
            &&!pig.isInWater()&&!pig.isOnFire()&&pig.getTarget()==null
            &&w.isPositionEntityTicking(pig.blockPosition())
            &&w.getWorldBorder().isWithinBounds(pig.blockPosition());
    }
    private static boolean hazardous(BlockState s){
        return s.is(Blocks.CACTUS)||s.is(Blocks.MAGMA_BLOCK)||s.is(Blocks.CAMPFIRE)
            ||s.is(Blocks.SOUL_CAMPFIRE)||s.is(Blocks.POWDER_SNOW)||s.is(Blocks.FIRE)
            ||s.is(Blocks.SOUL_FIRE)||s.is(Blocks.SWEET_BERRY_BUSH)||s.is(Blocks.WITHER_ROSE)
            ||s.is(Blocks.LAVA)||s.is(Blocks.WATER);
    }
    /** Only inspect geometry inside an already-loaded local area. Restrict to
     * solid supported dry cells; Minecraft pathfinder remains authoritative. */
    private boolean safeCell(ServerLevel w,BlockPos p){
        if(!w.getWorldBorder().isWithinBounds(p)||!w.isPositionEntityTicking(p)
            ||p.getY()<=w.getMinY()||p.getY()+2>=w.getMaxY()
            ||!VceMemory.loaded(w,p.offset(-2,0,-2),p.offset(2,0,2)))return false;
        var floor=w.getBlockState(p.below());
        if(floor.is(Blocks.FARMLAND)||hazardous(floor)||!floor.getFluidState().isEmpty()
            ||!floor.isFaceSturdy(w,p.below(),Direction.UP))return false;
        for(BlockPos q:new BlockPos[]{p,p.above()}){
            var s=w.getBlockState(q);
            if(s.is(Blocks.BROWN_MUSHROOM)||s.is(Blocks.RED_MUSHROOM)||hazardous(s)||!s.getFluidState().isEmpty()||!s.getCollisionShape(w,q).isEmpty())return false;
        }
        // Avoid known adjacent contact hazards without surveying unseen
        // territory; this rectangle was preflight-loaded for native pathing.
        for(Direction dir:Direction.Plane.HORIZONTAL){
            BlockPos q=p.relative(dir);
            if(hazardous(w.getBlockState(q)))return false;
        }
        return true;
    }



    private boolean visibleClue(ServerLevel w,BlockPos p){
        if(p==null||p.getY()<=w.getMinY()||p.getY()+1>=w.getMaxY()
            ||!w.getWorldBorder().isWithinBounds(p)||!w.isPositionEntityTicking(p)
            ||!VceMemory.loaded(w,pig.blockPosition(),p)
            ||pig.position().distanceToSqr(Vec3.atBottomCenterOf(p))>64)return false;
        if(!w.getBlockState(p).is(Blocks.BROWN_MUSHROOM))return false;
        BlockState floor=w.getBlockState(p.below());
        if(!(floor.is(Blocks.PODZOL)||floor.is(Blocks.MYCELIUM)||floor.is(Blocks.DIRT)
            ||floor.is(Blocks.GRASS_BLOCK)||floor.is(Blocks.COARSE_DIRT)||floor.is(Blocks.ROOTED_DIRT)))return false;
        Vec3 point=Vec3.atBottomCenterOf(p).add(0,.2,0);
        var hit=w.clip(new ClipContext(pig.getEyePosition(),point,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,pig));
        return hit.getType()==HitResult.Type.MISS||hit.getBlockPos().equals(p);
    }
    private boolean recentlyInspected(ServerLevel w,BlockPos p,VceLedger.Snapshot memory){
        long now=w.getGameTime();
        return memory.outcomes().stream().anyMatch(e->e.success()&&ACTION.equals(e.actionKey())
          &&e.context().x()==p.getX()&&e.context().y()==p.getY()&&e.context().z()==p.getZ()
          &&now>=e.attemptedAt()&&now-e.attemptedAt()<REVISIT_TTL);
    }
    private List<Destination> destinations(ServerLevel w){
        BlockPos start=pig.blockPosition();List<Destination> out=new ArrayList<>();
        var memory=VceMemory.snapshot(pig,w);int clues=0;
        // A sparse fan of real local clues, not scanning arbitrary chunks or
        // enumerating inventory/dropped items. All reads preflight-loaded.
        Set<BlockPos> checked=new HashSet<>();
        for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}}){
            for(int dist:d[0]*d[1]==0?new int[]{3,4,5,6}:new int[]{2,3,4}){
                for(int dy:new int[]{0,1,-1}){
                    BlockPos p=start.offset(d[0]*dist,dy,d[1]*dist);
                    if(clues>=6||!checked.add(p)||recentlyInspected(w,p,memory)||!visibleClue(w,p))continue;
                    clues++;
                    for(Direction side:Direction.Plane.HORIZONTAL){
                        BlockPos q=p.relative(side);
                        if(pig.position().distanceToSqr(Vec3.atBottomCenterOf(q))<4||!safeCell(w,q))continue;
                        double score=-pig.position().distanceToSqr(Vec3.atBottomCenterOf(q))
                           -VceMemory.failurePenalty(pig,w,ROUTE,q);
                        out.add(new Destination(p,q,score));
                    }
                }
            }
        }
        out.sort(Comparator.<Destination>comparingDouble(Destination::score).reversed()
            .thenComparingInt(d->d.clue.getX()).thenComparingInt(d->d.clue.getZ()).thenComparingInt(d->d.clue.getY())
            .thenComparingInt(d->d.pos.getX()).thenComparingInt(d->d.pos.getZ()));
        return out;
    }
    @Override public boolean canUse(){
        if(!(pig.level() instanceof ServerLevel w)||!permitted(w)||!pig.onGround())return false;
        long now=w.getGameTime();
        if(nextScan==Long.MIN_VALUE)nextScan=now+Math.floorMod(pig.getId(),SCAN_INTERVAL);
        if(now<nextScan)return false;
        Budget b=budget(w);
        if(b.scans>=MAX_SCANS||b.active.size()>=MAX_ACTIVE){nextScan=now+1+Math.floorMod(pig.getId(),5);return false;}
        b.scans++;nextScan=now+SCAN_INTERVAL;
        return rangeLoaded(w,pig.blockPosition(),NAV_RADIUS)&&!destinations(w).isEmpty();
    }
    private boolean safePath(ServerLevel w,Path path,BlockPos requested){
        if(path==null||!path.canReach()||path.getNodeCount()<2||path.getNodeCount()>MAX_PATH_NODES
            ||!requested.equals(path.getTarget())||!requested.equals(path.getNodePos(path.getNodeCount()-1)))return false;
        BlockPos previous=null,start=pig.blockPosition();
        for(int i=0;i<path.getNodeCount();i++){
            BlockPos p=path.getNodePos(i);
            if(Math.abs(p.getX()-start.getX())>FOLLOW_RANGE||Math.abs(p.getZ()-start.getZ())>FOLLOW_RANGE
                ||Math.abs(p.getY()-start.getY())>2||!safeCell(w,p)
                ||(previous!=null&&Math.abs(p.getY()-previous.getY())>1))return false;
            previous=p;
        }
        return true;
    }



    @Override public void start(){
        active=inspecting=false;ownPath=null;destination=clue=null;inspectionTicks=0;
        if(!(pig.level() instanceof ServerLevel w)||!permitted(w)||!pig.onGround()
            ||!rangeLoaded(w,pig.blockPosition(),NAV_RADIUS))return;
        long now=w.getGameTime();Budget b=budget(w);if(b.active.size()>=MAX_ACTIVE)return;
        origin=pig.position();int tries=0;
        for(Destination d:destinations(w)){
            if(tries>=2||b.paths>=MAX_PATHS)break;
            if(!safeCell(w,d.pos)||!visibleClue(w,d.clue))continue;
            tries++;b.paths++;
            Path candidate=pig.getNavigation().createPath(d.pos,0,FOLLOW_RANGE);
            if(!safePath(w,candidate,d.pos)||!pig.getNavigation().moveTo(candidate,SPEED)){
                VceMemory.noteOutcome(pig,w,ROUTE,d.pos,false);continue;
            }
            if(pig.getNavigation().getPath()!=candidate)break;
            ownPath=candidate;destination=d.pos;clue=d.clue;active=true;
            startedAt=lastRouteCheck=now;b.active.put(this,now);return;
        }
        if(tries>0)nextScan=now+RETRY_COOLDOWN;
    }
    private void finish(ServerLevel w,boolean success){
        if(active&&destination!=null&&clue!=null){
            if(success)VceMemory.noteOutcome(pig,w,ACTION,clue,true);
            else VceMemory.noteOutcome(pig,w,ROUTE,destination,false);
        }
        active=false;nextScan=w.getGameTime()+(success?SCAN_INTERVAL:RETRY_COOLDOWN);
    }
    @Override public boolean canContinueToUse(){
        if(!active||!(pig.level() instanceof ServerLevel w)||!permitted(w)
            ||destination==null||clue==null||!visibleClue(w,clue)||!safeCell(w,destination))return false;
        long now=w.getGameTime();if(now<startedAt)return false;
        if(inspecting){
            // Any foreign navigation or context loss cancels inspection,
            // without a learned failure or fake forage success.
            if(pig.getNavigation().getPath()!=null||pig.position().distanceToSqr(Vec3.atBottomCenterOf(clue))>5.0
                ||!pig.onGround()||now-startedAt>ATTEMPT_TIMEOUT+INSPECT_TICKS)return false;
            if(inspectionTicks>=INSPECT_TICKS){finish(w,true);return false;}
            return true;
        }
        if(ownPath==null||pig.getNavigation().getPath()!=ownPath)return false;
        boolean terminal=pig.getNavigation().isDone()||now-startedAt>=ATTEMPT_TIMEOUT;
        int i=ownPath.getNextNodeIndex();
        if(i<ownPath.getNodeCount()&&!safeCell(w,ownPath.getNodePos(i)))return false;
        if(terminal||now-lastRouteCheck>=5){
            lastRouteCheck=now;
            if(!rangeLoaded(w,pig.blockPosition(),NAV_RADIUS))return false;
            for(int j=i;j<ownPath.getNodeCount();j++)if(!safeCell(w,ownPath.getNodePos(j)))return false;
        }
        Vec3 p=pig.position();
        if(p.distanceToSqr(Vec3.atBottomCenterOf(destination))<=1.25
            &&p.distanceToSqr(origin)>=4&&p.distanceToSqr(Vec3.atBottomCenterOf(clue))<=5.0&&pig.onGround()){
            VceMemory.noteOutcome(pig,w,ROUTE,destination,true);
            if(pig.getNavigation().getPath()==ownPath)pig.getNavigation().stop();
            ownPath=null;inspecting=true;inspectionTicks=0;
            return true;
        }
        if(terminal){finish(w,false);return false;}
        return true;
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void tick(){
        // Actual native LookControl request at the fungal clue; no animation
        // teleport or synthetic item gain. Consecutive inspection ticks only.
        if(inspecting&&active&&clue!=null&&pig.level() instanceof ServerLevel w&&permitted(w)
            &&visibleClue(w,clue)&&pig.position().distanceToSqr(Vec3.atBottomCenterOf(clue))<=5.0){
            pig.getLookControl().setLookAt(Vec3.atBottomCenterOf(clue).add(0,.2,0));
            inspectionTicks++;
        }
    }
    @Override public void stop(){
        if(pig.level() instanceof ServerLevel w){Budget b=BUDGET.get(w);if(b!=null)b.active.remove(this);}
        if(ownPath!=null&&pig.getNavigation().getPath()==ownPath)pig.getNavigation().stop();
        active=inspecting=false;ownPath=null;destination=clue=null;origin=null;inspectionTicks=0;
    }
}
