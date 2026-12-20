package br.bench;

import java.nio.file.*;
import java.util.*;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.Blocks;

public final class Populations {
  @GameTest(maxTicks = 5100)
  public void sample(GameTestHelper h) {
    var w = h.getLevel();
    h.setTime(1000);
    w.updateSkyBrightness();
    var server = w.getServer();
    var all = new ArrayList<Villager>();
    var origin = h.absolutePos(new BlockPos(1, 2, 1));
    var p = h.makeMockServerPlayerInLevel();
    // Load only the controlled benchmark arena during this isolated test process.
    for (int cx = (origin.getX() - 2) >> 4; cx <= (origin.getX() + 22) >> 4; cx++)
      for (int cz = (origin.getZ() - 2) >> 4; cz <= (origin.getZ() + 14) >> 4; cz++)
        w.setChunkForced(cx, cz, true);
    p.snapTo(origin.getX() + 5.5, origin.getY() + 1, origin.getZ() + 5.5);
    for (int x = -1; x <= 20; x++)
      for (int z = -1; z <= 12; z++) {
        w.setBlockAndUpdate(origin.offset(x, -1, z), Blocks.STONE.defaultBlockState());
        if (x == -1 || x == 20 || z == -1 || z == 12)
          for (int y = 0; y <= 2; y++)
            w.setBlockAndUpdate(origin.offset(x, y, z), Blocks.GLASS.defaultBlockState());
      }
    var rows = new ArrayList<String>();
    rows.add("agents,alive,entity_ticks,samples,mean_ms,p50_ms,p95_ms,p99_ms,max_ms,heap_mib");
    int phase = 0;
    for (int n : new int[] {10, 50, 100, 200}) {
      int start = phase++ * 1200 + 1;
      var sample = new ArrayList<Long>();
      int[] before = {0};
      h.runAtTickTime(
          start,
          () -> {
            while (all.size() < n) {
              int k = all.size();
              all.add(h.spawn(EntityTypes.VILLAGER, 1 + k % 20, 2, 1 + k / 20));
            }
          });
      h.runAtTickTime(start + 150, () -> before[0] = all.stream().mapToInt(v -> v.tickCount).sum());
      for (int t = 151; t <= 1150; t++)
        h.runAtTickTime(
            start + t,
            () -> {
              var a = server.getTickTimesNanos();
              sample.add(a[Math.floorMod(server.getTickCount() - 1, a.length)]);
            });
      h.runAtTickTime(
          start + 1151,
          () -> {
            var a = sample.stream().mapToDouble(x -> x / 1e6).sorted().toArray();
            long alive = all.stream().filter(Villager::isAlive).count();
            int ticks = all.stream().mapToInt(v -> v.tickCount).sum() - before[0];
            h.assertTrue(
                a.length == 1000 && a[0] > 0 && alive == n && ticks >= n * 990,
                "população ativa " + n + " ticks=" + ticks + " vivos=" + alive);
            var rt = Runtime.getRuntime();
            String row =
                String.format(
                    Locale.ROOT,
                    "%d,%d,%d,%d,%.4f,%.4f,%.4f,%.4f,%.4f,%.1f",
                    n,
                    alive,
                    ticks,
                    a.length,
                    Arrays.stream(a).average().orElseThrow(),
                    a[499],
                    a[949],
                    a[989],
                    a[999],
                    (rt.totalMemory() - rt.freeMemory()) / 1048576d);
            rows.add(row);
            System.out.println("VM_BENCH " + row);
            if (n == 200) {
              for (int cx = (origin.getX() - 2) >> 4; cx <= (origin.getX() + 22) >> 4; cx++)
                for (int cz = (origin.getZ() - 2) >> 4; cz <= (origin.getZ() + 14) >> 4; cz++)
                  w.setChunkForced(cx, cz, false);
              try {
                Files.write(Path.of("bench.csv"), rows);
              } catch (Exception e) {
                throw new IllegalStateException(e);
              }
              h.succeed();
            }
          });
    }
  }
}
