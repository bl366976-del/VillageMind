package br.villagemind.worklearn.mixin;
import br.villagemind.WorkLearning;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="br.villagemind.Route")
public abstract class RouteWorkLearningMixin implements WorkLearning.RouteAccess {
    @Unique private transient WorkLearning.Scope vm$scope;
    @Override public WorkLearning.Scope vm$workScope(){return vm$scope;}
    @Override public void vm$setWorkScope(WorkLearning.Scope scope){vm$scope=scope;}
    @Inject(method="release",at=@At("HEAD"))
    private void vm$release(Villager v,CallbackInfo ci){WorkLearning.beforeRouteRelease(this,vm$scope,v);}
}
