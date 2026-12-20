package br.villagemind;

import java.nio.file.*;
import java.util.*;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;

/** Ten couriers contend for one stock. Recycle only goods actually delivered. */
public final class Traffic {
  @GameTest(maxTicks = 72300)
  public void sharing(GameTestHelper h) {
    int duration = "soak".equals(System.getProperty("vm.phase")) ? 72000 : 6000;
    var world = h.getLevel();
    h.setTime(1000);
    world.updateSkyBrightness();
    var server = world.getServer();
    var runtime = VillageMind.worlds.get(server);
    var origin = h.absolutePos(new BlockPos(1, 2, 1));
    var player = h.makeMockServerPlayerInLevel();
    player.getAbilities().mayBuild = true;
    player.snapTo(origin.getX() + 3.5, origin.getY(), origin.getZ() + .5);
    var stock = origin.offset(3, 0, 6);
    for (int x = -1; x <= 11; x++)
      for (int z = -1; z <= 13; z++) {
        world.setBlockAndUpdate(origin.offset(x, -1, z), Blocks.STONE.defaultBlockState());
        if (x == -1 || x == 11 || z == -1 || z == 13)
          for (int y = 0; y < 3; y++)
            world.setBlockAndUpdate(origin.offset(x, y, z), Blocks.GLASS.defaultBlockState());
        world.setChunkForced((origin.getX() + x) >> 4, (origin.getZ() + z) >> 4, true);
      }
    world.setBlockAndUpdate(stock, Blocks.BARREL.defaultBlockState());
    var bin = (Container) world.getBlockEntity(stock);
    var goods = Items.OAK_LOG;
    var couriers = new ArrayList<Villager>();
    var shop = new Workshop();
    shop.owner = player.getUUID();
    shop.dimension = world.dimension().identifier().toString();
    shop.marks.put(Workshop.Mark.ORIGEM, stock.asLong());
    for (int i = 0; i < 10; i++) {
      bin.setItem(i, new ItemStack(goods, 64));
      var worker = h.spawn(EntityTypes.VILLAGER, i % 5 + 2, 2, 2 + i / 5);
      couriers.add(worker);
      shop.save(worker);
    }
    var order = Order.parse("pegue 64 toras de carvalho");
    var reasons = new ArrayList<String>();
    reasons.add("tick,worker,stage,reason,delivered");
    var previous = new HashMap<Villager, Job>();
    var stages = new HashMap<Villager, String>();
    var times = new long[duration];
    var spikes = new ArrayList<String>();
    spikes.add("sample,ms");
    var rows = new ArrayList<String>();
    rows.add("tick,sent,returned,successful,aborted,active,inventory_total,heap_mib");
    int[] totals = new int[4];
    h.onEachTick(
        () -> {
          int tick = (int) h.getTick();
          if (tick > 0) {
            var hist = server.getTickTimesNanos();
            long elapsed = hist[Math.floorMod(server.getTickCount() - 1, hist.length)];
            times[tick - 1] = elapsed;
            if (elapsed > 50_000_000L) {
              spikes.add(String.format(Locale.ROOT, "%d,%.4f", tick, elapsed / 1e6));
            }
          }
          if (tick % 5 != 0) return;
          int supplied = Stock.move(player.getInventory(), bin, goods, 640);
          totals[1] += supplied;
          int sum = bin.countItem(goods) + player.getInventory().countItem(goods);
          for (var v : couriers) {
            h.assertTrue(v.isAlive(), "courier lost");
            sum += v.getInventory().countItem(goods);
            var last = previous.get(v);
            if (last != null && !runtime.active.containsKey(v)) {
              if (!last.success)
                reasons.add(
                    tick
                        + ","
                        + couriers.indexOf(v)
                        + ","
                        + stages.get(v).replace(',', ' ')
                        + ","
                        + last.stage.replace(',', ' ')
                        + ","
                        + last.delivered);
              previous.remove(v);
            }
            if (!runtime.active.containsKey(v) && tick < duration) {
              var work = new Job(player.getUUID(), order, world.getGameTime());
              work.persist(v);
              runtime.active.put(v, work);
              totals[0]++;
            }
            var active = runtime.active.get(v);
            if (active != null) {
              previous.put(v, active);
              stages.put(v, active.stage);
            }
          }
          h.assertTrue(sum == 640, "violation at tick " + tick + " total=" + sum);
          if (tick % 250 == 0) {
            totals[2] = couriers.stream().mapToInt(v -> Journal.read(v).jobs).sum();
            totals[3] = totals[0] - totals[2] - runtime.active.size();
            var rt = Runtime.getRuntime();
            rows.add(
                String.format(
                    Locale.ROOT,
                    "%d,%d,%d,%d,%d,%d,%d,%.1f",
                    tick,
                    totals[0],
                    totals[1],
                    totals[2],
                    totals[3],
                    runtime.active.size(),
                    sum,
                    (rt.totalMemory() - rt.freeMemory()) / 1048576d));
          }
          if (tick == duration) {
            var ms = Arrays.stream(times).mapToDouble(t -> t / 1e6).sorted().toArray();
            h.assertTrue(
                ms[0] > 0 && totals[2] >= 10 && totals[1] == totals[2] * 64,
                "throughput " + totals[2] + " deliveries " + totals[1] + " items");
            try {
              h.assertTrue(
                  reasons.size() - 1 == totals[3], "cada interrupção precisa de uma causa");
              Files.write(Path.of("reasons.csv"), reasons);
              Files.write(Path.of("traffic.csv"), rows);
              Files.write(Path.of("spikes.csv"), spikes);
              Files.writeString(
                  Path.of("timing.csv"),
                  String.format(
                      Locale.ROOT,
                      "samples,mean_ms,p50_ms,p95_ms,p99_ms,max_ms,steps,peak_queue_us%n%d,%.4f,%.4f,%.4f,%.4f,%.4f,%d,%.1f%n",
                      ms.length,
                      Arrays.stream(ms).average().orElseThrow(),
                      ms[duration / 2 - 1],
                      ms[duration * 95 / 100 - 1],
                      ms[duration * 99 / 100 - 1],
                      ms[duration - 1],
                      runtime.steps,
                      runtime.peak / 1e3));
            } catch (Exception ex) {
              throw new IllegalStateException(ex);
            }
            for (int x = -1; x <= 11; x++)
              for (int z = -1; z <= 13; z++)
                world.setChunkForced((origin.getX() + x) >> 4, (origin.getZ() + z) >> 4, false);
            h.succeed();
          }
        });
  }
}
