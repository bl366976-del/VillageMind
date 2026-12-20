package br.villagemind;

import static br.villagemind.Workshop.Mark.SERRARIA;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;

/** Operator-marked workstation. Inputs, output and progress travel with the worker. */
final class Sawmill {
  static Block BLOCK;

  static boolean validQuantity(int amount) {
    return amount >= 4 && amount <= 64 && amount % 4 == 0;
  }

  static void step(Job job, ServerPlayer player, Villager worker, Workshop shop, long now) {
    var bag = worker.getInventory();
    if (job.boards == job.order.amount()) {
      if (!job.close(player, worker, now)) return;
      int sent =
          Stock.move(bag, player.getInventory(), Items.OAK_PLANKS, job.boards - job.delivered);
      if (sent > 0) Gesture.show(worker, Gesture.OFFER);
      job.delivered += sent;
      if (job.delivered == job.boards) job.complete("Tábuas serradas e entregues.");
      else if (sent == 0) job.finish("Não consegui entregar o restante. Confira os inventários.");
      return;
    }
    if (!available(player, worker, shop)) {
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
    saw(job, player, worker, shop, now, job.order.amount());
  }

  static boolean available(ServerPlayer player, Villager worker, Workshop shop) {
    var pos = shop.pos(SERRARIA);
    return VillageMind.options.sawmill()
        && pos != null
        && shop.permits(player, worker, SERRARIA, pos)
        && player.level().getBlockState(pos).is(BLOCK);
  }

  static void saw(
      Job job, ServerPlayer player, Villager worker, Workshop shop, long now, int target) {
    var pos = shop.pos(SERRARIA);
    var bag = worker.getInventory();
    job.stage = "Serrando tábuas · " + job.boards + "/" + target + " prontas";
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
    Gesture.show(worker, Gesture.SAW);
    worker.swing(
        net.minecraft.world.InteractionHand.MAIN_HAND,
        net.minecraft.world.item.component.SwingAnimation.DEFAULT,
        true);
  }

  // Stage the entire transaction in a copy before changing a single live slot.
  private static boolean process(ServerPlayer player, SimpleContainer bag) {
    var copy = new SimpleContainer(bag.getContainerSize());
    for (int i = 0; i < copy.getContainerSize(); i++) copy.setItem(i, bag.getItem(i).copy());
    if (!stageBatch(player, copy)) return false;
    for (int i = 0; i < copy.getContainerSize(); i++) bag.setItem(i, copy.getItem(i));
    bag.setChanged();
    return true;
  }

  // Both planning and execution use the server recipe. Only call on a disposable copy.
  static boolean stageBatch(ServerPlayer player, SimpleContainer staged) {
    var log = staged.removeItemType(Items.OAK_LOG, 1);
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
        || Stock.insert(staged, out, 4) != 4) return false;
    return true;
  }
}
