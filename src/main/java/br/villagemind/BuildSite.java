package br.villagemind;

import static br.villagemind.Workshop.Mark.OBRA;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.Blocks;

/** Snapshot of a loaded, marked site. Check again before placement. */
record BuildSite(BlockPos first, int missing, String problem) {
  private static BuildSite blocked(String message) {
    return new BuildSite(null, 0, message);
  }

  static BuildSite inspect(ServerPlayer player, Villager worker, Workshop shop, boolean checkAll) {
    var base = shop.pos(OBRA);
    var world = player.level();
    if (base == null || !VillageMind.options.build())
      return blocked("Obra indisponível. Confira a marca obra.");
    for (int x = 0; x < 4; x++)
      for (int z = 0; z < 4; z++) {
        var floor = base.offset(x, -1, z);
        if (!world.isLoaded(floor)
            || !world.getBlockState(floor).isFaceSturdy(world, floor, Direction.UP))
          return blocked("Preciso de uma base plana e carregada.");
        for (int y = 0; y < 4; y++) {
          var rel = new BlockPos(x, y, z);
          var pos = base.offset(rel);
          var state = world.getBlockState(pos);
          if (!state.isAir() && (!state.is(Blocks.OAK_PLANKS) || !Work.HOUSE.contains(rel)))
            return blocked("Lote ocupado. Preservei o que havia ali.");
        }
      }
    BlockPos first = null;
    int missing = 0;
    for (var rel : Work.HOUSE) {
      var pos = base.offset(rel);
      if (!world.getBlockState(pos).isAir()) continue;
      if ((checkAll || first == null) && !shop.permits(player, worker, OBRA, pos))
        return blocked("O lote tem posições sem autorização.");
      if (first == null) first = pos;
      missing++;
    }
    return new BuildSite(first, missing, null);
  }
}
