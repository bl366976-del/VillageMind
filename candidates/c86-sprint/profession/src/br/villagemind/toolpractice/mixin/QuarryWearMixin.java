package br.villagemind.toolpractice.mixin;

import br.villagemind.QuarryToolPractice;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(targets="br.villagemind.Work")
public abstract class QuarryWearMixin {
    @Redirect(method="harvest(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/npc/villager/Villager;Lbr/villagemind/Workshop;Lnet/minecraft/core/BlockPos;Lbr/villagemind/Workshop$Mark;Lnet/minecraft/world/item/Item;)Ljava/util/List;",
        at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private static void vm$observedWear(ItemStack tool,int amount,LivingEntity target,EquipmentSlot slot,
        ServerPlayer p,Villager v,@Coerce Object shop,BlockPos at,@Coerce Object mark,Item wanted){
        QuarryToolPractice.wear(tool,amount,target,slot,p,v,shop,at,mark,wanted);
    }
}
