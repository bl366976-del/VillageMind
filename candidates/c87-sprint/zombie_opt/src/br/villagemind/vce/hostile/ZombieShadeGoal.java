package br.villagemind.vce.hostile;
import br.villagemind.vce.VceMemory;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Limited ordinary-zombie survival instinct in Minecraft: an idle burning
 * zombie that is presently exposed to the native sunlight conditions may
 * move into existing nearby visually accessible shade. No combat tactics,
 * targeting, fire resistance, extinguishing, equipment or block writes. */
public final class ZombieShadeGoal extends Goal {
    public static final String ACTION="zombie_shade";
    private static final int SCAN_INTERVAL=20,FOLLOW_RANGE=8,NAV_RADIUS=17,MAX_PATH_NODES=24,
        MAX_SCANS=8,MAX_PATHS=4,MAX_ACTIVE=24,ATTEMPT_TIMEOUT=80,RETRY_COOLDOWN=60;
    private static final double SPEED=1.0;
    private static final WeakHashMap<ServerLevel,Budget> BUDGET=new WeakHashMap<>();
    private static final class Budget {
        long tick=Long.MIN_VALUE; int scans,paths;
        final WeakHashMap<ZombieShadeGoal,Long> active=new WeakHashMap<>();
    }
    private record Destination(BlockPos pos,double score){}
    private record Prepared(ServerLevel world,long tick,Vec3 origin,List<Destination> choices){}
    private final Zombie zombie;
    private long nextScan=Long.MIN_VALUE,startedAt,lastRouteCheck;
    private Vec3 origin;
    private BlockPos destination;
    private Path ownPath;
    private boolean active;
    private Prepared prepared;
    public ZombieShadeGoal(Zombie zombie){this.zombie=zombie;setFlags(EnumSet.of(Flag.MOVE));}
    private static Budget budget(ServerLevel w){
        Budget b=BUDGET.computeIfAbsent(w,k->new Budget());
        long now=w.getGameTime();
        if(now!=b.tick){b.tick=now;b.scans=b.paths=0;
          b.active.entrySet().removeIf(e->now<e.getValue()||now-e.getValue()>ATTEMPT_TIMEOUT+5);}
        return b;
    }
    private boolean rangeLoaded(ServerLevel w,BlockPos p,int radius){
        return VceMemory.loaded(w,p.offset(-radius,0,-radius),p.offset(radius,0,radius));
    }
    private boolean permitted(ServerLevel w){
        return w!=null&&w.getServer().isSameThread()&&zombie.level()==w
            &&zombie.getType()==EntityTypes.ZOMBIE&&zombie.isAlive()&&!zombie.isRemoved()
            &&!zombie.isNoAi()&&!zombie.isBaby()&&!zombie.isLeashed()
            &&!zombie.isPassenger()&&!zombie.isVehicle()&&zombie.getTarget()==null
            &&!zombie.isInWaterOrRain()&&!zombie.fireImmune()
            &&zombie.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
            &&w.isPositionEntityTicking(zombie.blockPosition())
            &&w.getWorldBorder().isWithinBounds(zombie.blockPosition());
    }
    private boolean daylight(ServerLevel w){
        // Same environment attribute used by Mob.isSunBurnTick; no RNG
        // consumption or alteration of the original burning decision.
        return w.environmentAttributes().getValue(EnvironmentAttributes.MONSTERS_BURN,zombie.position());
    }
    private boolean exposed(ServerLevel w){
        // Fast reject before native environment/chunk/sky queries.
        if(!zombie.isOnFire()||!zombie.onGround()||!permitted(w)||!daylight(w))return false;
        BlockPos eye=BlockPos.containing(zombie.getEyePosition());
        return VceMemory.loaded(w,eye,eye)&&w.canSeeSky(eye);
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


    private boolean shade(ServerLevel w,BlockPos p){
        // Existing local hard roof and native sky query must agree. A roof
        // far above view or unloaded region does not become a magical refuge.
        if(!safeCell(w,p)||w.canSeeSky(p.above()))return false;
        for(int y=2;y<=5;y++){
            BlockPos q=p.above(y);
            if(q.getY()>=w.getMaxY())return false;
            BlockState state=w.getBlockState(q);
            if(state.isFaceSturdy(w,q,Direction.DOWN)&&state.isFaceSturdy(w,q,Direction.UP)
                &&state.getFluidState().isEmpty()&&!hazardous(state))return true;
        }
        return false;
    }
    private boolean visible(ServerLevel w,BlockPos p){
        if(!VceMemory.loaded(w,zombie.blockPosition(),p))return false;
        Vec3 to=Vec3.atBottomCenterOf(p).add(0,1.5,0);
        return w.clip(new ClipContext(zombie.getEyePosition(),to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,zombie)).getType()==HitResult.Type.MISS;
    }
    private List<Destination> destinations(ServerLevel w){
        BlockPos start=zombie.blockPosition();List<Destination> out=new ArrayList<>();
        // Fixed small candidate fan, no exhaustive map search.
        for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}}){
            for(int distance:d[0]*d[1]==0?new int[]{3,4,5,6}:new int[]{2,3,4}){
                for(int dy:new int[]{0,1,-1}){
                    BlockPos p=start.offset(d[0]*distance,dy,d[1]*distance);
                    if(!shade(w,p)||!visible(w,p))continue;
                    // Short accessible paths are preferable; repeated genuine
                    // native failures reduce the utility of that exact cell.
                    double score=-zombie.position().distanceToSqr(Vec3.atBottomCenterOf(p))-.5*Math.abs(dy)
                        -VceMemory.failurePenalty(zombie,w,ACTION,p);
                    out.add(new Destination(p,score));break;
                }
            }
        }
        out.sort(Comparator.<Destination>comparingDouble(Destination::score).reversed()
            .thenComparingInt(d->d.pos.getX()).thenComparingInt(d->d.pos.getZ()).thenComparingInt(d->d.pos.getY()));
        return out;
    }
    @Override public boolean canUse(){
        // The prepared list lives only across this selector's same-tick
        // canUse/start handoff, and is never treated as durable memory.
        prepared=null;
        if(!zombie.isOnFire()||!zombie.onGround()||!(zombie.level() instanceof ServerLevel w))return false;
        long now=w.getGameTime();
        if(nextScan!=Long.MIN_VALUE&&now<nextScan)return false;
        if(!exposed(w))return false;
        if(nextScan==Long.MIN_VALUE)nextScan=now+Math.floorMod(zombie.getId(),SCAN_INTERVAL);
        if(now<nextScan)return false;
        Budget b=budget(w);
        if(b.scans>=MAX_SCANS||b.active.size()>=MAX_ACTIVE){nextScan=now+1+Math.floorMod(zombie.getId(),5);return false;}
        b.scans++;nextScan=now+SCAN_INTERVAL;
        if(!rangeLoaded(w,zombie.blockPosition(),NAV_RADIUS))return false;
        Vec3 at=zombie.position();
        List<Destination> choices=destinations(w);
        if(choices.isEmpty())return false;
        prepared=new Prepared(w,now,at,List.copyOf(choices));return true;
    }
    private boolean safePath(ServerLevel w,Path path,BlockPos requested){
        if(path==null||!path.canReach()||path.getNodeCount()<2||path.getNodeCount()>MAX_PATH_NODES
            ||!requested.equals(path.getTarget())||!requested.equals(path.getNodePos(path.getNodeCount()-1)))return false;
        BlockPos previous=null,start=zombie.blockPosition();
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
        Prepared plan=prepared;prepared=null;
        active=false;ownPath=null;destination=null;
        if(!(zombie.level() instanceof ServerLevel w)||!zombie.isOnFire()||!zombie.onGround()
            ||!exposed(w)||!rangeLoaded(w,zombie.blockPosition(),NAV_RADIUS))return;
        long now=w.getGameTime();Budget b=budget(w);if(b.active.size()>=MAX_ACTIVE)return;
        // If native state/world/tick/origin changed between calls, do not
        // reuse anything. Normal selector calls are same-tick. A displaced
        // actor or newly discovered alternative waits the next bounded scan.
        if(plan==null||plan.world()!=w||plan.tick()!=now||!plan.origin().equals(zombie.position()))return;
        origin=zombie.position();int tries=0;
        // Every cached candidate still receives current shade, LOS and
        // region/path validation before the actual native route request.
        for(Destination d:plan.choices()){
            if(tries>=2||b.paths>=MAX_PATHS)break;
            if(!shade(w,d.pos)||!visible(w,d.pos))continue;
            tries++;b.paths++;
            Path candidate=zombie.getNavigation().createPath(d.pos,0,FOLLOW_RANGE);
            if(!safePath(w,candidate,d.pos)||!zombie.getNavigation().moveTo(candidate,SPEED)){
                VceMemory.noteOutcome(zombie,w,ACTION,d.pos,false);continue;
            }
            if(zombie.getNavigation().getPath()!=candidate)break;
            ownPath=candidate;destination=d.pos;active=true;
            startedAt=lastRouteCheck=now;b.active.put(this,now);return;
        }
        if(tries>0)nextScan=now+RETRY_COOLDOWN;
    }
    private void finish(ServerLevel w,boolean success){
        if(active&&destination!=null)VceMemory.noteOutcome(zombie,w,ACTION,destination,success);
        active=false;nextScan=w.getGameTime()+(success?SCAN_INTERVAL:RETRY_COOLDOWN);
    }
    @Override public boolean canContinueToUse(){
        if(!active||!(zombie.level() instanceof ServerLevel w)||!permitted(w)||!daylight(w)
            ||ownPath==null||destination==null||zombie.getNavigation().getPath()!=ownPath)return false;
        long now=w.getGameTime();if(now<startedAt)return false;
        boolean terminal=zombie.getNavigation().isDone()||now-startedAt>=ATTEMPT_TIMEOUT;
        // Cancellation before interpreting terminal: no false learned failure
        // if the roof vanishes, chunk unloads, path obstructs, or combat starts.
        if(!shade(w,destination))return false;
        int i=ownPath.getNextNodeIndex();
        if(i<ownPath.getNodeCount()&&!safeCell(w,ownPath.getNodePos(i)))return false;
        if(terminal||now-lastRouteCheck>=5){
            lastRouteCheck=now;
            if(!rangeLoaded(w,zombie.blockPosition(),NAV_RADIUS))return false;
            for(int j=i;j<ownPath.getNodeCount();j++)if(!safeCell(w,ownPath.getNodePos(j)))return false;
        }
        Vec3 p=zombie.position();
        if(p.distanceToSqr(Vec3.atBottomCenterOf(destination))<=2.0&&p.distanceToSqr(origin)>=4
            &&!w.canSeeSky(BlockPos.containing(zombie.getEyePosition()))){
            finish(w,true);return false;
        }
        if(terminal){finish(w,false);return false;}
        return true;
    }
    @Override public void stop(){
        if(zombie.level() instanceof ServerLevel w){Budget b=BUDGET.get(w);if(b!=null)b.active.remove(this);}
        if(ownPath!=null&&zombie.getNavigation().getPath()==ownPath)zombie.getNavigation().stop();
        prepared=null;active=false;ownPath=null;destination=null;origin=null;
    }
}
