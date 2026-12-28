package br.villagemind.vce.inspector;

import br.villagemind.vce.VceLedger;
import br.villagemind.vce.VceMemory;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.entity.EntityTypeTest;
import java.util.ArrayList;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.Comparator;
import java.util.Optional;

/** Read-only operator inspection of a single locally visible mob, using its real
 * native activity and already-recorded VCE evidence. No selector, teleport,
 * chunk requests, raw player contents, or inferred facts. */
public final class CognitiveInspector implements ModInitializer {
    public static final String COMMAND = "villagemind_cognition";
    public static final int RANGE = 8;
    private static final int MAX_ROWS = 8;
    private static final int MAX_CANDIDATES = 64;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, context, environment) -> register(dispatcher));
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(COMMAND)
            .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
            .executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if (!authorized(src)) {
                    src.sendFailure(Component.literal("VCE: inspeção disponível apenas a operadores jogadores."));
                    return 0;
                }
                ServerPlayer player = src.getPlayer();
                if (player == null) return 0;
                Mob mob = pointedMob(player);
                if (mob == null) {
                    src.sendFailure(Component.literal("VCE: aponte para uma criatura visível a até 8 blocos, em área carregada."));
                    return 0;
                }
                String report = report(mob, player.level());
                // Never broadcast inspector output to other operators or send to third parties.
                src.sendSuccess(() -> Component.literal(report), false);
                return 1;
            }));
    }

    static boolean authorized(CommandSourceStack src) {
        // Real player identity and command source must each have game-master permission.
        // This denies console, command blocks, and artificially elevated non-operator contexts.
        ServerPlayer player = src.getPlayer();
        return player != null && player.isAlive() && !player.isSpectator()
            && src.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)
            && player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    /** Read-only local geometry. A two-block margin also guards neighbor-sensitive
     * block collision shapes used by the native ray clip. */
    private static boolean loaded(ServerLevel world, AABB box) {
        int minX = ((int)Math.floor(box.minX)-2)>>4;
        int maxX = ((int)Math.floor(box.maxX)+2)>>4;
        int minZ = ((int)Math.floor(box.minZ)-2)>>4;
        int maxZ = ((int)Math.floor(box.maxZ)+2)>>4;
        for (int x=minX; x<=maxX; x++) for (int z=minZ; z<=maxZ; z++)
            if (world.getChunkSource().getChunkNow(x,z)==null) return false;
        return true;
    }

    private static boolean local(ServerPlayer player, Mob mob) {
        return mob.level()==player.level() && mob.isAlive() && !mob.isRemoved()
            && !mob.isInvisible() && !mob.isInvisibleTo(player) && player.distanceToSqr(mob)<=RANGE*RANGE
            && player.level().isPositionEntityTicking(mob.blockPosition())
            && player.level().getWorldBorder().isWithinBounds(mob.blockPosition());
    }

    private static Mob pointedMob(ServerPlayer player) {
        ServerLevel world = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0f).scale(RANGE));
        AABB volume = new AABB(eye,end).inflate(0.3);
        if (!loaded(world,volume)) return null;

        // Bound CPU even with an extreme mob crowd: reject ambiguity instead of
        // reporting a possibly non-nearest mob from a truncated candidate set.
        var candidates = new ArrayList<Mob>();
        world.getEntities(EntityTypeTest.forClass(Mob.class), volume, m -> local(player,m), candidates, MAX_CANDIDATES+1);
        if (candidates.size() > MAX_CANDIDATES) return null;
        Mob chosen = null;
        Vec3 hit = null;
        double best = Double.POSITIVE_INFINITY;
        for (Mob mob : candidates) {
            AABB bb = mob.getBoundingBox().inflate(0.08);
            Optional<Vec3> p = bb.contains(eye) ? Optional.of(eye) : bb.clip(eye,end);
            if (p.isEmpty()) continue;
            double distance = p.get().distanceToSqr(eye);
            if (distance >= best) continue;
            best = distance; chosen = mob; hit = p.get();
        }
        if (chosen==null || hit==null || !local(player,chosen)) return null;
        // Exact selected ray (not a separate center ray) must not cross a solid block.
        if (world.clip(new ClipContext(eye,hit,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player))
            .getType()!=HitResult.Type.MISS) return null;
        return chosen;
    }

    /** Package-visible for independent native QA; not registered as an external API.
     * Does not use SocialWorld.snapshot (its legacy state accessor is lazy). */
    static String report(Mob mob, ServerLevel world) {
        VceLedger.Snapshot s = VceMemory.snapshot(mob,world);
        long now = world.getGameTime();
        String nativeActivity = mob.getBrain().getActiveNonCoreActivity()
            .map(a -> String.valueOf(BuiltInRegistries.ACTIVITY.getKey(a))).orElse("nenhuma");
        StringBuilder out = new StringBuilder("VCE · Inspetor cognitivo\nTipo: ")
            .append(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()))
            .append("\nAtividade nativa: ").append(nativeActivity)
            .append(" | navegação: ").append(mob.getNavigation().isDone()?"parada":"ativa")
            .append(" | alvo atual: ").append(mob.getTarget()!=null?"definido":"nenhum")
            .append(" | IA: ").append(mob.isNoAi()?"desativada":"ativa")
            .append("\nMemória válida nesta dimensão: ").append(s.evidence().size()+s.outcomes().size())
            .append(" | registros armazenados: ").append(VceMemory.entries(mob))
            .append("/").append(VceLedger.CAPACITY).append(" (limite total por criatura)")
            .append("\nEvidências diretas: ").append(s.directCount())
            .append(" | relatos: ").append(s.relayCount())
            .append(" | experiências: ").append(s.outcomeCount());
        if (s.evidence().isEmpty() && s.outcomes().isEmpty())
            return out.append("\nNenhuma evidência VCE recente. Isso não significa ausência de IA nativa.").toString();

        // No subject UUID, source UUID, raw texts, or other players' locations.
        int shown = 0;
        for (VceLedger.Evidence e : s.evidence().stream()
            .sorted(Comparator.comparingLong(VceLedger.Evidence::observedAt).reversed()).toList()) {
            if (shown++>=MAX_ROWS) break;
            out.append("\n• ").append(e.origin()==VceLedger.Origin.DIRECT?"Direta":"Relato")
                .append(" | ").append(e.risk()==VceLedger.Risk.HOSTILE_TYPE?"tipo hostil":"risco desconhecido")
                .append(" | idade ").append(Math.max(0,now-e.observedAt())).append(" ticks")
                .append(" | confiança ").append(e.confidence(now)).append("/100");
        }
        if (s.evidence().size()>MAX_ROWS) out.append("\n… ").append(s.evidence().size()-MAX_ROWS).append(" evidências adicionais");
        shown = 0;
        for (VceLedger.Experience e : s.outcomes().stream()
            .sorted(Comparator.comparingLong(VceLedger.Experience::attemptedAt).reversed()).toList()) {
            if (shown++>=MAX_ROWS) break;
            out.append("\n• Experiência ").append(e.actionKey())
                .append(" | ").append(e.success()?"sucesso":"falha")
                .append(" | falhas consecutivas ").append(e.consecutiveFailures())
                .append(" | idade ").append(Math.max(0,now-e.attemptedAt())).append(" ticks")
                .append(" | penalidade contextual ").append(e.penalty(now)).append("/100");
        }
        if (s.outcomes().size()>MAX_ROWS) out.append("\n… ").append(s.outcomes().size()-MAX_ROWS).append(" experiências adicionais");
        return out.toString();
    }
}
