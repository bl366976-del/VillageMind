package br.villagemind.awareness;

import java.util.*;
import br.villagemind.social.SocialWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.*;
import br.villagemind.dwarf.DwarfEntity;
import br.villagemind.JesterEntity;
import br.villagemind.WoodGolem;
import br.villagemind.StoneGolem;
import net.minecraft.core.registries.BuiltInRegistries;

/** Server-only perception: text is data, never a command or navigation goal. */
public final class WorldAwareness {
    public static final int MAX_MEMORY = 16, MAX_SCANS_PER_WORLD_TICK = 4, PERIOD = 40;
    public static final double SIGN_RANGE = 7.0, PLAYER_RANGE = 24.0;
    // A written warning is an unverified advisory only, not an incident.
    // Re-read actual visible signs to sustain it; otherwise it decays quickly.
    public static final long WARNING_LIFETIME = 160;
    public static final int MAX_WARNING_PENALTY = 12;
    private static final double WARNING_RADIUS = 5.0;
    private static final int MAX_ENTRIES_PER_CHUNK = 64, MAX_RAYS = 8;
    private static final Set<String> VANILLA_GOLEMS=Set.of("minecraft:iron_golem","minecraft:copper_golem","minecraft:snow_golem");
    private static final Map<EntityType<?>, String> PROFILES = new IdentityHashMap<>();
    private static final Map<ServerLevel,Budget> BUDGET = new WeakHashMap<>();
    private static final Set<String> IDS = Set.of("warning","greeting","direction","help","shop","tavern","forge","workshop","mine","storage","farm","residence","joke","unknown");
    private WorldAwareness() {}
    public interface Carrier { State vmAwareness(); }
    public record Observation(String dimension, BlockPos position, String text, long observedTick, String semanticId) {}
    private record Key(String dimension, BlockPos position) {}
    private record Candidate(SignBlockEntity sign, Vec3 center, double distanceSquared) {}
    private static final class Budget { long tick=Long.MIN_VALUE; int count; }
    public static final class State {
        private final LinkedHashMap<Key, Observation> memory = new LinkedHashMap<>(16,.75f,true);
        // Ephemeral firsthand read recency. Do not change the persisted
        // Observation timestamp or replay dialogue when text is unchanged.
        private final LinkedHashMap<Key, Long> warningSeen = new LinkedHashMap<>();
        private long nextScan=Long.MIN_VALUE, lastReaction=Long.MIN_VALUE;
        private List<EnvironmentContext.Fact> environment = List.of();
        private long scans;
        private final SocialWorld.State social = new SocialWorld.State();
    }
    /** Call during mod bootstrap; this is explicit opt-in, not all mobs. */
    public static void registerProfile(EntityType<?> type, String role) {
        Objects.requireNonNull(type); Objects.requireNonNull(role);
        if (!role.matches("[a-z_]{1,32}")) throw new IllegalArgumentException("Invalid awareness profile");
        PROFILES.put(type,role);
    }
    /** Recognition does not imply ownership, language, ability, or permission to act. */
    public static boolean slime(Mob npc) {
        return npc instanceof br.villagemind.CompanionSlime || npc instanceof br.villagemind.RpgSlime || npc instanceof br.villagemind.ExpandedSlime;
    }
    public static UUID companionOwner(Mob npc) {
        if(npc instanceof br.villagemind.CompanionSlime m)return m.ownerUuid();
        if(npc instanceof br.villagemind.RpgSlime m)return m.ownerUuid();
        if(npc instanceof br.villagemind.ExpandedSlime m)return m.ownerUuid();
        return null;
    }
    public static boolean supportsPersistence(Mob npc) {
        // Owner UUID is loaded by the subclass AFTER Mob's load hook.
        return slime(npc)||profile(npc)!=null;
    }
    public static String profile(Mob npc) {
        if(slime(npc))return companionOwner(npc)!=null?"companion":null;
        String explicit = PROFILES.get(npc.getType());
        if (explicit != null) return explicit;
        if (npc instanceof Villager) return "villager";
        if (npc instanceof DwarfEntity) return "dwarf";
        if (npc instanceof JesterEntity) return "jester";
        if (npc instanceof WoodGolem || npc instanceof StoneGolem || npc instanceof br.villagemind.SteelGolem || npc instanceof br.villagemind.ClayGolem || npc instanceof br.villagemind.GlacialGolem || npc instanceof br.villagemind.SandGolem || npc instanceof br.villagemind.SandstoneGolem || npc instanceof br.villagemind.QuartzGolem || npc instanceof br.villagemind.TerracottaGolem || npc instanceof br.villagemind.BeaconGolem || npc instanceof br.villagemind.SolarBoar || VANILLA_GOLEMS.contains(BuiltInRegistries.ENTITY_TYPE.getKey(npc.getType()).toString())) return "golem";
        return null;
    }
    public static SocialWorld.State socialState(Mob npc) { return npc instanceof Carrier c && profile(npc)!=null ? c.vmAwareness().social : null; }
    public static List<Observation> snapshot(Mob npc) {
        return npc instanceof Carrier c && profile(npc)!=null && !slime(npc) ? List.copyOf(c.vmAwareness().memory.values()) : List.of();
    }
    /**
     * Advisory only: a bounded optional-social destination penalty near a
     * recently read warning. No world reads, targets, commands, route or
     * hostile evidence. No rereading through occlusion or after load.
     */
    public static int warningAt(Mob npc, ServerLevel world, BlockPos destination) {
        if(npc==null||world==null||destination==null||npc.level()!=world||!npc.isAlive()
            ||npc.isNoAi()||!(npc instanceof Carrier c))return 0;
        String role=profile(npc);
        if(!"villager".equals(role)&&!"dwarf".equals(role))return 0;
        long now=world.getGameTime();String dim=world.dimension().identifier().toString();
        int best=0;
        for(var entry:c.vmAwareness().warningSeen.entrySet()) {
            Key key=entry.getKey();long age=now-entry.getValue();
            if(!key.dimension().equals(dim)||age<0||age>=WARNING_LIFETIME
                ||npc.distanceToSqr(Vec3.atCenterOf(key.position()))>144)continue;
            double distance=Math.sqrt(destination.distSqr(key.position()));
            if(distance>=WARNING_RADIUS)continue;
            int penalty=(int)Math.round(MAX_WARNING_PENALTY*(1-age/(double)WARNING_LIFETIME)*(1-distance/WARNING_RADIUS));
            best=Math.max(best,penalty);
        }
        return best;
    }
    private static void markWarning(State state,Key key,String role,String id,long now) {
        // This is called only after the actual FRONT text and loaded LOS
        // checks below, not from the persisted memory or any semantic rumor.
        state.warningSeen.remove(key);
        if(("villager".equals(role)||"dwarf".equals(role))&&"warning".equals(id)) {
            state.warningSeen.put(key,now);
            while(state.warningSeen.size()>MAX_MEMORY)state.warningSeen.remove(state.warningSeen.keySet().iterator().next());
        }
    }
    public static List<EnvironmentContext.Fact> environment(Mob npc) {
        return npc instanceof Carrier c && profile(npc)!=null ? c.vmAwareness().environment : List.of();
    }
    public static long scanCount(Mob npc) { return npc instanceof Carrier c && profile(npc)!=null ? c.vmAwareness().scans : 0; }
    public static int scansThisTick(ServerLevel world) {
        Budget b = BUDGET.get(world);
        return b != null && b.tick==world.getGameTime() ? b.count : 0;
    }
    public static void tick(Mob npc, State state) {
        if (!(npc.level() instanceof ServerLevel world) || !npc.isAlive() || npc.isNoAi()) return;
        String role=profile(npc);
        if (role==null) return;
        long now=world.getGameTime();
        if (state.nextScan==Long.MIN_VALUE) state.nextScan=now+Math.floorMod(npc.getUUID().hashCode(),PERIOD);
        if (now<state.nextScan) return;
        // A missing nearby human or inactive entity postpones all reads.
        if (!world.isPositionEntityTicking(npc.blockPosition()) || !nearHuman(npc,world)) {
            state.nextScan=now+PERIOD; state.environment=List.of(); return;
        }
        Budget budget=BUDGET.computeIfAbsent(world,ignored->new Budget());
        if (budget.tick!=now) { budget.tick=now; budget.count=0; }
        if (budget.count>=MAX_SCANS_PER_WORLD_TICK) {
            state.nextScan=now+1+Math.floorMod(npc.getUUID().hashCode(),5); return;
        }
        budget.count++; state.scans++; state.nextScan=now+PERIOD;
        state.environment=List.copyOf(EnvironmentContext.scan(world,npc));
        if (!"companion".equals(role)) readNearest(npc,world,role,state,now);
        SocialWorld.scan(npc,world,role,state.social,state.environment,now);
    }
    private static boolean nearHuman(Mob npc, ServerLevel world) {
        for (ServerPlayer p:world.players()) if(p.isAlive() && !p.isSpectator() && p.distanceToSqr(npc)<=PLAYER_RANGE*PLAYER_RANGE) return true;
        return false;
    }
    private static void readNearest(Mob npc,ServerLevel world,String role,State state,long now) {
        Vec3 eye=npc.getEyePosition(), look=npc.getLookAngle().normalize();
        int minX=Mth.floor(eye.x-SIGN_RANGE)>>4,maxX=Mth.floor(eye.x+SIGN_RANGE)>>4;
        int minZ=Mth.floor(eye.z-SIGN_RANGE)>>4,maxZ=Mth.floor(eye.z+SIGN_RANGE)>>4;
        List<Candidate> choices=new ArrayList<>();
        for(int cx=minX;cx<=maxX;cx++) for(int cz=minZ;cz<=maxZ;cz++){
            LevelChunk chunk=world.getChunkSource().getChunkNow(cx,cz);
            if(chunk==null) continue;
            int n=0;
            for(BlockEntity be:chunk.getBlockEntities().values()){
                if(n++>=MAX_ENTRIES_PER_CHUNK) break;
                if(!(be instanceof SignBlockEntity sign) || be.isRemoved()) continue;
                BlockPos pos=sign.getBlockPos();
                if(!world.getWorldBorder().isWithinBounds(pos) || !(sign.getBlockState().getBlock() instanceof SignBlock block)) continue;
                Vec3 center=block.getSignHitboxCenterPosition(sign.getBlockState()).add(pos.getX(),pos.getY(),pos.getZ());
                Vec3 toward=center.subtract(eye); double d2=toward.lengthSqr();
                if(d2<.04 || d2>SIGN_RANGE*SIGN_RANGE || look.dot(toward.normalize())<.10) continue;
                // Same front-face convention as native SignBlockEntity#getSlotPlayerIsFacing.
                float angle=(float)(Mth.atan2(eye.z-center.z,eye.x-center.x)*180.0/Math.PI)-90f;
                if(Mth.degreesDifferenceAbs(block.getYRotationDegrees(sign.getBlockState()),angle)>75f) continue;
                choices.add(new Candidate(sign,center,d2));
            }
        }
        choices.sort(Comparator.comparingDouble(Candidate::distanceSquared).thenComparingLong(c->c.sign().getBlockPos().asLong()));
        String dim=world.dimension().identifier().toString();
        int rays=0;
        for(Candidate c:choices){
            if(rays++>=MAX_RAYS) break;
            SignBlockEntity sign=c.sign(); BlockPos pos=sign.getBlockPos().immutable();
            if(!loadedRay(world,eye,c.center())) continue;
            // Collision geometry occludes; a hit on the sign's own supporting cell is acceptable only
            // if the native ray reached that destination cell. No visibility through other blocks.
            BlockHitResult hit=world.clip(new ClipContext(eye,c.center(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,npc));
            if(hit.getType()!=HitResult.Type.MISS && !hit.getBlockPos().equals(pos)) continue;
            String raw=String.join(" ",sign.getText(SignTextSlot.FRONT).getMessages(true).stream().map(x->x.getString(96)).toList());
            String text=SignSemantics.sanitize(raw);
            Key key=new Key(dim,pos);
            Observation previous=state.memory.get(key);
            if(text.isBlank()) { state.memory.remove(key); state.warningSeen.remove(key); continue; }
            if(previous!=null && previous.text().equals(text)) {
                markWarning(state,key,role,previous.semanticId(),now);
                continue;
            }
            String id=SignSemantics.classify(text); if(!IDS.contains(id)) id="unknown";
            markWarning(state,key,role,id,now);
            Observation observation=new Observation(dim,pos,text,now,id);
            state.memory.put(key,observation);
            while(state.memory.size()>MAX_MEMORY) {
                Key old=state.memory.keySet().iterator().next();
                state.memory.remove(old);state.warningSeen.remove(old);
            }
            if(state.lastReaction==Long.MIN_VALUE || now-state.lastReaction>=60){
                state.lastReaction=now;
                if (!"golem".equals(role)) SignReactions.onRead(npc,world,pos,text,id,role);
            }
            break; // one actual new/changed observation per scheduled scan.
        }
    }
    private static boolean loadedRay(ServerLevel world,Vec3 a,Vec3 b){
        int x0=Mth.floor(Math.min(a.x,b.x))>>4,x1=Mth.floor(Math.max(a.x,b.x))>>4;
        int z0=Mth.floor(Math.min(a.z,b.z))>>4,z1=Mth.floor(Math.max(a.z,b.z))>>4;
        for(int x=x0;x<=x1;x++) for(int z=z0;z<=z1;z++) if(world.getChunkSource().getChunkNow(x,z)==null) return false;
        return true;
    }
    public static void save(Mob npc,State state,ValueOutput out){
        if(profile(npc)==null) return;
        SocialWorld.save(state.social,out);
        if(state.memory.isEmpty()) return;
        var list=out.childrenList("VMWorldAwareness");
        for(Observation o:state.memory.values()){
            ValueOutput v=list.addChild();
            v.putString("dimension",o.dimension()); v.putLong("position",o.position().asLong()); v.putString("text",o.text());
            v.putLong("tick",o.observedTick()); v.putString("meaning",o.semanticId());
        }
    }
    public static void load(Mob npc,State state,ValueInput in){
        state.memory.clear(); state.warningSeen.clear(); state.environment=List.of(); state.nextScan=Long.MIN_VALUE; state.lastReaction=Long.MIN_VALUE;
        if(!supportsPersistence(npc)) return;
        SocialWorld.load(state.social,in);
        if(slime(npc))return;
        int count=0;
        for(ValueInput v:in.childrenListOrEmpty("VMWorldAwareness")){
            if(count++>=MAX_MEMORY) break;
            String dim=v.getString("dimension").orElse("");
            if(!dim.matches("[a-z0-9_.-]+:[a-z0-9_./-]+") || dim.length()>128) continue;
            var pos=v.getLong("position"); if(pos.isEmpty()) continue;
            String text=SignSemantics.sanitize(v.getString("text").orElse(""));
            if(text.isBlank()) continue;
            String id=v.getString("meaning").orElse("unknown"); if(!IDS.contains(id)) id="unknown";
            BlockPos p=BlockPos.of(pos.get());
            state.memory.put(new Key(dim,p),new Observation(dim,p,text,Math.max(0,v.getLong("tick").orElse(0L)),id));
        }
    }
}
