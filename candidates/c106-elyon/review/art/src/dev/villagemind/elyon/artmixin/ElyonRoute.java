package dev.villagemind.elyon.artmixin;
import dev.villagemind.elyon.ElyonRenderer;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
abstract class ElyonRoute {
    @Inject(method="getRenderer(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer;", at=@At("HEAD"), cancellable=true)
    private void elyon$extract(Entity e, CallbackInfoReturnable<EntityRenderer<?,?>> ci) {
        if(e instanceof Villager v && ElyonRenderer.matches(v)) ci.setReturnValue(ElyonRenderer.current());
    }
    @Inject(method="getRenderer(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)Lnet/minecraft/client/renderer/entity/EntityRenderer;", at=@At("HEAD"), cancellable=true)
    private void elyon$submit(EntityRenderState s, CallbackInfoReturnable<EntityRenderer<?,?>> ci) {
        if(s instanceof ElyonRenderer.State) ci.setReturnValue(ElyonRenderer.current());
    }
}
