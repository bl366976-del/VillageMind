package br.villagemind.repairlearning.mixin;

import br.villagemind.MendEconomy;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(targets="br.villagemind.Services")
public abstract class MendEconomyMixin {
    @Inject(method="batch",at=@At("HEAD"),cancellable=true)
    private static void vm$repairInputChoice(@Coerce Object j,ServerPlayer p,Villager v,@Coerce Object shop,
                                           @Coerce Object action,SimpleContainer after,long now,CallbackInfoReturnable<List<ItemStack>> cir){
        var improved=MendEconomy.optimized(j,p,v,shop,action,after,now);
        if(improved!=null)cir.setReturnValue(improved);
    }
    @Inject(method="step",at=@At(value="INVOKE",target="Lbr/villagemind/Services;commit(Lnet/minecraft/world/SimpleContainer;Lnet/minecraft/world/Container;)V",shift=At.Shift.AFTER))
    private static void vm$observeCommittedWaste(@Coerce Object j,ServerPlayer p,Villager v,@Coerce Object shop,long now,CallbackInfo ci,
                                               @Local(index=10) SimpleContainer staged,
                                               @Local(index=11) List<?> used,
                                               @Local(index=13) ItemStack out){
        MendEconomy.committed(j,p,v,shop,staged,used,out);
    }
}
