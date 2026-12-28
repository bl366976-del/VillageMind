package br.villagemind;

import java.util.*;
import br.villagemind.vce.ResidentCaution;
import br.villagemind.awareness.WorldAwareness;
import br.villagemind.vce.ResidentRelay;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

/** Bounded server-side visits. The receiver keeps its own vanilla schedule. */
final class Community {
  enum Goal {
    FEED("Levando lanche para "),
    SHARE("Levando pão para "),
    INFORM("Levando notícias para "),
    COMFORT("Indo consolar "),
    TEACH("Vou ensinar carpintaria a "),
    LEARN("Vou aprender carpintaria com "),
    VISIT("Indo visitar ");
    final String text;

    Goal(String text) {
      this.text = text;
    }
  }

  record Choice(Goal goal, int score) {}

  record Visit(Villager receiver, Goal goal, Route route, long deadline) {}

  private final LinkedHashMap<Villager, Long> residents = new LinkedHashMap<>();
  private final LinkedHashMap<Villager, Visit> visits = new LinkedHashMap<>();
  private final Map<Villager, Villager> reserved = new HashMap<>();
  final Survival survival = new Survival();
  long completed, interrupted;

  void load(Villager v, long now) {
    if (VillageMind.options.autonomy())
      residents.put(v, now + 5 + Math.floorMod(v.getUUID().hashCode(), 10));
  }

  void unload(Villager v) {
    cancel(v);
    residents.remove(v);
  }

  void cancel(Villager v) {
    survival.cancel(v);
    var initiator = reserved.getOrDefault(v, v);
    var visit = visits.remove(initiator);
    if (visit == null) return;
    reserved.remove(visit.receiver);
    visit.route.release(initiator);
    interrupted++;
  }

  String status(Villager v) {
    if (survival.plans.containsKey(v)) return survival.status(v);
    var visit = visits.get(v);
    if (visit == null) return "";
    return visit.goal.text + Journal.name(visit.receiver);
  }

  // Only observed needs and the speaker's personal history enter this score.
  static Choice choose(
      Journal j, Journal.Traits t, UUID peer, boolean hungry, boolean surplus, long now) {
    var relation = j.bonds.get(peer);
    boolean family = j.kin(peer);
    boolean friend = relation != null && relation.friend();
    if (relation != null && (relation.fear >= 40 || relation.resentment >= 40)) return null;
    int tie = family ? 32 : friend ? 20 : 0;
    if (hungry && surplus && (family || friend || t.generosity() >= 75))
      return new Choice(Goal.SHARE, 95 + tie + t.generosity() / 5);
    if (!family && !friend) return null;
    var news = j.relayTo(peer, now);
    if (news.isPresent() && (relation == null || !news.get().id().equals(relation.reported)))
      return new Choice(Goal.INFORM, 78 + tie + t.empathy() / 5);
    if (family && t.empathy() >= 40 && j.grief(now).isPresent())
      return new Choice(Goal.COMFORT, 51 + tie + t.empathy() / 5);
    if (t.social() >= 30 && now - j.lastCompany >= 2400)
      return new Choice(Goal.VISIT, 20 + tie + t.social() / 4);
    return null;
  }

  // A visible family member can still be grieving a different incident,
  // or already have active relief from timely support. Reuse the same
  // persisted relief window that Journal.griefPenalty applies.
  private static boolean comfortEligible(Journal donor, Journal receiver, long now) {
    if (donor.version != 2 || receiver.version != 2) return false;
    var loss = receiver.grief(now);
    if (loss.isEmpty()
        || donor.grief(now).filter(f -> f.id().equals(loss.get().id())).isEmpty()) return false;
    return receiver.comfortedAt < loss.get().time() || now - receiver.comfortedAt >= 12000;
  }

  private static boolean available(Villager v, VillageMind state) {
    var brain = v.getBrain();
    return v.isAlive()
        && !v.isNoAi()
        && !v.isPassenger()
        && !state.active.containsKey(v)
        && !Job.busy(v)
        && (brain.isActive(Activity.IDLE) || brain.isActive(Activity.MEET));
  }

