package br.villagemind;

import static br.villagemind.Order.Action.*;
import static br.villagemind.Workshop.Mark.*;

import java.util.*;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.ai.memory.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class Job {
  static final AttachmentType<String> KEY = Journal.key("job_v3");
  UUID owner;
  Order order;
  long expires, ready;
  long waitingSince = -1, nextStockCheck;
  boolean seekingBlock, retrying;
  // Center, then clockwise rings. Opening a corner first gives access to both
  // sides of a stand instead of heading for the middle of its far wall.
  private static final int[] COLUMN_ORDER = {
    12, 6, 7, 8, 13, 18, 17, 16, 11, 0, 1, 2, 3, 4, 9, 14, 19, 24, 23, 22, 21, 20, 15, 10, 5
  };
  int bypassed, firstRetriesLeft;
  int boards;
  Carpentry project;
  boolean columns;
  boolean loadingLogs;
  boolean clearingAccess;
  int pickupRetries;
  List<Integer> deferred = new ArrayList<>();
  transient int scouting;
  int delivered, cursor, placed;
  boolean crafted, emptySource, homeAfter, returning, warned;
  String stage = "Avaliando";
  List<UUID> drops = new ArrayList<>();
  transient Route route = new Route();
  transient boolean done, success;
  transient String lastSaved;

  Job(UUID owner, Order order, long now) {
    this.owner = owner;
    this.order = order;
    // Earlier saved orders keep the layer-by-layer meaning of their cursor.
    if (order.action() == PROJECT) project = new Carpentry();
    columns = order.goods() == Order.Goods.LOG || project != null;
    expires = now + (order.action() == FOLLOW ? 2400 : 12000);
  }

  static Job load(String text) {
    var job = Journal.JSON.fromJson(text, Job.class);
    if (job.owner == null
        || job.order == null
        || job.order.action() == null
        || job.order.goods() == null
        || job.order.amount() < 0
        || job.order.amount() > 512
        || job.delivered < 0
        || job.delivered > job.order.amount()
        || job.drops.size() > 64
        || job.pickupRetries < 0
        || job.pickupRetries > 3
        || job.clearingAccess && (!job.columns || job.drops.isEmpty())
        || job.cursor < 0
        || job.cursor > 125
        || job.stage == null) throw new IllegalArgumentException("pedido inválido");
    if (job.deferred == null) {
      job.deferred = new ArrayList<>();
      job.waitingSince = -1;
    }
    if ((job.order.action() == PROJECT) != (job.project != null))
      throw new IllegalArgumentException("plano ausente ou fora de contexto");
    if (job.project != null) job.project.validate(job);
    if (job.columns && job.order.goods() != Order.Goods.LOG && job.project == null)
      throw new IllegalArgumentException("colunas inválidas");
    if (job.firstRetriesLeft < 0
        || job.firstRetriesLeft > job.deferred.size()
        || job.deferred.size() > 12
        || job.deferred.stream().anyMatch(i -> i == null || i < 0 || i >= 125))
      throw new IllegalArgumentException("rota inválida");
    if (job.order.action() == SAW
        && (job.order.goods() != Order.Goods.PLANK
            || !Sawmill.validQuantity(job.order.amount())
            || job.boards < job.delivered
            || job.boards > job.order.amount()
            || job.boards % 4 != 0))
      throw new IllegalArgumentException("progresso inválido na serraria");
    job.route = new Route();
    job.lastSaved = text;
    return job;
  }

  void persist(Villager v) {
    var text = Journal.JSON.toJson(this);
    if (!text.equals(lastSaved)) {
      Journal.target(v).setAttached(KEY, text);
      lastSaved = text;
    }
  }

  boolean construction() {
    return order.action() == BUILD || order.action() == REPAIR || order.action() == PROJECT;
  }

  String progress() {
    if (project != null) return stage + project.progress(this);
    return stage
        + (bypassed > 0 ? " · desvios " + bypassed : "")
        + (order.amount() > 0
            ? " · " + delivered + "/" + order.amount() + " entregues"
            : placed > 0 ? " · " + placed + " colocações" : "");
  }

  void finish(String reason) {
    done = true;
    stage = reason;
  }

  void complete(String result) {
    if (homeAfter && !returning) {
      returning = true;
      stage = result + " Vou para casa.";
      return;
    }
    success = true;
    finish(result);
  }

  static boolean danger(Villager v) {
    var brain = v.getBrain();
    return brain.hasMemoryValue(MemoryModuleType.HURT_BY)
        || brain.hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE);
  }

  static boolean busy(Villager v) {
    return v.isBaby()
        || v.isNoAi()
        || v.isPassenger()
        || v.isSleeping()
        || v.getTradingPlayer() != null
        || danger(v)
        || v.level().isDarkOutside();
  }

  boolean approach(Villager v, BlockPos pos, long now, boolean building) {
    if (pos == null || !v.level().isLoaded(pos)) {
      finish("Local sem marca ou descarregado.");
      return false;
    }
    if (Route.reach(v, pos) && (!building || !v.getBoundingBox().intersects(new AABB(pos)))) {
      route.release(v);
      v.getLookControl().setLookAt(Vec3.atCenterOf(pos));
      return true;
    }
    route.walk(v, pos, now, null);
    return false;
  }

  void step(ServerPlayer p, Villager v, Workshop shop, long now) {
    if (done) return;
    if (now >= expires) {
      finish("Prazo encerrado.");
      return;
    }
    if (route.failed && seekingBlock) {
      bypass(v);
      return;
    }
    if (route.failed) {
      finish(
          drops.isEmpty()
              ? "O caminho está bloqueado."
              : "Não consegui alcançar o material no chão.");
      return;
    }
    if (order.action() == FOLLOW && p != null && p.level() == v.level() && v.closerThan(p, 16)) {
      if (danger(v) && !warned)
        VillageMind.say(p, Journal.name(v) + ": Cuidado! Vou procurar abrigo.");
      warned = danger(v);
    }
    if (p == null
        || !owner.equals(p.getUUID())
        || p.isSpectator()
        || !p.isAlive()
        || p.level() != v.level()
        || !v.closerThan(p, VillageMind.options.range())
        || busy(v)) {
      route.release(v);
      ready = 0;
      stage = "Pausa por distância, perigo, descanso ou comércio";
      return;
    }
    if (returning || order.action() == HOME) {
      var home = v.getBrain().getMemory(MemoryModuleType.HOME).orElse(null);
      if (home == null
          || !home.dimension().equals(v.level().dimension())
          || !v.level().isLoaded(home.pos())
          || !v.level().getBlockState(home.pos()).is(net.minecraft.tags.BlockTags.BEDS)) {
        finish("Não encontrei minha cama nesta região.");
        return;
      }
      stage = "Voltando para casa";
      if (approach(v, home.pos(), now, false)) complete("Cheguei perto da minha cama.");
      return;
    }
    if (order.action() == FOLLOW) {
      if (v.closerThan(p, 3) && v.hasLineOfSight(p)) {
        route.release(v);
        v.getLookControl().setLookAt(p, 25, 30);
        stage = "Ao seu lado";
      } else {
        stage = "Acompanhando";
        route.follow(v, p, now);
      }
      return;
    }
    if (!VillageMind.options.work()
        || !shop.owns(p)
        || !p.getAbilities().mayBuild
        || !p.level().getGameRules().get(GameRules.MOB_GRIEFING)) {
      finish("Permissão revogada.");
      return;
    }
    if (waitingSince >= 0 && order.action() == WHEAT && !VillageMind.options.harvest()) {
      finish("Plantio desativado.");
      return;
    }
    if (waitingSince >= 0) {
      if (now - waitingSince >= 1200) {
        finish("O estoque não foi reposto a tempo.");
        return;
      }
      if (now < nextStockCheck) {
        if (!stage.startsWith("Aguardando")) stage = "Aguardando nova verificação do estoque";
        return;
      }
    }
    switch (order.action()) {
      case FETCH, STORE -> haul(p, v, shop, now);
      case CRAFT -> craft(p, v, shop, now);
      case SAW -> Sawmill.step(this, p, v, shop, now);
      case PROJECT -> project.step(this, p, v, shop, now);
      case BUILD, REPAIR -> build(p, v, shop, now);
      case WHEAT -> plant(p, v, shop, now);
      default -> finish("Tarefa inválida.");
    }
  }

  void bypass(Villager v) {
    advanceCursor(true);
    route.release(v);
    route.failed = false;

    seekingBlock = false;
    ready = 0;
    bypassed++;
    stage = "Caminho bloqueado. Vou tentar outro ponto.";
  }

  // Rotate a blocked column at most once while retrying. Other operations
  // can open a new line of sight. Persist the budget across unloads.
  private void advanceCursor(boolean blocked) {
    if (!retrying) {
      if (blocked && deferred.size() < 12) deferred.add(cursor);
      cursor++;
      return;
    }
    int point = deferred.removeFirst();
    if (firstRetriesLeft > 0) {
      firstRetriesLeft--;
      if (blocked) deferred.add(point);
    }
  }

  void awaitSupply(ServerPlayer p, Villager v, Item item, long now) {
    String label =
        switch (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString()) {
          case "minecraft:stick" -> "gravetos";
          case "minecraft:oak_planks" -> "tábuas de carvalho";
          case "minecraft:cobblestone" -> "pedregulhos";
          case "minecraft:wheat_seeds" -> "sementes de trigo";
          case "minecraft:stone" -> "pedras";
          case "minecraft:oak_log" -> "toras de carvalho";
          case "minecraft:carrot" -> "cenouras";
          default -> item.toString();
        };
    stage = "Aguardando reposição de " + label + " na origem";
    if (waitingSince < 0) {
      waitingSince = now;
      VillageMind.say(p, Journal.name(v) + ": " + stage + ". Posso esperar até um minuto.");
    }
    nextStockCheck = now + 60;
  }

  void obtain(ServerPlayer p, Villager v, Workshop shop, Item item, int count, long now) {
    stage = "Buscando insumos";
    if (!approach(v, shop.pos(ORIGEM), now, false)) return;
    var bin = shop.bin(p, v, ORIGEM);
    if (bin == null) {
      finish("Não tenho acesso ao estoque.");
      return;
    }
    if (bin.countItem(item) == 0) {
      awaitSupply(p, v, item, now);
      return;
    }
    waitingSince = -1;
    if (Stock.move(bin, v.getInventory(), item, count) == 0) finish("Falta espaço na mochila.");
  }

  boolean close(ServerPlayer p, Villager v, long now) {
    if (v.closerThan(p, 3) && v.hasLineOfSight(p)) {
      route.release(v);
      return true;
    }
    stage = "Voltando para entregar";
    route.approach(v, p, now);
    return false;
  }

  void haul(ServerPlayer p, Villager v, Workshop shop, long now) {
    Item type =
        switch (order.goods()) {
          case LOG -> Items.OAK_LOG;
          case PLANK -> Items.OAK_PLANKS;
          case STONE -> Items.STONE;
          case COBBLE -> Items.COBBLESTONE;
          case CARROT -> Items.CARROT;
          default -> Items.AIR;
        };
    var bag = v.getInventory();
    int need = order.amount() - delivered;
    if (type == Items.AIR || need <= 0) {
      finish("Quantidade ou material inválido.");
      return;
    }
    if (order.action() == STORE && shop.pos(DESTINO) == null) {
      finish("Marque o destino antes de retirar itens.");
      return;
    }
    int carried = bag.countItem(type);
    // Only combine logs from the current harvest. Deliver existing stock immediately.
    if (loadingLogs
        && type == Items.OAK_LOG
        && carried > 0
        && carried < Math.min(64, need)
        && shop.pos(CORTE) != null
        && !shop.loggingPaused
        && VillageMind.options.harvest()
        && (!retrying || !deferred.isEmpty() || !drops.isEmpty())
        && (!drops.isEmpty() || Work.tool(v, CORTE))
        && bag.canAddItem(new ItemStack(type))) {
      gather(p, v, shop, now, CORTE, type, Math.min(64, need) - carried);
      return;
    }
    if (carried > 0) {
      loadingLogs = false;
      waitingSince = -1;
      seekingBlock = false;
      ready = 0;
      int moved;
      if (order.action() == STORE) {
        stage = "Levando ao destino";
        if (!approach(v, shop.pos(DESTINO), now, false)) return;
        var dst = shop.bin(p, v, DESTINO);
        if (dst == null) {
          finish("Destino protegido ou indisponível.");
          return;
        }
        moved = Stock.move(bag, dst, type, need);
      } else {
        if (!close(p, v, now)) return;
        moved = Stock.move(bag, p.getInventory(), type, need);
      }
      if (moved > 0) Gesture.show(v, Gesture.OFFER);
      delivered += moved;
      if (delivered == order.amount()) complete("Entrega conferida.");
      else if (moved == 0) finish("Destino cheio. O restante ficou comigo.");
      return;
    }
    if (!order.field() && !emptySource && shop.pos(ORIGEM) != null) {
      stage = "Conferindo o estoque";
      if (!approach(v, shop.pos(ORIGEM), now, false)) return;
      var bin = shop.bin(p, v, ORIGEM);
      if (bin == null) {
        finish("Estoque protegido ou indisponível.");
        return;
      }
      if (Stock.move(bin, bag, type, need) > 0) {
        waitingSince = -1;
        return;
      }
      if (bin.countItem(type) > 0) {
        finish("Falta espaço na mochila.");
        return;
      }
      emptySource = true;
    }
    var mark =
        switch (order.goods()) {
          case LOG -> CORTE;
          case COBBLE -> PEDREIRA;
          case CARROT -> HORTA;
          default -> null;
        };
    if (mark == null || shop.pos(mark) == null || !VillageMind.options.harvest()) {
      if (!order.field() && shop.pos(ORIGEM) != null) {
        emptySource = false;
        awaitSupply(p, v, type, now);
      } else finish("Faltam recursos na área autorizada.");
      return;
    }
    gather(p, v, shop, now, mark, type, need);
  }

  void gather(
      ServerPlayer p,
      Villager v,
      Workshop shop,
      long now,
      Workshop.Mark mark,
      Item type,
      int need) {
    var bag = v.getInventory();
    var w = p.level();
    if (mark == CORTE && shop.loggingPaused) {
      finish("Corte suspenso até identificar sua base.");
      return;
    }
    stage = "Coletando em " + mark;
    while (!drops.isEmpty() && !clearingAccess) {
      var entity = w.getEntity(drops.getFirst());
      if (!(entity instanceof ItemEntity drop) || drop.getItem().getItem() != type) {
        drops.removeFirst();
        pickupRetries = 0;
        continue;
      }
      if (!Work.withinReach(v, drop)) {
        stage = "Indo recolher o material";
        route.approach(v, drop, now);
        // The next requested log can be the ceiling above a fallen item.
        // Keep its UUID, clear just one authorized log and retry the pickup.
        if (columns
            && pickupRetries < 3
            && now - route.since >= 85
            && need > pendingLogs(w)
            && Work.tool(v, CORTE)
            && (project == null || !project.atCutLimit())
            && (!retrying || !deferred.isEmpty())) {
          route.release(v);
          route.failed = false;
          clearingAccess = true;
          pickupRetries++;
        }
        return;
      }
      route.release(v);
      pickupRetries = 0;
      if (Work.pickup(v, drop, type, need) == 0) finish("Sem espaço para coletar.");
      else if (project == null && mark == CORTE) loadingLogs = true;
      if (!drop.isAlive()) drops.removeFirst();
      return;
    }
    if (project != null && project.atCutLimit()) {
      finish("Limite de corte alcançado. Confira os itens no chão.");
      return;
    }
    if (!bag.canAddItem(new ItemStack(type))) {
      finish("Sem espaço para coletar.");
      return;
    }
    if (!Work.tool(v, mark)) {
      finish("Preciso da ferramenta adequada. Use /aldeao equipar.");
      return;
    }
    int side = mark == PEDREIRA ? 3 : 5;
    int area = side * side;
    int max = mark == CORTE ? 125 : area;
    // Experience reduces scouting time, never tool damage or breaking time.
    if (scouting == 0) {
      var journal = Journal.read(v);
      scouting =
          8
              + (project != null
                  ? Carpentry.rank(journal)
                  : Math.min(8, journal.skills.getOrDefault(order.action().name(), 0) / 4));
    }
    for (int n = 0; n < scouting; n++) {
      if (cursor >= max && !retrying) {
        retrying = true;
        firstRetriesLeft = columns ? deferred.size() : 0;
      }
      if (retrying && deferred.isEmpty()) {
        if (clearingAccess) {
          clearingAccess = false;
          return;
        }
        if (loadingLogs && bag.countItem(type) > 0) return;
        finish("Área examinada. Faltou material acessível.");
        return;
      }
      int index = retrying ? deferred.getFirst() : cursor;
      if (index >= max) {
        finish("Marca alterada durante a coleta.");
        return;
      }
      int height = columns ? index % 5 : index / area;
      int k = columns ? COLUMN_ORDER[index / 5] : (index + area / 2) % area;
      var at = shop.pos(mark).offset(k % side - side / 2, height, k / side - side / 2);
      if (!Work.match(w, at, mark) || !shop.permits(p, v, mark, at)) {
        advanceCursor(false);
        if (seekingBlock) route.release(v);
        seekingBlock = false;
        ready = 0;
        continue;
      }
      // A skipped trunk can strand the next drop on top of a solid column.
      // Revisit the base before felling the upper section, even after a reload.
      if (columns && height > 0 && lowerLog(w, at, height)) {
        bypass(v);
        continue;
      }
      seekingBlock = true;
      if (!approach(v, at, now, false)) {
        ready = 0;
        if (!done && (route.failed || route.waypoint == null && now - route.since >= 65)) bypass(v);
        return;
      }
      if (ready == 0) {
        var state = w.getBlockState(at);
        ready =
            now
                + Math.max(
                    5,
                    (long)
                        Math.ceil(
                            30
                                * state.getDestroySpeed(w, at)
                                / Math.max(1, v.getOffhandItem().getDestroySpeed(state))));
        v.swing(
            net.minecraft.world.InteractionHand.OFF_HAND,
            net.minecraft.world.item.component.SwingAnimation.DEFAULT,
            true);
        return;
      }
      if (now < ready) return;
      drops.addAll(Work.harvest(p, v, shop, at, mark));
      clearingAccess = false;
      if (project != null && !w.getBlockState(at).is(Blocks.OAK_LOG)) project.felled++;
      ready = 0;
      seekingBlock = false;
      advanceCursor(false);
      return;
    }
  }

  private int pendingLogs(ServerLevel level) {
    int count = 0;
    for (UUID id : drops) {
      if (level.getEntity(id) instanceof ItemEntity item && item.getItem().is(Items.OAK_LOG))
        count += item.getItem().getCount();
    }
    return count;
  }

  private static boolean lowerLog(ServerLevel level, BlockPos at, int height) {
    for (int down = 1; down <= height; down++) {
      if (level.getBlockState(at.below(down)).is(Blocks.OAK_LOG)) return true;
    }
    return false;
  }

  void craft(ServerPlayer p, Villager v, Workshop shop, long now) {
    var bag = v.getInventory();
    var plan = Work.ToolPlan.of(order.goods());
    if (crafted) {
      if (!close(p, v, now)) return;
      if (Stock.move(bag, p.getInventory(), plan.product, 1) == 1) {
        Gesture.show(v, Gesture.OFFER);
        delivered = 1;
        complete("Ferramenta fabricada e entregue.");
      } else finish("Não consegui entregar a ferramenta.");
      return;
    }
    if (shop.pos(BANCADA) == null) {
      finish("Preciso de uma bancada marcada.");
      return;
    }
    if (bag.countItem(plan.product) > 0) {
      finish("Já carrego uma ferramenta desse tipo.");
      return;
    }
    if (bag.countItem(Items.COBBLESTONE) < plan.stone) {
      obtain(p, v, shop, Items.COBBLESTONE, plan.stone - bag.countItem(Items.COBBLESTONE), now);
      return;
    }
    if (bag.countItem(Items.STICK) < 2) {
      obtain(p, v, shop, Items.STICK, 2 - bag.countItem(Items.STICK), now);
      return;
    }
    stage = "Na bancada";
    if (!approach(v, shop.pos(BANCADA), now, false)) return;
    crafted = Work.craft(p, v, shop, plan);
    if (crafted) Gesture.show(v, Gesture.CRAFT);
    if (!crafted) finish("Bancada, receita ou espaço indisponível.");
  }

  void plant(ServerPlayer p, Villager v, Workshop shop, long now) {
    var center = shop.pos(HORTA);
    var w = p.level();
    if (center == null || !VillageMind.options.harvest()) {
      finish("Horta indisponível.");
      return;
    }
    while (cursor < 25) {
      var at = center.offset(cursor % 5 - 2, 0, cursor / 5 - 2);
      if (!w.isLoaded(at)
          || !w.getBlockState(at).isAir()
          || w.getBlockState(at.below()).getBlock() != Blocks.FARMLAND) {
        cursor++;
        continue;
      }
      if (v.getInventory().countItem(Items.WHEAT_SEEDS) == 0) {
        obtain(p, v, shop, Items.WHEAT_SEEDS, 1, now);
        return;
      }
      stage = "Plantando trigo";
      if (!approach(v, at, now, false)) return;
      if (Work.place(p, v, shop, at, true)) placed++;
      else {
        finish("Plantio impedido no canteiro.");
        return;
      }
      cursor++;
      return;
    }
    if (placed > 0) complete("Plantio conferido.");
    else finish("Não encontrei terra arada livre.");
  }

  void build(ServerPlayer p, Villager v, Workshop shop, long now) {
    var site = BuildSite.inspect(p, v, shop, false);
    if (site.problem() != null) {
      finish(site.problem());
      return;
    }
    if (site.missing() == 0) {
      complete("Estrutura conferida no terreno.");
      return;
    }
    if (v.getInventory().countItem(Items.OAK_PLANKS) == 0) {
      obtain(p, v, shop, Items.OAK_PLANKS, site.missing(), now);
      return;
    }
    placeNext(p, v, shop, now, site);
  }

  void placeNext(ServerPlayer p, Villager v, Workshop shop, long now, BuildSite site) {
    stage = "Construindo · faltam " + site.missing();
    if (!approach(v, site.first(), now, true)) return;
    if (Work.place(p, v, shop, site.first(), false)) placed++;
    else finish("Posição protegida ou ocupada.");
  }
}
