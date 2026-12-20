package br.villagemind;

import static br.villagemind.Workshop.Mark.*;

import br.villagemind.Workshop.Mark;
import java.util.*;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.*;

final class Work {
  static boolean match(ServerLevel w, BlockPos pos, Mark mark) {
    if (!w.isLoaded(pos)) return false;
    var s = w.getBlockState(pos);
    return switch (mark) {
      case CORTE -> s.getBlock() == Blocks.OAK_LOG;
      case PEDREIRA ->
          s.getBlock() == Blocks.STONE
              && w.getBlockState(pos.below()).isFaceSturdy(w, pos.below(), Direction.UP)
              && w.getEntitiesOfClass(Entity.class, new AABB(pos.above()), Entity::isAlive)
                  .isEmpty();
      case HORTA -> s.getBlock() == Blocks.CARROTS && ((CropBlock) Blocks.CARROTS).isMaxAge(s);
      default -> false;
    };
  }

  static boolean tool(Villager v, Mark mark) {
    var stack = v.getOffhandItem();
    return mark == HORTA
        || mark == CORTE && stack.is(ItemTags.AXES)
        || mark == PEDREIRA
            && stack.is(ItemTags.PICKAXES)
            && stack.isCorrectToolForDrops(Blocks.STONE.defaultBlockState());
  }

  static List<UUID> harvest(ServerPlayer p, Villager v, Workshop shop, BlockPos at, Mark mark) {
    var w = p.level();
    if (!VillageMind.options.harvest()
        || !shop.permits(p, v, mark, at)
        || !match(w, at, mark)
        || !Route.reach(v, at)
        || !tool(v, mark)
        || !w.getGameRules().get(GameRules.BLOCK_DROPS)) return List.of();
    var state = w.getBlockState(at);
    var tool = mark == HORTA ? ItemStack.EMPTY : v.getOffhandItem();
    if (!PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(w, p, at, state, null))
      return List.of();
    var drops = Block.getDrops(state, w, at, null, v, tool);
    var expected =
        switch (mark) {
          case CORTE -> Items.OAK_LOG;
          case PEDREIRA -> Items.COBBLESTONE;
          case HORTA -> Items.CARROT;
          default -> Items.AIR;
        };
    if (drops.stream()
        .noneMatch(stack -> stack.getItem() == expected && v.getInventory().canAddItem(stack)))
      return List.of();
    if (w.getBlockState(at) != state || !w.destroyBlock(at, false, v, 128)) return List.of();
    if (mark != HORTA) tool.hurtAndBreak(1, v, EquipmentSlot.OFFHAND);
    // Keep cut logs at the exposed side of the block instead of flinging them
    // sideways into a neighboring trunk. They still fall, exist as entities,
    // and require normal navigation, visibility and inventory space to collect.
    var cutFace = mark == CORTE ? cutPoint(v, at) : null;
    var ids = new ArrayList<UUID>();
    for (var stack : drops) {
      if (stack.isEmpty()) continue;
      var drop =
          cutFace == null
              ? new ItemEntity(w, at.getX() + .5, at.getY() + .25, at.getZ() + .5, stack)
              : new ItemEntity(w, cutFace.x, cutFace.y, cutFace.z, stack);
      if (cutFace != null) drop.setDeltaMovement(Vec3.ZERO);
      if (w.addFreshEntity(drop)) ids.add(drop.getUUID());
    }
    PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(w, p, at, state, null);
    return ids;
  }

  // An item spans a quarter block. Leave clearance on both axes, even at corners.
  static Vec3 cutPoint(Villager v, BlockPos at) {
    var eye = v.getEyePosition();
    var p =
        new Vec3(
            Math.clamp(eye.x, at.getX() + .18, at.getX() + .82),
            at.getY() + .25,
            Math.clamp(eye.z, at.getZ() + .18, at.getZ() + .82));
    if (Route.ray(v, eye, at, p)) return p;
    return Vec3.atCenterOf(at);
  }

  static boolean withinReach(Villager v, ItemEntity e) {
    return e.level() == v.level()
        && e.isAlive()
        && v.closerThan(e, Route.PICKUP_RANGE)
        && v.hasLineOfSight(e);
  }

  static int pickup(Villager v, ItemEntity e, Item type, int max) {
    if (!withinReach(v, e) || e.getItem().getItem() != type) return 0;
    var stack = e.getItem();
    int n = Stock.insert(v.getInventory(), stack, Math.min(max, stack.getCount()));
    if (n == stack.getCount()) e.discard();
    else if (n > 0) e.setItem(stack.copyWithCount(stack.getCount() - n));
    return n;
  }

  static final List<BlockPos> HOUSE = house();

