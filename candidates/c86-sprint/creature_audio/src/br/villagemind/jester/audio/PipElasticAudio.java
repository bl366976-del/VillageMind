package br.villagemind.jester.audio;

import br.villagemind.JesterEntity;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/** Original short elastic hold Foley, filling the interval before the native rebound. */
public final class PipElasticAudio implements ModInitializer {
    private static SoundEvent tension;
    @Override public void onInitialize() {
        var id=Identifier.fromNamespaceAndPath("villagemind","jester.tension");
        tension=Registry.register(BuiltInRegistries.SOUND_EVENT,id,SoundEvent.createVariableRangeEvent(id));
    }
    public static boolean tension(JesterEntity pip) {
        if (tension==null || !(pip.level() instanceof ServerLevel world) || !pip.isAlive()
            || pip.isSilent() || pip.quiet() || pip.motionState()!=JesterEntity.MOTION_SQUASH || pip.motionTicks()!=3)
            return false;
        // Cursed rubber deepens in timbre as the existing visible curse advances. No AI RNG.
        int stage=Math.clamp(pip.curseStage(),0,5);
        float pitch=1.08f-stage*.047f;
        float gain=.40f+stage*.018f;
        world.playSound(null,pip.getX(),pip.getY()+pip.getBbHeight()*.55,pip.getZ(),tension,SoundSource.NEUTRAL,gain,pitch);
        return true;
    }
}
