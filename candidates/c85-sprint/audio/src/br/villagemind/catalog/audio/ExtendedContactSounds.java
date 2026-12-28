package br.villagemind.catalog.audio;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Register only new original nonmusical material effects. Existing events untouched. */
public final class ExtendedContactSounds implements ModInitializer {
    @Override public void onInitialize() {
        for (String material : new String[]{"gem","glass","logic","magma","fungus","gold"}) {
            var id = Identifier.fromNamespaceAndPath("villagemind","golem."+material+".step");
            Registry.register(BuiltInRegistries.SOUND_EVENT,id,SoundEvent.createVariableRangeEvent(id));
        }
    }
}
