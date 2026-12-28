package br.villagemind.client;

import br.villagemind.Gesture;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.Pose;

/** UV layout in art/Wardrobe.java. The mesh is baked once per resource reload. */
final class ResidentModel extends HumanoidModel<ResidentState> {
  private static final int VARIANTS = 48;
  private final ModelPart[] faces = new ModelPart[VARIANTS],
      hair = new ModelPart[VARIANTS],
      iris = new ModelPart[VARIANTS],
      beard = new ModelPart[VARIANTS],
      leftBrow = new ModelPart[VARIANTS],
      rightBrow = new ModelPart[VARIANTS];
  private final ModelPart[] lips = new ModelPart[4];
  private int oldFace, oldHair, oldEyes;

  enum Expression {
    CALM,
    JOY,
    SADNESS,
    WORRY,
    SURPRISE,
    FOCUS,
    IRRITATION,
    FATIGUE
  }

  static Expression expression(ResidentState s) {
    if (s.pose == Pose.SLEEPING || s.deathTime > 0) return Expression.CALM;
    if (s.startled || s.airborne) return Expression.SURPRISE;
    if (s.refusing) return Expression.IRRITATION;
    if (s.wounded) return Expression.SADNESS;
    if (s.concerned) return Expression.WORRY;
    if (s.gesture == Gesture.GREET || s.gesture == Gesture.OFFER) return Expression.JOY;
    if (s.gesture == Gesture.CRAFT
        || s.gesture == Gesture.SAW
        || s.gesture == Gesture.PLACE
        || s.gesture == Gesture.PLANT) return Expression.FOCUS;
    if (s.tired) return Expression.FATIGUE;
    return Expression.CALM;
  }

  private final ModelPart brim, glasses, visor, scarf, pouch, satchel;
  private final ModelPart rightElbow, leftElbow, rightKnee, leftKnee;

