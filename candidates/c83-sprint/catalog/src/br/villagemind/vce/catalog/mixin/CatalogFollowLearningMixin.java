package br.villagemind.vce.catalog.mixin;

import br.villagemind.catalog.CatalogGolem;
import br.villagemind.vce.VceMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shared catalogue owner-follow planner. Native path gates and global budget remain
 * authoritative. Learning applies only to actual concluded planning attempts, not
 * offline chunks, canceled commands, or simulated arrival. */
@Mixin(targets="br.villagemind.catalog.CatalogGolem$FollowBoundOwner")
abstract class CatalogFollowLearningMixin {
    @Shadow @Final private CatalogGolem this$0;
    @Shadow private ServerPlayer target;
    @Shadow private long nextPath;
    @Unique private static final String vm$action="catalog_follow_plan";
    @Unique private BlockPos vm$failedContext;
    @Inject(method="start",at=@At("HEAD"))
    private void vm$start(CallbackInfo ci){vm$failedContext=null;}
    @Inject(method="stop",at=@At("HEAD"))
    private void vm$stop(CallbackInfo ci){vm$failedContext=null;}
    @Inject(method="tick",at=@At("HEAD"))
    private void vm$changedContext(CallbackInfo ci){
        if(vm$failedContext==null||target==null||!(this$0.level() instanceof ServerLevel w))return;
        if(!vm$failedContext.equals(target.blockPosition())){
            // The old destination no longer explains a delay. Never bypass the
            // native per-world budget, owner validity or normal path validation.
            nextPath=Math.min(nextPath,w.getGameTime()+1);
            vm$failedContext=null;
        }
    }
    @Unique private void vm$outcome(boolean accepted){
        if(!(this$0.level() instanceof ServerLevel w)||target==null||target.level()!=w
           ||!this$0.isOwnedBy(target)||this$0.mode()!=CatalogGolem.FOLLOW||this$0.isNoAi()
           ||!this$0.isAlive()||!target.isAlive()||target.isSpectator())return;
        BlockPos at=target.blockPosition().immutable();
        VceMemory.noteOutcome(this$0,w,vm$action,at,accepted);
        if(accepted){vm$failedContext=null;return;}
        int penalty=VceMemory.failurePenalty(this$0,w,vm$action,at);
        if(penalty<=0)return;
        vm$failedContext=at;
        // Native default is 20t. A genuinely rejected plan can rest for at most
        // 60t while the exact destination is unchanged and is always retried.
        long gap=20+Math.min(40,10L*((penalty+24)/25));
        nextPath=Math.max(nextPath,w.getGameTime()+gap);
    }
    @Redirect(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/ai/navigation/PathNavigation;createPath(Lnet/minecraft/world/entity/Entity;I)Lnet/minecraft/world/level/pathfinder/Path;"))
    private Path vm$plan(PathNavigation nav,Entity entity,int accuracy){
        Path p=nav.createPath(entity,accuracy);
        if(p==null||!p.canReach())vm$outcome(false);
        return p; // length, loaded nodes, border gates still run in original code
    }
    @Redirect(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/ai/navigation/PathNavigation;moveTo(Lnet/minecraft/world/level/pathfinder/Path;D)Z"))
    private boolean vm$accept(PathNavigation nav,Path path,double speed){
        boolean accepted=nav.moveTo(path,speed);
        vm$outcome(accepted);
        return accepted; // plan accepted != physical arrival
    }
}
