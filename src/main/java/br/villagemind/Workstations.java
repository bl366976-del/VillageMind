package br.villagemind;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;

final class Workstations {
  static Block desk;

  static void register() {
    Sawmill.BLOCK = station("sawmill");
    desk = station("drafting_table");
    UseBlockCallback.EVENT.register(
        (user, world, hand, hit) -> {
          var pos = hit.getBlockPos();
          if (hand != InteractionHand.MAIN_HAND
              || !user.getMainHandItem().isEmpty()
              || user.isShiftKeyDown()
              || user.isSpectator()
              || !world.isLoaded(pos)
              || !world.getBlockState(pos).is(desk)) return InteractionResult.PASS;
          if (user instanceof ServerPlayer p) {
            if (!p.isAlive() || p.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) > 36)
              return InteractionResult.FAIL;
            var v = VillageMind.selected(p);
            if (v != null && pos.equals(Workshop.get(v).pos(Workshop.Mark.PROJETO)))
              Conversation.send(p, "orçamento", true);
            else if (v != null)
              VillageMind.say(p, "Selecione a mesa marcada com /aldeao oficina projeto.");
          }
          return InteractionResult.SUCCESS;
        });
  }

  static Block station(String name) {
    var id = Identifier.fromNamespaceAndPath("villagemind", name);
    var blockKey = ResourceKey.create(Registries.BLOCK, id);
    var properties =
        BlockBehaviour.Properties.of()
            .setId(blockKey)
            .strength(2.5f)
            .sound(BlockSoundSets.WOOD)
            .mapColor(MapColor.WOOD);
    Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, new Block(properties));
    var itemKey = ResourceKey.create(Registries.ITEM, id);
    Registry.register(
        BuiltInRegistries.ITEM,
        itemKey,
        new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
    var tab =
        ResourceKey.create(
            Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("functional_blocks"));
    CreativeModeTabEvents.modifyOutputEvent(tab).register(output -> output.accept(block));
    return block;
  }
}
