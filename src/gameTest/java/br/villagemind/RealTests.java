package br.villagemind;

import static br.villagemind.Workshop.Mark.*;

import java.nio.file.*;
import java.util.*;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.*;

public class RealTests {
  record Scene(ServerLevel w, ServerPlayer p, Villager v, Workshop shop, BlockPos barrel) {
    void mark(Workshop.Mark m, BlockPos pos) {
      shop.marks.put(m, pos.asLong());
      shop.save(v);
    }

    void select() {
      p.setShiftKeyDown(true);
      UseEntityCallback.EVENT.invoker().interact(p, w, InteractionHand.MAIN_HAND, v, null);
    }

    void command(String text) {
      var server = w.getServer();
      server
          .getCommands()
          .performPrefixedCommand(
              server
                  .createCommandSourceStack()
                  .withEntity(p)
                  .withPosition(p.position())
                  .withLevel(w),
              "aldeao " + text);
    }

    Job job(String text) {
      return new Job(p.getUUID(), Order.parse(text), w.getGameTime());
    }

    void step(Job job) {
      job.step(p, v, shop, w.getGameTime());
    }

    Container bin() {
      return (Container) w.getBlockEntity(barrel);
    }
  }

  Scene scene(GameTestHelper h) {
    var w = h.getLevel();
    h.setTime(1000);
    w.updateSkyBrightness();
    for (int x = 0; x < 11; x++) for (int z = 0; z < 10; z++) h.setBlock(x, 1, z, Blocks.STONE);
    var v = h.spawn(EntityTypes.VILLAGER, 1, 2, 1);
    var p = h.makeMockServerPlayerInLevel();
    p.snapTo(v.position().add(.7, 0, 0));
    p.getAbilities().mayBuild = true;
    var shop = new Workshop();
    shop.owner = p.getUUID();
    shop.dimension = w.dimension().identifier().toString();
    var at = h.absolutePos(new BlockPos(1, 2, 2));
    w.setBlockAndUpdate(at, Blocks.BARREL.defaultBlockState());
    var s = new Scene(w, p, v, shop, at);
    s.mark(ORIGEM, at);
    return s;
  }

  @GameTest
  public void greetingCue(GameTestHelper h) {
    var s = scene(h);
    s.select();
    s.command("falar oi");
    long now = s.w.getGameTime();
    long signal = Gesture.read(s.v);
    h.assertTrue(
        Gesture.active(signal, now) == Gesture.GREET
            && Gesture.active(signal, now + 22) == Gesture.IDLE,
        "aceno temporário por diálogo");
    s.v.getBrain().setMemory(MemoryModuleType.HURT_BY, s.w.damageSources().generic());
    Gesture.show(s.v, Gesture.TEACH);
    h.assertTrue(Gesture.read(s.v) == signal, "perigo impede nova aula");
    h.succeed();
  }

  @GameTest
  public void pace(GameTestHelper h) {
    var s = scene(h);
    var job = s.job("venha comigo");
    var start = s.v.position();
    s.p.snapTo(start.add(6, 0, 0));
    s.step(job);
    var brain = s.v.getBrain();
    float walk = brain.getMemory(MemoryModuleType.WALK_TARGET).orElseThrow().getSpeedModifier();
    s.p.setSprinting(true);
    s.step(job);
    float run = brain.getMemory(MemoryModuleType.WALK_TARGET).orElseThrow().getSpeedModifier();
    s.p.snapTo(start.add(4, 0, 0));
    s.step(job);
    float slow = brain.getMemory(MemoryModuleType.WALK_TARGET).orElseThrow().getSpeedModifier();
    h.assertTrue(slow < walk && walk < run, "ritmo de aproximação e corrida");
    h.assertTrue(s.v.getLookControl().isLookingAtTarget(), "olhar durante a aproximação");
    s.p.snapTo(start.add(2, 0, 0));
    s.step(job);
    h.assertTrue(
        !brain.hasMemoryValue(MemoryModuleType.WALK_TARGET)
            && s.v.getLookControl().isLookingAtTarget()
            && start.equals(s.v.position()),
        "parada, olhar e posição preservada");
    h.succeed();
  }

  @GameTest(maxTicks = 350)
  public void walkingTogether(GameTestHelper h) {
    var s = scene(h);
    var job = s.job("venha comigo");
    var start = s.v.position();
    s.p.snapTo(start.add(6, 0, 5));
    s.p.setSprinting(true);
    var last = new net.minecraft.world.phys.Vec3[] {start};
    h.onEachTick(
        () -> {
          h.assertTrue(s.v.position().distanceToSqr(last[0]) < 2.25, "deslocamento contínuo");
          last[0] = s.v.position();
          if (h.getTick() % 5 == 0) s.step(job);
        });
    h.succeedWhen(
        () ->
            h.assertTrue(
                s.v.position().distanceToSqr(start) > 22
                    && s.v.closerThan(s.p, 3)
                    && job.stage.equals("Ao seu lado"),
                "chegada por navegação: " + job.stage));
  }

  @GameTest
  public void placementCue(GameTestHelper h) {
    var s = scene(h);
    var at = s.barrel.east();
    s.mark(OBRA, at);
    s.v.getInventory().setItem(0, new ItemStack(Items.OAK_PLANKS, 1));
    var target = at;
    s.w.setBlockAndUpdate(target, Blocks.STONE.defaultBlockState());
    h.assertTrue(
        !Work.place(s.p, s.v, s.shop, target, false) && Gesture.read(s.v) == 0,
        "sem gesto ao falhar");
    s.w.setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
    h.assertTrue(
        Work.place(s.p, s.v, s.shop, target, false)
            && Gesture.active(Gesture.read(s.v), s.w.getGameTime()) == Gesture.PLACE
            && s.v.getInventory().isEmpty(),
        "gesto só após consumir tábua e colocar bloco");
    h.succeed();
  }

  @GameTest
  public void incident(GameTestHelper h) {
    var s = scene(h);
    var peer = h.spawn(EntityTypes.VILLAGER, 2, 2, 1);
    var now = s.w.getGameTime();
    var id = UUID.randomUUID();
    var dead = UUID.randomUUID();
    var observed =
        new Journal.Fact(
            id,
            Journal.Kind.DEATH,
            null,
            dead,
            "João",
            s.v.getUUID(),
            s.v.getUUID(),
            now,
            "praça",
            100,
            90,
            0);
    var source =
        new Journal.Fact(
            id,
            Journal.Kind.DEATH,
            s.p.getUUID(),
            dead,
            "João",
            peer.getUUID(),
            peer.getUUID(),
            now,
            "praça",
            100,
            90,
            0);
    var wife = Journal.read(s.v);
    wife.partners.put(dead, "João");
    wife.accept(observed, s.v.getUUID(), now);
    wife.save(s.v);
    var witness = Journal.read(peer);
    witness.accept(source, peer.getUUID(), now);
    witness.save(peer);
    s.v.gossip(s.w, peer, 5000);
    var result = Journal.read(s.v);
    var message = Conversation.news(result, s.p.getUUID());
    h.assertTrue(
        result.events.size() == 1
            && message.contains("Vi a morte")
            && message.contains("Disseram")
            && result.bond(s.p.getUUID()).resentment > 0,
        "distinção entre visão e relato " + message);
    h.succeed();
  }

  @GameTest(maxTicks = 700)
  public void initiative(GameTestHelper h) {
    var s = scene(h);
    // Keep the receiver in place so its own walk cannot satisfy the distance check.
    // Isolate this household from concurrent GameTests with other hungry villagers.
    for (int x = 0; x <= 10; x++)
      for (int z = 0; z <= 9; z++)
        if (x == 0 || x == 10 || z == 0 || z == 9)
          for (int y = 2; y <= 4; y++) h.setBlock(x, y, z, Blocks.GLASS);
    s.p.snapTo(s.v.position().add(1, 0, 4));
    var peer = h.spawn(EntityTypes.VILLAGER, 7, 2, 1);
    peer.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
    var j = Journal.read(s.v);
    Journal.link(j.children, peer);
    j.save(s.v);
    s.v.getInventory().addItem(new ItemStack(Items.BREAD, 5));
    var start = s.v.position();
    var state = VillageMind.state(s.p);
    boolean[] visited = {false};
    h.onEachTick(
        () -> {
          if (!state.community.status(s.v).isEmpty() && s.v.distanceToSqr(start) > 1)
            visited[0] = true;
        });
    h.succeedWhen(
        () ->
            h.assertTrue(
                visited[0]
                    && peer.getInventory().countItem(Items.BREAD) == 1
                    && s.v.getInventory().countItem(Items.BREAD) == 4
                    && Journal.read(s.v).events.stream()
                        .anyMatch(e -> e.kind() == Journal.Kind.SHARED),
                "visita autônoma e partilha "
                    + visited[0]
                    + " "
                    + state.community.status(s.v)
                    + " "
                    + s.v.getBrain().getActiveNonCoreActivity()
                    + " distância="
                    + s.v.distanceTo(peer)
                    + " pão="
                    + peer.getInventory().countItem(Items.BREAD)
                    + " doador="
                    + s.v.getInventory().countItem(Items.BREAD)));
  }

  @GameTest
  public void dangerVisit(GameTestHelper h) {
    var s = scene(h);
    var peer = h.spawn(EntityTypes.VILLAGER, 6, 2, 1);
    var j = Journal.read(s.v);
    Journal.link(j.children, peer);
    j.save(s.v);
    s.v.getInventory().addItem(new ItemStack(Items.BREAD, 5));
    var state = VillageMind.state(s.p);
    var social = new Community();
    var now = s.w.getGameTime();
    social.consider(state, s.v, now);
    h.assertTrue(
        !social.status(s.v).isEmpty(),
        "escolha de visita " + s.v.getBrain().getActiveNonCoreActivity());
    s.v.getBrain().setMemory(MemoryModuleType.HURT_BY, s.w.damageSources().generic());
    social.tick(state, now + 10, Long.MAX_VALUE);
    h.assertTrue(
        social.status(s.v).isEmpty() && peer.getInventory().countItem(Items.BREAD) == 0,
        "perigo impede visita");
    h.succeed();
  }

