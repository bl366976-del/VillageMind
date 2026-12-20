package br.villagemind;

import net.fabricmc.fabric.api.attachment.v1.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.Villager;

/** Transient pose cue. No dialogue, inventory, target or other private data goes to observers. */
public enum Gesture {
  IDLE(0),
  GREET(22),
  SPEAK(16),
  OFFER(13),
  TEACH(27),
  LISTEN(22),
  PLACE(7),
  PLANT(9),
  CRAFT(12),
  SAW(14);

  private static final Gesture[] TYPES = values();
  private static AttachmentType<Long> cue;
  public final int ticks;

  Gesture(int ticks) {
    this.ticks = ticks;
  }

  static void register() {
    cue =
        AttachmentRegistry.<Long>builder()
            .syncWith(ByteBufCodecs.LONG, AttachmentSyncPredicate.all())
            .buildAndRegister(Identifier.fromNamespaceAndPath("villagemind", "gesture"));
  }

  static void show(Villager v, Gesture gesture) {
    if (v.isSleeping() || Job.danger(v)) return;
    long now = v.level().getGameTime();
    Journal.target(v).setAttached(cue, (now << 4) | gesture.ordinal());
  }

  public static long read(Villager v) {
    Long value = Journal.target(v).getAttached(cue);
    return value == null ? 0L : value;
  }

  public static Gesture active(long packed, long time) {
    int index = (int) (packed & 15L);
    if (index >= TYPES.length) return IDLE;
    long age = time - (packed >> 4);
    return age >= 0 && age < TYPES[index].ticks ? TYPES[index] : IDLE;
  }
}
