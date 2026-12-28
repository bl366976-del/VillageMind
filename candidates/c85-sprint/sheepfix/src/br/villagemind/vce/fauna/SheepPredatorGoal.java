package br.villagemind.vce.fauna;

import br.villagemind.vce.VceMemory;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/**
 * A species-specific visual caution instinct, not human mentality. The native
 * GoalSelector owns MOVE and the existing PathNavigation executes actual paths.
 * A wild adult wolf is a native sheep-predator category; its hidden intentions,
 * future decisions and unseen current position are never inferred. No damage,
 * target assignment, teleportation, block mutation, forced chunks or food
 * creation are performed here.
 */
public final class SheepPredatorGoal extends Goal {
    public static final String ACTION="sheep_avoid";
    private static final int SIGHT=8, MAX_WOLVES=8, SCAN_INTERVAL=20,
        MAX_SCANS_PER_TICK=12, MAX_PATHS_PER_TICK=4, MAX_PATHS_PER_ATTEMPT=2, MAX_ACTIVE=32,
        FOLLOW_RANGE=8, NAV_RADIUS=FOLLOW_RANGE+8+1, MAX_PATH_NODES=24,
        SIGHT_MEMORY=40, ATTEMPT_TIMEOUT=80, RETRY_COOLDOWN=60;
    private static final double SPEED=1.15;
    private static final WeakHashMap<ServerLevel,Budget> BUDGET=new WeakHashMap<>();
    private static final class Budget {
        long tick=Long.MIN_VALUE; int scans,paths;
        final WeakHashMap<SheepPredatorGoal,Long> active=new WeakHashMap<>();
    }
    private record Destination(BlockPos pos,double score){}
    private final Sheep sheep;
    private long nextScan=Long.MIN_VALUE, startedAt,lastSeen,lastSightCheck,lastRouteCheck;
    private Wolf predator;
    private Vec3 perceived, origin;
    private List<Destination> prepared=List.of();
    private BlockPos destination;
    private Path ownPath;
    private boolean active;

