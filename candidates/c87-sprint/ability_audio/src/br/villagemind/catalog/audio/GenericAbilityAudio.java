package br.villagemind.catalog.audio;

import br.villagemind.catalog.CatalogGolem;
import br.villagemind.catalog.ability.CatalogAbilities;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;

/** A single local earcon for successful native generic duty commits only.
 * Dedicated service animations/audio and Luminium's torch capability remain separate. */
public final class GenericAbilityAudio implements ModInitializer {
    public record Cue(String name, float gain,float pitch) {}
    public static boolean reserved(int id) {
        // Mirrors exact C86 client reserved set; Luminium torch bypasses the generic callsite itself.
        return id==13 || id==20 || id==22 || (id>=28&&id<=37);
    }
    public static Cue cue(CatalogAbilities.Duty duty) {
        return switch(duty){
            case GUARD -> new Cue("guard",.53f,.94f);
            case SCOUT -> new Cue("scout",.39f,1.05f);
            case WORK -> new Cue("work",.45f,1f);
            case HEAL -> new Cue("heal",.43f,1.02f);
            case REPAIR -> new Cue("repair",.52f,.91f);
            case EXTINGUISH -> null; // No generic fallback ID in exact C86.1; reserve dedicated cues.
        };
    }
    static Identifier key(String cue){return Identifier.fromNamespaceAndPath("villagemind","golem.generic."+cue+".commit");}
    @Override public void onInitialize() {
        for(String c:new String[]{"guard","scout","work","heal","repair"}){
            var id=key(c);Registry.register(BuiltInRegistries.SOUND_EVENT,id,SoundEvent.createVariableRangeEvent(id));
        }
    }
    /** Called only after CatalogAbilities.use's single successful paid commit site. */
    public static void committed(CatalogGolem g,ServerPlayer p) {
        if(!(g.level() instanceof ServerLevel w)||p.level()!=w||!g.isAlive()||g.isSilent()
            ||!g.isOwnedBy(p)||reserved(g.catalogId())||g.abilityTicks()!=CatalogGolem.ABILITY_POSE_TICKS
            ||g.abilitySerial()<=0||g.abilityCooldown()<=0)return;
        var voice=cue(CatalogAbilities.policy(g).duty());if(voice==null)return;
        var event=BuiltInRegistries.SOUND_EVENT.get(key(voice.name())).map(h->h.value()).orElse(null);
        if(event==null)return;
        // Small material/size variation, no extra sound layer, no AI random source.
        float mass=Math.clamp((float)Math.sqrt(g.profile().width()/1.3f),.78f,1.20f);
        float gain=Math.clamp(voice.gain()*mass,.27f,.65f);
        float pitch=Math.clamp(voice.pitch()/mass,.75f,1.30f);
        w.playSound(null,g.getX(),g.getY()+g.getBbHeight()*.50,g.getZ(),event,g.getSoundSource(),gain,pitch);
        if(Boolean.getBoolean("villagemind.generic.audio.trace"))
            System.out.println("VM_C87_GENERIC_CUE id="+g.catalogId()+" serial="+g.abilitySerial()+" duty="+voice.name()+" tick="+g.tickCount+" event="+key(voice.name()));
    }
}
