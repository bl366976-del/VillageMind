package br.villagemind.mixin;
import br.villagemind.JesterCurseSounds;
import br.villagemind.JesterEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Legacy direct level broadcasts ignored vanilla Silent and Pip's quiet mode. */
@Mixin(JesterCurseSounds.class)
public abstract class PipNativeSoundSilenceMixin {
    @Inject(method="play",at=@At("HEAD"),cancellable=true)
    private static void c86$honorSilence(ServerLevel world,Entity entity,SoundEvent sound,float gain,CallbackInfo ci) {
        if(entity instanceof JesterEntity pip && (!pip.isAlive() || pip.isSilent() || pip.quiet()))ci.cancel();
    }
}
