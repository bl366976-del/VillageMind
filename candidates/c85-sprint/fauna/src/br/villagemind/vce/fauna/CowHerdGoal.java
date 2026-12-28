package br.villagemind.vce.fauna;
import br.villagemind.vce.VceMemory;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** An ordinary adult cow's social instinct: an isolated cow may walk towards
 * the perimeter of a currently visible small herd. This is neither human AI
 * nor a leash substitute. Native navigation and higher-priority goals own
 * locomotion; no teleportation, spawning, breeding, attack or world writes. */
public final class CowHerdGoal extends Goal {
    public static final String ACTION="cow_regroup";
    private static final int SIGHT=12, SCAN_INTERVAL=40, FOLLOW_RANGE=8,
        NAV_RADIUS=FOLLOW_RANGE+8+1, MAX_PATH_NODES=24, MAX_SCANS=8,
        MAX_PATHS=4, MAX_ACTIVE=24, ATTEMPT_TIMEOUT=100, RETRY_COOLDOWN=80;
    private static final double SPEED=1.0;
    private static final WeakHashMap<ServerLevel,Budget> BUDGET=new WeakHashMap<>();
    private static final class Budget {
        long tick=Long.MIN_VALUE; int scans,paths;
        final WeakHashMap<CowHerdGoal,Long> active=new WeakHashMap<>();
    }
    private record Destination(BlockPos pos,double score){}
    private record Herd(Cow first,Cow second,Vec3 center){}
    private final Cow cow;
    private long nextScan=Long.MIN_VALUE,startedAt,lastSightCheck,lastRouteCheck;
    private Herd herd;
    private Vec3 origin;
    private BlockPos destination;
    private Path ownPath;
    private boolean active;
    public CowHerdGoal(Cow cow){this.cow=cow;setFlags(EnumSet.of(Flag.MOVE));}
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
    private boolean calm(Cow c){
        return c.isAlive()&&!c.isRemoved()&&!c.isBaby()&&!c.isLeashed()
            &&!c.isPassenger()&&!c.isVehicle()&&!c.isInLove()&&!c.isInWater()
            &&!c.isOnFire()&&!c.isPanicking()&&!c.isNoAi()&&c.getTarget()==null;
    }
    private boolean permitted(ServerLevel w){
        return w!=null&&w.getServer().isSameThread()&&cow.level()==w&&calm(cow)
            &&w.isPositionEntityTicking(cow.blockPosition())
            &&w.getWorldBorder().isWithinBounds(cow.blockPosition());
    }
    private boolean visible(ServerLevel w,Cow c){
        return c!=null&&c!=cow&&c.level()==w&&calm(c)&&!c.isInvisible()
            &&cow.distanceToSqr(c)<=SIGHT*SIGHT&&w.isPositionEntityTicking(c.blockPosition())
            &&w.getWorldBorder().isWithinBounds(c.blockPosition())
            &&VceMemory.loaded(w,cow.blockPosition(),c.blockPosition())&&cow.hasLineOfSight(c);
    }
    private Herd visibleHerd(ServerLevel w){
        // Bounded nearest visible candidates. A close adult already supplies
        // social proximity; do not crowd or pull a settled cow across its pen.
        var visible=w.getEntitiesOfClass(Cow.class,cow.getBoundingBox().inflate(SIGHT,3,SIGHT),
            c->c!=cow&&c.level()==w&&calm(c)&&!c.isInvisible()&&cow.distanceToSqr(c)<=SIGHT*SIGHT)
            .stream().sorted(Comparator.<Cow>comparingDouble(cow::distanceToSqr).thenComparing(Cow::getUUID))
            .limit(12).filter(c->visible(w,c)).toList();
        if(visible.stream().anyMatch(c->cow.distanceToSqr(c)<=36))return null;
        Herd best=null;double bestScore=Double.MAX_VALUE;
        for(int i=0;i<visible.size();i++)for(int j=i+1;j<visible.size();j++){
            Cow a=visible.get(i),b=visible.get(j);
            if(a.distanceToSqr(b)>16||!VceMemory.loaded(w,a.blockPosition(),b.blockPosition())
                ||!a.hasLineOfSight(b))continue;
            Vec3 center=a.position().add(b.position()).scale(.5);
            double score=cow.position().distanceToSqr(center);
            if(score<bestScore){bestScore=score;best=new Herd(a,b,center);}
        }
        return best;
    }
    private boolean observe(ServerLevel w,Herd h){
        return h!=null&&visible(w,h.first)&&visible(w,h.second)
            &&h.first.distanceToSqr(h.second)<=16
            &&VceMemory.loaded(w,h.first.blockPosition(),h.second.blockPosition())
            &&h.first.hasLineOfSight(h.second)
            &&VceMemory.observe(cow,h.first,w,SIGHT)&&VceMemory.observe(cow,h.second,w,SIGHT);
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

    private List<Destination> destinations(ServerLevel w,Vec3 center){
        BlockPos start=cow.blockPosition();List<Destination> out=new ArrayList<>();
        double prior=cow.position().distanceToSqr(center);
        for(int dx=-6;dx<=6;dx++)for(int dz=-6;dz<=6;dz++){
            if(dx*dx+dz*dz<9||dx*dx+dz*dz>36)continue;
            for(int dy:new int[]{0,1,-1}){
                BlockPos p=start.offset(dx,dy,dz);
                double gap=Vec3.atBottomCenterOf(p).distanceToSqr(center);
                // Prefer the herd perimeter, not collision/crowding at its center.
                if(gap<9||gap>30||prior-gap<9||!safeCell(w,p))continue;
                if(!w.getEntitiesOfClass(Cow.class,new net.minecraft.world.phys.AABB(p).inflate(1.15),x->x!=cow&&x.isAlive()).isEmpty())continue;
                double score=-Math.abs(Math.sqrt(gap)-3.5)-.1*Math.sqrt(dx*dx+dz*dz)-.5*Math.abs(dy)
                    -VceMemory.failurePenalty(cow,w,ACTION,p);
                out.add(new Destination(p,score));break;
            }
        }
        out.sort(Comparator.<Destination>comparingDouble(Destination::score).reversed()
            .thenComparingInt(d->d.pos.getX()).thenComparingInt(d->d.pos.getZ()).thenComparingInt(d->d.pos.getY()));
        return out;
    }
    @Override public boolean canUse(){
        if(!(cow.level() instanceof ServerLevel w)||!permitted(w)||!cow.onGround())return false;
        long now=w.getGameTime();
        if(nextScan==Long.MIN_VALUE)nextScan=now+Math.floorMod(cow.getId(),SCAN_INTERVAL);
        if(now<nextScan)return false;
        Budget b=budget(w);
        if(b.scans>=MAX_SCANS||b.active.size()>=MAX_ACTIVE){nextScan=now+1+Math.floorMod(cow.getId(),5);return false;}
        b.scans++;nextScan=now+SCAN_INTERVAL;herd=null;
        if(!rangeLoaded(w,cow.blockPosition(),NAV_RADIUS))return false;
        Herd h=visibleHerd(w);if(!observe(w,h))return false;
        herd=h;return true;
    }
    private boolean safePath(ServerLevel w,Path path,BlockPos requested){
        if(path==null||!path.canReach()||path.getNodeCount()<2||path.getNodeCount()>MAX_PATH_NODES
            ||!requested.equals(path.getTarget())||!requested.equals(path.getNodePos(path.getNodeCount()-1)))return false;
        BlockPos previous=null,start=cow.blockPosition();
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
        if(!(cow.level() instanceof ServerLevel w)||!permitted(w)||!cow.onGround()
            ||!rangeLoaded(w,cow.blockPosition(),NAV_RADIUS)||!observe(w,herd))return;
        long now=w.getGameTime();Budget b=budget(w);if(b.active.size()>=MAX_ACTIVE)return;
        herd=new Herd(herd.first,herd.second,herd.first.position().add(herd.second.position()).scale(.5));
        origin=cow.position();int tries=0;
        for(Destination d:destinations(w,herd.center)){
            if(tries>=2||b.paths>=MAX_PATHS)break;
            if(!safeCell(w,d.pos))continue;
            tries++;b.paths++;
            Path candidate=cow.getNavigation().createPath(d.pos,0,FOLLOW_RANGE);
            if(!safePath(w,candidate,d.pos)||!cow.getNavigation().moveTo(candidate,SPEED)){
                VceMemory.noteOutcome(cow,w,ACTION,d.pos,false);continue;
            }
            if(cow.getNavigation().getPath()!=candidate)break;
            ownPath=candidate;destination=d.pos;active=true;
            startedAt=lastSightCheck=lastRouteCheck=now;b.active.put(this,now);return;
        }
        if(tries>0)nextScan=now+RETRY_COOLDOWN;
    }
    private void finish(ServerLevel w,boolean success){
        if(active&&destination!=null)VceMemory.noteOutcome(cow,w,ACTION,destination,success);
        active=false;nextScan=w.getGameTime()+(success?SCAN_INTERVAL:RETRY_COOLDOWN);
    }
    @Override public boolean canContinueToUse(){
        if(!active||!(cow.level() instanceof ServerLevel w)||!permitted(w)||ownPath==null
            ||destination==null||cow.getNavigation().getPath()!=ownPath)return false;
        long now=w.getGameTime();if(now<startedAt)return false;
        // No blind following or movement after herd dispersal. Check current
        // visibility at a short bounded interval. Never retarget the old path.
        if(now-lastSightCheck>=10){
            lastSightCheck=now;
            if(!observe(w,herd))return false;
            Vec3 current=herd.first.position().add(herd.second.position()).scale(.5);
            if(current.distanceToSqr(herd.center)>4)return false;
        }
        // Check route validity before interpreting a terminal native path or
        // arrival. An external obstruction, unloaded area, or changed herd
        // is cancellation, not evidence of a failed attempt.
        boolean terminal=cow.getNavigation().isDone()||now-startedAt>=ATTEMPT_TIMEOUT;
        int index=ownPath.getNextNodeIndex();
        if(!safeCell(w,destination))return false;
        if(index<ownPath.getNodeCount()&&!safeCell(w,ownPath.getNodePos(index)))return false;
        if(terminal||now-lastRouteCheck>=5){
            lastRouteCheck=now;
            if(!rangeLoaded(w,cow.blockPosition(),NAV_RADIUS))return false;
            for(int i=index;i<ownPath.getNodeCount();i++)if(!safeCell(w,ownPath.getNodePos(i)))return false;
        }
        Vec3 p=cow.position();
        if(p.distanceToSqr(Vec3.atBottomCenterOf(destination))<=2.0
            &&p.distanceToSqr(origin)>=4&&p.distanceToSqr(herd.center)<=origin.distanceToSqr(herd.center)-9
            &&observe(w,herd)&&p.distanceToSqr(herd.first.position().add(herd.second.position()).scale(.5))<=36){
            finish(w,true);return false;
        }
        if(terminal){if(observe(w,herd))finish(w,false);return false;}
        return true;
    }
    @Override public void stop(){
        if(cow.level() instanceof ServerLevel w){Budget b=BUDGET.get(w);if(b!=null)b.active.remove(this);}
        if(ownPath!=null&&cow.getNavigation().getPath()==ownPath)cow.getNavigation().stop();
        active=false;ownPath=null;destination=null;herd=null;origin=null;
    }
}