  @GameTest
  public void support(GameTestHelper h) {
    var s = scene(h);
    var peer = h.spawn(EntityTypes.VILLAGER, 2, 2, 1);
    var now = s.w.getGameTime();
    var dead = UUID.randomUUID();
    var fact =
        new Journal.Fact(
            UUID.randomUUID(),
            Journal.Kind.DEATH,
            null,
            dead,
            "João",
            s.v.getUUID(),
            s.v.getUUID(),
            now,
            "vila",
            100,
            90,
            0);
    var j = Journal.read(s.v);
    Journal.link(j.children, peer);
    j.partners.put(dead, "João");
    j.accept(fact, s.v.getUUID(), now);
    j.save(s.v);
    var son = Journal.read(peer);
    son.parents.put(dead, "João");
    son.save(peer);
    var state = VillageMind.state(s.p);
    var social = new Community();
    social.consider(state, s.v, now);
    social.tick(state, now + 1, Long.MAX_VALUE);
    h.assertTrue(Journal.read(peer).grief(now + 1).isPresent(), "familiar recebeu o relato");
    h.assertTrue(
        Journal.read(s.v).bond(peer.getUUID()).reported.equals(fact.id()), "entrega registrada");
    h.succeed();
  }

  @GameTest
  public void refilling(GameTestHelper h) {
    var s = scene(h);
    var job = s.job("pegue 20 pedras");
    long now = s.w.getGameTime();
    s.step(job);
    h.assertTrue(!job.done && job.waitingSince == now, "aguarda estoque");
    job.persist(s.v);
    var resumed = Job.load(Journal.target(s.v).getAttached(Job.KEY));
    s.bin().setItem(0, new ItemStack(Items.STONE, 31));
    s.step(resumed);
    h.assertTrue(s.bin().countItem(Items.STONE) == 31, "não consulta a cada tick");
    resumed.step(s.p, s.v, s.shop, now + 60);
    resumed.step(s.p, s.v, s.shop, now + 65);
    h.assertTrue(
        resumed.success
            && s.p.getInventory().countItem(Items.STONE) == 20
            && s.bin().countItem(Items.STONE) == 11,
        "retomada com estoque real");
    h.succeed();
  }

  @GameTest
  public void timeout(GameTestHelper h) {
    var s = scene(h);
    var job = s.job("pegue 30 pedras");
    s.step(job);
    job.step(s.p, s.v, s.shop, s.w.getGameTime() + 1200);
    h.assertTrue(
        job.done && !job.success && job.delivered == 0 && job.stage.contains("tempo"),
        "espera limitada");
    h.succeed();
  }

