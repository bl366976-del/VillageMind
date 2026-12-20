package br.villagemind.mixin;

import br.villagemind.client.ResidentRenderer;
import java.util.Map;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderers.class)
abstract class ResidentRenderMixin {
  @Inject(method = "createEntityRenderers", at = @At("RETURN"), cancellable = true)
  private static void villagemindResidents(
      EntityRendererProvider.Context context,
      CallbackInfoReturnable<Map<EntityType<?>, EntityRenderer<?, ?>>> result) {
    var original = result.getReturnValue();
    var updated = ResidentRenderer.install(context, original);
    if (updated != original) result.setReturnValue(updated);
  }
}
