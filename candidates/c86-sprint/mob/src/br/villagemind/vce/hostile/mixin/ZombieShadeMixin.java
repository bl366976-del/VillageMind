package br.villagemind.vce.hostile.mixin;
import br.villagemind.vce.hostile.ZombieShadeGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Zombie.class)
abstract class ZombieShadeMixin extends Monster {
    protected ZombieShadeMixin(EntityType<? extends Monster> type,Level level){super(type,level);}
    @Inject(method="registerGoals",at=@At("TAIL"))
    private void villagemind$seekShade(CallbackInfo ci){
        Zombie z=(Zombie)(Object)this;
        if(z.getType()==EntityTypes.ZOMBIE)goalSelector.addGoal(5,new ZombieShadeGoal(z));
    }
}