  // Food offers require actual eligible recipients, not merely a nearby baby
  // or a zero-bread inventory. Read this context only for visible peers.
  // This is an intention preflight; FamilyLife.care and Journal.share remain
  // the sole transaction owners and repeat their original permission checks.
  private static boolean foodPeer(
      Villager actor, Journal donor, Villager peer, Journal receiver, boolean parental) {
    if (donor.version != 2 || receiver.version != 2
        || actor.isBaby()
        || !actor.isAlive() || !peer.isAlive()
        || actor.isSleeping() || peer.isSleeping()
        || actor.isNoAi() || peer.isNoAi()
        || actor.isPassenger() || peer.isPassenger()
        || peer.isInvisible()
        || actor.level() != peer.level()
        || !ResidentRelay.compatibleTeams(actor, peer)
        || Job.busy(actor) || !parental && Job.busy(peer)
        || Journal.target(actor).hasAttached(Job.KEY)
        || Journal.target(peer).hasAttached(Job.KEY)
        || actor.getInventory().countItem(Items.BREAD) < 5
        || !peer.wantsMoreFood()
        || peer.getInventory().countItem(Items.BREAD) != 0
        || !peer.getInventory().canAddItem(new ItemStack(Items.BREAD))) return false;
    if (parental)
      return donor.children.containsKey(peer.getUUID())
          && receiver.parents.containsKey(actor.getUUID())
          && FamilyLife.wantsFood(peer);
    if (peer.isBaby()) return false;
    var known = donor.bonds.get(peer.getUUID());
    return (known == null || known.fear < 40 && known.resentment < 40)
        && (donor.kin(peer.getUUID()) || known != null && known.friend()
            || donor.traits(actor.getUUID()).generosity() >= 75);
  }

  // A visible wound is evidence of an adult's current need. It can break
  // ties between otherwise eligible recipients, but is not a fabricated
  // request, extra ration, or permission to feed an unknown/unwilling peer.
  private static int foodUrgency(Villager peer) {
    return Math.clamp(Math.round(24 * (1 - peer.getHealth() / peer.getMaxHealth())), 0, 18);
  }

  static boolean nearby(Villager v) {
    for (var p : v.level().players())
      if (!p.isSpectator()
          && p.isAlive()
          && p.closerThan(v, Math.min(48, VillageMind.options.range()))) return true;
    return false;
  }

  // A pupil must already know the teacher. Compare only eligible, visible offers.
  private static Choice lesson(
      Villager actor,
      Journal journal,
      Journal.Traits traits,
      Villager peer,
      boolean mayTeach,
      boolean mayAsk,
      long now) {
    var other = Journal.read(peer);
    if (mayTeach && Carpentry.canTeach(actor, journal, peer, other, now))
      return new Choice(Goal.TEACH, 48 + traits.empathy() / 5 + traits.discipline() / 6);
    if (!mayAsk
        || now < other.nextInitiative
        || !Carpentry.canTeach(peer, other, actor, journal, now)) return null;
    var bond = journal.bonds.get(peer.getUUID());
    int respect = bond == null ? 0 : Math.clamp(bond.respect, 0, 12);
    int experienceGap = Carpentry.practice(other) - Carpentry.practice(journal) - journal.lessons;
    int benefit = Math.min(18, experienceGap);
    return new Choice(Goal.LEARN, 36 + traits.discipline() / 10 + benefit + respect);
  }

