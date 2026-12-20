package br.villagemind.client;

import br.villagemind.Gesture;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import org.slf4j.LoggerFactory;

public final class ResidentRenderer
    extends HumanoidMobRenderer<Villager, ResidentState, ResidentModel> {
  private static final Map<String, Identifier> CLOTHES = wardrobe();

  private static Map<String, Identifier> wardrobe() {
    Map<String, Identifier> textures = new HashMap<>();
    for (String job :
        List.of(
            "none",
            "nitwit",
            "farmer",
            "fisherman",
            "fletcher",
            "shepherd",
            "mason",
            "leatherworker",
            "butcher",
            "toolsmith",
            "weaponsmith",
            "armorer",
            "cartographer",
            "librarian",
            "cleric")) {
      textures.put(
          job,
          Identifier.fromNamespaceAndPath(
              "villagemind", "textures/entity/resident/" + job + ".png"));
    }
    return Map.copyOf(textures);
  }

  private ResidentRenderer(EntityRendererProvider.Context context) {
    super(context, new ResidentModel(), .48f);
  }

  public static Map<EntityType<?>, EntityRenderer<?, ?>> install(
      EntityRendererProvider.Context context, Map<EntityType<?>, EntityRenderer<?, ?>> original) {
    var previous = original.get(EntityTypes.VILLAGER);
    if (previous == null || previous.getClass() != VillagerRenderer.class) return original;
    var path = FabricLoader.getInstance().getConfigDir().resolve("villagemind-visual.properties");
    var options = new Properties();
    try {
      if (Files.notExists(path))
        Files.writeString(path, "classic=false\n", java.nio.file.StandardOpenOption.CREATE_NEW);
      try (var input = Files.newBufferedReader(path)) {
        options.load(input);
      }
      if (Boolean.parseBoolean(options.getProperty("classic", "false").trim())) return original;
      var updated = new HashMap<>(original);
      updated.put(EntityTypes.VILLAGER, new ResidentRenderer(context));
      return Map.copyOf(updated);
    } catch (IOException | RuntimeException ex) {
      LoggerFactory.getLogger("VillageMind")
          .warn("Aparência clássica ativada. Confira os recursos e a configuração visual.", ex);
      return original;
    }
  }

  @Override
  public ResidentState createRenderState() {
    return new ResidentState();
  }

  @Override
  public void extractRenderState(Villager entity, ResidentState s, float partialTick) {
    super.extractRenderState(entity, s, partialTick);
    int seed = entity.getUUID().hashCode();
    s.face = Math.floorMod(seed, 8);
    s.phase = Math.floorMod(seed, 131);
    s.outfit =
        entity
            .getVillagerData()
            .profession()
            .unwrapKey()
            .map(k -> k.identifier().getPath())
            .orElse("none");
    s.refusing = entity.getUnhappyCounter() > 0;
    // A newly tracked stationary entity can arrive before the grounded flag.
    s.airborne =
        !entity.onGround() && !entity.isInWater() && Math.abs(entity.getY() - entity.yo) > .001;
    s.hatFree = entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty();
    long signal = Gesture.read(entity);
    long now = entity.level().getGameTime();
    s.gesture = Gesture.active(signal, now);
    s.elapsed = (int) (now - (signal >> 4)) + partialTick;
  }

  @Override
  public Identifier getTextureLocation(ResidentState s) {
    return CLOTHES.getOrDefault(s.outfit, CLOTHES.get("none"));
  }

  @Override
  protected void scale(ResidentState s, PoseStack poses) {
    float factor = s.isBaby ? .48f : .965f;
    poses.scale(factor, factor, factor);
  }
}