  @GameTest
  public void exclusion(GameTestHelper h) {
    var s = scene(h);
    var at = s.barrel;
    s.mark(CORTE, at);
    s.w.setBlockAndUpdate(at, Blocks.OAK_LOG.defaultBlockState());
    s.v.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_AXE));
    s.select();
    s.command("falar Não corte as árvores perto da minha base");
    var paused = Workshop.get(s.v);
    h.assertTrue(
        paused.loggingPaused && Work.harvest(s.p, s.v, paused, at, CORTE).isEmpty(),
        "pausa imediata");
    var stranger = h.makeMockServerPlayerInLevel();
    paused.protect(stranger, s.v, true);
    h.assertTrue(paused.protectedBase == null, "terceiro não define o local");
    paused.protect(s.p, s.v, true);
    var saved = Workshop.get(s.v);
    h.assertTrue(
        !saved.loggingPaused
            && saved.protectedTree(s.p.blockPosition().east(12))
            && !saved.protectedTree(s.p.blockPosition().east(13)),
        "raio persistente");
    h.assertTrue(
        Work.harvest(s.p, s.v, saved, at, CORTE).isEmpty()
            && s.w.getBlockState(at).getBlock() == Blocks.OAK_LOG,
        "não quebrar perto da base");
    h.succeed();
  }

  @GameTest(maxTicks = 700)
  public void detour(GameTestHelper h) {
    var s = scene(h);
    var center = h.absolutePos(new BlockPos(4, 2, 3));
    s.mark(CORTE, center);
    for (int x = -1; x <= 1; x++)
      for (int y = 0; y <= 1; y++)
        for (int z = -1; z <= 1; z++)
          s.w.setBlockAndUpdate(center.offset(x, y, z), Blocks.GLASS.defaultBlockState());
    s.w.setBlockAndUpdate(center, Blocks.OAK_LOG.defaultBlockState());
    var spare = center.offset(-2, 0, 0);
    s.w.setBlockAndUpdate(spare, Blocks.OAK_LOG.defaultBlockState());
    s.v.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_AXE));
    s.select();
    s.command("falar corte 1 tora de carvalho");
    h.succeedWhen(
        () ->
            h.assertTrue(
                s.p.getInventory().countItem(Items.OAK_LOG) == 1
                    && s.w.getBlockState(spare).isAir()
                    && s.w.getBlockState(center).getBlock() == Blocks.OAK_LOG
                    && Journal.read(s.v).lastJob.contains("desvios"),
                "rota alternativa " + Journal.read(s.v).lastJob));
  }

  @GameTest
  public void betrayal(GameTestHelper h) {
    var s = scene(h);
    s.select();
    s.command("falar pegue 3 pedras");
    h.assertTrue(Journal.target(s.v).hasAttached(Job.KEY), "pedido antes do dano");
    s.v.hurtServer(s.w, s.w.damageSources().playerAttack(s.p), 2);
    var j = Journal.read(s.v);
    h.assertTrue(
        !Journal.target(s.v).hasAttached(Job.KEY)
            && j.bond(s.p.getUUID()).resentment > 0
            && j.outcome(s.p.getUUID()).contains("machucou")
            && j.jobs == 0,
        "fim do acordo após agressão");
    h.succeed();
  }

  @GameTest
  public void displacedStock(GameTestHelper h) {
    var s = scene(h);
    var job = s.job("pegue 6 pedras");
    s.step(job);
    s.w.setBlockAndUpdate(s.barrel, Blocks.STONE.defaultBlockState());
    job.step(s.p, s.v, s.shop, s.w.getGameTime() + 60);
    h.assertTrue(
        job.done && !job.success && job.delivered == 0, "origem substituída durante espera");
    h.succeed();
  }

  @GameTest
  public void retry(GameTestHelper h) {
    var s = scene(h);
    var pos = s.barrel;
    s.mark(CORTE, pos);
    s.w.setBlockAndUpdate(pos, Blocks.OAK_LOG.defaultBlockState());
    s.v.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_AXE));
    var job = s.job("corte 1 tora de carvalho");
    job.seekingBlock = true;
    job.route.failed = true;
    s.step(job);
    job.persist(s.v);
    job = Job.load(Journal.target(s.v).getAttached(Job.KEY));
    for (int i = 0; i < 30 && !job.done; i++)
      job.step(s.p, s.v, s.shop, s.w.getGameTime() + i * 20);
    h.assertTrue(
        job.success
            && job.bypassed == 1
            && job.retrying
            && s.p.getInventory().countItem(Items.OAK_LOG) == 1,
        "revisita de ponto reaberto " + job.progress());
    h.succeed();
  }

  @GameTest(maxTicks = 320)
  public void landing(GameTestHelper h) {
    var s = scene(h);
    var ledge = h.absolutePos(new BlockPos(5, 2, 3));
    s.w.setBlockAndUpdate(ledge, Blocks.STONE.defaultBlockState());
    var drop =
        new ItemEntity(
            s.w,
            ledge.getX() + .5,
            ledge.getY() + 1,
            ledge.getZ() + .5,
            new ItemStack(Items.OAK_LOG));
    drop.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
    s.w.addFreshEntity(drop);
    var route = new Route();
    h.assertTrue(Work.pickup(s.v, drop, Items.OAK_LOG, 1) == 0, "não coletar à distância");
    h.runAtTickTime(
        4,
        () -> {
          long now = s.w.getGameTime();
          route.approach(s.v, drop, now - 40);
          route.approach(s.v, drop, now);
          h.assertTrue(
              route.waypoint != null
                  && !route.waypoint.equals(drop.blockPosition())
                  && route.waypoint.closerThan(drop.blockPosition(), 2.25),
              "escolha de célula lateral "
                  + route.waypoint
                  + " alvo "
                  + drop.blockPosition()
                  + " solo "
                  + s.v.onGround());
        });
    h.succeedWhen(
        () -> {
          h.assertTrue(h.getTick() > 4, "aguardar o primeiro caminho");
          if (Work.pickup(s.v, drop, Items.OAK_LOG, 1) == 0)
            route.approach(s.v, drop, s.w.getGameTime());
          h.assertTrue(
              !drop.isAlive() && s.v.getInventory().countItem(Items.OAK_LOG) == 1,
              "coleta lateral efetiva");
        });
  }

  @GameTest
  public void legacy(GameTestHelper h) throws Exception {
    var w = h.getLevel();
    var v = EntityTypes.VILLAGER.create(w, EntitySpawnReason.LOAD);
    try (var input = RealTests.class.getResourceAsStream("/fixture/villager-030.nbt")) {
      if (input == null) throw new IllegalStateException("Falta a entidade de teste 0.3");
      v.load(
          TagValueInput.create(
              ProblemReporter.DISCARDING,
              w.registryAccess(),
              NbtIo.readCompressed(input, NbtAccounter.defaultQuota())));
    }
    var j = Journal.read(v);
    var job = Job.load(Journal.target(v).getAttached(Job.KEY));
    h.assertTrue(
        j.bond(new UUID(91, 15)).trust == 37
            && j.outcomes.isEmpty()
            && job.deferred.isEmpty()
            && job.waitingSince == -1
            && job.delivered == 2
            && v.getInventory().countItem(Items.STONE) == 4,
        "dados reais da versão anterior");
    h.succeed();
  }

  @GameTest
  public void clarify(GameTestHelper h) {
    var s = scene(h);
    s.select();
    s.command("falar Você consegue me trazer uma pilha de madeiras, por favor?");
    var state = VillageMind.state(s.p);
    var talk = state.talks.get(s.p.getUUID());
    h.assertTrue(
        talk.pending != null && talk.pending.amount() == 64 && !state.active.containsKey(s.v),
        "aguarda material");
    h.runAtTickTime(
        10,
        () -> {
          s.command("falar toras de carvalho por favor");
          var job = state.active.get(s.v);
          h.assertTrue(
              job != null && job.order.goods() == Order.Goods.LOG && job.order.amount() == 64,
              "retém quantidade e esclarece material");
          s.command("cancelar");
          h.succeed();
        });
  }

  @GameTest
  public void gift(GameTestHelper h) {
    var s = scene(h);
    s.select();
    s.p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD, 3));
    s.command("falar te trouxe um presente");
    h.assertTrue(
        s.p.getMainHandItem().getCount() == 2
            && s.v.getInventory().countItem(Items.BREAD) == 1
            && Journal.read(s.v).bond(s.p.getUUID()).friend(),
        "pão e amizade");
    h.succeed();
  }

  @GameTest(maxTicks = 600)
  public void route(GameTestHelper h) {
    var s = scene(h);
    var pos = h.absolutePos(new BlockPos(8, 2, 2));
    s.w.setBlockAndUpdate(pos, Blocks.BARREL.defaultBlockState());
    s.mark(ORIGEM, pos);
    var bin = (Container) s.w.getBlockEntity(pos);
    bin.setItem(0, new ItemStack(Items.OAK_LOG, 64));
    bin.setItem(1, new ItemStack(Items.OAK_LOG, 7));
    var start = s.v.position();
    double[] max = {0};
    s.select();
    s.command("falar pegue 64 toras de carvalho");
    h.onEachTick(() -> max[0] = Math.max(max[0], s.v.position().distanceTo(start)));
    h.succeedWhen(
        () -> {
          h.assertTrue(
              s.p.getInventory().countItem(Items.OAK_LOG) == 64
                  && bin.countItem(Items.OAK_LOG) == 7
                  && max[0] > 3
                  && Journal.read(s.v).jobs == 1,
              "percurso e entrega: " + Journal.read(s.v).lastJob);
        });
  }

  @GameTest(maxTicks = 12050)
  public void harvestToDelivery(GameTestHelper h) {
    var s = scene(h);
    var center = h.absolutePos(new BlockPos(6, 2, 5));
    var stand = new ArrayList<BlockPos>();
    // Four layers around a walkable center, with walk lanes outside the perimeter.
    for (int y = 0; y < 4; y++)
      for (int z = -2; z <= 2; z++)
        for (int x = -2; x <= 2; x++) {
          if (Math.abs(x) != 2 && Math.abs(z) != 2) continue;
          var pos = center.offset(x, y, z);
          stand.add(pos);
          s.w.setBlockAndUpdate(pos, Blocks.OAK_LOG.defaultBlockState());
        }
    var outside = center.offset(3, 0, 0);
    s.w.setBlockAndUpdate(outside, Blocks.OAK_LOG.defaultBlockState());
    s.mark(CORTE, center);
    s.v.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_AXE));
    h.assertTrue(
        s.p.getInventory().countItem(Items.OAK_LOG) == 0
            && s.v.getInventory().countItem(Items.OAK_LOG) == 0
            && s.bin().countItem(Items.OAK_LOG) == 0,
        "sem toras iniciais em inventários");
    var start = s.v.position();
    double[] max = {0};
    s.select();
    s.command("falar pegue 64 toras de carvalho");
    h.assertTrue(Journal.target(s.v).hasAttached(Job.KEY), "pedido de corte aceito");
    h.onEachTick(() -> max[0] = Math.max(max[0], s.v.position().distanceTo(start)));
    h.succeedWhen(
        () -> {
          int delivered = s.p.getInventory().countItem(Items.OAK_LOG);
          int onTree =
              (int) stand.stream().filter(pos -> s.w.getBlockState(pos).is(Blocks.OAK_LOG)).count();
          var j = Journal.read(s.v);
          h.assertTrue(
              delivered == 64
                  && onTree == stand.size() - 64
                  && s.v.getInventory().countItem(Items.OAK_LOG) == 0
                  && s.bin().countItem(Items.OAK_LOG) == 0
                  && s.w.getBlockState(outside).is(Blocks.OAK_LOG)
                  && s.v.getOffhandItem().getDamageValue() == 64
                  && max[0] > 3
                  && !Journal.target(s.v).hasAttached(Job.KEY)
                  && j.jobs == 1,
              "do corte à entrega: "
                  + delivered
                  + " entregues, "
                  + onTree
                  + " blocos restantes, alcance "
                  + max[0]
                  + "; "
                  + j.lastJob);
        });
  }

  @GameTest
  public void deposit(GameTestHelper h) {
    var s = scene(h);
    var dst = s.barrel.east();
    s.w.setBlockAndUpdate(dst, Blocks.BARREL.defaultBlockState());
    s.mark(DESTINO, dst);
    s.bin().setItem(0, new ItemStack(Items.STONE, 41));
    var j = s.job("coloque 32 pedras naquele baú");
    s.step(j);
    s.step(j);
    h.assertTrue(
        j.success
            && s.bin().countItem(Items.STONE) == 9
            && ((Container) s.w.getBlockEntity(dst)).countItem(Items.STONE) == 32,
        "depósito");
    h.succeed();
  }

  @GameTest
  public void stock(GameTestHelper h) {
    var a = new SimpleContainer(10);
    var b = new SimpleContainer(1);
    for (int i = 0; i < 10; i++) a.setItem(i, new ItemStack(Items.STONE, 64));
    b.setItem(0, new ItemStack(Items.STONE, 60));
    h.assertTrue(
        Stock.move(a, b, Items.STONE, 512) == 4
            && a.countItem(Items.STONE) == 636
            && b.countItem(Items.STONE) == 64
            && Stock.move(a, a, Items.STONE, 1) == 0,
        "conservação");
    h.succeed();
  }

  @GameTest
  public void craft(GameTestHelper h) {
    var s = scene(h);
    var at = s.barrel.east();
    s.mark(BANCADA, at);
    s.w.setBlockAndUpdate(at, Blocks.CRAFTING_TABLE.defaultBlockState());
    s.bin().setItem(0, new ItemStack(Items.COBBLESTONE, 3));
    s.bin().setItem(1, new ItemStack(Items.STICK, 2));
    var j = s.job("fabrique uma picareta de pedra");
    for (int i = 0; i < 4; i++) s.step(j);
    h.assertTrue(
        j.success
            && s.bin().isEmpty()
            && s.v.getInventory().isEmpty()
            && s.p.getInventory().countItem(Items.STONE_PICKAXE) == 1,
        "fabricação real " + j.progress());
    h.succeed();
  }

  @GameTest
  public void tools(GameTestHelper h) {
    var s = scene(h);
    var at = s.barrel.east();
    s.mark(BANCADA, at);
    s.w.setBlockAndUpdate(at, Blocks.CRAFTING_TABLE.defaultBlockState());
    var names = List.of("um machado", "uma enxada", "uma pá");
    var products = List.of(Items.STONE_AXE, Items.STONE_HOE, Items.STONE_SHOVEL);
    s.bin().setItem(0, new ItemStack(Items.COBBLESTONE, 6));
    s.bin().setItem(1, new ItemStack(Items.STICK, 6));
    for (int i = 0; i < 3; i++) {
      var j = s.job("fabrique " + names.get(i) + " de pedra");
      for (int k = 0; k < 4; k++) s.step(j);
      h.assertTrue(
          j.success && s.p.getInventory().countItem(products.get(i)) == 1,
          "receita " + names.get(i) + " " + j.progress());
    }
    h.assertTrue(s.bin().isEmpty() && s.v.getInventory().isEmpty(), "consumo de ingredientes");
    h.succeed();
  }

  @GameTest
  public void mutualAid(GameTestHelper h) {
    var s = scene(h);
    var parent = h.spawn(EntityTypes.VILLAGER, 2, 2, 1);
    var j = Journal.read(parent);
    Journal.link(j.children, s.v);
    j.save(parent);
    parent.getInventory().addItem(new ItemStack(Items.BREAD, 5));
    s.job("pegue 3 pedras").persist(parent);
    Journal.meet(s.v, parent, 4000);
    h.assertTrue(
        s.v.getInventory().countItem(Items.BREAD) == 0
            && parent.getInventory().countItem(Items.BREAD) == 5,
        "sem partilha espontânea durante o serviço");
    Journal.target(parent).removeAttached(Job.KEY);
    s.v.gossip(s.w, parent, 5000);
    h.assertTrue(
        s.v.getInventory().countItem(Items.BREAD) == 1
            && parent.getInventory().countItem(Items.BREAD) == 4
            && Journal.read(s.v).bond(parent.getUUID()).gratitude > 0,
        "partilha voluntária");
    h.succeed();
  }

  @GameTest
  public void panel(GameTestHelper h) {
    var s = scene(h);
    s.select();
    var packet = Panel.packet(s.p, s.v, List.of("Olá, como você está?", "Estou bem."), null);
    var wire =
        new net.minecraft.network.RegistryFriendlyByteBuf(
            io.netty.buffer.Unpooled.buffer(), s.w.registryAccess());
    net.minecraft.server.dialog.MultiActionDialog dialog;
    try {
      var codec = net.minecraft.network.protocol.common.ClientboundShowDialogPacket.STREAM_CODEC;
      codec.encode(wire, packet);
      dialog = (net.minecraft.server.dialog.MultiActionDialog) codec.decode(wire).dialog().value();
      h.assertTrue(
          !wire.isReadable()
              && dialog.actions().size() == 8
              && dialog.common().inputs().size() == 1
              && dialog.common().body().size() == 4,
          "codificação do diálogo");
    } finally {
      wire.release();
    }
    var click =
        dialog
            .actions()
            .getFirst()
            .action()
            .orElseThrow()
            .createAction(
                Map.of(
                    "mensagem",
                    net.minecraft.server.dialog.action.Action.ValueGetter.of(
                        "te trouxe um presente")))
            .orElseThrow();
    var command = ((net.minecraft.network.chat.ClickEvent.RunCommand) click).command();
    h.assertTrue(
        command.equals("/aldeao responder te trouxe um presente"),
        "substituição do painel " + command);
    s.p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD, 1));
    s.command(command.substring("/aldeao ".length()));
    var talk = VillageMind.state(s.p).talks.get(s.p.getUUID());
    h.assertTrue(
        talk.chat(s.p, s.v, Journal.read(s.v), "lembra de mim?", s.w.getGameTime()).contains("pão"),
        "lembrança contextual");
    h.succeed();
  }

  @GameTest
  public void restart(GameTestHelper h) throws Exception {
    var file = Path.of("persisted-villager.nbt");
    var id = new UUID(91, 15);
    var w = h.getLevel();
    h.setTime(1000);
    w.updateSkyBrightness();
    if ("read".equals(System.getProperty("vm.phase"))) {
      var copy = EntityTypes.VILLAGER.create(w, EntitySpawnReason.LOAD);
      copy.load(
          TagValueInput.create(
              ProblemReporter.DISCARDING,
              w.registryAccess(),
              NbtIo.readCompressed(file, NbtAccounter.defaultQuota())));
      h.assertTrue(
          Journal.read(copy).bond(id).trust == 37
              && Journal.read(copy).outcome(id).equals("Retirei 2 de 6 pedras.")
              && Workshop.get(copy).protectedBase != null
              && copy.getInventory().countItem(Items.STONE) == 4
              && Job.load(Journal.target(copy).getAttached(Job.KEY)).delivered == 2,
          "memória, mochila e pedido após reinício");
      for (int batches : new int[] {0, 1, 12}) {
        var worker = EntityTypes.VILLAGER.create(w, EntitySpawnReason.LOAD);
        worker.load(
            TagValueInput.create(
                ProblemReporter.DISCARDING,
                w.registryAccess(),
                NbtIo.readCompressed(
                    Path.of("carpentry-" + batches + ".nbt"), NbtAccounter.defaultQuota())));
        var job = Job.load(Journal.target(worker).getAttached(Job.KEY));
        var journal = Journal.read(worker);
        h.assertTrue(
            job.project != null
                && job.boards == batches * 4
                && job.order.field()
                && journal.lessons == 1
                && journal.lastMentor.equals("Dora")
                && journal.practiceAtLesson == 0
                && worker.getInventory().countItem(Items.OAK_PLANKS) == 4 * batches
                && worker.getInventory().countItem(Items.OAK_LOG) == 12 - batches
                && Workshop.get(worker).pos(PROJETO) != null,
            "etapa de carpintaria " + batches);
      }
    } else {
      var s = scene(h);
      var j = Journal.read(s.v);
      j.bond(id).trust = 37;
      j.rememberWork(id, "Retirei 2 de 6 pedras.");
      j.rememberWork(new UUID(1, 3), "Entrega de outra pessoa.");
      s.shop.protectedBase = s.p.blockPosition().asLong();
      s.shop.save(s.v);
      j.save(s.v);
      s.v.getInventory().addItem(new ItemStack(Items.STONE, 4));
      var order = s.job("pegue 6 pedras");
      order.delivered = 2;
      order.persist(s.v);
      var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, w.registryAccess());
      s.v.saveWithoutId(out);
      NbtIo.writeCompressed(out.buildResult(), file);
      j.jobs++;
      j.save(s.v);
      Journal.target(s.v).setAttached(Journal.DATA, "corrupt");
      h.assertTrue(Journal.read(s.v).bond(id).trust == 37, "cópia de segurança");
      s.v.getInventory().clearContent();
      j.lessons = 1;
      j.lastMentor = "Dora";
      j.practiceAtLesson = 0;
      j.save(s.v);
      var desk = s.barrel.west();
      var saw = s.barrel.east();
      w.setBlockAndUpdate(desk, Workstations.desk.defaultBlockState());
      w.setBlockAndUpdate(saw, Sawmill.BLOCK.defaultBlockState());
      s.mark(PROJETO, desk);
      s.mark(SERRARIA, saw);
      s.mark(OBRA, h.absolutePos(new BlockPos(3, 2, 3)));
      s.bin().setItem(0, new ItemStack(Items.OAK_LOG, 12));
      var project = s.job("construa uma casa com a serraria e corte");
      long now = w.getGameTime();
      int snapshots = 0;
      for (int i = 0; i < 45 && snapshots < 3; i++) {
        project.step(s.p, s.v, s.shop, now + i * 40L);
        int batches = project.boards / 4;
        if (s.bin().isEmpty() && batches == new int[] {0, 1, 12}[snapshots]) {
          project.persist(s.v);
          var snapshot =
              TagValueOutput.createWithContext(ProblemReporter.DISCARDING, w.registryAccess());
          s.v.saveWithoutId(snapshot);
          NbtIo.writeCompressed(snapshot.buildResult(), Path.of("carpentry-" + batches + ".nbt"));
          snapshots++;
        }
      }
      h.assertTrue(snapshots == 3, "gravação da obra " + project.progress());
    }
    h.succeed();
  }

  @GameTest
  public void family(GameTestHelper h) throws Exception {
    var s = scene(h);
    var father = h.spawn(EntityTypes.VILLAGER, 2, 2, 1);
    var other = h.spawn(EntityTypes.VILLAGER, 0, 2, 0);
    other.snapTo(s.v.position().add(20, 0, 0));
    var method =
        VillagerMakeLove.class.getDeclaredMethod(
            "breed", ServerLevel.class, Villager.class, Villager.class);
    method.setAccessible(true);
    var child =
        (Villager)
            ((Optional<?>) method.invoke(new VillagerMakeLove(), s.w, s.v, father)).orElseThrow();
    h.assertTrue(
        Journal.read(child).parents.size() == 2
            && Journal.read(s.v).children.containsKey(child.getUUID()),
        "parentesco");
    father.hurtServer(s.w, s.w.damageSources().playerAttack(s.p), 1000);
    h.assertTrue(
        Journal.read(s.v).grief(s.w.getGameTime()).isPresent()
            && Journal.read(other).events.isEmpty(),
        "testemunha e distância");
    other.snapTo(s.v.position().add(.5, 0, .5));
    other.gossip(s.w, s.v, 5000);
    h.assertTrue(
        Journal.read(other).events.stream()
            .anyMatch(f -> f.hops() == 1 && f.source().equals(s.v.getUUID())),
        "rumor");
    h.succeed();
  }

  @GameTest
  public void deny(GameTestHelper h) {
    var s = scene(h);
    var at = s.barrel;
    s.w.setBlockAndUpdate(at, Blocks.OAK_LOG.defaultBlockState());
    s.mark(CORTE, at);
    s.v.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_AXE));
    s.shop.owner = UUID.randomUUID();
    h.assertTrue(
        Work.harvest(s.p, s.v, s.shop, at, CORTE).isEmpty()
            && s.w.getBlockState(at).getBlock() == Blocks.OAK_LOG,
        "responsável incorreto");
    s.shop.owner = s.p.getUUID();
    s.mark(CORTE, at.offset(3, 0, 0));
    h.assertTrue(Work.harvest(s.p, s.v, s.shop, at, CORTE).isEmpty(), "fora da área");
    s.mark(CORTE, at);
    var rules = s.w.getGameRules();
    boolean old = rules.get(GameRules.MOB_GRIEFING);
    try {
      rules.set(GameRules.MOB_GRIEFING, false, s.w.getServer());
      h.assertTrue(Work.harvest(s.p, s.v, s.shop, at, CORTE).isEmpty(), "gamerule");
    } finally {
      rules.set(GameRules.MOB_GRIEFING, old, s.w.getServer());
    }
    h.succeed();
  }

  @GameTest
  public void wood(GameTestHelper h) {
    harvest(h, true);
  }

  @GameTest
  public void stone(GameTestHelper h) {
    harvest(h, false);
  }

  void harvest(GameTestHelper h, boolean wood) {
    var s = scene(h);
    var pos = s.barrel;
    var mark = wood ? CORTE : PEDREIRA;
    s.mark(mark, pos);
    s.w.setBlockAndUpdate(pos, (wood ? Blocks.OAK_LOG : Blocks.STONE).defaultBlockState());
    h.assertTrue(Work.harvest(s.p, s.v, s.shop, pos, mark).isEmpty(), "ferramenta obrigatória");
    s.v.setItemSlot(
        EquipmentSlot.OFFHAND, new ItemStack(wood ? Items.IRON_AXE : Items.IRON_PICKAXE));
    var drops = Work.harvest(s.p, s.v, s.shop, pos, mark);
    h.assertTrue(
        !drops.isEmpty()
            && s.w.getBlockState(pos).isAir()
            && s.v.getOffhandItem().getDamageValue() == 1,
        "desgaste e quebra");
    var drop = (ItemEntity) s.w.getEntity(drops.getFirst());
    var material = wood ? Items.OAK_LOG : Items.COBBLESTONE;
    h.assertTrue(
        Work.pickup(s.v, drop, material, 1) == 1
            && s.v.getInventory().countItem(material) == 1
            && !drop.isAlive(),
        "coleta de drop");
    h.succeed();
  }

  @GameTest
  public void wheat(GameTestHelper h) {
    var s = scene(h);
    var at = s.barrel.east();
    s.w.setBlockAndUpdate(at.below(), Blocks.FARMLAND.defaultBlockState());
    s.mark(HORTA, at);
    s.bin().setItem(0, new ItemStack(Items.WHEAT_SEEDS, 2));
    var job = s.job("faça uma plantação de trigo");
    for (int i = 0; i < 3; i++) s.step(job);
    h.assertTrue(
        job.success
            && s.w.getBlockState(at).getBlock() == Blocks.WHEAT
            && s.bin().countItem(Items.WHEAT_SEEDS) == 1,
        "plantio: " + job.progress());
    h.succeed();
  }

  @GameTest
  public void carrots(GameTestHelper h) {
    var s = scene(h);
    var pos = s.barrel;
    s.w.setBlockAndUpdate(pos.below(), Blocks.FARMLAND.defaultBlockState());
    s.mark(HORTA, pos);
    var crop = (CropBlock) Blocks.CARROTS;
    s.w.setBlockAndUpdate(pos, crop.defaultBlockState());
    h.assertTrue(Work.harvest(s.p, s.v, s.shop, pos, HORTA).isEmpty(), "protege brotos");
    s.w.setBlockAndUpdate(pos, crop.getStateForAge(crop.getMaxAge()));
    var job = s.job("colha 1 cenoura");
    s.step(job);
    h.assertTrue(job.ready > 0 && s.w.getBlockState(pos).getBlock() == crop, "aguarda colheita");
    for (int i = 0; i < 3; i++)
      job.step(s.p, s.v, s.shop, job.ready == 0 ? s.w.getGameTime() + 10 : job.ready);
    h.assertTrue(
        job.success
            && s.p.getInventory().countItem(Items.CARROT) == 1
            && s.w.getBlockState(pos).isAir(),
        "cenoura entregue " + job.progress());
    h.succeed();
  }

  @GameTest
  public void equipment(GameTestHelper h) {
    var s = scene(h);
    s.select();
    s.p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
    s.command("equipar");
    h.assertTrue(
        s.p.getMainHandItem().isEmpty() && s.v.getOffhandItem().getItem() == Items.IRON_AXE,
        "ferramenta física");
    s.v.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_AXE));
    s.command("equipar");
    h.assertTrue(
        s.p.getMainHandItem().getItem() == Items.IRON_AXE
            && s.v.getOffhandItem().isEmpty()
            && s.v.getMainHandItem().getItem() == Items.DIAMOND_AXE,
        "não retirar exibição de troca");
    h.succeed();
  }

  @GameTest
  public void full(GameTestHelper h) {
    var s = scene(h);
    var at = s.barrel;
    s.mark(CORTE, at);
    s.w.setBlockAndUpdate(at, Blocks.OAK_LOG.defaultBlockState());
    for (int i = 0; i < s.v.getInventory().getContainerSize(); i++)
      s.v.getInventory().setItem(i, new ItemStack(Items.STONE, 64));
    s.v.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_AXE));
    var j = s.job("corte 1 tora de carvalho");
    s.step(j);
    h.assertTrue(
        j.done && !j.success && s.w.getBlockState(at).getBlock() == Blocks.OAK_LOG,
        "inventário cheio bloqueia corte");
    h.succeed();
  }

  @GameTest
  public void home(GameTestHelper h) {
    var s = scene(h);
    var at = s.barrel.east();
    var bed = Blocks.BED.red().defaultBlockState();
    s.w.setBlockAndUpdate(at, bed);
    s.w.setBlockAndUpdate(
        at.relative(bed.getValue(BedBlock.FACING)),
        bed.setValue(BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
    s.v.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(s.w.dimension(), at));
    var job = s.job("pegue 1 pedra");
    job.homeAfter = true;
    s.v.getInventory().addItem(new ItemStack(Items.STONE));
    s.step(job);
    h.assertTrue(job.returning && !job.done && job.delivered == 1, "entrega antes do retorno");
    s.step(job);
    h.assertTrue(job.success && job.stage.contains("cama"), "retorno à cama " + job.progress());
    h.succeed();
  }

  @GameTest
  public void cancel(GameTestHelper h) {
    var s = scene(h);
    s.select();
    s.command("falar pegue 64 toras de carvalho");
    var stranger = h.makeMockServerPlayerInLevel();
    stranger.snapTo(s.p.position());
    var other = new Scene(s.w, stranger, s.v, s.shop, s.barrel);
    other.select();
    other.command("cancelar");
    h.assertTrue(Journal.target(s.v).hasAttached(Job.KEY), "outro jogador não cancela");
    s.command("cancelar");
    h.assertTrue(
        !Journal.target(s.v).hasAttached(Job.KEY)
            && Journal.read(s.v).lastJob.contains("Cancelado"),
        "cancelamento pelo dono");
    h.succeed();
  }

  @GameTest
  public void pause(GameTestHelper h) {
    var s = scene(h);
    s.v.getInventory().addItem(new ItemStack(Items.OAK_LOG, 64));
    var job = s.job("pegue 64 toras de carvalho");
    s.v.getBrain().setMemory(MemoryModuleType.HURT_BY, s.w.damageSources().generic());
    s.step(job);
    h.assertTrue(!job.done && job.delivered == 0, "pausa");
    s.v.getBrain().eraseMemory(MemoryModuleType.HURT_BY);
    s.step(job);
    h.assertTrue(job.success && job.delivered == 64, "retomada");
    h.succeed();
  }

  @GameTest(maxTicks = 2200)
  public void house(GameTestHelper h) {
    var s = scene(h);
    var base = h.absolutePos(new BlockPos(3, 2, 3));
    s.mark(OBRA, base);
    s.bin().setItem(0, new ItemStack(Items.OAK_PLANKS, Work.HOUSE.size()));
    s.select();
    s.command("falar construa uma casa pequena");
    h.succeedWhen(
        () ->
            h.assertTrue(
                Journal.read(s.v).jobs == 1
                    && s.bin().isEmpty()
                    && s.v.getInventory().isEmpty()
                    && Work.HOUSE.stream()
                        .allMatch(
                            r -> s.w.getBlockState(base.offset(r)).getBlock() == Blocks.OAK_PLANKS),
                "obra: " + Journal.read(s.v).lastJob));
  }

  @GameTest
  public void repair(GameTestHelper h) {
    var s = scene(h);
    var base = h.absolutePos(new BlockPos(1, 2, 3));
    s.mark(OBRA, base);
    for (var r : Work.HOUSE)
      s.w.setBlockAndUpdate(base.offset(r), Blocks.OAK_PLANKS.defaultBlockState());
    s.w.setBlockAndUpdate(base, Blocks.DIAMOND_BLOCK.defaultBlockState());
    s.v.getInventory().addItem(new ItemStack(Items.OAK_PLANKS));
    var blocked = s.job("repare a casa");
    s.step(blocked);
    h.assertTrue(
        blocked.done
            && !blocked.success
            && s.w.getBlockState(base).getBlock() == Blocks.DIAMOND_BLOCK,
        "proteção");
    s.w.setBlockAndUpdate(base, Blocks.AIR.defaultBlockState());
    s.w.setBlockAndUpdate(s.barrel, Blocks.AIR.defaultBlockState());
    var fix = s.job("repare a casa");
    s.step(fix);
    s.step(fix);
    h.assertTrue(
        fix.success && fix.placed == 1 && s.v.getInventory().isEmpty(), "reparo de lacuna");
    h.succeed();
  }

  private Scene mill(GameTestHelper h) {
    var s = scene(h);
    var pos = s.barrel.east();
    s.w.setBlockAndUpdate(pos, Sawmill.BLOCK.defaultBlockState());
    s.mark(SERRARIA, pos);
    return s;
  }

  @GameTest
  public void sawmillRecipe(GameTestHelper h) {
    var s = mill(h);
    var tab =
        net.minecraft.resources.ResourceKey.create(
            net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB,
            net.minecraft.resources.Identifier.withDefaultNamespace("functional_blocks"));
    var params =
        new net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters(
            s.w.enabledFeatures(), false, s.w.registryAccess());
    var listed = new ArrayList<ItemStack>();
    var searchable = new ArrayList<ItemStack>();
    var output =
        new net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput(
            params, listed, searchable);
    net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(tab)
        .invoker()
        .modifyOutput(output);
    h.assertTrue(
        listed.stream().anyMatch(stack -> stack.is(Sawmill.BLOCK.asItem()))
            && searchable.stream().anyMatch(stack -> stack.is(Sawmill.BLOCK.asItem())),
        "aba funcional e busca");
    var grid = new ArrayList<ItemStack>();
    for (Item i :
        List.of(
            Items.IRON_INGOT,
            Items.IRON_INGOT,
            Items.IRON_INGOT,
            Items.OAK_PLANKS,
            Items.CRAFTING_TABLE,
            Items.OAK_PLANKS,
            Items.OAK_PLANKS,
            Items.AIR,
            Items.OAK_PLANKS)) grid.add(i == Items.AIR ? ItemStack.EMPTY : new ItemStack(i));
    var input = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, grid);
    var recipe =
        s.w
            .recipeAccess()
            .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, s.w);
    h.assertTrue(
        recipe.isPresent() && recipe.get().value().assemble(input).is(Sawmill.BLOCK.asItem()),
        "receita registrada");
    var at = s.shop.pos(SERRARIA);
    var loot =
        Block.getDrops(s.w.getBlockState(at), s.w, at, null, s.p, new ItemStack(Items.IRON_AXE));
    h.assertTrue(
        loot.size() == 1
            && loot.getFirst().getCount() == 1
            && loot.getFirst().is(Sawmill.BLOCK.asItem()),
        "saque da bancada");
    h.succeed();
  }

  @GameTest(maxTicks = 1500)
  public void sawmillOrder(GameTestHelper h) {
    var s = mill(h);
    var remote = h.absolutePos(new BlockPos(7, 2, 4));
    s.w.setBlockAndUpdate(remote, Sawmill.BLOCK.defaultBlockState());
    s.mark(SERRARIA, remote);
    s.bin().setItem(0, new ItemStack(Items.OAK_LOG, 17));
    s.select();
    s.command("falar serre 64 tábuas de carvalho");
    h.assertTrue(Journal.target(s.v).hasAttached(Job.KEY), "aceite real");
    h.succeedWhen(
        () ->
            h.assertTrue(
                s.p.getInventory().countItem(Items.OAK_PLANKS) == 64
                    && s.bin().countItem(Items.OAK_LOG) == 1
                    && s.v.getInventory().isEmpty()
                    && Journal.read(s.v).jobs == 1
                    && !Journal.target(s.v).hasAttached(Job.KEY),
                "serraria e entrega " + Journal.read(s.v).lastJob));
  }

  @GameTest
  public void sawmillResume(GameTestHelper h) {
    var s = mill(h);
    s.bin().setItem(0, new ItemStack(Items.OAK_LOG, 2));
    var j = s.job("serre 8 tábuas de carvalho");
    long t = s.w.getGameTime();
    for (int i = 0; i < 3; i++) j.step(s.p, s.v, s.shop, t + i * 20);
    h.assertTrue(
        j.boards == 4 && s.v.getInventory().countItem(Items.OAK_LOG) == 1, "primeira tábua");
    j.persist(s.v);
    j = Job.load(Journal.target(s.v).getAttached(Job.KEY));
    for (int i = 3; i < 7 && !j.done; i++) j.step(s.p, s.v, s.shop, t + i * 20);
    h.assertTrue(
        j.success
            && s.p.getInventory().countItem(Items.OAK_PLANKS) == 8
            && s.v.getInventory().isEmpty(),
        "retomada exata");
    h.succeed();
  }

  @GameTest
  public void sawmillFull(GameTestHelper h) {
    var s = mill(h);
    var bag = s.v.getInventory();
    for (int i = 1; i < bag.getContainerSize(); i++) bag.setItem(i, new ItemStack(Items.STONE, 64));
    bag.setItem(0, new ItemStack(Items.OAK_LOG, 2));
    var j = s.job("serre 4 tábuas de carvalho");
    s.step(j);
    j.step(s.p, s.v, s.shop, s.w.getGameTime() + 20);
    h.assertTrue(
        j.done
            && !j.success
            && bag.countItem(Items.OAK_LOG) == 2
            && bag.countItem(Items.OAK_PLANKS) == 0,
        "mochila sem espaço");
    h.succeed();
  }

  @GameTest
  public void sawmillRemoved(GameTestHelper h) {
    var s = mill(h);
    s.bin().setItem(0, new ItemStack(Items.OAK_LOG, 1));
    var j = s.job("serre 4 tábuas de carvalho");
    s.step(j);
    s.w.setBlockAndUpdate(s.shop.pos(SERRARIA), Blocks.STONE.defaultBlockState());
    s.step(j);
    h.assertTrue(
        j.done && !j.success && s.v.getInventory().countItem(Items.OAK_LOG) == 1 && j.boards == 0,
        "remoção durante o serviço");
    h.succeed();
  }

  @GameTest
  public void sawmillDenied(GameTestHelper h) {
    var s = mill(h);
    s.bin().setItem(0, new ItemStack(Items.OAK_LOG, 1));
    s.shop.owner = UUID.randomUUID();
    var j = s.job("serre 4 tábuas de carvalho");
    s.step(j);
    h.assertTrue(j.done && !j.success && s.bin().countItem(Items.OAK_LOG) == 1, "dono incorreto");
    h.succeed();
  }

  @GameTest
  public void logClearance(GameTestHelper h) {
    var s = scene(h);
    var at = s.barrel.east();
    s.v.snapTo(at.getX() - .1, at.getY(), at.getZ() - .8);
    s.w.setBlockAndUpdate(at, Blocks.OAK_LOG.defaultBlockState());
    s.w.setBlockAndUpdate(at.west(), Blocks.OAK_LOG.defaultBlockState());
    s.w.setBlockAndUpdate(at.above(), Blocks.OAK_LOG.defaultBlockState());
    s.v.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_AXE));
    s.mark(CORTE, at);
    var drops = Work.harvest(s.p, s.v, s.shop, at, CORTE);
    h.assertTrue(drops.size() == 1, "corte de quina");
    var item = (ItemEntity) s.w.getEntity(drops.getFirst());
    h.assertTrue(
        item != null
            && s.w.noCollision(item)
            && new net.minecraft.world.phys.AABB(at).contains(item.position()),
        "item dentro da célula livre");
    h.succeed();
  }

  @GameTest
  public void retryBudget(GameTestHelper h) {
    var s = scene(h);
    var job = s.job("corte 2 toras de carvalho");
    job.retrying = true;
    job.cursor = 125;
    job.deferred.addAll(List.of(5, 10));
    job.firstRetriesLeft = 2;
    job.bypass(s.v);
    job.persist(s.v);
    job = Job.load(Journal.target(s.v).getAttached(Job.KEY));
    h.assertTrue(
        job.firstRetriesLeft == 1 && job.deferred.equals(List.of(10, 5)), "fila preservada");
    for (int i = 0; i < 3; i++) job.bypass(s.v);
    h.assertTrue(job.deferred.isEmpty() && job.firstRetriesLeft == 0, "revisitas limitadas");
    h.succeed();
  }

  private Scene project(GameTestHelper h) {
    var s = mill(h);
    var desk = h.absolutePos(new BlockPos(0, 2, 1));
    s.w.setBlockAndUpdate(desk, Workstations.desk.defaultBlockState());
    s.mark(PROJETO, desk);
    s.mark(OBRA, h.absolutePos(new BlockPos(3, 2, 3)));
    return s;
  }

  @GameTest
  public void desk(GameTestHelper h) {
    var s = project(h);
    var grid = new ArrayList<ItemStack>();
    for (var item :
        List.of(
            Items.PAPER,
            Items.INK_SAC,
            Items.PAPER,
            Items.OAK_PLANKS,
            Items.OAK_PLANKS,
            Items.OAK_PLANKS,
            Items.OAK_PLANKS,
            Items.AIR,
            Items.OAK_PLANKS)) grid.add(item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item));
    var input = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, grid);
    var recipe =
        s.w
            .recipeAccess()
            .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, s.w);
    h.assertTrue(
        recipe.isPresent() && recipe.get().value().assemble(input).is(Workstations.desk.asItem()),
        "receita da mesa");
    var pos = s.shop.pos(PROJETO);
    var loot =
        Block.getDrops(s.w.getBlockState(pos), s.w, pos, null, s.p, new ItemStack(Items.IRON_AXE));
    h.assertTrue(
        loot.size() == 1 && loot.getFirst().is(Workstations.desk.asItem()), "saque da mesa");
    s.select();
    s.p.setShiftKeyDown(false);
    var hit =
        new net.minecraft.world.phys.BlockHitResult(
            net.minecraft.world.phys.Vec3.atCenterOf(pos), Direction.EAST, pos, false);
    var result =
        net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT
            .invoker()
            .interact(s.p, s.w, InteractionHand.MAIN_HAND, hit);
    var talk = VillageMind.state(s.p).talks.get(s.p.getUUID());
    h.assertTrue(
        result == InteractionResult.SUCCESS
            && !talk.history.isEmpty()
            && talk.history.getLast().contains("48 tábuas")
            && talk.history.getLast().contains("12 toras")
            && !Journal.target(s.v).hasAttached(Job.KEY),
        "orçamento por clique " + talk.history);
    h.succeed();
  }

  @GameTest(maxTicks = 3600)
  public void forestToHouse(GameTestHelper h) {
    var s = project(h);
    var stump = h.absolutePos(new BlockPos(8, 2, 2));
    s.mark(CORTE, stump);
    var trees = new ArrayList<BlockPos>();
    for (int x = -1; x <= 1; x++)
      for (int y = 0; y < 2; y++)
        for (int z = 0; z < 2; z++) {
          var log = stump.offset(x, y, z);
          trees.add(log);
          s.w.setBlockAndUpdate(log, Blocks.OAK_LOG.defaultBlockState());
        }
    s.bin().setItem(0, new ItemStack(Items.IRON_AXE));
    s.select();
    s.command("falar construa uma casa com a serraria e corte");
    h.assertTrue(Journal.target(s.v).hasAttached(Job.KEY), "pedido admitido");
    var recording = "trace".equals(System.getProperty("vm.phase"));
    var frames = new ArrayList<String>();
    frames.add("tick,x,y,z,logs,planks,axe_damage,trees,house,stage");
    var origin = h.absolutePos(BlockPos.ZERO);
    h.succeedWhen(
        () -> {
          var journal = Journal.read(s.v);
          var job = VillageMind.state(s.p).active.get(s.v);
          var base = s.shop.pos(OBRA);
          if (recording) {
            int remaining = 0;
            for (int index = 0; index < trees.size(); index++)
              if (s.w.getBlockState(trees.get(index)).is(Blocks.OAK_LOG)) remaining |= 1 << index;
            long mask = 0;
            for (var rel : Work.HOUSE)
              if (s.w.getBlockState(base.offset(rel)).is(Blocks.OAK_PLANKS))
                mask |= 1L << (rel.getX() + 4 * rel.getZ() + 16 * rel.getY());
            frames.add(
                String.format(
                    Locale.ROOT,
                    "%d,%.4f,%.4f,%.4f,%d,%d,%d,%x,%x,%s",
                    h.getTick(),
                    s.v.getX() - origin.getX(),
                    s.v.getY() - origin.getY(),
                    s.v.getZ() - origin.getZ(),
                    s.v.getInventory().countItem(Items.OAK_LOG),
                    s.v.getInventory().countItem(Items.OAK_PLANKS),
                    s.v.getOffhandItem().getDamageValue(),
                    remaining,
                    mask,
                    job == null ? "Fim" : job.stage.replace(',', ' ')));
          }
          h.assertTrue(
              journal.jobs == 1
                  && journal.skills.getOrDefault("CARPENTRY", 0) == 1
                  && job == null
                  && s.bin().isEmpty()
                  && s.v.getInventory().isEmpty()
                  && s.v.getOffhandItem().getDamageValue() == 12
                  && trees.stream().allMatch(at -> s.w.getBlockState(at).isAir())
                  && Work.HOUSE.stream()
                      .allMatch(rel -> s.w.getBlockState(base.offset(rel)).is(Blocks.OAK_PLANKS)),
              "da floresta à obra " + (job == null ? journal.lastJob : job.progress()));
          if (recording) {
            try {
              Files.write(Path.of("forest.csv"), frames);
            } catch (java.io.IOException ex) {
              throw new java.io.UncheckedIOException(ex);
            }
          }
        });
  }

  @GameTest
  public void quoteShortfall(GameTestHelper h) {
    var s = project(h);
    var bag = s.v.getInventory();
    bag.setItem(0, new ItemStack(Items.OAK_PLANKS, 8));
    bag.setItem(1, new ItemStack(Items.OAK_LOG, 4));
    s.bin().setItem(0, new ItemStack(Items.OAK_PLANKS, 4));
    s.bin().setItem(1, new ItemStack(Items.OAK_LOG, 2));
    s.bin().setItem(2, new ItemStack(Items.SPRUCE_LOG, 32));
    String quote = Carpentry.estimate(s.p, s.v, s.shop);
    h.assertTrue(
        quote.contains("4 tábuas e 2 toras")
            && quote.contains("9 toras")
            && quote.contains("Faltam 3 toras")
            && bag.countItem(Items.OAK_LOG) == 4
            && s.bin().countItem(Items.OAK_PLANKS) == 4
            && s.bin().countItem(Items.SPRUCE_LOG) == 32
            && !Journal.target(s.v).hasAttached(Job.KEY),
        quote);
    h.succeed();
  }

  @GameTest
  public void privateQuote(GameTestHelper h) {
    var s = project(h);
    s.bin().setItem(0, new ItemStack(Items.OAK_PLANKS, 48));
    var stranger = h.makeMockServerPlayerInLevel();
    stranger.snapTo(s.p.position());
    stranger.getAbilities().mayBuild = true;
    var denial = Carpentry.estimate(stranger, s.v, s.shop);
    h.assertTrue(denial.contains("oficina autorizada") && !denial.contains("48"), denial);
    // Only the player stays at the desk. A worker too far from the bin cannot disclose its stock.
    s.v.snapTo(s.v.position().add(0, 0, -4));
    String before = Carpentry.estimate(s.p, s.v, s.shop);
    s.bin().clearContent();
    String after = Carpentry.estimate(s.p, s.v, s.shop);
    h.assertTrue(
        before.equals(after) && before.contains("só a mochila") && before.contains("12 toras"),
        before);
    h.succeed();
  }

  @GameTest
  public void blockedQuote(GameTestHelper h) {
    var s = project(h);
    s.w.setBlockAndUpdate(s.barrel, Blocks.CHEST.defaultBlockState());
    s.bin().setItem(0, new ItemStack(Items.OAK_PLANKS, 48));
    s.w.setBlockAndUpdate(s.barrel.above(), Blocks.STONE.defaultBlockState());
    String locked = Carpentry.estimate(s.p, s.v, s.shop);
    h.assertTrue(locked.contains("só a mochila") && locked.contains("Faltam 12 toras"), locked);
    s.w.setBlockAndUpdate(s.barrel.above(), Blocks.AIR.defaultBlockState());
    String open = Carpentry.estimate(s.p, s.v, s.shop);
    h.assertTrue(
        open.contains("Material suficiente") && s.bin().countItem(Items.OAK_PLANKS) == 48, open);
    h.succeed();
  }

  @GameTest
  public void quoteRepair(GameTestHelper h) {
    var s = project(h);
    for (int i = 0; i < 47; i++)
      s.w.setBlockAndUpdate(
          s.shop.pos(OBRA).offset(Work.HOUSE.get(i)), Blocks.OAK_PLANKS.defaultBlockState());
    s.bin().setItem(0, new ItemStack(Items.OAK_LOG, 1));
    s.w.setBlockAndUpdate(s.shop.pos(SERRARIA), Blocks.AIR.defaultBlockState());
    String first = Carpentry.estimate(s.p, s.v, s.shop);
    h.assertTrue(
        first.contains("requer 1 tábua.")
            && first.contains("1 tora.")
            && first.contains("serraria está indisponível"),
        first);
    s.bin().setItem(1, new ItemStack(Items.OAK_PLANKS, 2));
    String second = Carpentry.estimate(s.p, s.v, s.shop);
    h.assertTrue(
        second.contains("1 tábua e 0 toras")
            && second.contains("Dispensa serraria")
            && s.bin().countItem(Items.OAK_PLANKS) == 2,
        second);
    h.succeed();
  }

  @GameTest
  public void quoteOutputSpace(GameTestHelper h) {
    var s = project(h);
    var bag = s.v.getInventory();
    for (int i = 1; i < bag.getContainerSize(); i++) bag.setItem(i, new ItemStack(Items.STONE, 64));
    s.bin().setItem(0, new ItemStack(Items.OAK_LOG, 12));
    String quote = Carpentry.estimate(s.p, s.v, s.shop);
    var job = s.job("construa uma casa com a serraria");
    s.step(job);
    job.step(s.p, s.v, s.shop, s.w.getGameTime() + 50);
    h.assertTrue(
        quote.contains("espaço para as tábuas")
            && job.done
            && !job.success
            && s.bin().countItem(Items.OAK_LOG) == 12
            && bag.countItem(Items.OAK_LOG) == 0,
        quote);
    h.succeed();
  }

  @GameTest
  public void sharedSupply(GameTestHelper h) {
    var s = project(h);
    var second = h.makeMockServerPlayerInLevel();
    second.snapTo(s.p.position());
    second.getAbilities().mayBuild = true;
    var peer = h.spawn(EntityTypes.VILLAGER, 1, 2, 1);
    var otherShop = Workshop.get(s.v);
    otherShop.owner = second.getUUID();
    otherShop.save(peer);
    var other = new Scene(s.w, second, peer, otherShop, s.barrel);
    s.bin().setItem(0, new ItemStack(Items.OAK_LOG, 12));
    String quote = Carpentry.estimate(second, peer, otherShop);
    h.assertTrue(quote.contains("Material suficiente"), quote);
    var first = s.job("construa uma casa com a serraria");
    var next = other.job("construa uma casa com a serraria");
    s.step(first);
    other.step(next);
    long t = s.w.getGameTime() + 50;
    first.step(s.p, s.v, s.shop, t);
    next.step(second, peer, otherShop, t);
    h.assertTrue(
        s.v.getInventory().countItem(Items.OAK_LOG) == 12
            && s.bin().isEmpty()
            && peer.getInventory().isEmpty()
            && next.waitingSince >= 0,
        next.progress());
    s.bin().setItem(0, new ItemStack(Items.OAK_PLANKS, 48));
    next.step(second, peer, otherShop, t + 80);
    h.assertTrue(
        next.waitingSince < 0
            && s.bin().isEmpty()
            && peer.getInventory().countItem(Items.OAK_PLANKS) == 48
            && s.v.getInventory().countItem(Items.OAK_LOG) == 12
            && next.boards == 0,
        next.progress());
    h.succeed();
  }

  @GameTest(maxTicks = 2600)
  public void mixedProject(GameTestHelper h) {
    var s = project(h);
    s.bin().setItem(0, new ItemStack(Items.OAK_PLANKS, 7));
    s.bin().setItem(1, new ItemStack(Items.OAK_LOG, 14));
    var quote = Carpentry.estimate(s.p, s.v, s.shop);
    h.assertTrue(
        quote.contains("7 tábuas e 11 toras")
            && quote.contains("Sobra prevista de 3 tábuas")
            && s.bin().countItem(Items.OAK_LOG) == 14
            && s.v.getInventory().isEmpty(),
        quote);
    s.select();
    s.command("falar construa uma casa com a serraria");
    h.succeedWhen(
        () -> {
          var j = Journal.read(s.v);
          h.assertTrue(
              j.jobs == 1
                  && s.bin().countItem(Items.OAK_LOG) == 3
                  && s.bin().countItem(Items.OAK_PLANKS) == 0
                  && s.v.getInventory().countItem(Items.OAK_PLANKS) == 3
                  && Work.HOUSE.stream()
                      .allMatch(
                          rel ->
                              s.w
                                  .getBlockState(s.shop.pos(OBRA).offset(rel))
                                  .is(Blocks.OAK_PLANKS)),
              "saldo misto " + j.lastJob);
        });
  }

  @GameTest
  public void projectNoCut(GameTestHelper h) {
    var s = project(h);
    var tree = s.barrel.south();
    s.mark(CORTE, tree);
    s.w.setBlockAndUpdate(tree, Blocks.OAK_LOG.defaultBlockState());
    s.bin().setItem(0, new ItemStack(Items.IRON_AXE));
    var j = s.job("construa uma casa com a serraria");
    long t = s.w.getGameTime();
    for (int i = 0; i < 6; i++) j.step(s.p, s.v, s.shop, t + 60 * i);
    h.assertTrue(
        j.waitingSince >= 0
            && s.v.getOffhandItem().isEmpty()
            && s.w.getBlockState(tree).is(Blocks.OAK_LOG),
        "corte precisa ser explícito " + j.progress());
    s.bin().setItem(1, new ItemStack(Items.OAK_PLANKS, 48));
    j.step(s.p, s.v, s.shop, t + 400);
    h.assertTrue(
        j.waitingSince < 0 && s.v.getInventory().countItem(Items.OAK_PLANKS) == 48,
        "replanejamento");
    h.succeed();
  }

  @GameTest
  public void projectResume(GameTestHelper h) {
    var s = project(h);
    s.bin().setItem(0, new ItemStack(Items.OAK_LOG, 12));
    var j = s.job("construa uma casa com a serraria");
    long t = s.w.getGameTime();
    for (int i = 0; i < 5; i++) j.step(s.p, s.v, s.shop, t + i * 40);
    h.assertTrue(j.boards == 4, "primeiro lote " + j.progress());
    j.persist(s.v);
    var restored = Job.load(Journal.target(s.v).getAttached(Job.KEY));
    restored.step(s.p, s.v, s.shop, t + 220);
    restored.step(s.p, s.v, s.shop, t + 245);
    h.assertTrue(
        restored.boards == 8
            && s.v.getInventory().countItem(Items.OAK_LOG) == 10
            && s.v.getInventory().countItem(Items.OAK_PLANKS) == 8
            && s.bin().isEmpty(),
        "sem repetir o saque");
    s.w.setBlockAndUpdate(s.shop.pos(SERRARIA), Blocks.AIR.defaultBlockState());
    restored.step(s.p, s.v, s.shop, t + 275);
    h.assertTrue(
        restored.done && !restored.success && s.v.getInventory().countItem(Items.OAK_LOG) == 10,
        "estação removida");
    h.succeed();
  }

  @GameTest
  public void plotLease(GameTestHelper h) {
    var s = project(h);
    var book = new PlotBook();
    var second = h.spawn(EntityTypes.VILLAGER, 2, 2, 1);
    var pos = s.shop.pos(OBRA);
    h.assertTrue(
        book.reserve(s.v, pos, 1)
            && !book.reserve(second, pos.east(), 2)
            && book.reserve(second, pos.offset(4, 0, 0), 3),
        "sobreposição");
    book.release(s.v);
    h.assertTrue(
        book.reserve(second, pos, 4) && !book.reserve(s.v, pos, 243) && book.reserve(s.v, pos, 244),
        "expiração");
    h.succeed();
  }

  @GameTest
  public void projectCancel(GameTestHelper h) {
    var s = project(h);
    s.bin().setItem(0, new ItemStack(Items.OAK_LOG, 12));
    s.select();
    s.command("falar construa uma casa com a serraria");
    var rt = VillageMind.state(s.p);
    var j = rt.active.get(s.v);
    long t = s.w.getGameTime();
    rt.plots.reserve(s.v, s.shop.pos(OBRA), t);
    for (int i = 0; i < 5; i++) j.step(s.p, s.v, s.shop, t + 40 * i);
    s.command("falar cancele");
    h.assertTrue(
        !rt.active.containsKey(s.v)
            && !Journal.target(s.v).hasAttached(Job.KEY)
            && s.v.getInventory().countItem(Items.OAK_LOG) == 11
            && s.v.getInventory().countItem(Items.OAK_PLANKS) == 4
            && Journal.read(s.v).jobs == 0
            && Carpentry.rank(Journal.read(s.v)) == 0,
        "cancelamento e conservação");
    var peer = h.spawn(EntityTypes.VILLAGER, 2, 2, 1);
    h.assertTrue(rt.plots.reserve(peer, s.shop.pos(OBRA), t + 1), "reserva liberada");
    rt.plots.release(peer);
    h.succeed();
  }

  @GameTest
  public void changedPlot(GameTestHelper h) {
    var s = project(h);
    s.bin().setItem(0, new ItemStack(Items.OAK_LOG, 12));
    var j = s.job("construa uma casa com a serraria e corte");
    long t = s.w.getGameTime();
    s.step(j);
    s.w.setBlockAndUpdate(s.shop.pos(OBRA), Blocks.DIAMOND_BLOCK.defaultBlockState());
    j.step(s.p, s.v, s.shop, t + 45);
    h.assertTrue(
        j.done && !j.success && s.bin().countItem(Items.OAK_LOG) == 12,
        "lote alterado antes do consumo");
    h.succeed();
  }

  private Villager instructor(GameTestHelper h, Scene s, int x, int skill, String name) {
    var teacher = h.spawn(EntityTypes.VILLAGER, x, 2, 0);
    teacher.setCustomName(net.minecraft.network.chat.Component.literal(name));
    s.shop.save(teacher);
    var tutor = Journal.read(teacher);
    Journal.link(tutor.children, s.v);
    tutor.skills.put("CARPENTRY", skill);
    tutor.save(teacher);
    var pupil = Journal.read(s.v);
    Journal.link(pupil.parents, teacher);
    pupil.save(s.v);
    return teacher;
  }

  @GameTest
  public void seekMentor(GameTestHelper h) {
    var s = project(h);
    var near = instructor(h, s, 1, 6, "Lia");
    var expert = instructor(h, s, 2, 30, "Dora");
    var social = new Community();
    var state = VillageMind.state(s.p);
    long now = s.w.getGameTime();
    social.consider(state, s.v, now);
    h.assertTrue(
        social.status(s.v).equals("Vou aprender carpintaria com Dora"), social.status(s.v));
    social.tick(state, now + 1, Long.MAX_VALUE);
    var pupil = Journal.read(s.v);
    h.assertTrue(
        pupil.lessons == 1
            && pupil.lastMentor.equals("Dora")
            && Journal.read(expert).events.stream().anyMatch(e -> e.kind() == Journal.Kind.LESSON)
            && Journal.read(near).events.isEmpty(),
        "aula apenas com a escolhida");
    long later = now + 25001;
    social.consider(state, s.v, later);
    h.assertTrue(!social.status(s.v).startsWith("Vou aprender"), "sem prática não há segunda aula");
    social.cancel(s.v);
    pupil.skills.put("CARPENTRY", 1);
    pupil.bond(expert.getUUID()).fear = 60;
    pupil.save(s.v);
    social.consider(state, s.v, later);
    h.assertTrue(social.status(s.v).equals("Vou aprender carpintaria com Lia"), social.status(s.v));
    social.tick(state, later + 1, Long.MAX_VALUE);
    var after = Journal.read(s.v);
    h.assertTrue(after.lessons == 2 && after.lastMentor.equals("Lia"), "alternativa após medo");
    h.succeed();
  }

  @GameTest
  public void reconsiderLesson(GameTestHelper h) {
    var s = project(h);
    var teacher = instructor(h, s, 1, 12, "Ivo");
    var social = new Community();
    var state = VillageMind.state(s.p);
    long now = s.w.getGameTime();
    social.consider(state, s.v, now);
    h.assertTrue(social.status(s.v).startsWith("Vou aprender"), "procurou o mestre");
    s.w.setBlockAndUpdate(s.shop.pos(PROJETO), Blocks.AIR.defaultBlockState());
    social.tick(state, now + 1, Long.MAX_VALUE);
    h.assertTrue(
        social.status(s.v).isEmpty()
            && Journal.read(s.v).lessons == 0
            && Journal.read(teacher).events.isEmpty(),
        "mesa removida impede a aula");
    social.consider(state, s.v, now + 2);
    h.assertTrue(!social.status(s.v).startsWith("Vou aprender"), "mesa ausente");
    h.succeed();
  }

  @GameTest(maxTicks = 640)
  public void mentor(GameTestHelper h) {
    var s = project(h);
    var peer = h.spawn(EntityTypes.VILLAGER, 1, 2, 0);
    var mentor = Journal.read(s.v);
    Journal.link(mentor.children, peer);
    mentor.skills.put("CARPENTRY", 6);
    mentor.save(s.v);
    s.v.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
    peer.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
    h.succeedWhen(
        () -> {
          var learner = Journal.read(peer);
          h.assertTrue(
              learner.lessons == 1
                  && learner.lastMentor.equals(Journal.name(s.v))
                  && learner.events.stream().anyMatch(f -> f.kind() == Journal.Kind.LESSON)
                  && Carpentry.rank(learner) == 1
                  && learner.bond(s.v.getUUID()).respect >= 2,
              "aula presencial durante a visita");
          long later = s.w.getGameTime() + 25000;
          h.assertTrue(
              !Carpentry.canTeach(s.v, mentor, peer, learner, later), "nova aula exige prática");
          learner.skills.put("CARPENTRY", 1);
          h.assertTrue(
              Carpentry.canTeach(s.v, mentor, peer, learner, later)
                  && !Carpentry.canTeach(s.v, mentor, peer, learner, s.w.getGameTime()),
              "intervalo das aulas");
          learner.bond(s.v.getUUID()).fear = 65;
          h.assertTrue(
              !Carpentry.canTeach(s.v, mentor, peer, learner, later), "medo impede a aula");
        });
  }

  @GameTest
  public void projectFull(GameTestHelper h) {
    var s = project(h);
    var bag = s.v.getInventory();
    for (int i = 1; i < bag.getContainerSize(); i++) bag.setItem(i, new ItemStack(Items.STONE, 64));
    s.bin().setItem(0, new ItemStack(Items.OAK_PLANKS, 4));
    s.bin().setItem(1, new ItemStack(Items.OAK_LOG, 11));
    var job = s.job("construa uma casa com a serraria");
    s.step(job);
    job.step(s.p, s.v, s.shop, s.w.getGameTime() + 50);
    h.assertTrue(
        job.done
            && !job.success
            && bag.countItem(Items.OAK_PLANKS) == 0
            && s.bin().countItem(Items.OAK_PLANKS) == 4
            && s.bin().countItem(Items.OAK_LOG) == 11,
        "reserva sem saque parcial");
    h.succeed();
  }

  @GameTest
  public void projectProtection(GameTestHelper h) {
    var s = project(h);
    var tree = s.barrel.south();
    s.w.setBlockAndUpdate(tree, Blocks.OAK_LOG.defaultBlockState());
    s.mark(CORTE, tree);
    s.shop.protectedBase = tree.asLong();
    s.shop.save(s.v);
    s.bin().setItem(0, new ItemStack(Items.IRON_AXE));
    var j = s.job("construa uma casa com a serraria e corte");
    for (int i = 0; i < 30 && !j.done; i++) j.step(s.p, s.v, s.shop, s.w.getGameTime() + 40 * i);
    h.assertTrue(
        j.done && !j.success && j.project.felled == 0 && s.w.getBlockState(tree).is(Blocks.OAK_LOG),
        "zona de exclusão no projeto");
    h.succeed();
  }

  @GameTest(maxTicks = 1100)
  public void partialBatch(GameTestHelper h) {
    var s = scene(h);
    var first = h.absolutePos(new BlockPos(4, 2, 4));
    s.mark(CORTE, first);
    s.w.setBlockAndUpdate(first, Blocks.OAK_LOG.defaultBlockState());
    s.w.setBlockAndUpdate(first.above(), Blocks.OAK_LOG.defaultBlockState());
    s.v.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_AXE));
    s.select();
    s.command("falar corte 4 toras de carvalho");
    h.succeedWhen(
        () ->
            h.assertTrue(
                s.p.getInventory().countItem(Items.OAK_LOG) == 2
                    && s.v.getInventory().isEmpty()
                    && !Journal.target(s.v).hasAttached(Job.KEY)
                    && Journal.read(s.v).jobs == 0
                    && Journal.read(s.v).outcome(s.p.getUUID()).contains("2/4"),
                "entrega parcial e resultado fiel " + Journal.read(s.v).lastJob));
  }

  @GameTest
  public void strandedLog(GameTestHelper h) {
    var s = scene(h);
    var base = h.absolutePos(new BlockPos(3, 2, 1));
    s.mark(CORTE, base);
    s.v.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_AXE));
    s.w.setBlockAndUpdate(base, Blocks.OAK_LOG.defaultBlockState());
    var at = base.east();
    var log =
        new ItemEntity(
            s.w, at.getX() + .5, at.getY(), at.getZ() + .5, new ItemStack(Items.OAK_LOG));
    h.assertTrue(s.w.addFreshEntity(log), "tora no chão");
    long now = s.w.getGameTime();
    for (int required = 1; required <= 2; required++) {
      var job = s.job("corte " + required + " toras de carvalho");
      job.drops.add(log.getUUID());
      job.step(s.p, s.v, s.shop, now);
      job.step(s.p, s.v, s.shop, now + 90);
      h.assertTrue(
          job.clearingAccess == (required == 2) && job.drops.contains(log.getUUID()),
          "preservar a tora, sem ampliar o pedido");
      job.route.release(s.v);
      job = Job.load(Journal.JSON.toJson(job));
      job.step(s.p, s.v, s.shop, now + 95);
      job.step(s.p, s.v, s.shop, now + 125);
      h.assertTrue(
          s.w.getBlockState(base).isAir() == (required == 2)
              && job.drops.size() == required
              && !job.clearingAccess
              && s.v.getInventory().isEmpty()
              && s.v.getOffhandItem().getDamageValue() == required - 1,
          "corte adicional limitado ao saldo e sem coleta remota");
      job.route.release(s.v);
    }
    h.succeed();
  }

  @GameTest
  public void blockedTrunk(GameTestHelper h) {
    var s = scene(h);
    var base = h.absolutePos(new BlockPos(3, 2, 1));
    s.mark(CORTE, base);
    for (int i = 0; i < 3; i++)
      s.w.setBlockAndUpdate(base.above(i), Blocks.OAK_LOG.defaultBlockState());
    s.v.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_AXE));
    var order = new Order(Order.Action.FETCH, Order.Goods.LOG, 3, true);
    var job = new Job(s.p.getUUID(), order, s.w.getGameTime());
    job.bypass(s.v);
    job = Job.load(Journal.JSON.toJson(job));
    job.gather(s.p, s.v, s.shop, s.w.getGameTime(), CORTE, Items.OAK_LOG, 3);
    h.assertTrue(
        job.deferred.equals(List.of(0, 1, 2)) && job.ready == 0 && !job.seekingBlock,
        "copa deve aguardar a base adiada");
    h.succeed();
  }

  @GameTest(maxTicks = 1800)
  public void unevenOak(GameTestHelper h) {
    var s = scene(h);
    var base = h.absolutePos(new BlockPos(5, 2, 4));
    s.mark(CORTE, base);
    var logs =
        List.of(base, base.above(), base.above(2), base.above(2).east(), base.above(3).east());
    s.w.setBlockAndUpdate(base.east(), Blocks.STONE.defaultBlockState());
    s.w.setBlockAndUpdate(base.above(4).east(), Blocks.OAK_LEAVES.defaultBlockState());
    for (var at : logs) s.w.setBlockAndUpdate(at, Blocks.OAK_LOG.defaultBlockState());
    s.v.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_AXE));
    s.select();
    s.command("falar corte 5 toras de carvalho");
    h.succeedWhen(
        () ->
            h.assertTrue(
                s.p.getInventory().countItem(Items.OAK_LOG) == 5
                    && logs.stream().allMatch(at -> s.w.getBlockState(at).isAir())
                    && s.w.getBlockState(base.east()).is(Blocks.STONE)
                    && s.v.getInventory().isEmpty()
                    && s.v.getOffhandItem().getDamageValue() == 5
                    && Journal.read(s.v).jobs == 1,
                "galho lateral em desnível " + Journal.read(s.v).lastJob));
  }
}
