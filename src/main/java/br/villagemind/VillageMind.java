package br.villagemind;

import static br.villagemind.Order.Action.*;
import static net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS;
import static net.minecraft.commands.Commands.*;

import br.villagemind.core.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;

public final class VillageMind implements ModInitializer {
  static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("villagemind");
  static Options options;
  static final Map<MinecraftServer, VillageMind> worlds = new IdentityHashMap<>();
  final LinkedHashMap<Villager, Job> active = new LinkedHashMap<>();
  final Map<UUID, Conversation> talks = new HashMap<>();
  final Map<UUID, Long> rate = new HashMap<>();
  long steps, peak, total;
  final PlotBook plots = new PlotBook();
  final Community community = new Community();
  MemoryStore old;

  static Journal migrate(Villager v) {
    var j = new Journal();
    if (!(v.level() instanceof ServerLevel w)) return j;
    var state = worlds.get(w.getServer());
    if (state == null || state.old == null) return j;
    var profile = state.old.find(v.getUUID());
    if (profile == null) return j;
    profile.contacts.forEach(
        (id, r) -> {
          var b = j.bond(id);
          b.trust = r.trust;
          b.familiarity = Math.min(100, r.meetings);
        });
    return j;
  }

  static void say(ServerPlayer p, String line) {
    p.sendSystemMessage(Component.literal(line));
  }

  static boolean valid(ServerPlayer p, Villager v) {
    return v != null
        && v.isAlive()
        && p.isAlive()
        && !p.isSpectator()
        && v.level() == p.level()
        && v.closerThan(p, 8)
        && p.hasLineOfSight(v);
  }

  static VillageMind state(ServerPlayer p) {
    return worlds.get(p.level().getServer());
  }

  static int begin(ServerPlayer p, Villager v) {
    if (!valid(p, v)) {
      say(p, "Olhe para um aldeão a menos de oito blocos.");
      return 0;
    }
    var state = state(p);
    var now = p.level().getGameTime();
    var c = state.talks.get(p.getUUID());
    if (c == null || !c.id.equals(v.getUUID()) || c.until < now) {
      c = new Conversation(v.getUUID());
      state.talks.put(p.getUUID(), c);
    }
    c.until = now + 2400;
    Panel.show(p, v, c.history, state.active.get(v));
    return 1;
  }

  static Villager selected(ServerPlayer p) {
    var c = state(p).talks.get(p.getUUID());
    if (c != null
        && c.until >= p.level().getGameTime()
        && p.level().getEntity(c.id) instanceof Villager v
        && valid(p, v)) return v;
    say(p, "Selecione um aldeão próximo com /aldeao conversar.");
    return null;
  }

