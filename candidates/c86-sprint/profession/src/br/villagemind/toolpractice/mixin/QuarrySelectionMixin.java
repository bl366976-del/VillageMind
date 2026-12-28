package br.villagemind.toolpractice.mixin;

import br.villagemind.QuarryToolPractice;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(targets="br.villagemind.FieldKit")
public abstract class QuarrySelectionMixin {
    @Redirect(method="ready",at=@At(value="INVOKE",target="Lbr/villagemind/FieldKit;best(Lnet/minecraft/world/Container;Lbr/villagemind/Workshop$Mark;Lnet/minecraft/world/level/block/state/BlockState;)I"))
    private static int vm$budgetTool(Container rack,@Coerce Object mark,BlockState state,
        @Coerce Object j,ServerPlayer p,Villager v,@Coerce Object shop,long now,@Coerce Object originalMark,BlockState originalState){
        return QuarryToolPractice.select(rack,mark,state,j,p,v,shop);
    }
}