    public SheepPredatorGoal(Sheep sheep){
        this.sheep=sheep;
        setFlags(EnumSet.of(Flag.MOVE));
    }
    private static Budget budget(ServerLevel w){
        Budget b=BUDGET.computeIfAbsent(w,k->new Budget());
        long now=w.getGameTime();
        if(b.tick!=now){
            b.tick=now;b.scans=0;b.paths=0;
            // A removed/unloaded actor may never call stop. Expire abandoned
            // leases so the active cap cannot starve others indefinitely.
            b.active.entrySet().removeIf(e->now<e.getValue()||now-e.getValue()>ATTEMPT_TIMEOUT+5);
        }
        return b;
    }
    private boolean permitted(ServerLevel w){
        return w!=null&&w.getServer().isSameThread()&&sheep.level()==w&&sheep.isAlive()
            &&!sheep.isRemoved()&&!sheep.isNoAi()&&!sheep.isBaby()&&!sheep.isLeashed()
            &&!sheep.isPassenger()&&!sheep.isVehicle()&&!sheep.isInLove()
            &&!sheep.isInWater()&&!sheep.isOnFire()
            &&w.isPositionEntityTicking(sheep.blockPosition())
            &&w.getWorldBorder().isWithinBounds(sheep.blockPosition());
    }
    private boolean rangeLoaded(ServerLevel w,BlockPos p,int radius){
        return VceMemory.loaded(w,p.offset(-radius,0,-radius),p.offset(radius,0,radius));
    }
    private boolean predatorBasic(ServerLevel w,Wolf wolf){
        return wolf!=null&&wolf.level()==w&&wolf.isAlive()&&!wolf.isRemoved()
            &&!wolf.isNoAi()&&!wolf.isTame()&&!wolf.isBaby()&&!wolf.isInvisible()
            &&wolf.canAttack(sheep)&&!wolf.isAlliedTo(sheep)&&!sheep.isAlliedTo(wolf)
            &&sheep.distanceToSqr(wolf)<=SIGHT*SIGHT
            &&w.getWorldBorder().isWithinBounds(wolf.blockPosition())
            &&w.isPositionEntityTicking(wolf.blockPosition())
            &&VceMemory.loaded(w,sheep.blockPosition(),wolf.blockPosition());
    }
    private boolean predatorVisible(ServerLevel w,Wolf wolf){
        return predatorBasic(w,wolf)&&sheep.hasLineOfSight(wolf);
    }
    private Wolf visibleWolf(ServerLevel w){
        return w.getEntitiesOfClass(Wolf.class,sheep.getBoundingBox().inflate(SIGHT,3,SIGHT),a->predatorBasic(w,a))
            .stream().sorted(Comparator.<Wolf>comparingDouble(sheep::distanceToSqr).thenComparing(Wolf::getUUID))
            .limit(MAX_WOLVES).filter(a->predatorVisible(w,a)).findFirst().orElse(null);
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
        if(hazardous(floor)||!floor.getFluidState().isEmpty()
            ||!floor.isFaceSturdy(w,p.below(),Direction.UP))return false;
        for(BlockPos q:new BlockPos[]{p,p.above()}){
            var s=w.getBlockState(q);
            if(hazardous(s)||!s.getFluidState().isEmpty()||!s.getCollisionShape(w,q).isEmpty())return false;
        }
        // Avoid known adjacent contact hazards without surveying unseen
        // territory; this rectangle was preflight-loaded for native pathing.
        for(Direction dir:Direction.Plane.HORIZONTAL){
            BlockPos q=p.relative(dir);
            if(hazardous(w.getBlockState(q)))return false;
        }
        return true;
    }
    private List<Destination> destinations(ServerLevel w,Vec3 observed){
        BlockPos start=sheep.blockPosition();
        List<Destination> out=new ArrayList<>();
        double awayX=sheep.getX()-observed.x, awayZ=sheep.getZ()-observed.z;
        double mag=Math.sqrt(awayX*awayX+awayZ*awayZ);
        if(mag<.1)return List.of();
        double prior=sheep.position().distanceToSqr(observed);
        // Small deterministic ray fan; candidates are actual safe feet
        // positions. Penalize previously failed exact destinations locally.
        for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}}){
            double dot=(d[0]*awayX+d[1]*awayZ)/(mag*Math.sqrt(d[0]*d[0]+d[1]*d[1]));
            if(dot<.1)continue;
            int[] distances=d[0]!=0&&d[1]!=0?new int[]{3,4}:new int[]{4,5,6};
            for(int dist:distances){
                for(int dy:new int[]{0,1,-1}){
                    BlockPos p=start.offset(d[0]*dist,dy,d[1]*dist);
                    double gain=Vec3.atBottomCenterOf(p).distanceToSqr(observed)-prior;
                    if(gain<4||!safeCell(w,p))continue;
                    int penalty=VceMemory.failurePenalty(sheep,w,ACTION,p);
                    // Gain + direction keeps normal choices away from the
                    // observed predator, penalty favours an alternative.
                    double score=12*dot+Math.min(6,Math.sqrt(gain))-.2*dist-.5*Math.abs(dy)-penalty;
                    out.add(new Destination(p,score));
                    break;
                }
            }
        }
        out.sort(Comparator.<Destination>comparingDouble(Destination::score).reversed()
            .thenComparingInt(d->d.pos.getX()).thenComparingInt(d->d.pos.getY()).thenComparingInt(d->d.pos.getZ()));
        return List.copyOf(out);
    }
    @Override public boolean canUse(){
        if(!(sheep.level() instanceof ServerLevel w)||!permitted(w)||!sheep.onGround())return false;
        long now=w.getGameTime();
        if(nextScan==Long.MIN_VALUE)nextScan=now+Math.floorMod(sheep.getId(),SCAN_INTERVAL);
        if(now<nextScan)return false;
        Budget b=budget(w);
        if(b.scans>=MAX_SCANS_PER_TICK||b.active.size()>=MAX_ACTIVE){nextScan=now+1+Math.floorMod(sheep.getId(),5);return false;}
        b.scans++;
        nextScan=now+SCAN_INTERVAL;
        predator=null;perceived=null;prepared=List.of();
        if(!rangeLoaded(w,sheep.blockPosition(),NAV_RADIUS))return false;
        Wolf wolf=visibleWolf(w);
        if(wolf==null||!VceMemory.observe(sheep,wolf,w,SIGHT))return false;
        Vec3 sight=wolf.position(); // only after present LOS was verified
        List<Destination> choices=destinations(w,sight);
        if(choices.isEmpty())return false; // no actual path attempt, no failure record
        predator=wolf;perceived=sight;prepared=choices;
        return true;
    }
    private boolean safePath(ServerLevel w,Path path,BlockPos requested){
        if(path==null||!path.canReach()||path.getNodeCount()<2||path.getNodeCount()>MAX_PATH_NODES
            ||!requested.equals(path.getTarget())||!requested.equals(path.getNodePos(path.getNodeCount()-1)))return false;
        BlockPos previous=null,start=sheep.blockPosition();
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
        active=false;ownPath=null;destination=null;
        if(!(sheep.level() instanceof ServerLevel w)||!permitted(w)||!sheep.onGround()
            ||!rangeLoaded(w,sheep.blockPosition(),NAV_RADIUS)||!predatorVisible(w,predator)
            ||!VceMemory.observe(sheep,predator,w,SIGHT))return;
        long now=w.getGameTime();
        Budget b=budget(w);
        if(b.active.size()>=MAX_ACTIVE)return;
        // Refresh position only from genuine current sight; then commit one
        // route from currently safe candidates. Never replan toward hidden prey.
        perceived=predator.position();origin=sheep.position();
        prepared=destinations(w,perceived);
        int tries=0;
        for(Destination d:prepared){
            if(tries>=MAX_PATHS_PER_ATTEMPT||b.paths>=MAX_PATHS_PER_TICK)break;
            if(!safeCell(w,d.pos))continue; // temporary/context change, not attempted
            tries++;b.paths++;
            Path candidate=sheep.getNavigation().createPath(d.pos,0,FOLLOW_RANGE);
            if(!safePath(w,candidate,d.pos)||!sheep.getNavigation().moveTo(candidate,SPEED)){
                // Actual bounded native request was rejected or unsuitable.
                // Exact destination only, decaying penalty; no false success.
                VceMemory.noteOutcome(sheep,w,ACTION,d.pos,false);
                continue;
            }
            if(sheep.getNavigation().getPath()!=candidate) {
                // Another path is authoritative; relinquish without mutation.
                break;
            }
            ownPath=candidate;destination=d.pos;active=true;
            lastRouteCheck=lastSightCheck=lastSeen=startedAt=now;
            b.active.put(this,now);
            return;
        }
        if(tries>0)nextScan=now+RETRY_COOLDOWN; // release MOVE promptly, vanilla fallback
    }
    private void finish(ServerLevel w,boolean success){
        if(active&&destination!=null)VceMemory.noteOutcome(sheep,w,ACTION,destination,success);
        active=false;
        nextScan=w.getGameTime()+(success?SCAN_INTERVAL:RETRY_COOLDOWN);
    }
    @Override public boolean canContinueToUse(){
        if(!active||!(sheep.level() instanceof ServerLevel w)||!permitted(w)
            ||ownPath==null||destination==null||sheep.getNavigation().getPath()!=ownPath)return false;
        long now=w.getGameTime();
        if(now<startedAt||now-lastSeen>SIGHT_MEMORY)return false;
        if(predator==null||predator.isRemoved()||!predator.isAlive()||predator.level()!=w)return false;
        // Re-observe only at bounded intervals. Even when sight is renewed, the
        // old retreat route is NOT updated with new or hidden predator position.
        if(now-lastSightCheck>=10){
            lastSightCheck=now;
            if(predatorVisible(w,predator)&&VceMemory.observe(sheep,predator,w,SIGHT))lastSeen=now;
        }
        // An externally invalidated destination or unloaded route is a
        // cancellation, including when vanilla has already marked its path
        // terminal. Check context before interpreting success/failure.
        boolean terminal=sheep.getNavigation().isDone()||now-startedAt>=ATTEMPT_TIMEOUT;
        int index=ownPath.getNextNodeIndex();
        if(!safeCell(w,destination))return false;
        if(index<ownPath.getNodeCount()&&!safeCell(w,ownPath.getNodePos(index)))return false;
        if(terminal||now-lastRouteCheck>=5){
            lastRouteCheck=now;
            if(!rangeLoaded(w,sheep.blockPosition(),NAV_RADIUS))return false;
            for(int i=index;i<ownPath.getNodeCount();i++){
                if(!safeCell(w,ownPath.getNodePos(i)))return false;
            }
        }
        // Arrival and measurable physical movement away from the originally
        // observed position establish success, not moveTo() acceptance.
        Vec3 p=sheep.position();
        boolean arrived=p.distanceToSqr(Vec3.atBottomCenterOf(destination))<=1.75*1.75
            &&p.distanceToSqr(origin)>=4
            &&p.distanceToSqr(perceived)>=origin.distanceToSqr(perceived)+4;
        if(arrived){finish(w,true);return false;}
        if(terminal){finish(w,false);return false;}
        return true;
    }
    @Override public void stop(){
        if(sheep.level() instanceof ServerLevel w){
            Budget b=BUDGET.get(w);
            if(b!=null)b.active.remove(this);
        }
        if(ownPath!=null&&sheep.getNavigation().getPath()==ownPath)sheep.getNavigation().stop();
        active=false;ownPath=null;destination=null;predator=null;perceived=null;origin=null;prepared=List.of();
    }
}
