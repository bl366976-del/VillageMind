package br.villagemind.profession.mixin;

import br.villagemind.GardenLearning;
import br.villagemind.vce.VceLedger;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="br.villagemind.Garden")
public abstract class GardenLearningMixin {
    // Never add fields to the persisted legacy Garden schema.
    @Unique private transient List<VceLedger.Experience> vm$gardenPractice;
    @Unique private transient int vm$previousCargo;
    @Unique private transient String vm$attemptedCrop;
    @Shadow abstract int load();
    @Inject(method="reap",at=@At("HEAD"))
    private void vm$captureHarvest(@Coerce Object job,ServerPlayer p,Villager v,
                                   @Coerce Object shop,BlockPos at,CallbackInfo ci){
        vm$attemptedCrop=GardenLearning.attempt(p,v,at);
        vm$previousCargo=load();
    }
    @Inject(method="reap",at=@At("RETURN"))
    private void vm$releaseHarvest(@Coerce Object job,ServerPlayer p,Villager v,
                                   @Coerce Object shop,BlockPos at,CallbackInfo ci){
        vm$attemptedCrop=null;
    }
    @Inject(method="reap",at=@At(value="FIELD",target="Lbr/villagemind/Garden;harvests:I",opcode=Opcodes.PUTFIELD,shift=At.Shift.AFTER))
    private void vm$recordHarvest(@Coerce Object job,ServerPlayer p,Villager v,
                                   @Coerce Object shop,BlockPos at,CallbackInfo ci){
        if(vm$attemptedCrop!=null&&load()>vm$previousCargo)GardenLearning.committed(p,v,at,vm$attemptedCrop);
    }
    @Inject(method="step",at=@At("HEAD"))
    private void vm$resetPractice(@Coerce Object job,ServerPlayer p,Villager v,@Coerce Object shop,long now,CallbackInfo ci){
        vm$gardenPractice=null;
    }
    @Inject(method="step",at=@At("RETURN"))
    private void vm$releasePractice(@Coerce Object job,ServerPlayer p,Villager v,@Coerce Object shop,long now,CallbackInfo ci){
        vm$gardenPractice=null;
    }
    @Redirect(method="step",at=@At(value="INVOKE",target="Lnet/minecraft/world/phys/Vec3;distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D"))
    private double vm$preferPracticedPlot(Vec3 from,Vec3 to,@Coerce Object job,ServerPlayer p,Villager v,@Coerce Object shop,long now){
        if(vm$gardenPractice==null)vm$gardenPractice=GardenLearning.practice(p,v,shop);
        return GardenLearning.cost(from.distanceToSqr(to),to,p,v,vm$gardenPractice);
    }
}
