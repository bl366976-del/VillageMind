package br.villagemind.worklearn.mixin;
import br.villagemind.WorkLearning;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(targets="br.villagemind.Job")
public abstract class JobWorkLearningMixin {
    // Job's Gson serialization must retain the current exact schema.
    @Unique private transient WorkLearning.JobState vm$learning;
    @Inject(method="haul",at=@At("HEAD"))
    private void vm$beginHaul(ServerPlayer p,Villager v,@Coerce Object shop,long now,CallbackInfo ci){
        vm$learning=WorkLearning.beginHaul(this,vm$learning,p,v,shop);
    }
    @Inject(method="haul",at=@At("RETURN"))
    private void vm$endHaul(ServerPlayer p,Villager v,@Coerce Object shop,long now,CallbackInfo ci){
        WorkLearning.endHaul(this,vm$learning,v);
    }
    @Redirect(method="haul",at=@At(value="INVOKE",target="Lbr/villagemind/Stock;move(Lnet/minecraft/world/Container;Lnet/minecraft/world/Container;Lnet/minecraft/world/item/Item;I)I"),require=3)
    private int vm$stockMove(Container from,Container to,Item type,int count){
        return WorkLearning.stockMove(vm$learning,from,to,type,count);
    }
    @Inject(method="approach",at=@At("HEAD"))
    private void vm$beginApproach(Villager v,BlockPos at,long now,boolean building,CallbackInfoReturnable<Boolean> ci){
        WorkLearning.beginApproach(this,vm$learning,v,at,now,building);
    }
    @Inject(method="approach",at=@At("RETURN"))
    private void vm$endApproach(Villager v,BlockPos at,long now,boolean building,CallbackInfoReturnable<Boolean> ci){
        WorkLearning.endApproach(this,vm$learning,v,at,ci.getReturnValueZ());
    }
    @Inject(method="waitForRoute",at=@At("HEAD"))
    private void vm$beginWait(Villager v,long now,CallbackInfoReturnable<Boolean> ci){WorkLearning.beginWait(this,vm$learning);}
    @Inject(method="waitForRoute",at=@At("RETURN"))
    private void vm$endWait(Villager v,long now,CallbackInfoReturnable<Boolean> ci){
        WorkLearning.endWait(this,vm$learning,v,now,ci.getReturnValueZ());
    }
}
