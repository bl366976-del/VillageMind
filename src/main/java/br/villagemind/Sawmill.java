package br.villagemind;

import static br.villagemind.Workshop.Mark.SERRARIA;

import java.util.List;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Operator-marked workstation. Inputs, output and progress travel with the worker. */
final class Sawmill {
  static Block BLOCK;

  static void register() {
    var id = Identifier.fromNamespaceAndPath("villagemind", "sawmill");
    var blockKey = ResourceKey.create(Registries.BLOCK, id);
    var properties =
        BlockBehaviour.Properties.of()
            .setId(blockKey)
            .strength(2.5f)
            .sound(BlockSoundSets.WOOD)
            .mapColor(MapColor.WOOD);
    BLOCK = Registry.register(BuiltInRegistries.BLOCK, blockKey, new Block(properties));
    var itemKey = ResourceKey.create(Registries.ITEM, id);
    Registry.register(
        BuiltInRegistries.ITEM,
        itemKey,
        new BlockItem(BLOCK, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
    var tab =
        ResourceKey.create(
            Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("functional_blocks"));
    CreativeModeTabEvents.modifyOutputEvent(tab).register(output -> output.accept(BLOCK));
  }

  static boolean validQuantity(int amount) {
    return amount >= 4 && amount <= 64 && amount % 4 == 0;
  }

  static void step(Job job, ServerPlayer player, Villager worker, Workshop shop, long now) {
    var bag = worker.getInventory();
    if (job.boards == job.order.amount()) {
      if (!job.close(player, worker, now)) return;
      int sent =
          Stock.move(bag, player.getInventory(), Items.OAK_PLANKS, job.boards - job.delivered);
      job.delivered += sent;
      if (job.delivered == job.boards) job.complete("Tábuas serradas e entregues.");
      else if (sent == 0) job.finish("Não consegui entregar o restante. Confira os inventários.");
      return;
    }
    var pos = shop.pos(SERRARIA);
    var level = player.level();
    if (!VillageMind.options.sawmill()
        || pos == null
        || !shop.permits(player, worker, SERRARIA, pos)
        || !level.getBlockState(pos).is(BLOCK)) {
      job.finish("Preciso de uma serraria marcada e autorizada.");
      return;
    }
    int needed = (job.order.amount() - job.boards) / 4;
    int available = bag.countItem(Items.OAK_LOG);
    if (available < needed) {
      job.ready = 0;
      job.obtain(player, worker, shop, Items.OAK_LOG, needed - available, now);
      return;
    }
    job.stage = "Serrando tábuas · " + job.boards + "/" + job.order.amount() + " prontas";
    if (!job.approach(worker, pos, now, false)) {
      job.ready = 0;
      return;
    }
    if (job.ready == 0) {
      job.ready = now + 20;
      return;
    }
    if (now < job.ready) return;
    job.ready = 0;
    if (!process(player, bag)) {
      job.finish("Confira a receita de tábuas e o espaço na mochila.");
      return;
    }
    job.boards += 4;
    worker.swing(
        net.minecraft.world.InteractionHand.MAIN_HAND,
        net.minecraft.world.item.component.SwingAnimation.DEFAULT,
        true);
  }

  // Stage the entire transaction in a copy before changing a single live slot.
  private static boolean process(ServerPlayer player, SimpleContainer bag) {
    var copy = new SimpleContainer(bag.getContainerSize());
    for (int i = 0; i < copy.getContainerSize(); i++) copy.setItem(i, bag.getItem(i).copy());
    var log = copy.removeItemType(Items.OAK_LOG, 1);
    if (log.isEmpty()) return false;
    var input = CraftingInput.of(1, 1, List.of(log));
    var level = player.level();
    var recipe = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level);
    if (recipe.isEmpty()) return false;
    var value = recipe.get().value();
    var out = value.assemble(input);
    if (!out.is(Items.OAK_PLANKS)
        || out.getCount() != 4
        || value.getRemainingItems(input).stream().anyMatch(stack -> !stack.isEmpty())
        || Stock.insert(copy, out, 4) != 4) return false;
    for (int i = 0; i < copy.getContainerSize(); i++) bag.setItem(i, copy.getItem(i));
    bag.setChanged();
    return true;
  }
}
