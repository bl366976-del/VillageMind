package br.villagemind.mixin;

import br.villagemind.JesterEntity;
import br.villagemind.jester.audio.PipElasticAudio;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Attach to actual existing motion transition only; once per motion serial, no global loop. */
@Mixin(JesterEntity.class)
public abstract class PipElasticTensionMixin {
    @Unique private int c86$lastTensionSerial=-1;
    @Inject(method="advanceMotion",at=@At("RETURN"))
    private void c86$heldCompression(CallbackInfo ci) {
        JesterEntity pip=(JesterEntity)(Object)this;
        if(pip.motionState()!=JesterEntity.MOTION_SQUASH || pip.motionTicks()!=3 || pip.motionSerial()==c86$lastTensionSerial)return;
        c86$lastTensionSerial=pip.motionSerial(); // never replay after muting or repeated invocation
        PipElasticAudio.tension(pip);
    }
}
