package br.villagemind;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.Items;

/** Bounded server-side visits. The receiver keeps its own vanilla schedule. */
final class Community {
  enum Goal {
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
  long completed, interrupted;

  void load(Villager v, long now) {
    if (VillageMind.options.social() && VillageMind.options.autonomy())
      residents.put(v, now + 5 + Math.floorMod(v.getUUID().hashCode(), 10));
  }

  void unload(Villager v) {
    cancel(v);
    residents.remove(v);
  }

  void cancel(Villager v) {
    var initiator = reserved.getOrDefault(v, v);
    var visit = visits.remove(initiator);
    if (visit == null) return;
    reserved.remove(visit.receiver);
    visit.route.release(initiator);
    interrupted++;
  }

  String status(Villager v) {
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

  private static boolean available(Villager v, VillageMind state) {
    var brain = v.getBrain();
    return v.isAlive()
        && !v.isNoAi()
        && !v.isPassenger()
        && !state.active.containsKey(v)
        && !Job.busy(v)
        && (brain.isActive(Activity.IDLE) || brain.isActive(Activity.MEET));
  }

  private static boolean nearby(Villager v) {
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
    if (!available(v, state) || visits.containsKey(v) || reserved.containsKey(v) || !nearby(v))
      return;
    boolean surplus = v.getInventory().countItem(Items.BREAD) >= 5;
    if (!surplus && !Journal.target(v).hasAttached(Journal.DATA)) return;
    var j = Journal.read(v);
    if (j.version != 2 || now < j.nextInitiative) return;
    var t = Journal.Traits.of(v.getUUID());
    if (!surplus
        && j.bonds.isEmpty()
        && j.partners.isEmpty()
        && j.children.isEmpty()
        && j.parents.isEmpty()
        && j.siblings.isEmpty()) return;
    var world = (ServerLevel) v.level();
    var visible =
        world.getEntitiesOfClass(
            Villager.class,
            v.getBoundingBox().inflate(10, 3, 10),
            peer ->
                peer != v
                    && peer.closerThan(v, 10)
                    && !reserved.containsKey(peer)
                    && !visits.containsKey(peer)
                    && available(peer, state));
    visible.sort(Comparator.comparingDouble(v::distanceToSqr));
    Visit best = null;
    double bestScore = 0;
    boolean mayTeach = Carpentry.practice(j) >= 6 && Journal.target(v).hasAttached(Workshop.KEY);
    boolean ready = Carpentry.readyToLearn(j, now);
    for (int i = 0; i < Math.min(visible.size(), 8); i++) {
      var peer = visible.get(i);
      boolean hungry =
          surplus && peer.wantsMoreFood() && peer.getInventory().countItem(Items.BREAD) == 0;
      var choice = choose(j, t, peer.getUUID(), hungry, surplus, now);
      boolean mayAsk =
          ready
              && Carpentry.knowsTeacher(j, peer)
              && Journal.target(peer).hasAttached(Workshop.KEY);
      if (choice == null && !mayTeach && !mayAsk) continue;
      if (!v.hasLineOfSight(peer)) continue;
      if ((mayTeach || mayAsk) && (choice == null || choice.goal == Goal.VISIT)) {
        var study = lesson(v, j, t, peer, mayTeach, mayAsk, now);
        if (study != null) choice = study;
      }
      if (choice == null) continue;
      double score = choice.score - v.distanceTo(peer) * (1 + t.caution() / 100.0);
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
        || !available(peer, state)
        || actor.level() != peer.level()
        || !actor.closerThan(peer, 14)
        || !nearby(actor)) return false;
    if (!actor.closerThan(peer, 2.45) || !actor.hasLineOfSight(peer)) {
      visit.route.approach(actor, peer, now);
      return true;
    }
    var donor = Journal.read(actor);
    var receiver = Journal.read(peer);
    if (receiver.version != 2 || donor.version != 2) return false;
    var event = donor.relayTo(peer.getUUID(), now);
    if (visit.goal == Goal.SHARE) {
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
      // A loss is shared only after both have learned of the same death.
      var grief = receiver.grief(now);
      if (grief.isEmpty()
          || donor.grief(now).filter(f -> f.id().equals(grief.get().id())).isEmpty()) return false;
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
