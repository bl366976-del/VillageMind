package br.villagemind.client.mixin;
import br.villagemind.client.SlimeContactMotion;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Client-only observation of actual native physical contact events. */
@Mixin(AbstractCubeMob.class)
public abstract class SlimeContactObserver implements SlimeContactMotion.Carrier {
    @Unique private SlimeContactMotion.History vm$history;
    @Override public SlimeContactMotion.History vm$contactHistory(){return vm$history;}
    @Inject(method="tick",at=@At("RETURN"))
    private void vm$contactTick(CallbackInfo ci){
        AbstractCubeMob mob=(AbstractCubeMob)(Object)this;
        if(!SlimeContactMotion.eligible(mob))return;
        float target=mob.targetSquish;
        if(!SlimeContactMotion.landing(target)&&!SlimeContactMotion.lifting(target))return;
        if(vm$history==null)vm$history=new SlimeContactMotion.History();
        SlimeContactMotion.observe(vm$history,mob.tickCount,target);
    }
}
