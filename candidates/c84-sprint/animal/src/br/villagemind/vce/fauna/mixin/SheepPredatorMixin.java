package br.villagemind.vce.fauna.mixin;

import br.villagemind.vce.fauna.SheepPredatorGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Add a narrow native MOVE goal after vanilla's grass-eating goal. */
@Mixin(Sheep.class)
abstract class SheepPredatorMixin extends Animal {
    protected SheepPredatorMixin(EntityType<? extends Animal> type,Level level){super(type,level);}
    @Inject(method="registerGoals",at=@At("TAIL"))
    private void villagemind$predatorCaution(CallbackInfo ci){
        goalSelector.addGoal(5,new SheepPredatorGoal((Sheep)(Object)this));
    }
}