  static List<BlockPos> house() {
    var result = new ArrayList<BlockPos>();
    for (int y = 0; y < 4; y++)
      for (int z = 3; z >= 0; z--)
        for (int x = 0; x < 4; x++) {
          boolean hole = z == 0 && x == 1 && y < 2 || y == 1 && (x == 0 || x == 3) && z == 2;
          if (!hole && (y == 3 || x == 0 || x == 3 || z == 0 || z == 3))
            result.add(new BlockPos(x, y, z));
        }
    // Build the roof from the rear support before closing the lintels.
    var support = new BlockPos(0, 2, 3);
    result.sort(
        java.util.Comparator.comparingInt(
            pos ->
                pos.getY() < 2 ? pos.getY() : pos.equals(support) ? 2 : pos.getY() == 3 ? 3 : 4));
    return List.copyOf(result);
  }

  static boolean place(ServerPlayer p, Villager v, Workshop shop, BlockPos at, boolean wheat) {
    var w = p.level();
    var bag = v.getInventory();
    Item item = wheat ? Items.WHEAT_SEEDS : Items.OAK_PLANKS;
    if (!(wheat ? VillageMind.options.harvest() : VillageMind.options.build())
        || !shop.permits(p, v, wheat ? HORTA : OBRA, at)
        || !Route.reach(v, at)
        || !w.getBlockState(at).isAir()
        || bag.countItem(item) < 1) return false;
    if (wheat) {
      if (w.getBlockState(at.below()).getBlock() != Blocks.FARMLAND
          || !Blocks.WHEAT.defaultBlockState().canSurvive(w, at)) return false;
    } else if (!HOUSE.contains(at.subtract(shop.pos(OBRA)))
        || !w.getEntitiesOfClass(Entity.class, new AABB(at), Entity::isAlive).isEmpty())
      return false;
    var state = (wheat ? Blocks.WHEAT : Blocks.OAK_PLANKS).defaultBlockState();
    if (!w.setBlockAndUpdate(at, state)) return false;
    bag.removeItemType(item, 1);
    if (w.getBlockState(at).getBlock() != state.getBlock()) return false;
    Gesture.show(v, wheat ? Gesture.PLANT : Gesture.PLACE);
    return true;
  }

  // Tight bounding boxes matching the shaped crafting inputs. The server recipe
  // manager remains authoritative, including when a datapack changes a recipe.
  enum ToolPlan {
    PICK(Items.STONE_PICKAXE, 3, "###", " | ", " | "),
    AXE(Items.STONE_AXE, 3, "##", "#|", " |"),
    HOE(Items.STONE_HOE, 2, "##", " |", " |"),
    SHOVEL(Items.STONE_SHOVEL, 1, "#", "|", "|");
    final Item product;
    final int stone;
    final List<String> rows;

    ToolPlan(Item product, int stone, String... pattern) {
      this.product = product;
      this.stone = stone;
      this.rows = List.of(pattern);
    }

    static ToolPlan of(Order.Goods goods) {
      return switch (goods) {
        case AXE -> AXE;
        case HOE -> HOE;
        case SHOVEL -> SHOVEL;
        default -> PICK;
      };
    }
  }

  static boolean craft(ServerPlayer p, Villager v, Workshop shop, ToolPlan plan) {
    var at = shop.pos(BANCADA);
    var w = p.level();
    var bag = v.getInventory();
    if (at == null
        || !shop.permits(p, v, BANCADA, at)
        || !Route.reach(v, at)
        || w.getBlockState(at).getBlock() != Blocks.CRAFTING_TABLE) return false;
    if (bag.countItem(Items.COBBLESTONE) < plan.stone || bag.countItem(Items.STICK) < 2)
      return false;
    var copy = new SimpleContainer(bag.getContainerSize());
    for (int i = 0; i < copy.getContainerSize(); i++) copy.setItem(i, bag.getItem(i).copy());
    var grid = new ArrayList<ItemStack>();
    for (String row : plan.rows)
      for (char slot : row.toCharArray())
        grid.add(
            switch (slot) {
              case '#' -> copy.removeItemType(Items.COBBLESTONE, 1);
              case '|' -> copy.removeItemType(Items.STICK, 1);
              default -> ItemStack.EMPTY;
            });
    var input = CraftingInput.of(plan.rows.getFirst().length(), plan.rows.size(), grid);
    var recipe = w.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, w);
    if (recipe.isEmpty()) return false;
    var recipeValue = recipe.get().value();
    var out = recipeValue.assemble(input);
    if (out.getItem() != plan.product
        || out.getCount() != 1
        || recipeValue.getRemainingItems(input).stream().anyMatch(a -> !a.isEmpty())
        || Stock.insert(copy, out, 1) != 1) return false;
    for (int i = 0; i < copy.getContainerSize(); i++) bag.setItem(i, copy.getItem(i));
    bag.setChanged();
    return true;
  }
}
