package br.villagemind.catalog.audio;

import br.villagemind.catalog.CatalogGolem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;

/** Native contact callback only. No tick loop, resource edits, random world access or save data. */
public final class CatalogContactAudio {
    private CatalogContactAudio() {}
    /** Explicit allowlist of original project Foley; unmapped materials keep vanilla. */
    public record Voice(String event, float volume, float pitch, int gap) {}
    public static Voice voice(String material) {
        return switch (material) {
            case "iron" -> new Voice("iron", .60f, .92f, 5);
            case "steel" -> new Voice("iron", .67f, .81f, 5);
            case "copper" -> new Voice("copper", .48f, 1.02f, 5);
            case "rock" -> new Voice("stone", .60f, .92f, 5);
            case "brick" -> new Voice("stone", .49f, 1.12f, 5);
            case "bark" -> new Voice("wood", .49f, .96f, 4);
            case "reed" -> new Voice("wood", .32f, 1.25f, 4);
            case "ice" -> new Voice("snow", .45f, .95f, 4);
            case "gem" -> new Voice("gem", .44f, .98f, 5);
            case "glass" -> new Voice("glass", .36f, 1.08f, 5);
            case "logic" -> new Voice("logic", .43f, 1.04f, 5);
            case "magma" -> new Voice("magma", .58f, .85f, 6);
            case "fungus" -> new Voice("fungus", .38f, 1.01f, 5);
            case "gold" -> new Voice("gold", .59f, .86f, 5);
            default -> null;
        };
    }
    public static SoundEvent event(Voice voice) {
        return BuiltInRegistries.SOUND_EVENT.get(Identifier.fromNamespaceAndPath("villagemind", "golem."+voice.event()+".step"))
            .map(h -> h.value()).orElse(null);
    }
    public static boolean eligible(CatalogGolem g, BlockState state) {
        return g.isAlive() && g.level() instanceof ServerLevel && !g.isSilent()
            && g.onGround() && !g.isInWater() && !state.isAir();
    }
    /** A single body Foley + optional quieter physical surface layer; no duplicate event. */
    public static void emit(CatalogGolem g, BlockPos pos, BlockState state, Voice voice, SoundEvent body) {
        float mass = Math.clamp((float)Math.sqrt(g.profile().width()/1.3f),.72f,1.22f);
        float pitch = Math.clamp(voice.pitch()/mass,.68f,1.4f);
        // Deterministic microvariation, avoids advancing the mob's AI RNG.
        pitch *= 1f + ((g.tickCount + g.getId()*13)%5-2)*.012f;
        float gain = Math.clamp(voice.volume()*mass,.20f,.78f);
        var sounds = state.getSounds(g.level());
        var surface = sounds.stepSound().map(h -> h.value()).orElse(null);
        g.playSound(body,gain,pitch);
        boolean layered = surface != null && !surface.equals(body);
        if (layered) g.playSound(surface,Math.clamp(sounds.volume()*.09f*mass,.02f,.14f), sounds.pitch());
        if (Boolean.getBoolean("villagemind.catalog.audio.trace"))
            System.out.println("VM_C84_CONTACT id="+g.catalogId()+" uuid="+g.getUUID()+" tick="+g.tickCount+" event="+voice.event()+" layer="+layered+" pos="+pos);
    }
}
