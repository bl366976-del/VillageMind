package br.villagemind.mixin;

import br.villagemind.Journal;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerMakeLove.class)
abstract class FamilyMixin {
  @Inject(method = "breed", at = @At("RETURN"))
  private void record(
      ServerLevel world,
      Villager a,
      Villager b,
      CallbackInfoReturnable<Optional<Villager>> result) {
    result.getReturnValue().ifPresent(child -> Journal.birth(a, b, child));
  }
}
