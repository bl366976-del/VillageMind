package br.villagemind;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.npc.villager.Villager;

/** Server-thread leases. A disconnected worker never holds a permanent claim. */
final class PlotBook {
  private record Lease(String dimension, BlockPos base, long until) {
    boolean overlaps(String other, BlockPos at) {
      return dimension.equals(other)
          && Math.abs(base.getX() - at.getX()) < 4
          && Math.abs(base.getZ() - at.getZ()) < 4
          && Math.abs(base.getY() - at.getY()) <= 4;
    }
  }

  private final Map<UUID, Lease> leases = new HashMap<>();

  boolean reserve(Villager worker, BlockPos base, long now) {
    var id = worker.getUUID();
    String dim = worker.level().dimension().identifier().toString();
    leases.values().removeIf(lease -> lease.until <= now);
    for (var entry : leases.entrySet())
      if (!entry.getKey().equals(id) && entry.getValue().overlaps(dim, base)) return false;
    leases.put(id, new Lease(dim, base.immutable(), now + 240));
    return true;
  }

  void release(Villager worker) {
    leases.remove(worker.getUUID());
  }

  int count() {
    return leases.size();
  }
}
