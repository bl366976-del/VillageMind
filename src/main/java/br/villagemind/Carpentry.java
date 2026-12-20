package br.villagemind;

import static br.villagemind.Workshop.Mark.*;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Items;

/** Persistent plan. The carried stacks are the only reserved materials. */
final class Carpentry {
  private static final String[] RANKS = {
    "Novato",
    "Aprendiz",
    "Praticante",
    "Profissional",
    "Especialista",
    "Mestre",
    "Grão-mestre",
    "Lendário"
  };
  private static final int[] THRESHOLDS = {0, 1, 3, 6, 10, 20, 36, 64};

  private int planned = -1;
  private boolean checkedStock;
  private int cutLimit;
  int felled;

  void validate(Job job) {
    if (job.order.goods() != Order.Goods.PLANK
        || job.order.amount() != 0
        || planned < -1
        || planned > Work.HOUSE.size()
        || cutLimit < 0
        || cutLimit > 12
        || felled < 0
        || felled > cutLimit
        || job.boards < 0
        || job.boards > 48
        || job.boards % 4 != 0
        || job.placed < 0
        || job.placed > 48
        || (!job.order.field() && cutLimit != 0))
      throw new IllegalArgumentException("projeto inválido");
  }

  static int practice(Journal j) {
    return Math.clamp(j.skills.getOrDefault("CARPENTRY", 0), 0, 100);
  }

  static int rank(Journal j) {
    int count = Math.min(100, practice(j) + j.lessons);
    int rank = 0;
    while (rank + 1 < THRESHOLDS.length && count >= THRESHOLDS[rank + 1]) rank++;
    return rank;
  }

  static String experience(Journal j) {
    int rank = rank(j);
    int count = Math.min(100, practice(j) + j.lessons);
    return "Carpintaria · "
        + RANKS[rank]
        + " · experiência "
        + count
        + "/100. "
        + (rank + 1 == THRESHOLDS.length
            ? "Cheguei ao último nível."
            : "Próximo nível com " + THRESHOLDS[rank + 1] + " pontos.")
        + (j.lessons == 0 ? "" : " Aprendi com " + j.lastMentor + ". Aulas: " + j.lessons + ".");
  }

  static boolean readyToLearn(Journal pupil, long now) {
    return VillageMind.options.projects()
        && VillageMind.options.mentoring()
        && pupil.version == 2
        && pupil.lessons < 8
        && practice(pupil) > pupil.practiceAtLesson
        && now >= pupil.nextLesson;
  }

  static boolean knowsTeacher(Journal pupil, Villager teacher) {
    var id = teacher.getUUID();
    var bond = pupil.bonds.get(id);
    return pupil.kin(id) || (bond != null && bond.friend());
  }

  static boolean canTeach(
      Villager teacher, Journal mentor, Villager peer, Journal pupil, long now) {
    if (!readyToLearn(pupil, now)
        || mentor.version != 2
        || practice(mentor) < 6
        || practice(pupil) + pupil.lessons >= practice(mentor)) return false;
    var known = mentor.bonds.get(peer.getUUID());
    var trust = pupil.bonds.get(teacher.getUUID());
    if (!mentor.kin(peer.getUUID()) && (known == null || !known.friend())) return false;
    if (known != null && (known.resentment >= 20 || known.fear >= 40)
        || trust != null && (trust.resentment >= 20 || trust.fear >= 40)) return false;
    var shop = Workshop.get(teacher);
    var desk = shop.pos(PROJETO);
    var world = teacher.level();
    return desk != null
        && world == peer.level()
        && world.dimension().identifier().toString().equals(shop.dimension)
        && world.isLoaded(desk)
        && world.getBlockState(desk).is(Workstations.desk)
        && Route.reach(teacher, desk)
        && Route.reach(peer, desk);
  }

  static void teach(Villager teacher, Journal mentor, Villager peer, Journal pupil, long now) {
    Gesture.show(teacher, Gesture.TEACH);
    Gesture.show(peer, Gesture.LISTEN);
    pupil.practiceAtLesson = practice(pupil);
    pupil.lessons++;
    pupil.lastMentor = Journal.name(teacher);
    pupil.nextLesson = now + 24000;
    pupil.note(peer, Journal.Kind.LESSON, teacher.getUUID(), 62);
    mentor.note(teacher, Journal.Kind.LESSON, peer.getUUID(), 48);
    var bond = pupil.bond(teacher.getUUID());
    bond.respect = Math.min(100, bond.respect + 2);
  }

  private static String deskProblem(ServerPlayer p, Villager v, Workshop shop) {
    if (!VillageMind.options.projects() || !VillageMind.options.work() || !shop.owns(p))
      return "Preciso de uma oficina autorizada com projetos ativos.";
    var desk = shop.pos(PROJETO);
    if (desk == null
        || !shop.permits(p, v, PROJETO, desk)
        || !p.level().getBlockState(desk).is(Workstations.desk))
      return "Preciso de uma mesa de projetos marcada e autorizada.";
    return null;
  }

  static String estimate(ServerPlayer p, Villager v, Workshop shop) {
    String problem = deskProblem(p, v, shop);
    if (problem != null) return problem;
    var desk = shop.pos(PROJETO);
    if (!p.closerThan(v, 8) || !Route.clear(v, p.getEyePosition(), desk))
      return "Aproxime-se da mesa de projetos e olhe para ela.";
    var site = BuildSite.inspect(p, v, shop, true);
    if (site.problem() != null) return site.problem();
    if (site.missing() == 0) return "O abrigo está completo.";
    var origin = shop.pos(ORIGEM);
    var bin =
        origin != null && p.level().isLoaded(origin) && Route.clear(v, p.getEyePosition(), origin)
            ? shop.bin(p, v, ORIGEM)
            : null;
    var bag = v.getInventory();
    var plan = OakPlan.calculate(site.missing(), bag, bin);
    String quote = plan.describe(site.missing(), origin != null, bin != null);
    if (plan.batches() > 0 && !Sawmill.available(p, v, shop))
      return quote + " A serraria está indisponível.";
    String warning = plan.packingProblem(p, bag, bin);
    return warning == null ? quote : quote + " " + warning;
  }

