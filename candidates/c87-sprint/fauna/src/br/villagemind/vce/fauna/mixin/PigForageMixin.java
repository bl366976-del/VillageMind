package br.villagemind.vce.fauna.mixin;
import br.villagemind.vce.fauna.PigForageGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Pig.class)
abstract class PigForageMixin extends Animal {
    protected PigForageMixin(EntityType<? extends Animal> type,Level level){super(type,level);}
    @Inject(method="registerGoals",at=@At("TAIL"))
    private void villagemind$forage(CallbackInfo ci){
        Pig pig=(Pig)(Object)this;
        if(pig.getType()==EntityTypes.PIG)goalSelector.addGoal(5,new PigForageGoal(pig));
    }
}