  public void onInitialize() {
    Workstations.register();
    Journal.register();
    Gesture.register();
    Objects.requireNonNull(Workshop.KEY);
    Objects.requireNonNull(Job.KEY);
    options =
        Options.load(FabricLoader.getInstance().getConfigDir().resolve("villagemind.properties"));
    ServerLifecycleEvents.SERVER_STARTING.register(
        server -> {
          var state = new VillageMind();
          worlds.put(server, state);
          var path =
              server.getWorldPath(LevelResource.ROOT).resolve("villagemind/memory.properties");
          if (Files.isRegularFile(path))
            try {
              var store = new MemoryStore(path);
              store.load();
              state.old = store;
            } catch (Exception e) {
              LOG.warn("Importação 0.1 indisponível", e);
            }
          state.language =
              Language.open(
                  FabricLoader.getInstance()
                      .getConfigDir()
                      .resolve("villagemind-language.properties"));
        });
    ServerLifecycleEvents.SERVER_STOPPED.register(
        server -> {
          var state = worlds.remove(server);
          if (state != null && state.language != null) state.language.close();
        });
    ServerEntityEvents.ENTITY_LOAD.register(
        (entity, w) -> {
          if (entity instanceof Villager v) {
            worlds.get(w.getServer()).community.load(v, w.getGameTime());
            var data = Journal.target(v).getAttached(Job.KEY);
            if (data != null)
              try {
                worlds.get(w.getServer()).active.put(v, Job.load(data));
              } catch (RuntimeException e) {
                LOG.warn("Pedido inválido {}", v.getUUID(), e);
              }
          }
        });
    ServerEntityEvents.ENTITY_UNLOAD.register(
        (entity, w) -> {
          var s = worlds.get(w.getServer());
          if (entity instanceof Villager v && s != null) {
            s.active.remove(v);
            s.plots.release(v);
            s.community.unload(v);
          }
        });
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          var state = worlds.get(server);
          if (state != null) state.tick(server);
        });
    ServerLivingEntityEvents.AFTER_DEATH.register(
        (dead, source) -> {
          if (options.social() && dead instanceof Villager v && v.level() instanceof ServerLevel w)
            Journal.death(w, v, source.getEntity());
        });
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (entity, source, amount, taken, blocked) -> {
          if (options.social()
              && !blocked
              && taken > 0
              && entity instanceof Villager v
              && source.getEntity() instanceof ServerPlayer p
              && v.hasLineOfSight(p)) {
            var j = Journal.read(v);
            j.note(v, Journal.Kind.HARM, p.getUUID(), 72);
            j.save(v);
            var state = state(p);
            state.community.cancel(v);
            var job = state.active.get(v);
            if (job != null && job.owner.equals(p.getUUID())) {
              job.finish("Você me machucou. Vou interromper nosso acordo.");
              state.end(v, job, p);
            }
          }
        });
    UseEntityCallback.EVENT.register(
        (player, w, hand, e, hit) -> {
          if (!(e instanceof Villager v) || player.isSpectator()) return InteractionResult.PASS;
          if (hand == InteractionHand.MAIN_HAND
              && player.isShiftKeyDown()
              && player.getItemInHand(hand).isEmpty()) {
            if (player instanceof ServerPlayer p) begin(p, v);
            return InteractionResult.SUCCESS;
          }
          if (options.social() && player instanceof ServerPlayer p && valid(p, v)) {
            var b = Journal.read(v).bonds.get(p.getUUID());
            if (b != null && b.resentment >= 48) {
              say(p, "<" + Journal.name(v) + "> Ainda prefiro não negociar com você.");
              return InteractionResult.FAIL;
            }
          }
          return InteractionResult.PASS;
        });
    registerCommands();
  }

  Language language;
  long lastQuery = -200;

  void tick(MinecraftServer server) {
    long now = server.overworld().getGameTime();
    if (server.getTickCount() % 200 == 0) {
      talks
          .entrySet()
          .removeIf(
              e ->
                  e.getValue().until < now || server.getPlayerList().getPlayer(e.getKey()) == null);
      rate.keySet().retainAll(talks.keySet());
    }
    if (server.getTickCount() % options.period() != 0) return;
    long deadline = System.nanoTime() + options.micros() * 1000L;
    long start = System.nanoTime();
    int limit = Math.min(active.size(), options.budget());
    for (int i = 0; i < limit; i++) {
      var e = active.pollFirstEntry();
      if (e == null) break;
      var v = e.getKey();
      var job = e.getValue();
      if (!v.isAlive()) {
        plots.release(v);
        continue;
      }
      var p = server.getPlayerList().getPlayer(job.owner);
      try {
        var shop = Workshop.get(v);
        if (job.construction()
            && !job.returning
            && shop.pos(Workshop.Mark.OBRA) != null
            && p != null
            && shop.owns(p)
            && !plots.reserve(v, shop.pos(Workshop.Mark.OBRA), now))
          job.finish("Outra pessoa já está trabalhando neste lote.");
        else job.step(p, v, shop, now);
        if (job.returning) plots.release(v);
        if (job.done) end(v, job, p);
        else if (v.isAlive()) {
          job.persist(v);
          active.put(v, job);
        }
      } catch (RuntimeException ex) {
        plots.release(v);
        job.route.release(v);
        Journal.target(v).removeAttached(Job.KEY);
        LOG.error("Pedido interrompido {}", v.getUUID(), ex);
        if (p != null) say(p, "O trabalho foi interrompido por um erro. Consulte o log.");
      }
      steps++;
      if (System.nanoTime() >= deadline) break;
    }
    community.tick(this, now, deadline);
    long elapsed = System.nanoTime() - start;
    total += elapsed;
    peak = Math.max(peak, elapsed);
  }

  void end(Villager v, Job job, ServerPlayer p) {
    active.remove(v);
    plots.release(v);
    job.route.release(v);
    Journal.target(v).removeAttached(Job.KEY);
    var j = Journal.read(v);
    j.rememberWork(job.owner, job.progress());
    if (job.success) {
      j.jobs = Math.min(1000000, j.jobs + 1);
      if (job.boards > 0 || job.construction() && job.placed > 0)
        j.skills.merge("CARPENTRY", 1, (a, b) -> Math.min(100, a + b));
      j.skills.merge(job.order.action().name(), 1, (x, y) -> Math.min(100, x + y));
      var b = j.bond(job.owner);
      b.respect = Math.min(100, b.respect + 1);
    }
    j.note(v, Journal.Kind.WORK, job.owner, 40);
    j.save(v);
    if (p != null) say(p, "<" + Journal.name(v) + "> " + job.progress());
  }

  static void registerCommands() {
    CommandRegistrationCallback.EVENT.register(
        (d, r, e) -> {
          var cmd =
              literal("aldeao")
                  .executes(
                      c -> {
                        say(
                            c.getSource().getPlayerOrException(),
                            "Use conversar, falar, perfil, tarefa, cancelar, equipar ou sair.");
                        return 1;
                      });
          cmd.then(
              literal("conversar")
                  .executes(
                      c -> {
                        var p = c.getSource().getPlayerOrException();
                        var target =
                            p
                                .level()
                                .getEntitiesOfClass(
                                    Villager.class,
                                    p.getBoundingBox().inflate(8),
                                    v ->
                                        valid(p, v)
                                            && v.getBoundingBox()
                                                .inflate(.3)
                                                .clip(
                                                    p.getEyePosition(),
                                                    p.getEyePosition()
                                                        .add(p.getLookAngle().scale(8)))
                                                .isPresent())
                                .stream()
                                .min(Comparator.comparingDouble(p::distanceToSqr))
                                .orElse(null);
                        return begin(p, target);
                      }));
          for (var key : List.of("falar", "responder"))
            cmd.then(
                literal(key)
                    .then(
                        argument("texto", StringArgument.greedyString())
                            .executes(
                                c ->
                                    Conversation.send(
                                        c.getSource().getPlayerOrException(),
                                        StringArgument.getString(c, "texto"),
                                        key.equals("responder")))));
          for (var key : List.of("perfil", "tarefa", "cancelar"))
            cmd.then(
                literal(key)
                    .executes(
                        c ->
                            Conversation.send(
                                c.getSource().getPlayerOrException(),
                                key.equals("tarefa") ? "status" : key,
                                false)));
          cmd.then(
              literal("sair")
                  .executes(
                      c -> {
                        var p = c.getSource().getPlayerOrException();
                        state(p).talks.remove(p.getUUID());
                        say(p, "Conversa encerrada.");
                        return 1;
                      }));
          cmd.then(
              literal("ia")
                  .then(
                      argument("consentir", net.minecraft.commands.arguments.BooleanArgument.bool())
                          .executes(
                              c -> {
                                var p = c.getSource().getPlayerOrException();
                                if (selected(p) == null) return 0;
                                var t = state(p).talks.get(p.getUUID());
                                t.consent =
                                    net.minecraft.commands.arguments.BooleanArgument.getBool(
                                        c, "consentir");
                                say(p, "Envio de perguntas nesta conversa: " + t.consent);
                                return 1;
                              })));
          cmd.then(
              literal("equipar")
                  .executes(
                      c -> {
                        var p = c.getSource().getPlayerOrException();
                        var v = selected(p);
                        if (v == null) return 0;
                        var stack = p.getMainHandItem();
                        if (!Workshop.get(v).owns(p)
                            || Job.busy(v)
                            || state(p).active.containsKey(v)
                            || !v.closerThan(p, 3)) {
                          say(p, "Aproxime-se de um adulto autorizado e livre.");
                          return 0;
                        }
                        if (stack.isEmpty()
                            && (v.getOffhandItem().is(ItemTags.AXES)
                                || v.getOffhandItem().is(ItemTags.PICKAXES))) {
                          var held = v.getOffhandItem();
                          v.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                          p.setItemInHand(InteractionHand.MAIN_HAND, held);
                          say(p, "Ferramenta devolvida.");
                          return 1;
                        }
                        if (!(stack.is(ItemTags.AXES) || stack.is(ItemTags.PICKAXES))
                            || !v.getOffhandItem().isEmpty()) {
                          say(
                              p,
                              "Segure um machado ou uma picareta. Mão vazia recupera a"
                                  + " ferramenta.");
                          return 0;
                        }
                        v.setItemSlot(EquipmentSlot.OFFHAND, stack.split(1));
                        say(p, "Ferramenta entregue.");
                        return 1;
                      }));
          var admin = literal("oficina").requires(hasPermission(LEVEL_GAMEMASTERS));
          for (var m : Workshop.Mark.values())
            admin.then(
                literal(m.name().toLowerCase(Locale.ROOT))
                    .executes(
                        c -> {
                          var p = c.getSource().getPlayerOrException();
                          var v = selected(p);
                          if (v == null) return 0;
                          if (state(p).active.containsKey(v)) {
                            say(p, "Cancele o trabalho primeiro.");
                            return 0;
                          }
                          say(p, Workshop.get(v).mark(p, v, m));
                          return 1;
                        }));
          admin.then(
              literal("responsavel")
                  .then(
                      argument("jogador", EntityArgument.player())
                          .executes(
                              c -> {
                                var p = c.getSource().getPlayerOrException();
                                var v = selected(p);
                                if (v == null || state(p).active.containsKey(v)) return 0;
                                var shop = Workshop.get(v);
                                shop.owner = EntityArgument.getPlayer(c, "jogador").getUUID();
                                shop.save(v);
                                say(p, "Responsável atualizado.");
                                return 1;
                              })));
          admin.then(
              literal("revogar")
                  .executes(
                      c -> {
                        var p = c.getSource().getPlayerOrException();
                        var v = selected(p);
                        if (v == null) return 0;
                        Journal.target(v).removeAttached(Workshop.KEY);
                        say(p, "Oficina revogada.");
                        return 1;
                      }));
          cmd.then(admin)
              .then(
                  literal("diagnostico")
                      .requires(hasPermission(LEVEL_GAMEMASTERS))
                      .executes(
                          c -> {
                            var s = worlds.get(c.getSource().getServer());
                            c.getSource()
                                .sendSystemMessage(
                                    Component.literal(
                                        "Pedidos "
                                            + s.active.size()
                                            + " · lotes "
                                            + s.plots.count()
                                            + " · ciclos "
                                            + s.steps
                                            + " · acumulado "
                                            + s.total / 1000000
                                            + " ms · pico "
                                            + s.peak / 1000
                                            + " µs · visitas "
                                            + s.community.completed
                                            + " · interrompidas "
                                            + s.community.interrupted));
                            return 1;
                          }));
          d.register(cmd);
        });
  }
}
