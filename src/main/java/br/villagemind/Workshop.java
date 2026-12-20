package br.villagemind;

import java.util.*;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.Container;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.*;

final class Workshop {
  enum Mark {
    ORIGEM,
    DESTINO,
    CORTE,
    HORTA,
    BANCADA,
    OBRA,
    PEDREIRA,
    SERRARIA,
    PROJETO
  }

  static final AttachmentType<String> KEY = Journal.key("workshop");
  UUID owner;
  String dimension;
  Long protectedBase;
  boolean loggingPaused;

  boolean protectedTree(BlockPos at) {
    if (loggingPaused) return true;
    if (protectedBase == null) return false;
    var center = BlockPos.of(protectedBase);
    long dx = at.getX() - center.getX(), dz = at.getZ() - center.getZ();
    return dx * dx + dz * dz <= 144;
  }

  String protect(ServerPlayer player, Villager v, boolean locate) {
    if (!owns(player)) return "Só o responsável desta oficina pode registrar a base.";
    if (protectedBase != null)
      return "Já evito cortar árvores num raio de 12 blocos de "
          + BlockPos.of(protectedBase).toShortString()
          + ".";
    if (locate && !loggingPaused) return "Peça primeiro para eu evitar o corte perto da base.";
    if (locate) protectedBase = player.blockPosition().asLong();
    loggingPaused = !locate;
    save(v);
    return locate
        ? "Vou proteger as árvores num raio de 12 blocos daqui, em "
            + player.blockPosition().toShortString()
            + "."
        : "Suspendi o corte. Na sua base, me diga “minha base fica aqui”.";
  }

  EnumMap<Mark, Long> marks = new EnumMap<>(Mark.class);

  static Workshop get(Villager v) {
    String data = Journal.target(v).getAttached(KEY);
    if (data != null)
      try {
        var shop = Journal.JSON.fromJson(data, Workshop.class);
        if (shop != null && shop.marks != null) return shop;
      } catch (RuntimeException e) {
        VillageMind.LOG.warn("Oficina inválida {}", v.getUUID());
      }
    return new Workshop();
  }

  void save(Villager v) {
    Journal.target(v).setAttached(KEY, Journal.JSON.toJson(this));
  }

  BlockPos pos(Mark mark) {
    var n = marks.get(mark);
    return n == null ? null : BlockPos.of(n);
  }

  boolean owns(ServerPlayer p) {
    return p.getUUID().equals(owner)
        && p.level().dimension().identifier().toString().equals(dimension);
  }

  String mark(ServerPlayer p, Villager v, Mark m) {
    if (!(p.pick(6, 1, false) instanceof BlockHitResult hit)
        || hit.getType() != HitResult.Type.BLOCK) return "Olhe para o bloco a até seis blocos.";
    var at = hit.getBlockPos();
    var state = p.level().getBlockState(at);
    var b = state.getBlock();
    boolean legal =
        switch (m) {
          case ORIGEM, DESTINO ->
              b == Blocks.BARREL
                  || b == Blocks.CHEST && state.getValue(ChestBlock.TYPE) == ChestType.SINGLE;
          case CORTE -> b == Blocks.OAK_LOG;
          case HORTA -> b == Blocks.CARROTS || b == Blocks.FARMLAND || b == Blocks.WHEAT;
          case PROJETO -> b == Workstations.desk;
          case SERRARIA -> b == Sawmill.BLOCK;
          case BANCADA -> b == Blocks.CRAFTING_TABLE;
          case PEDREIRA -> b == Blocks.STONE;
          case OBRA -> state.isFaceSturdy(p.level(), at, Direction.UP);
        };
    if (!legal) return "Bloco incompatível com a marca.";
    if (m == Mark.OBRA || b == Blocks.FARMLAND) at = at.above();
    if (m == Mark.ORIGEM && at.equals(pos(Mark.DESTINO))
        || m == Mark.DESTINO && at.equals(pos(Mark.ORIGEM)))
      return "Origem e destino precisam ser diferentes.";
    String dim = p.level().dimension().identifier().toString();
    if (!dim.equals(dimension)) {
      dimension = dim;
      marks.clear();
      protectedBase = null;
      loggingPaused = false;
    }
    if (owner == null) owner = p.getUUID();
    marks.put(m, at.asLong());
    save(v);
    return m + " em " + at.toShortString();
  }

  boolean permits(ServerPlayer p, Villager v, Mark m, BlockPos at) {
    var w = p.level();
    var start = pos(m);
    if (start == null
        || !owns(p)
        || !p.isAlive()
        || p.isSpectator()
        || !p.getAbilities().mayBuild
        || v.level() != w
        || !w.isLoaded(at)
        || !w.getWorldBorder().isWithinBounds(at)
        || !w.getGameRules().get(GameRules.MOB_GRIEFING)
        || !p.mayInteract(w, at)) return false;
    int x = at.getX() - start.getX(), y = at.getY() - start.getY(), z = at.getZ() - start.getZ();
    boolean inside =
        switch (m) {
          case CORTE ->
              !protectedTree(at) && Math.abs(x) <= 2 && Math.abs(z) <= 2 && y >= 0 && y < 5;
          case HORTA -> Math.abs(x) <= 2 && Math.abs(z) <= 2 && y == 0;
          case PEDREIRA -> Math.abs(x) <= 1 && Math.abs(z) <= 1 && y == 0;
          case OBRA -> x >= 0 && x < 4 && z >= 0 && z < 4 && y >= 0 && y < 4;
          default -> at.equals(start);
        };
    return inside && WorkPermission.CHECK.invoker().allow(p, v, at, m.name());
  }

  Container bin(ServerPlayer p, Villager v, Mark m) {
    var at = pos(m);
    if (at == null || !permits(p, v, m, at) || !Route.reach(v, at)) return null;
    var w = p.level();
    if (!(w.getBlockEntity(at) instanceof RandomizableContainerBlockEntity bin)
        || bin.getLootTable() != null
        || !bin.canOpen(p)) return null;
    var state = w.getBlockState(at);
    if (state.getBlock() == Blocks.BARREL
        || state.getBlock() == Blocks.CHEST
            && state.getValue(ChestBlock.TYPE) == ChestType.SINGLE
            && !ChestBlock.isChestBlockedAt(w, at)) return bin;
    return null;
  }
}