  void consider(VillageMind state, Villager v, long now) {
    if (visits.containsKey(v)
        || reserved.containsKey(v)
        || survival.plans.containsKey(v)
        || !nearby(v)) return;
    if (v.isOnFire()) {
      survival.burning(v, now);
      return;
    }
    if (survival.consider(state, v, now) || !VillageMind.options.social() || !available(v, state))
      return;
    boolean surplus = v.getInventory().countItem(Items.BREAD) >= 5;
    if (!surplus && !Journal.target(v).hasAttached(Journal.DATA)) return;
    var j = Journal.read(v);
    if (j.version != 2 || now < j.nextInitiative) return;
    var t = j.traits(v.getUUID());
    if (!surplus
        && j.bonds.isEmpty()
        && j.partners.isEmpty()
        && j.children.isEmpty()
        && j.parents.isEmpty()
        && j.grandparents.isEmpty()
        && j.grandchildren.isEmpty()
        && j.siblings.isEmpty()) return;
    var world = (ServerLevel) v.level();
    var visible =
        world.getEntitiesOfClass(
            Villager.class,
            v.getBoundingBox().inflate(10, 3, 10),
            peer ->
                peer != v
                    && peer.closerThan(v, 10)
                    && !survival.plans.containsKey(peer)
                    && !reserved.containsKey(peer)
                    && !visits.containsKey(peer)
                    && (available(peer, state)
                        || surplus
                            && j.children.containsKey(peer.getUUID())
                            && FamilyLife.wantsFood(peer)));
    visible.sort(Comparator.comparingDouble(v::distanceToSqr));
    Visit best = null;
    double bestScore = 0;
    var nature = Disposition.of(v.getUUID(), j);
    boolean mayTeach = Carpentry.practice(j) >= 6 && Journal.target(v).hasAttached(Workshop.KEY);
    boolean ready = Carpentry.readyToLearn(j, now);
    for (int i = 0; i < Math.min(visible.size(), 8); i++) {
      var peer = visible.get(i);
      // Inspect only the bounded, currently visible candidate. Do not reserve a
      // child that is not hungry, not our child, or cannot receive the meal.
      if (!v.hasLineOfSight(peer)) continue;
      boolean hungry = surplus && peer.wantsMoreFood()
          && peer.getInventory().countItem(Items.BREAD) == 0
          && foodPeer(v, j, peer, Journal.read(peer), peer.isBaby());
      if (peer.isBaby() && !hungry) continue;
      var choice =
          peer.isBaby()
              ? new Choice(Goal.FEED, 180 + t.empathy() / 5)
              : choose(j, t, peer.getUUID(), hungry, surplus, now);
      boolean mayAsk =
          ready
              && Carpentry.knowsTeacher(j, peer)
              && Journal.target(peer).hasAttached(Workshop.KEY);
      if (choice == null && !mayTeach && !mayAsk) continue;
      // Only inspect the shared emotional context of an already visible
      // candidate. Ordinary companionship remains an independent decision.
      if (choice != null && choice.goal == Goal.COMFORT
          && !comfortEligible(j, Journal.read(peer), now)) {
        choice = t.social() >= 30 && now - j.lastCompany >= 2400
            ? new Choice(Goal.VISIT, 52 + t.social() / 4)
            : null;
      }
      if ((mayTeach || mayAsk) && (choice == null || choice.goal == Goal.VISIT)) {
        var study = lesson(v, j, t, peer, mayTeach, mayAsk, now);
        if (study != null) choice = study;
      }
      if (choice == null) continue;
      // Meals and feeding retain the existing priority. Optional visits/lessons
      // can be redirected around a recently observed danger cell.
      int caution = choice.goal == Goal.FEED || choice.goal == Goal.SHARE
          ? 0 : ResidentCaution.riskAt(v, world, peer.blockPosition());
      if (caution >= ResidentCaution.DEFER_VISIT) continue;
      // A rumor can break a tie toward an alternative, but is never a hard
      // prohibition; only directly observed evidence launches the caution gate.
      int suspicion = choice.goal == Goal.FEED || choice.goal == Goal.SHARE
          ? 0 : ResidentCaution.suspicionAt(v, world, peer.blockPosition());
      // Written warnings are unverified local clues, never a hard gate.
      // Like a rumor, they only bias new elective destinations; care,
      // survival, commands and accepted routes keep their original priority.
      int warning = choice.goal == Goal.FEED || choice.goal == Goal.SHARE
          ? 0 : WorldAwareness.warningAt(v,world,peer.blockPosition());
      double score =
          choice.score
              + nature.priority(
                  choice.goal,
                  j.kin(peer.getUUID()),
                  j.bonds.get(peer.getUUID()),
                  now - j.lastCompany)
              - v.distanceTo(peer) * (1 + t.caution() / 100.0) - caution * 2 - suspicion * 3 / 2 - warning * (.75 + t.caution() / 200.0)
              + (choice.goal == Goal.SHARE ? foodUrgency(peer) : 0);
      if (score > bestScore) {
        bestScore = score;
        best = new Visit(peer, choice.goal, new Route(), now + 180);
      }
    }
    if (best != null) {
      visits.put(v, best);
      reserved.put(best.receiver, v);
    }
  }

