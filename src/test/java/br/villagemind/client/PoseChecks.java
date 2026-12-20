package br.villagemind.client;

import br.villagemind.Gesture;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.component.SwingAnimation;

public final class PoseChecks {
  private static int checks;

  private static void expect(boolean match, String name) {
    if (!match) throw new AssertionError(name);
    System.out.println("POSE " + (++checks) + " " + name);
  }

  public static void main(String[] args) throws IOException {
    net.minecraft.SharedConstants.tryDetectVersion();
    net.minecraft.server.Bootstrap.bootStrap();
    var s = new ResidentState();
    var m = new ResidentModel();
    s.ageInTicks = 10;
    s.walkAnimationSpeed = .75f;
    m.setupAnim(s);
    expect(
        m.rightArm.xRot * m.leftArm.xRot < 0 && m.rightLeg.xRot * m.rightArm.xRot < 0,
        "passos alternados");
    s.walkAnimationSpeed = 0;
    s.airborne = true;
    m.setupAnim(s);
    float raised = m.leftLeg.xRot;
    s.airborne = false;
    m.setupAnim(s);
    expect(raised > .2f && Math.abs(m.leftLeg.xRot) < .01f, "apoio dos pés ao aterrissar");
    s.ageInTicks = 84;
    m.setupAnim(s);
    var lids = m.head.getChild("portrait0").getChild("lids");
    expect(lids.visible, "piscar");
    s.ageInTicks = 90;
    s.outfit = "farmer";
    m.setupAnim(s);
    expect(!lids.visible && m.head.getChild("straw").visible, "olhos abertos e chapéu");
    s.hatFree = false;
    s.face = 5;
    s.isBaby = true;
    m.setupAnim(s);
    expect(
        !m.head.getChild("straw").visible
            && !m.head.getChild("portrait0").visible
            && m.head.getChild("portrait5").visible
            && m.head.xScale > 1,
        "troca de pessoa e equipamento");
    s.isBaby = false;
    s.gesture = Gesture.GREET;
    s.elapsed = 11;
    m.setupAnim(s);
    expect(m.head.xScale == 1 && m.rightArm.zRot > 2, "aceno sem herdar escala");
    s.gesture = Gesture.PLANT;
    s.elapsed = 4;
    m.setupAnim(s);
    expect(m.body.xRot > .3f && m.rightArm.xRot < -.8f, "plantio");
    s.pose = Pose.SLEEPING;
    m.setupAnim(s);
    expect(
        m.body.xRot == 0 && m.head.getChild("portrait5").getChild("lids").visible,
        "sono suspende trabalho");
    s.pose = Pose.STANDING;
    s.gesture = Gesture.IDLE;
    s.currentSwing =
        new LivingEntity.SwingDescription(InteractionHand.OFF_HAND, SwingAnimation.DEFAULT, 6);
    s.swingAnimation = .35f;
    m.setupAnim(s);
    expect(Math.abs(m.leftArm.xRot) > Math.abs(m.rightArm.xRot), "golpe da mão auxiliar");
    long code = (100L << 4) | Gesture.TEACH.ordinal();
    expect(
        Gesture.active(code, 99) == Gesture.IDLE
            && Gesture.active(code, 101) == Gesture.TEACH
            && Gesture.active(code, 127) == Gesture.IDLE
            && Gesture.active(15, 0) == Gesture.IDLE,
        "limites dos gestos");
    int count = 0;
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
      var image =
          ImageIO.read(
              Objects.requireNonNull(
                  PoseChecks.class.getResource(
                      "/assets/villagemind/textures/entity/resident/" + job + ".png")));
      if (image.getWidth() != 128 || image.getHeight() != 128) throw new AssertionError(job);
      for (int i = 0; i < 8; i++) {
        var state = new ResidentState();
        state.face = i;
        state.outfit = job;
        m.setupAnim(state);
        var sink = new MeshSink(null);
        m.renderToBuffer(new PoseStack(), sink, 0, 0, -1);
        if (sink.vertices < 144 || sink.vertices % 4 != 0) throw new AssertionError(job);
        count++;
      }
    }
    expect(count == 120, "120 combinações de rosto e roupa com geometria e UV válidas");
    if (args.length == 1) capture(m, Path.of(args[0]));
  }

  // Optional diagnostic: one stream of actual model quads per motion, without GPU or world.
  private static void capture(ResidentModel m, Path folder) throws IOException {
    Files.createDirectories(folder);
    String[] jobs = {
      "none", "farmer", "librarian", "toolsmith", "cleric", "cartographer", "armorer", "shepherd"
    };
    for (int i = 0; i < jobs.length; i++) {
      var s = new ResidentState();
      s.face = i;
      s.outfit = jobs[i];
      s.phase = 9 * i;
      try (var out =
          new DataOutputStream(
              new BufferedOutputStream(Files.newOutputStream(folder.resolve(s.outfit + ".bin"))))) {
        for (int frame = 0; frame < 160; frame++) {
          s.ageInTicks = 20 + frame;
          s.walkAnimationPos = frame * .58f;
          s.walkAnimationSpeed =
              frame >= 20 && frame < 70 ? .65f : frame >= 70 && frame < 90 ? .95f : 0;
          s.airborne = frame >= 79 && frame < 86;
          s.gesture =
              frame < 90
                  ? Gesture.IDLE
                  : frame < 112 ? Gesture.GREET : frame < 139 ? Gesture.TEACH : Gesture.PLANT;
          s.elapsed = frame < 112 ? frame - 90 : frame < 139 ? frame - 112 : frame - 139;
          s.yRot = (float) Math.sin(frame * .11) * 13;
          s.xRot = frame >= 139 ? 25 : 0;
          m.setupAnim(s);
          var buffer = new ByteArrayOutputStream();
          var sink = new MeshSink(new DataOutputStream(buffer));
          m.renderToBuffer(new PoseStack(), sink, 0, 0, -1);
          out.writeInt(sink.vertices);
          buffer.writeTo(out);
        }
      }
    }
  }

  private static final class MeshSink implements VertexConsumer {
    private final DataOutputStream out;
    int vertices;

    MeshSink(DataOutputStream out) {
      this.out = out;
    }

    @Override
    public void addVertex(
        float x,
        float y,
        float z,
        int color,
        float u,
        float v,
        int overlay,
        int light,
        float nx,
        float ny,
        float nz) {
      if (!Float.isFinite(x + y + z + u + v + nx + ny + nz) || u < 0 || v < 0 || u > 1 || v > 1)
        throw new AssertionError("Vértice inválido");
      vertices++;
      if (out != null)
        try {
          for (float n : new float[] {x, y, z, u, v, nx, ny, nz}) out.writeFloat(n);
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
    }

    // ModelPart.Cube uses the complete vertex overload. Fail if the game changes this contract.
    public VertexConsumer addVertex(float x, float y, float z) {
      throw new UnsupportedOperationException();
    }

    public VertexConsumer setColor(int r, int g, int b, int a) {
      throw new UnsupportedOperationException();
    }

    public VertexConsumer setColor(int c) {
      throw new UnsupportedOperationException();
    }

    public VertexConsumer setUv(float u, float v) {
      throw new UnsupportedOperationException();
    }

    public VertexConsumer setUv1(int u, int v) {
      throw new UnsupportedOperationException();
    }

    public VertexConsumer setUv2(int u, int v) {
      throw new UnsupportedOperationException();
    }

    public VertexConsumer setUv3(float u, float v) {
      throw new UnsupportedOperationException();
    }

    public VertexConsumer setNormal(float x, float y, float z) {
      throw new UnsupportedOperationException();
    }

    public VertexConsumer setLineWidth(float width) {
      throw new UnsupportedOperationException();
    }
  }
}
