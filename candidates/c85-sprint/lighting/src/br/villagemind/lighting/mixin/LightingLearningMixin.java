package br.villagemind.lighting.mixin;

import br.villagemind.LightingLearning;
import br.villagemind.vce.VceLedger;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="br.villagemind.Lighting")
public abstract class LightingLearningMixin {
    @Shadow int target;
    @Unique private transient List<VceLedger.Experience> vm$lightingHistory;
    @Unique private transient LightingLearning.Attempt vm$lightAttempt;
    @Unique private transient int vm$torchBefore;
    @Inject(method="step",at=@At("HEAD"))
    private void vm$reset(@Coerce Object j,ServerPlayer p,Villager v,@Coerce Object shop,long now,CallbackInfo ci){
        vm$lightingHistory=null;vm$lightAttempt=null;vm$torchBefore=-1;
    }
    @Inject(method="step",at=@At("RETURN"))
    private void vm$release(@Coerce Object j,ServerPlayer p,Villager v,@Coerce Object shop,long now,CallbackInfo ci){
        vm$lightingHistory=null;vm$lightAttempt=null;vm$torchBefore=-1;
    }
    @Redirect(method="step",at=@At(value="INVOKE",target="Lnet/minecraft/world/phys/Vec3;distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D"))
    private double vm$preferUnblocked(Vec3 from,Vec3 to,@Coerce Object j,ServerPlayer p,Villager v,@Coerce Object shop,long now){
        if(vm$lightingHistory==null)vm$lightingHistory=LightingLearning.history(j,p,v,shop);
        return LightingLearning.cost(from.distanceToSqr(to),to,p,v,vm$lightingHistory);
    }
    @Inject(method="step",at=@At(value="INVOKE",target="Lbr/villagemind/Job;approach(Lnet/minecraft/world/entity/npc/villager/Villager;Lnet/minecraft/core/BlockPos;JZ)Z",ordinal=2))
    private void vm$beginWorkApproach(@Coerce Object j,ServerPlayer p,Villager v,@Coerce Object shop,long now,CallbackInfo ci){
        vm$lightAttempt=LightingLearning.begin(j,p,v,shop,target,now);
    }
    @Inject(method="step",at=@At(value="INVOKE",target="Lbr/villagemind/Lighting;skip(Lbr/villagemind/Job;Lnet/minecraft/world/entity/npc/villager/Villager;)V",ordinal=1))
    private void vm$recordPhysicalSkip(@Coerce Object j,ServerPlayer p,Villager v,@Coerce Object shop,long now,CallbackInfo ci){
        LightingLearning.skipped(j,p,v,shop,target,now,vm$lightAttempt);
    }
    @Inject(method="step",at=@At(value="INVOKE",target="Lnet/minecraft/world/SimpleContainer;removeItem(II)Lnet/minecraft/world/item/ItemStack;"))
    private void vm$beforeTorchDebit(@Coerce Object j,ServerPlayer p,Villager v,@Coerce Object shop,long now,CallbackInfo ci){
        vm$torchBefore=LightingLearning.prePurchase(v);
    }
    @Inject(method="step",at=@At(value="FIELD",target="Lbr/villagemind/Job;placed:I",opcode=Opcodes.PUTFIELD,shift=At.Shift.AFTER))
    private void vm$afterTorchPlacement(@Coerce Object j,ServerPlayer p,Villager v,@Coerce Object shop,long now,CallbackInfo ci){
        LightingLearning.placed(j,p,v,shop,target,vm$torchBefore);
    }
}
