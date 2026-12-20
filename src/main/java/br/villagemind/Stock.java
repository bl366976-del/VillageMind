package br.villagemind;

import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;

final class Stock {
  // Dry run on copies, including stack components, before touching either live inventory.
  static SimpleContainer previewOak(Container from, SimpleContainer bag, int planks, int logs) {
    var preview = new SimpleContainer(bag.getContainerSize());
    for (int i = 0; i < bag.getContainerSize(); i++) preview.setItem(i, bag.getItem(i).copy());
    if (planks == 0 && logs == 0) return preview;
    if (from == null) return null;
    for (int i = 0; i < slots(from) && planks > 0; i++) {
      var stack = from.getItem(i);
      if (stack.is(Items.OAK_PLANKS))
        planks -= insert(preview, stack, Math.min(planks, stack.getCount()));
    }
    for (int i = 0; i < slots(from) && logs > 0; i++) {
      var stack = from.getItem(i);
      if (stack.is(Items.OAK_LOG)) logs -= insert(preview, stack, Math.min(logs, stack.getCount()));
    }
    return planks == 0 && logs == 0 ? preview : null;
  }

  static int slots(Container c) {
    return c instanceof Inventory ? Math.min(36, c.getContainerSize()) : c.getContainerSize();
  }

  static int insert(Container to, ItemStack stack, int limit) {
    int moved = 0;
    for (int pass = 0; pass < 2 && moved < limit; pass++)
      for (int i = 0; i < slots(to) && moved < limit; i++) {
        var dst = to.getItem(i);
        if (dst.isEmpty() != (pass == 1)
            || !to.canPlaceItem(i, stack)
            || !dst.isEmpty() && !ItemStack.isSameItemSameComponents(dst, stack)) continue;
        int amount =
            Math.min(
                limit - moved,
                Math.min(to.getMaxStackSize(stack), stack.getMaxStackSize()) - dst.getCount());
        if (amount <= 0) continue;
        to.setItem(i, stack.copyWithCount(dst.getCount() + amount));
        moved += amount;
      }
    if (moved > 0) to.setChanged();
    return moved;
  }

  static int move(Container from, Container to, Item type, int limit) {
    if (from == to || limit < 1) return 0;
    int moved = 0;
    for (int i = 0; i < slots(from) && moved < limit; i++) {
      var stack = from.getItem(i);
      if (stack.isEmpty() || stack.getItem() != type) continue;
      int n = insert(to, stack, Math.min(stack.getCount(), limit - moved));
      if (n > 0) {
        from.removeItem(i, n);
        moved += n;
      }
    }
    if (moved > 0) from.setChanged();
    return moved;
  }
}
