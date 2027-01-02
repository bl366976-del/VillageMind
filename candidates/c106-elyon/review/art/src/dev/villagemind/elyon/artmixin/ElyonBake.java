package dev.villagemind.elyon.artmixin;
import dev.villagemind.elyon.ElyonRenderer;
import net.minecraft.client.renderer.entity.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(EntityRenderers.class)
abstract class ElyonBake {
    @Inject(method="createEntityRenderers",at=@At("HEAD"))
    private static void elyon$bake(EntityRendererProvider.Context context, CallbackInfoReturnable<?> ci) {
        ElyonRenderer.reload(context);
    }
}
