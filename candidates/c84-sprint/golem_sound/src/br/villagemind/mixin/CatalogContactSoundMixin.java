package br.villagemind.mixin;

import br.villagemind.catalog.CatalogGolem;
import br.villagemind.catalog.audio.CatalogContactAudio;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Restrict replacement to catalog golems; legacy golems keep their own contact mixins. */
@Mixin(Entity.class)
public abstract class CatalogContactSoundMixin {
    @Unique private int c84$lastMaterialContact = -1000000;
    @Inject(method="playStepSound", at=@At("HEAD"), cancellable=true)
    private void c84$contact(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!((Object)this instanceof CatalogGolem g)) return;
        var voice = CatalogContactAudio.voice(g.profile().material());
        if (voice == null) return;
        var body = CatalogContactAudio.event(voice);
        if (body == null) return; // Registry missing? honor native surface.
        // Client never emits this custom replacement; server broadcasts it.
        if (g.level().isClientSide()) { ci.cancel(); return; }
        if (!CatalogContactAudio.eligible(g,state)) return; // native liquid/other traversal unchanged.
        ci.cancel(); // includes debounce so there is no vanilla step between material contacts.
        if ((long)g.tickCount - c84$lastMaterialContact < voice.gap()) return;
        c84$lastMaterialContact = g.tickCount;
        CatalogContactAudio.emit(g,pos,state,voice,body);
    }
}
