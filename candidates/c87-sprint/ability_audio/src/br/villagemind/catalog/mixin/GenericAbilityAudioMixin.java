package br.villagemind.catalog.mixin;
import br.villagemind.catalog.CatalogGolem;
import br.villagemind.catalog.ability.CatalogAbilities;
import br.villagemind.catalog.audio.GenericAbilityAudio;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Success callsite only: all prior resource/authorization/effect failures and special
 * method returns bypass this injection. No new timer or callback on generic tick. */
@Mixin(CatalogAbilities.class)
public abstract class GenericAbilityAudioMixin {
    @Inject(method="use",at=@At(value="INVOKE",target="Lbr/villagemind/catalog/CatalogGolem;commitAbility(I)V",shift=At.Shift.AFTER))
    private static void c87$committed(CatalogGolem g,ServerPlayer p,InteractionHand hand,CallbackInfoReturnable<InteractionResult> ci){
        GenericAbilityAudio.committed(g,p);
    }
}
