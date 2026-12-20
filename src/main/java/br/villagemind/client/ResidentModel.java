package br.villagemind.client;

import br.villagemind.Gesture;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.Pose;

/** UV layout in art/Wardrobe.java. The mesh is baked once per resource reload. */
final class ResidentModel extends HumanoidModel<ResidentState> {
  private final ModelPart[] faces = new ModelPart[8];
  private final ModelPart brim, glasses, visor, scarf;

  ResidentModel() {
    super(mesh());
    for (int i = 0; i < faces.length; i++) faces[i] = head.getChild("portrait" + i);
    brim = head.getChild("straw");
    glasses = head.getChild("glasses");
    visor = head.getChild("visor");
    scarf = body.getChild("scarf");
  }

  private static CubeListBuilder box(
      int u, int v, float x, float y, float z, int w, int h, int depth) {
    return CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, depth);
  }

  private static ModelPart mesh() {
    var mesh = new MeshDefinition();
    var root = mesh.getRoot();
    var head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
    head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
    for (int i = 0; i < 8; i++) {
      int u = i % 4 * 32, v = i / 4 * 40;
      var face =
          head.addOrReplaceChild(
              "portrait" + i,
              box(u, v, -4, -8, -4, 8, 8, 8).texOffs(u + 14, v + 32).addBox(-1, -3, -4.8f, 2, 1, 1),
              PartPose.ZERO);
      face.addOrReplaceChild(
          "hair",
          CubeListBuilder.create()
              .texOffs(u, v + 16)
              .addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(.27f)),
          PartPose.ZERO);
      face.addOrReplaceChild("lids", box(u, v + 32, -3, -4, -4.06f, 6, 2, 1), PartPose.ZERO);
      face.addOrReplaceChild(
          "mouth", box(u + 20, v + 32, -1, -1.85f, -4.09f, 2, 1, 1), PartPose.ZERO);
    }
    head.addOrReplaceChild(
        "straw",
        box(0, 96, -6, -8, -6, 12, 1, 12).texOffs(0, 109).addBox(-4.5f, -10, -4.5f, 9, 2, 9),
        PartPose.ZERO);
    head.addOrReplaceChild(
        "glasses", box(48, 120, -8, -9, -10, 16, 6, 1), PartPose.ZERO.withScale(.5f));
    head.addOrReplaceChild("visor", box(48, 101, -4.5f, -7.7f, -5, 9, 2, 1), PartPose.ZERO);
    var body =
        root.addOrReplaceChild(
            "body",
            box(0, 80, -4, 0, -2, 8, 12, 4)
                .texOffs(70, 96)
                .addBox(1, 8, -3, 3, 3, 1)
                .texOffs(80, 96)
                .addBox(-3, 2, 2, 6, 7, 2),
            PartPose.ZERO);
    body.addOrReplaceChild("scarf", box(48, 106, -4, .1f, -2.5f, 8, 2, 5), PartPose.ZERO);
    root.addOrReplaceChild(
        "right_arm", box(24, 80, -3, -2, -2, 4, 12, 4), PartPose.offset(-5, 2, 0));
    root.addOrReplaceChild("left_arm", box(40, 80, -1, -2, -2, 4, 12, 4), PartPose.offset(5, 2, 0));
    root.addOrReplaceChild(
        "right_leg", box(56, 80, -2, 0, -2, 4, 12, 4), PartPose.offset(-2, 12, 0));
    root.addOrReplaceChild("left_leg", box(72, 80, -2, 0, -2, 4, 12, 4), PartPose.offset(2, 12, 0));
    return LayerDefinition.create(mesh, 128, 128).bakeRoot();
  }

  @Override
  public void setupAnim(ResidentState s) {
    super.setupAnim(s);
    boolean sleeping = s.pose == Pose.SLEEPING;
    boolean detail = s.distanceToCameraSq < 32 * 32;
    boolean standing =
        !sleeping && s.deathTime == 0 && !s.isPassenger && !s.isVisuallySwimming && !s.isFallFlying;
    boolean hat = s.hatFree && !sleeping;
    for (int i = 0; i < faces.length; i++) faces[i].visible = i == s.face;
    var face = faces[s.face];
    face.getChild("hair").visible = s.hatFree;
    face.getChild("lids").visible =
        sleeping || s.deathTime > 0 || detail && (s.ageInTicks + s.phase) % 83 < 2.7f;
    var mouth = face.getChild("mouth");
    mouth.visible = false;
    brim.visible = hat && (s.outfit.equals("farmer") || s.outfit.equals("fisherman"));
    glasses.visible = hat && (s.outfit.equals("librarian") || s.outfit.equals("cartographer"));
    visor.visible = hat && (s.outfit.endsWith("smith") || s.outfit.equals("armorer"));
    if (s.isBaby) head.xScale = head.yScale = head.zScale = 1.22f;
    if (!standing) return;
    float time = s.ageInTicks + s.phase;
    float stride = Math.clamp(s.walkAnimationSpeed, 0, 1);
    float rest = 1 - stride;
    if (detail) {
      float breath = (float) Math.sin(time * .097f) * rest * .085f;
      head.y += breath;
      scarf.y += breath;
      rightArm.y += breath;
      leftArm.y += breath;
    }
    if (s.refusing) {
      head.yRot += (float) Math.sin(s.ageInTicks * .53f) * .32f;
      head.zRot += .1f;
    }
    if (s.airborne && !s.isInWater) {
      rightLeg.xRot -= .26f;
      leftLeg.xRot += .26f;
      rightArm.zRot += .22f;
      leftArm.zRot -= .22f;
    } else if (!s.isCrouching) {
      float lean = Math.max(0, stride - .52f) * .38f;
      body.xRot += lean;
      head.z -= lean * 8;
    }
    if (s.gesture == Gesture.IDLE || !detail || s.isUsingItem) return;
    float portion = Math.clamp(s.elapsed / s.gesture.ticks, 0, 1);
    float weight = (float) Math.sin(portion * Math.PI);
    float beat = (float) Math.sin(portion * Math.PI * 4);
    boolean speaking =
        s.gesture == Gesture.SPEAK || s.gesture == Gesture.GREET || s.gesture == Gesture.TEACH;
    mouth.visible = speaking && weight > .12f && beat > -.2f;
    if (speaking || s.gesture == Gesture.LISTEN) head.xRot += weight * (.1f + .09f * beat);
    if (s.swingAnimation > 0 && s.gesture != Gesture.SAW) return;
    switch (s.gesture) {
      case GREET -> {
        if (s.rightHandItemStack.isEmpty()) {
          rightArm.zRot += weight * (2.2f + beat * .23f);
          rightArm.xRot -= weight * .42f;
        }
      }
      case OFFER, TEACH, SPEAK -> {
        float reach = s.gesture == Gesture.TEACH ? 1.29f : s.gesture == Gesture.OFFER ? 1.1f : .55f;
        rightArm.xRot -= weight * (reach + .11f * beat);
        rightArm.zRot += weight * .16f;
      }
      case PLACE, PLANT, CRAFT, SAW -> {
        float dip = s.gesture == Gesture.PLANT ? .35f : .12f;
        body.xRot += dip * weight;
        head.z -= dip * weight * 8;
        if (s.swingAnimation == 0) rightArm.xRot -= weight * (1.22f + beat * .24f);
        if (s.gesture == Gesture.CRAFT || s.gesture == Gesture.SAW) leftArm.xRot -= weight * .68f;
      }
      default -> {}
    }
  }
}