  boolean atCutLimit() {
    return felled >= cutLimit;
  }

  String progress(Job j) {
    return " · corte "
        + felled
        + "/"
        + cutLimit
        + " · serradas "
        + j.boards
        + " · colocadas "
        + j.placed;
  }

  void step(Job job, ServerPlayer p, Villager v, Workshop shop, long now) {
    var issue = deskProblem(p, v, shop);
    if (issue != null) {
      job.finish(issue);
      return;
    }
    if (planned < 0) {
      job.stage = "Calculando materiais na mesa de projetos";
      if (!job.approach(v, shop.pos(PROJETO), now, false)) {
        job.ready = 0;
        return;
      }
      if (job.ready == 0) {
        job.ready = now + 40 - 4 * rank(Journal.read(v));
        return;
      }
      if (now < job.ready) return;
      job.ready = 0;
    }
    var site =
        BuildSite.inspect(
            p, v, shop, planned < 0 || job.seekingBlock && job.ready > 0 && now >= job.ready);
    if (site.problem() != null) {
      job.finish(site.problem());
      return;
    }
    if (site.missing() == 0) {
      job.complete("Abrigo conferido no terreno.");
      return;
    }
    if (planned < 0) planned = site.missing();
    if (site.missing() + job.placed > planned) {
      job.finish("O lote perdeu blocos. Preciso de um novo orçamento.");
      return;
    }
    var bag = v.getInventory();
    int deficit = site.missing() - bag.countItem(Items.OAK_PLANKS);
    if (deficit <= 0) {
      job.ready = 0;
      job.seekingBlock = false;
      job.placeNext(p, v, shop, now, site);
      return;
    }
    if (!checkedStock && shop.pos(ORIGEM) != null) {
      job.stage = "Separando tábuas e toras na origem";
      if (!job.approach(v, shop.pos(ORIGEM), now, false)) return;
      var bin = shop.bin(p, v, ORIGEM);
      if (bin == null) {
        job.finish("Sem acesso à origem.");
        return;
      }
      var plan = OakPlan.calculate(site.missing(), bag, bin);
      if (plan.batches() > 0 && !Sawmill.available(p, v, shop)) {
        job.finish("Faltam tábuas e a serraria está indisponível.");
        return;
      }
      if (plan.shortLogs() > 0 && !canCut(job, shop)) {
        job.awaitSupply(p, v, Items.OAK_LOG, now);
        return;
      }
      if (plan.shortLogs() > 0
          && !Work.tool(v, CORTE)
          && (!v.getOffhandItem().isEmpty() || !hasAxe(bin))) {
        job.finish("Preciso de um machado na mão auxiliar ou na origem com a mão livre.");
        return;
      }
      var problem = plan.packingProblem(p, bag, bin);
      if (problem != null) {
        job.finish(problem);
        return;
      }
      if (Stock.move(bin, bag, Items.OAK_PLANKS, plan.takePlanks()) != plan.takePlanks()
          || Stock.move(bin, bag, Items.OAK_LOG, plan.takeLogs()) != plan.takeLogs()) {
        job.finish("O estoque mudou durante a retirada. Confira a mochila.");
        return;
      }
      job.waitingSince = -1;
      cutLimit = plan.shortLogs();
      if (cutLimit > 0 && v.getOffhandItem().isEmpty()) equipAxe(v, bin);
      checkedStock = true;
      return;
    }
    if (!Sawmill.available(p, v, shop)) {
      job.finish("Confira a serraria e sua autorização.");
      return;
    }
    var carried = OakPlan.calculate(site.missing(), bag, null);
    int toCut = carried.shortLogs();
    if (!checkedStock) {
      cutLimit = canCut(job, shop) ? toCut : 0;
      checkedStock = true;
    }
    if (toCut > 0) {
      if (!canCut(job, shop)) {
        job.finish("Faltam toras. O corte precisa de autorização e área marcada.");
        return;
      }
      job.gather(p, v, shop, now, CORTE, Items.OAK_LOG, toCut);
      return;
    }
    if (job.boards >= 48) {
      job.finish("Atingi o limite de produção da obra.");
      return;
    }
    if (job.seekingBlock) {
      job.ready = 0;
      job.seekingBlock = false;
    }
    Sawmill.saw(job, p, v, shop, now, job.boards + 4 * carried.batches());
  }

  private static boolean canCut(Job job, Workshop shop) {
    return job.order.field()
        && VillageMind.options.harvest()
        && !shop.loggingPaused
        && shop.pos(CORTE) != null;
  }

  private static boolean hasAxe(Container bin) {
    for (int slot = 0; slot < bin.getContainerSize(); slot++)
      if (bin.getItem(slot).is(ItemTags.AXES)) return true;
    return false;
  }

  private static void equipAxe(Villager v, Container bin) {
    for (int slot = 0; slot < bin.getContainerSize(); slot++) {
      if (!bin.getItem(slot).is(ItemTags.AXES)) continue;
      var axe = bin.removeItem(slot, 1);
      if (!axe.isEmpty()) {
        v.setItemSlot(EquipmentSlot.OFFHAND, axe);
        bin.setChanged();
      }
      return;
    }
  }
}
