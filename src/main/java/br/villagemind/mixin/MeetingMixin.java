package br.villagemind.mixin;

import br.villagemind.Journal;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
abstract class MeetingMixin {
  @Inject(
      method = "gossip",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/entity/ai/gossip/GossipContainer;transferFrom(Lnet/minecraft/world/entity/ai/gossip/GossipContainer;Lnet/minecraft/util/RandomSource;I)I"))
  private void report(ServerLevel world, Villager other, long time, CallbackInfo callback) {
    Journal.meet((Villager) (Object) this, other, time);
  }
}
