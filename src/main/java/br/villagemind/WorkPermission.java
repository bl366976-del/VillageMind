package br.villagemind;

import net.fabricmc.fabric.api.event.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;

public interface WorkPermission {
  Event<WorkPermission> CHECK =
      EventFactory.createArrayBacked(
          WorkPermission.class,
          handlers ->
              (p, v, pos, operation) -> {
                for (var h : handlers) if (!h.allow(p, v, pos, operation)) return false;
                return true;
              });

  boolean allow(ServerPlayer p, Villager v, BlockPos pos, String operation);
}