  ResidentModel() {
    super(mesh());
    for (int i = 0; i < VARIANTS; i++) {
      faces[i] = head.getChild("portrait" + i);
      hair[i] = head.getChild("hair" + i);
      iris[i] = head.getChild("iris" + i);
      beard[i] = head.getChild("beard" + i);
      leftBrow[i] = head.getChild("leftBrow" + i);
      rightBrow[i] = head.getChild("rightBrow" + i);
      faces[i].visible =
          hair[i].visible =
              iris[i].visible =
                  beard[i].visible = leftBrow[i].visible = rightBrow[i].visible = false;
    }
    for (int i = 0; i < 4; i++) lips[i] = head.getChild("lip" + i);
    brim = head.getChild("straw");
    glasses = head.getChild("glasses");
    visor = head.getChild("visor");
    scarf = body.getChild("scarf");
    pouch=body.getChild("pouch"); satchel=body.getChild("satchel");
    rightElbow = rightArm.getChild("forearm");
    leftElbow = leftArm.getChild("forearm");
    rightKnee = rightLeg.getChild("shin");
    leftKnee = leftLeg.getChild("shin");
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
    for (int i = 0; i < VARIANTS; i++) {
      int u = i % 8 * 32, v = i / 8 * 40 + (i >= 16 ? 48 : 0);
      head.addOrReplaceChild("beard" + i, box(u, v + 36, -4, -2, -4.03f, 8, 2, 1), PartPose.ZERO);
      for (int sign : new int[] {-1, 1})
        head.addOrReplaceChild(
            (sign == 1 ? "leftBrow" : "rightBrow") + i,
            box(u + 24, v + 33, -1, -.5f, -4.08f, 2, 1, 1),
            PartPose.offset(2 * sign, -4.56f, 0));
      var face =
          head.addOrReplaceChild(
              "portrait" + i,
              box(u, v, -4, -8, -4, 8, 8, 8).texOffs(u + 14, v + 32).addBox(-1, -3, -4.45f, 2, 1, 1),
              PartPose.ZERO);
      for (int side : new int[] {-1, 1})
        face.addOrReplaceChild(
            "ear" + side,
            box(u + 8, v + 9, -.5f, -2f, -.5f, 1, 2, 1)
                .texOffs(u + 9, v + 9)
                .addBox(-.36f, -3, -.4f, .72f, 1, .8f),
            PartPose.offsetAndRotation(side * 4, -2, 0, 0, 0, side * .9f));
      head.addOrReplaceChild(
          "iris" + i, box(u + 14, v + 35, -2, -3.5f, -4.035f, 4, 1, 1), PartPose.ZERO);
      head.addOrReplaceChild(
          "hair" + i,
          CubeListBuilder.create()
              .texOffs(u, v + 16)
              .addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(.19f + (i % 5) * .04f)),
          PartPose.ZERO);
      face.addOrReplaceChild("lids", box(u, v + 32, -3, -4, -4.06f, 6, 2, 1), PartPose.ZERO);
      face.addOrReplaceChild(
          "mouth", box(u + 20, v + 32, -1, -1.85f, -4.09f, 2, 1, 1), PartPose.ZERO);
    }
    for (int i = 0; i < 4; i++)
      head.addOrReplaceChild(
          "lip" + i,
          box(i * 32, 299, -3, -1.94f, -8.3f, 6, 2, 1),
          PartPose.offset(0, -.9f, 0).withScale(.5f));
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
            box(0, 80, -4, 0, -2, 8, 12, 4), PartPose.ZERO);
    body.addOrReplaceChild("pouch",box(70,96,1,8,-3,3,3,1),PartPose.ZERO);
    body.addOrReplaceChild("satchel",box(80,96,-3,2,2,6,7,2),PartPose.ZERO);
    body.addOrReplaceChild("scarf", box(48, 106, -4, .1f, -2.5f, 8, 2, 5), PartPose.ZERO);
    // Dedicated split UVs preserve the original outer skin and paint the new joint caps.
    limb(root, "right_arm", "forearm", 128, -3, -2, -5, 2);
    limb(root, "left_arm", "forearm", 144, -1, -2, 5, 2);
    limb(root, "right_leg", "shin", 160, -2, 0, -2, 12);
    limb(root, "left_leg", "shin", 176, -2, 0, 2, 12);
    return LayerDefinition.create(mesh, 256, 384).bakeRoot();
  }

  private static void limb(PartDefinition root, String name, String joint, int u,
      float cubeX, float cubeY, float pivotX, float pivotY) {
    var upper = root.addOrReplaceChild(name,
        box(u, 80, cubeX, cubeY, -2, 4, 6, 4),
        PartPose.offset(pivotX, pivotY, 0));
    upper.addOrReplaceChild(joint,
        CubeListBuilder.create().texOffs(u, 90)
            .addBox(cubeX, 0, -2, 4, 6, 4, new CubeDeformation(.025f)),
        PartPose.offset(0, cubeY + 6, 0));
  }

  /** Preserve vanilla item placement when straight and rotate with a bent forearm. */
  @Override
  public void translateToHand(ResidentState s, HumanoidArm arm, PoseStack poses) {
    super.translateToHand(s, arm, poses);
    (arm == HumanoidArm.RIGHT ? rightElbow : leftElbow).translateAndRotate(poses);
    poses.translate(0, -.25f, 0);
  }

  @Override
  public void setupAnim(ResidentState s) {
    super.setupAnim(s);
    boolean sleeping = s.pose == Pose.SLEEPING;
    boolean detail = s.distanceToCameraSq < 32 * 32;
    boolean standing =
        !sleeping && s.deathTime == 0 && !s.isPassenger && !s.isVisuallySwimming && !s.isFallFlying;
    boolean hat = s.hatFree && !sleeping;
    faces[oldFace].visible =
        hair[oldHair].visible = beard[oldHair].visible = iris[oldEyes].visible = false;
    leftBrow[oldHair].visible = rightBrow[oldHair].visible = false;
    oldFace = s.face;
    oldHair = s.hair;
    oldEyes = s.eyes;
    var face = faces[s.face];
    face.visible = hair[s.hair].visible = iris[s.eyes].visible = true;
    beard[s.hair].visible = !s.isBaby;
    beard[s.hair].yScale = s.people == 1 ? 1.45f : 1;
    beard[s.hair].y = s.people == 1 ? .9f : 0;
    face.getChild("ear1").visible = face.getChild("ear-1").visible = s.people == 2;
    var mood = detail ? expression(s) : Expression.CALM;
    boolean closed =
        sleeping || s.deathTime > 0
            || detail && blink(s.ageInTicks, s.phase, mood == Expression.FATIGUE);
    face.getChild("lids").visible = closed;
    iris[s.eyes].visible = !closed;
    for (int sign : new int[] {-1, 1}) {
      var brow = sign == 1 ? leftBrow[s.hair] : rightBrow[s.hair];
      brow.visible = !sleeping;
      brow.y +=
          switch (mood) {
            case SURPRISE -> -.43f;
            case FOCUS, FATIGUE -> .20f;
            case IRRITATION -> .17f;
            case WORRY -> sign * .18f;
            default -> 0;
          };
      brow.zRot =
          sign
              * switch (mood) {
                case SADNESS, WORRY -> .20f;
                case IRRITATION -> -.28f;
                case FOCUS -> -.15f;
                default -> 0;
              };
    }
    var mouth = face.getChild("mouth");
    mouth.visible = mood == Expression.SURPRISE;
    int line =
        switch (mood) {
          case JOY -> 0;
          case SADNESS, WORRY -> 1;
          case FOCUS, IRRITATION -> 2;
          case FATIGUE -> 3;
          default -> -1;
        };
    for (int i = 0; i < 4; i++) lips[i].visible = i == line;
    brim.visible = hat && (s.outfit.equals("farmer") || s.outfit.equals("fisherman"));
    glasses.visible =
        hat
            && (s.outfit.equals("librarian")
                || s.outfit.equals("cartographer")
                || s.outfit.equals("teacher"));
    visor.visible =
        hat
            && (s.outfit.endsWith("smith")
                || s.outfit.equals("armorer")
                || s.outfit.equals("engineer")
                || s.outfit.equals("founder"));
    pouch.visible = !s.outfit.equals("nitwit") && !s.outfit.equals("cleric");
    satchel.visible = s.outfit.equals("none") || s.outfit.equals("geologist") || s.outfit.equals("cartographer")
        || s.outfit.equals("fletcher") || s.outfit.equals("fisherman") || s.outfit.equals("vet");
    scarf.visible = s.outfit.equals("geologist") || s.outfit.equals("shepherd")
        || s.outfit.equals("cleric") || s.outfit.equals("fletcher");
    if (s.isBaby) head.xScale = head.yScale = head.zScale = 1.22f;
    if (!standing) return;
    float time = s.ageInTicks + s.phase;
    float stride = Math.clamp(s.walkAnimationSpeed, 0, 1);
    float gait = smooth(Math.min(1, stride * 1.55f));
    float rest = 1 - gait;
    float near = 1 - smooth((float)((s.distanceToCameraSq - 26*26) / (38*38 - 26*26)));
    float cycle = s.walkAnimationPos * .6662f;
    float step = (float)Math.sin(cycle);
    float foot = (float)Math.cos(cycle);
    boolean twoHanded = (s.rightArmPose != null && s.rightArmPose.isTwoHanded())
        || (s.leftArmPose != null && s.leftArmPose.isTwoHanded());
    boolean freeArms = !s.isUsingItem && s.swingAnimation <= 0
        && s.chestEquipment.isEmpty() && !twoHanded;
    boolean freeLegs = s.legsEquipment.isEmpty() && s.feetEquipment.isEmpty();
    if (freeLegs && !s.isCrouching && !s.isInWater) {
      rightLeg.xRot *= .82f; leftLeg.xRot *= .82f;
      rightKnee.xRot = gait * (.12f + .46f * Math.max(0, -foot));
      leftKnee.xRot = gait * (.12f + .46f * Math.max(0, foot));
    }
    if (freeArms) {
      rightElbow.xRot = -.15f * rest - gait * (.18f + .25f * Math.max(0, foot));
      leftElbow.xRot = -.10f * rest - gait * (.18f + .25f * Math.max(0, -foot));
    }
    if (!s.isCrouching && !s.isInWater && !s.airborne) {
      float breathe = respiration(time, s.phase);
      float shift = (float)((Math.sin(time * .032f + s.phase*.07f)
          + .27*Math.sin(time*.071f + s.phase*.113f))/1.27);
      float shoulder = step * gait * .15f + shift * rest * .052f * near;
      float rise = (float)Math.cos(cycle*2) * gait * .20f + breathe * rest * .22f * near;
      body.yRot += shoulder;
      body.zRot += step * gait * .065f + shift * rest * .065f * near;
      head.yRot -= shoulder * .38f;
      head.zRot -= body.zRot * .45f;
      head.y -= rise;
      body.y -= rise;
      rightArm.y -= rise + shoulder * .9f;
      leftArm.y -= rise - shoulder * .9f;
      // Arms are siblings of the torso in the vanilla rig. Follow its turn laterally too.
      rightArm.z += shoulder * 4.4f;
      leftArm.z -= shoulder * 4.4f;
      if (freeArms) {
        rightArm.yRot += shoulder;
        leftArm.yRot += shoulder;
        rightArm.zRot += .085f + shift * rest * .043f * near;
        leftArm.zRot -= .075f - shift * rest * .043f * near;
        rightArm.xRot -= breathe * rest * .045f * near;
        leftArm.xRot += breathe * rest * .035f * near;
      }
      if (freeLegs) {
        rightLeg.zRot += shift * rest * .018f * near;
        leftLeg.zRot -= shift * rest * .018f * near;
      }
      // Slow local gaze changes, not simulated tracking of an unknown target.
      // Native look direction takes precedence and this vanishes when walking/acting.
      if (s.gesture == Gesture.IDLE && !s.refusing && !s.isUsingItem
          && s.swingAnimation <= 0 && !twoHanded) {
        float quiet = 1 - smooth((Math.abs(s.yRot) + Math.abs(s.xRot) - 8f)/28f);
        float influence = rest * near * quiet;
        head.yRot += influence * .047f * slowSample(time, s.phase, 41f, 0x51a71);
        head.xRot += influence * .022f * slowSample(time, s.phase, 53f, 0x641f3);
        head.zRot += influence * .014f * slowSample(time, s.phase, 67f, 0x12653);
      }
    }
    if (s.refusing) {
      head.yRot += (float) Math.sin(s.ageInTicks * .46f) * .24f;
      head.zRot += .075f;
    }
    if (s.airborne && !s.isInWater) {
      rightLeg.xRot -= .26f;
      leftLeg.xRot += .26f;
      rightArm.zRot += .22f;
      leftArm.zRot -= .22f;
      if (freeLegs) {rightKnee.xRot = .46f;leftKnee.xRot = .28f;}
      if (freeArms) {rightElbow.xRot = -.47f;leftElbow.xRot = -.35f;}
    } else if (!s.isCrouching) {
      float lean = Math.max(0, stride - .52f) * .38f;
      body.xRot += lean;
      head.z -= lean * 8;
    }
    // For grounded poses the actual articulated support is solved after all gestures.
    // Planting used to add a fixed drop *after* the gait solve and could sink the boots.
    boolean groundSupport = !s.airborne && !s.isCrouching && !s.isInWater
        && (gait > 0 || freeLegs);
    if (s.gesture == Gesture.IDLE || near <= 0 || s.isUsingItem) {
      if (groundSupport) stabilizeBoots();
      return;
    }
    float portion = Math.clamp(s.elapsed / s.gesture.ticks, 0, 1);
    float weight = ease(portion / .23f) * ease((1-portion) / .30f) * near;
    float beat = (float)(.74*Math.sin(portion*Math.PI*4)
        +.26*Math.sin(portion*Math.PI*6 + .55));
    boolean speaking =
        s.gesture == Gesture.SPEAK || s.gesture == Gesture.GREET || s.gesture == Gesture.TEACH;
    if (speaking && weight > .10f) {
      // A small syllabic curve tied to the elapsed gesture, not an invented dialogue.
      float syllable = (float)(.70*Math.sin(portion*Math.PI*12)
          + .30*Math.sin(portion*Math.PI*18 + s.phase*.071));
      if (syllable > -.08f) {
        mouth.visible = true;
        if (mood != Expression.SURPRISE) {
          // Scale about the mouth's own center (-1.35px), never let it climb the face.
          mouth.yScale = .72f + .28f * smooth((syllable+.08f)/.85f);
          mouth.y += -1.35f*(1-mouth.yScale);
        }
      }
    }
    if (mouth.visible && line >= 0) lips[line].visible = false;
    if (speaking) head.xRot += weight * (.075f + .067f * beat);
    if (s.gesture == Gesture.LISTEN) {
      float nod = ease((portion-.26f)/.18f) * ease((.80f-portion)/.24f);
      head.xRot += near * .14f * nod;
      head.zRot += weight * .042f;
    }
    if ((s.swingAnimation > 0 && s.gesture != Gesture.SAW) || twoHanded) {
      if (groundSupport) stabilizeBoots();
      return;
    }
    switch (s.gesture) {
      case GREET -> {
        boolean right = emptyGestureHand(s, true);
        boolean left = emptyGestureHand(s, false);
        if (right || left) {
          boolean useRight = right && (!left || s.mainArm != HumanoidArm.LEFT);
          float side = useRight ? 1f : -1f;
          ModelPart waving = useRight ? rightArm : leftArm;
          ModelPart elbow = useRight ? rightElbow : leftElbow;
          ModelPart other = useRight ? leftArm : rightArm;
          // Anticipated shoulder lift, then independent wrist/elbow swing.
          float wave = (float)Math.sin(Math.PI*4*portion);
          waving.zRot += side * weight * (1.95f + .10f * wave);
          waving.xRot -= weight * (.27f + .06f * beat);
          if (freeArms) {
            elbow.xRot -= weight * (.57f + .20f * beat);
            elbow.zRot += side * weight * (.18f + .30f * wave);
          }
          head.zRot += side * weight * .105f;
          body.yRot += side * weight * .075f;
          if (useRight ? left : right) other.zRot -= side * weight * .055f;
        }
      }
      case OFFER, TEACH, SPEAK -> {
        boolean offer = s.gesture == Gesture.OFFER;
        boolean right = emptyGestureHand(s, true);
        boolean left = emptyGestureHand(s, false);
        if (offer || right || left) {
          boolean useRight = offer ? s.mainArm != HumanoidArm.LEFT
              : right && (!left || s.mainArm != HumanoidArm.LEFT);
          float side = useRight ? 1f : -1f;
          ModelPart leading = useRight ? rightArm : leftArm;
          ModelPart elbow = useRight ? rightElbow : leftElbow;
          ModelPart other = useRight ? leftArm : rightArm;
          ModelPart otherElbow = useRight ? leftElbow : rightElbow;
          float reach = s.gesture == Gesture.TEACH ? 1.23f : offer ? 1.07f : .51f;
          leading.xRot -= weight * (reach + .13f * beat);
          leading.zRot += side * weight * .15f;
          body.yRot += side * weight * .085f;
          if (freeArms) {
            elbow.xRot -= weight * (.58f + .15f * beat);
            elbow.zRot += side * weight * .105f * beat;
            // The off hand only mirrors when actually free to move.
            if (useRight ? left : right) {
              if (offer) {
                otherElbow.xRot -= weight * .31f;
                other.xRot -= weight * .22f;
              } else {
                other.xRot -= weight * (.10f + .075f * beat);
              }
            }
          }
        }
      }
      case PLACE, PLANT, CRAFT, SAW -> {
        float dip = s.gesture == Gesture.PLANT ? .35f : .12f;
        body.xRot += dip * weight;
        head.z -= dip * weight * 8;
        if (freeLegs && s.gesture == Gesture.PLANT && gait < .25f) {
          rightLeg.xRot -= weight * .16f;
          leftLeg.xRot -= weight * .12f;
          rightKnee.xRot += weight * .42f;
          leftKnee.xRot += weight * .37f;
          body.y += weight * .65f;head.y += weight * .65f;
          rightArm.y += weight * .65f;leftArm.y += weight * .65f;
          rightLeg.y += weight * .65f;leftLeg.y += weight * .65f;
        }
        boolean rightWork = s.mainArm != HumanoidArm.LEFT;
        ModelPart leading = rightWork ? rightArm : leftArm;
        ModelPart elbow = rightWork ? rightElbow : leftElbow;
        ModelPart supporting = rightWork ? leftArm : rightArm;
        ModelPart supportElbow = rightWork ? leftElbow : rightElbow;
        boolean paired = s.gesture == Gesture.CRAFT || s.gesture == Gesture.SAW;
        if (s.swingAnimation == 0) leading.xRot -= weight * (1.22f + beat * .24f);
        if (paired && emptyGestureHand(s,!rightWork)) supporting.xRot -= weight * .68f;
        if (freeArms) {
          elbow.xRot -= weight * (.45f + .15f * beat);
          if (paired && emptyGestureHand(s,!rightWork))
            supportElbow.xRot -= weight * .40f;
        }
      }
      default -> {}
    }
    if (groundSupport) stabilizeBoots();
  }

  private static boolean emptyGestureHand(ResidentState s, boolean right) {
    var stack = right ? s.rightHandItemStack : s.leftHandItemStack;
    var pose = right ? s.rightArmPose : s.leftArmPose;
    return stack != null && stack.isEmpty() && (pose == null || pose == ArmPose.EMPTY);
  }

  private void stabilizeBoots() {
    // Same native model transform as the previous gait-only support; now also
    // after idle weight transfer and the final planting/kneeling joint angles.
    float shift = Math.clamp(24.025f - Math.max(bootBottom(rightLeg,rightKnee),
        bootBottom(leftLeg,leftKnee)), -1.25f, 3.5f);
    body.y += shift; head.y += shift;
    rightArm.y += shift; leftArm.y += shift;
    rightLeg.y += shift; leftLeg.y += shift;
  }

  private static int hash(int x) {
    x=(x^(x>>>16))*0x7feb352d; x=(x^(x>>>15))*0x846ca68b; return x^(x>>>16);
  }

  private static float signedHash(int x) {
    return ((hash(x)>>>8) / 8388607.5f)-1f;
  }

  private static float cycleFraction(float t) {
    return t-(float)Math.floor(t);
  }

  static float respiration(float time, int phase) {
    // Individual cadence, short inhale and a longer exhale; C2 transitions.
    float period=61f + Math.floorMod(phase*7,19);
    float p=cycleFraction(time/period);
    if (p<.38f) return -1 + 2*ease(p/.38f);
    if (p<.425f) return 1;
    if (p<.93f) return 1 - 2*ease((p-.425f)/.505f);
    return -1;
  }

  static float slowSample(float time,int identity,float period,int salt) {
    float q=time/period;
    int step=(int)Math.floor(q), seed=hash(identity ^ salt);
    float a=signedHash(seed ^ step), b=signedHash(seed ^ (step+1));
    return a+(b-a)*ease(q-step);
  }

  static boolean blink(float age,int identity,boolean fatigue) {
    // Each 82-tick window uses a different deterministic opening. Different
    // identities and windows never require cached state on the reused renderer.
    float q=(age+identity)/82f;
    int window=(int)Math.floor(q);
    float local=(q-window)*82f;
    int seed=hash(identity*131 ^ window*0x9e3779b9);
    float start=12 + Math.floorMod(seed,43);
    float duration=fatigue ? 6.4f + Math.floorMod(seed>>>8,15)*.10f
        : 3.0f + Math.floorMod(seed>>>10,6)*.10f;
    if (local>=start && local<start+duration) return true;
    return !fatigue && (seed&15)==0 && local>=start+6.5f && local<start+8.3f;
  }

  private static float ease(float x) {
    x=Math.clamp(x,0,1);
    return x*x*x*(x*(x*6-15)+10);
  }

  static float bootBottom(ModelPart thigh, ModelPart shin) {
    // Y row of the thigh's ZYX rotation/scale; compose the shin's local transform
    // analytically. Support of the convex cuboid is attained at an extreme corner.
    // No PoseStack, temporary vectors or per-frame heap allocations.
    double sx=Math.sin(thigh.xRot), cx=Math.cos(thigh.xRot);
    double sy=Math.sin(thigh.yRot), cy=Math.cos(thigh.yRot);
    double sz=Math.sin(thigh.zRot), cz=Math.cos(thigh.zRot);
    double u=sz*cy*thigh.xScale;
    double v=(sz*sy*sx+cz*cx)*thigh.yScale;
    double w=(sz*sy*cx-cz*sx)*thigh.zScale;
    double offset=thigh.y+u*shin.x+v*shin.y+w*shin.z;
    double sa=Math.sin(shin.zRot), ca=Math.cos(shin.zRot);
    double a=u*ca+v*sa,b=-u*sa+v*ca;
    sa=Math.sin(shin.yRot);ca=Math.cos(shin.yRot);
    double c=a*ca-w*sa,d=a*sa+w*ca;
    sa=Math.sin(shin.xRot);ca=Math.cos(shin.xRot);
    double qx=c*shin.xScale,qy=(b*ca+d*sa)*shin.yScale,
        qz=(-b*sa+d*ca)*shin.zScale;
    return (float)(offset+2.025*(Math.abs(qx)+Math.abs(qz))
        +qy*(qy>=0?6.025:-.025));
  }

  private static float smooth(float x) {
    x = Math.clamp(x,0,1);
    return x*x*(3-2*x);
  }
}
