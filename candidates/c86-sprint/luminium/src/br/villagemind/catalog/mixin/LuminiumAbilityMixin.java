package br.villagemind.catalog.mixin;
import br.villagemind.catalog.CatalogGolem;
import br.villagemind.catalog.ability.CatalogAbilities;
import br.villagemind.catalog.ability.LuminiumTorch;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(CatalogAbilities.class)
public class LuminiumAbilityMixin{
 @Inject(method="use",at=@At("HEAD"),cancellable=true)
 private static void vm$luminium(CatalogGolem g,ServerPlayer p,InteractionHand h,CallbackInfoReturnable<InteractionResult> cir){
  var r=LuminiumTorch.use(g,p,h);if(r!=InteractionResult.PASS)cir.setReturnValue(r);
 }
}
