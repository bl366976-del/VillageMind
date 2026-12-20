package br.villagemind;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.*;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

final class Route {
  static final double PICKUP_RANGE = 2.25;
  BlockPos goal, waypoint;
  long since, replan;
  WalkTarget ours;
  boolean failed;

  // Aim just inside the accessible face. A center-only ray fails under roof edges.
  static Vec3 aim(Vec3 eye, BlockPos at) {
    return new Vec3(
        Math.clamp(eye.x, at.getX() + .08, at.getX() + .92),
        Math.clamp(eye.y, at.getY() + .42, at.getY() + .72),
        Math.clamp(eye.z, at.getZ() + .08, at.getZ() + .92));
  }

  static boolean clear(Villager v, Vec3 eye, BlockPos at) {
    return ray(v, eye, at, aim(eye, at)) || ray(v, eye, at, Vec3.atCenterOf(at));
  }

  static boolean ray(Villager v, Vec3 eye, BlockPos at, Vec3 center) {
    if (eye.distanceToSqr(center) > 12.25) return false;
    var hit =
        v.level()
            .clip(
                new ClipContext(
                    eye, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, v));
    return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(at);
  }

  static boolean reach(Villager v, BlockPos at) {
    return clear(v, v.getEyePosition(), at);
  }

  void release(Villager v) {
    if (ours != null && v.getBrain().getMemory(MemoryModuleType.WALK_TARGET).orElse(null) == ours) {
      v.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
      v.getNavigation().stop();
    }
    goal = null;
    ours = null;
    waypoint = null;
    replan = 0;
  }

  void approach(Villager v, Entity target, long now) {
    walk(v, target.blockPosition(), now, target);
  }

  void follow(Villager v, ServerPlayer player, long now) {
    double gap = v.distanceToSqr(player);
    float pace = gap >= 64 || player.isSprinting() && gap >= 25 ? .92f : gap >= 25 ? .72f : .53f;
    // MoveToTargetSink caches its speed when it starts a path. Update an active
    // path only while the brain still holds this request's own walk target.
    if (ours != null
        && ours.getSpeedModifier() != pace
        && v.getBrain().getMemory(MemoryModuleType.WALK_TARGET).orElse(null) == ours
        && !v.getNavigation().isDone()) {
      v.getNavigation().setSpeedModifier(pace);
    }
    if (gap < 25 && v.hasLineOfSight(player)) v.getLookControl().setLookAt(player, 25, 30);
    walk(v, player.blockPosition(), now, player, pace, true);
  }

  void walk(Villager v, BlockPos target, long now, Entity entity) {
    walk(v, target, now, entity, .57f, false);
  }

  private void walk(
      Villager v, BlockPos target, long now, Entity entity, float pace, boolean following) {
    if (!target.equals(goal)) {
      // Keep the current navigation path while a moving companion changes cells.
      if (!following) release(v);
      replan = 0;
      goal = target;
      since = now;
    }
    if (now - since >= 300) {
      failed = true;
      release(v);
      return;
    }
    if (entity != null && now - since < 35) waypoint = target;
    else if (now >= replan) {
      waypoint = entity == null ? vantage(v, target) : rendezvous(v, entity);
      replan = now + 25;
    }
    if (waypoint == null) return;
    var brain = v.getBrain();
    if (ours == null
        || brain.getMemory(MemoryModuleType.WALK_TARGET).orElse(null) != ours
        || ours.getSpeedModifier() != pace
        || !ours.getTarget().currentBlockPosition().equals(waypoint)) {
      ours =
          following && now - since < 35
              ? new WalkTarget(entity, pace, 2)
              : new WalkTarget(waypoint, pace, 0);
      brain.setMemoryWithExpiry(MemoryModuleType.WALK_TARGET, ours, 35);
    }
  }

  // A drop can rest on a ledge. The exact target cell need not be walkable.
  // Re-evaluate visibility and distance from the actual entity before every transfer.
  BlockPos rendezvous(Villager v, Entity other) {
    var world = v.level();
    var targets = new HashSet<BlockPos>();
    var at = other.blockPosition();
    for (int x = -2; x <= 2; x++)
      for (int z = -2; z <= 2; z++)
        for (int y = -2; y <= 1; y++) {
          var feet = at.offset(x, y, z);
          if (feet.equals(at) || feet.equals(v.blockPosition()) || !world.isLoaded(feet)) continue;
          var standing = Vec3.atBottomCenterOf(feet);
          if (standing.distanceToSqr(other.position()) >= PICKUP_RANGE * PICKUP_RANGE) continue;
          if (!world.getBlockState(feet).isAir()
              || !world.getBlockState(feet.above()).isAir()
              || !world.getBlockState(feet.below()).isFaceSturdy(world, feet.below(), Direction.UP))
            continue;
          var eye = standing.add(0, v.getEyeHeight(), 0);
          var ray =
              world.clip(
                  new ClipContext(
                      eye,
                      other.getEyePosition(),
                      ClipContext.Block.COLLIDER,
                      ClipContext.Fluid.NONE,
                      v));
          if (ray.getType() == HitResult.Type.MISS) targets.add(feet);
        }
    if (targets.isEmpty()) return at;
    var path = v.getNavigation().createPath(targets, 0);
    return path != null && path.canReach() ? path.getTarget() : at;
  }

  BlockPos vantage(Villager v, BlockPos at) {
    var world = v.level();
    var cells = new HashSet<BlockPos>();
    var near = new HashSet<BlockPos>();
    for (int x = -3; x <= 3; x++)
      for (int z = -3; z <= 3; z++)
        for (int y = -4; y <= 1; y++) {
          var feet = at.offset(x, y, z);
          if (feet.equals(v.blockPosition())
              || feet.equals(at)
              || feet.above().equals(at)
              || !world.isLoaded(feet)) continue;
          var eye = Vec3.atBottomCenterOf(feet).add(0, v.getEyeHeight(), 0);
          double squared = eye.distanceToSqr(aim(eye, at));
          if (squared > 12.25
              || !world.getBlockState(feet.below()).isFaceSturdy(world, feet.below(), Direction.UP))
            continue;
          if (!world.getBlockState(feet).isAir()
              || !world.getBlockState(feet.above()).isAir()
              || !clear(v, eye, at)) continue;
          cells.add(feet);
          if (squared < 3.0) near.add(feet);
        }
    if (cells.isEmpty()) return null;
    var path = near.isEmpty() ? null : v.getNavigation().createPath(near, 0);
    if (path == null || !path.canReach()) path = v.getNavigation().createPath(cells, 0);
    return path != null && path.canReach() ? path.getTarget() : null;
  }
}
