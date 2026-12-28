package br.villagemind.vce.mixin;

import br.villagemind.vce.VceLedger;
import br.villagemind.vce.VceMemoryAccess;
import br.villagemind.vce.VcePersistence;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMemoryMixin implements VceMemoryAccess {
    @Unique private VceLedger villagemind$vceLedger;
    @Override public VceLedger villagemind$vceLedger(){return villagemind$vceLedger;}
    @Override public void villagemind$setVceLedger(VceLedger ledger){villagemind$vceLedger=ledger;}
    @Inject(method="addAdditionalSaveData",at=@At("TAIL"))
    private void vm$vceSave(ValueOutput output,CallbackInfo ci) {
        Mob self=(Mob)(Object)this;
        if(villagemind$vceLedger!=null&&self.level() instanceof ServerLevel w)
            VcePersistence.write(output,villagemind$vceLedger,w.getGameTime());
    }
    @Inject(method="readAdditionalSaveData",at=@At("TAIL"))
    private void vm$vceLoad(ValueInput input,CallbackInfo ci) {
        Mob self=(Mob)(Object)this;
        villagemind$vceLedger=self.level() instanceof ServerLevel w
            ?VcePersistence.read(input,self.getUUID(),w.getGameTime()):null;
    }
}