  private boolean advance(VillageMind state, Villager actor, Visit visit, long now) {
    var peer = visit.receiver;
    if (now >= visit.deadline
        || visit.route.failed
        || !available(actor, state)
        || (visit.goal == Goal.FEED ? !FamilyLife.wantsFood(peer) : !available(peer, state))
        || actor.level() != peer.level()
        || !actor.closerThan(peer, 14)
        || !nearby(actor)) return false;
    // Elective visits are intentions, not promises: a new treatable wound
    // can outweigh them. The ongoing parental feeding commitment is retained.
    // Use both checks even when the first succeeds; both adults may need care.
    if (visit.goal != Goal.FEED) {
      boolean actorMeal = survival.urgentMeal(state, actor, now);
      boolean peerMeal = survival.urgentMeal(state, peer, now);
      if (actorMeal || peerMeal) return false; // tick releases the visit/route/reservation
    }
    // Revalidate the destination before any optional route approach or social
    // exchange. Returning false uses the original tick cleanup and reservation
    // release, rather than altering native or commanded movement.
    if (visit.goal != Goal.FEED && visit.goal != Goal.SHARE
        && actor.level() instanceof ServerLevel world
        && ResidentCaution.riskAt(actor,world,peer.blockPosition()) >= ResidentCaution.DEFER_VISIT)
      return false;
    boolean food = visit.goal == Goal.FEED || visit.goal == Goal.SHARE;
    if (food && (!VillageMind.options.autonomy() || !VillageMind.options.social()
        || !ResidentRelay.compatibleTeams(actor, peer)
        || actor.getInventory().countItem(Items.BREAD) < 5)) return false;
    // Visible changes invalidate a stale aid intention before another route
    // step. This new preflight runs only with LOS; retain the original
    // parental safety gate above even while the child is occluded.
    boolean visibleNow = actor.hasLineOfSight(peer);
    if (food && visibleNow
        && !foodPeer(actor, Journal.read(actor), peer, Journal.read(peer), visit.goal == Goal.FEED))
      return false;
    if (!actor.closerThan(peer, 2.45) || !visibleNow) {
      visit.route.approach(actor, peer, now);
      return true;
    }
    var donor = Journal.read(actor);
    var receiver = Journal.read(peer);
    if (receiver.version != 2 || donor.version != 2) return false;
    var event = donor.relayTo(peer.getUUID(), now);
    if (visit.goal == Goal.FEED) {
      if (!FamilyLife.care(actor, peer, donor, receiver, now)) return false;
    } else if (visit.goal == Goal.SHARE) {
      if (!Journal.share(peer, actor, receiver, donor, now)) return false;
      Gesture.show(actor, Gesture.OFFER);
      donor.note(actor, Journal.Kind.SHARED, peer.getUUID(), 42);
    } else if (visit.goal == Goal.INFORM) {
      if (event.isEmpty()) return false;
      var fact = event.get();
      receiver.accept(fact.via(actor.getUUID()), peer.getUUID(), now);
      donor.bond(peer.getUUID()).reported = fact.id();
    } else if (visit.goal == Goal.TEACH) {
      if (!Carpentry.canTeach(actor, donor, peer, receiver, now)) return false;
      Carpentry.teach(actor, donor, peer, receiver, now);
    } else if (visit.goal == Goal.LEARN) {
      if (!Carpentry.knowsTeacher(donor, peer)
          || now < receiver.nextInitiative
          || !Carpentry.canTeach(peer, receiver, actor, donor, now)) return false;
      Carpentry.teach(peer, receiver, actor, donor, now);
    } else if (visit.goal == Goal.COMFORT) {
      // Revalidate at contact: a different event or intervening support
      // can invalidate the intention selected earlier during perception.
      if (!comfortEligible(donor, receiver, now)) return false;
      receiver.comfortedAt = now;
      receiver.note(peer, Journal.Kind.COMFORT, actor.getUUID(), 55);
      donor.bond(peer.getUUID()).affinity = Math.min(100, donor.bond(peer.getUUID()).affinity + 2);
    }
    if (visit.goal == Goal.COMFORT || visit.goal == Goal.VISIT || visit.goal == Goal.INFORM) {
      Gesture.show(actor, Gesture.SPEAK);
      Gesture.show(peer, Gesture.LISTEN);
    }
    donor.lastCompany = receiver.lastCompany = now;
    donor.nextInitiative = now + 1200;
    receiver.nextInitiative = Math.max(receiver.nextInitiative, now + 400);
    donor.contact(peer.getUUID(), actor.getUUID(), now);
    receiver.contact(actor.getUUID(), peer.getUUID(), now);
    actor.getLookControl().setLookAt(peer, 30, 30);
    peer.getLookControl().setLookAt(actor, 30, 30);
    donor.save(actor);
    receiver.save(peer);
    completed++;
    return false;
  }

  void tick(VillageMind state, long now, long deadline) {
    survival.tick(state, now, deadline);
    int budget = Math.max(1, VillageMind.options.budget() / 3);
    int slots = budget * 2;
    int steps = Math.min(budget, visits.size());
    for (int i = 0; i < steps && System.nanoTime() < deadline; i++) {
      var e = visits.firstEntry();
      var v = e.getKey();
      var visit = e.getValue();
      try {
        long before = completed;
        if (advance(state, v, visit, now)) {
          visits.putLast(v, visit);
          continue;
        }
        if (completed == before) interrupted++;
      } catch (RuntimeException ex) {
        interrupted++;
        VillageMind.LOG.warn("Visita interrompida {}", v.getUUID(), ex);
      }
      visits.remove(v);
      reserved.remove(visit.receiver);
      visit.route.release(v);
      residents.replace(v, now + 400);
    }
    int count = Math.min(residents.size(), budget * 3);
    for (int i = 0; i < count && visits.size() < slots && System.nanoTime() < deadline; i++) {
      var entry = residents.pollFirstEntry();
      var v = entry.getKey();
      if (!v.isAlive()) continue;
      if (entry.getValue() > now) {
        residents.put(v, entry.getValue());
        continue;
      }
      residents.put(v, now + 160);
      try {
        consider(state, v, now);
      } catch (RuntimeException ex) {
        VillageMind.LOG.warn("Percepção social interrompida {}", v.getUUID(), ex);
      }
      if (--budget <= 0) break;
    }
  }
}
