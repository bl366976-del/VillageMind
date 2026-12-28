package br.villagemind.vce.fauna.mixin;
import br.villagemind.vce.fauna.CowHerdGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Cow inherits the native goal registry from AbstractCow (also Mooshroom). */
@Mixin(AbstractCow.class)
abstract class CowHerdMixin extends Animal {
    protected CowHerdMixin(EntityType<? extends Animal> type,Level level){super(type,level);}
    @Inject(method="registerGoals",at=@At("TAIL"))
    private void villagemind$herd(CallbackInfo ci){
        if((Object)this instanceof Cow cow)goalSelector.addGoal(4,new CowHerdGoal(cow));
    }
}
