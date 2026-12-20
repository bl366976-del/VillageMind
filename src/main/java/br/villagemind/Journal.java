package br.villagemind;

import br.villagemind.core.Mind;
import com.google.gson.Gson;
import com.mojang.serialization.Codec;
import java.util.*;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.npc.villager.Villager;

public final class Journal {
  static final Gson JSON = new Gson();

  static AttachmentType<String> key(String path) {
    return AttachmentRegistry.createPersistent(
        Identifier.fromNamespaceAndPath("villagemind", path), Codec.STRING);
  }

  static AttachmentType<String> DATA, PREVIOUS;

  static void register() {
    DATA = key("journal_v2");
    PREVIOUS = key("journal_previous");
  }

  static AttachmentTarget target(Object v) {
    return (AttachmentTarget) v;
  }

  public static String name(Villager v) {
    String n =
        v.hasCustomName() ? v.getCustomName().getString() : new Mind.Profile(v.getUUID()).name;
    return n.substring(0, n.offsetByCodePoints(0, Math.min(40, n.codePointCount(0, n.length()))));
  }

  enum Kind {
    DEATH,
    BIRTH,
    GIFT,
    MET,
    HARM,
    WORK,
    APOLOGY,
    DISCOVERY,
    SHARED,
    COMFORT,
    LESSON
  }

  record Fact(
      UUID id,
      Kind kind,
      UUID actor,
      UUID subject,
      String subjectName,
      UUID witness,
      UUID source,
      long time,
      String place,
      int confidence,
      int weight,
      int hops,
      boolean sawDeath) {
    Fact(
        UUID id,
        Kind kind,
        UUID actor,
        UUID subject,
        String subjectName,
        UUID witness,
        UUID source,
        long time,
        String place,
        int confidence,
        int weight,
        int hops) {
      this(
          id,
          kind,
          actor,
          subject,
          subjectName,
          witness,
          source,
          time,
          place,
          confidence,
          weight,
          hops,
          hops == 0 && kind == Kind.DEATH);
    }

    boolean direct() {
      return sawDeath || hops == 0;
    }

    Fact withObservation() {
      return new Fact(
          id,
          kind,
          actor,
          subject,
          subjectName,
          witness,
          source,
          time,
          place,
          confidence,
          weight,
          hops,
          true);
    }

    Fact via(UUID peer) {
      return new Fact(
          id,
          kind,
          actor,
          subject,
          subjectName,
          witness,
          peer,
          time,
          place,
          confidence - 22,
          weight,
          hops + 1);
    }
  }

  record Traits(
      int courage,
      int social,
      int discipline,
      int generosity,
      int forgiveness,
      int empathy,
      int caution) {
    static Traits of(UUID id) {
      var r =
          new SplittableRandom(
              id.getMostSignificantBits() ^ Long.rotateLeft(id.getLeastSignificantBits(), 17));
      return new Traits(
          r.nextInt(101),
          r.nextInt(101),
          r.nextInt(101),
          r.nextInt(101),
          r.nextInt(101),
          r.nextInt(101),
          r.nextInt(101));
    }
  }

  static final class Bond {
    UUID reported;
    long lastContact = -24000, lastInjury = -24000, lastRepair = -24000;
    int trust, gratitude, familiarity, resentment, fear, respect, affinity;
    long lastKindness = -24000, lastApology = -24000, lastVisit = -24000;

    boolean friend() {
      return trust >= 5 && affinity >= 2 && resentment < 20 && fear < 40;
    }

    void gift(long now) {
      if (now - lastKindness < 1200) return;
      lastKindness = now;
      // Reconciliation requires an apology after the injury and a later helpful act.
      if (resentment > 0
          && lastApology > lastInjury
          && now > lastApology
          && now - lastRepair >= 24000) {
        resentment = Math.max(0, resentment - 4);
        fear = Math.max(0, fear - 3);
        lastRepair = now;
      }
      trust = Math.min(100, trust + 6);
      gratitude = Math.min(100, gratitude + 8);
      affinity = Math.min(100, affinity + 3);
    }

    boolean forgive(Traits t, long now) {
      if (resentment == 0 || now - lastApology < 24000) return false;
      int amount = 1 + t.forgiveness / 20 + gratitude / 20;
      resentment = Math.max(0, resentment - amount);
      fear = Math.max(0, fear - amount);
      trust = Math.min(100, trust + amount);
      lastApology = now;
      return true;
    }
  }

  int version = 2, jobs;
  int lessons, practiceAtLesson = -1;
  long nextLesson;
  String lastMentor = "";
  long nextInitiative, lastCompany = -24000, comfortedAt = -24000;
  String lastJob = "";
  Map<UUID, String> outcomes = new LinkedHashMap<>();

  void rememberWork(UUID player, String outcome) {
    lastJob = outcome;
    lastOwner = player;
    outcomes.remove(player);
    if (outcomes.size() >= 8) outcomes.remove(outcomes.keySet().iterator().next());
    outcomes.put(player, outcome);
  }

  String outcome(UUID player) {
    return outcomes.getOrDefault(
        player, player.equals(lastOwner) ? lastJob : "Sem trabalho seu registrado.");
  }

  Optional<Fact> recall(UUID player, long now) {
    Fact best = null;
    long max = Long.MIN_VALUE;
    for (var f : events) {
      if (!player.equals(f.actor)) continue;
      long age = Math.clamp((now - f.time) / 600, 0, 300);
      long score = value(f, now) - age;
      if (f.kind == Kind.HARM || f.kind == Kind.DEATH)
        score += bonds.containsKey(player) ? bonds.get(player).resentment / 2 : 0;
      if (score >= max) {
        best = f;
        max = score;
      }
    }
    return Optional.ofNullable(best);
  }

  UUID lastOwner;
  Map<UUID, Bond> bonds = new LinkedHashMap<>();
  Map<UUID, String> parents = new LinkedHashMap<>(),
      children = new LinkedHashMap<>(),
      partners = new LinkedHashMap<>(),
      siblings = new LinkedHashMap<>();
  List<Fact> events = new ArrayList<>();
  Map<String, Integer> skills = new HashMap<>();

  static Journal parse(String text) {
    if (text == null || text.length() > 60000) throw new IllegalArgumentException();
    var j = JSON.fromJson(text, Journal.class);
    if (j == null
        || j.version != 2
        || j.bonds.size() > 64
        || j.bonds.containsValue(null)
        || j.events.size() > 48
        || j.parents.size() > 2
        || j.children.size() > 48
        || j.partners.size() > 48
        || j.siblings.size() > 48
        || j.skills == null
        || j.skills.containsValue(null)
        || j.lessons < 0
        || j.lessons > 8
        || j.practiceAtLesson < -1
        || j.practiceAtLesson > 100
        || j.lastMentor == null
        || j.lastMentor.length() > 80
        || j.outcomes == null
        || j.outcomes.size() > 8
        || j.outcomes.containsValue(null)
        || j.lastJob == null
        || j.events.stream()
            .anyMatch(
                e ->
                    e == null
                        || e.id == null
                        || e.subject == null
                        || e.kind == null
                        || e.subjectName == null
                        || e.confidence < 0
                        || e.confidence > 100
                        || e.hops < 0
                        || e.hops > 3
                        || e.witness == null)) throw new IllegalArgumentException();
    return j;
  }

  static Journal read(Villager v) {
    var a = target(v);
    var text = a.getAttached(DATA);
    if (text == null) return VillageMind.migrate(v);
    try {
      return parse(text);
    } catch (RuntimeException ex) {
      try {
        String prev = a.getAttached(PREVIOUS);
        var backup = parse(prev);
        a.setAttached(DATA, prev);
        VillageMind.LOG.warn("Diário recuperado {}", v.getUUID());
        return backup;
      } catch (RuntimeException invalid) {
        var j = new Journal();
        j.version = -1;
        return j;
      }
    }
  }

  // NBT strings use modified UTF-8, including two three-byte surrogate halves.
  static int encodedSize(String text) {
    int count = 0;
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      if (c > 0 && c < 128) count++;
      else if (c < 2048) count += 2;
      else count += 3;
    }
    return count;
  }

  void save(Villager v) {
    if (version != 2) return;
    var a = target(v);
    var old = a.getAttached(DATA);
    String data = JSON.toJson(this);
    if (data.equals(old)) return;
    if (data.length() > 19000 && encodedSize(data) > 60000) {
      // Trim low-value events first, preserving the previous complete snapshot.
      while (events.size() > 1 && encodedSize(data) > 60000) {
        long now = v.level().getGameTime();
        events.remove(Collections.min(events, Comparator.comparingInt(f -> value(f, now))));
        data = JSON.toJson(this);
      }
    }
    if (data.length() > 19000 && encodedSize(data) > 60000) {
      VillageMind.LOG.warn("Diário excedeu o limite {}", v.getUUID());
      return;
    }
    if (old != null) a.setAttached(PREVIOUS, old);
    a.setAttached(DATA, data);
  }

  Bond bond(UUID id) {
    if (!bonds.containsKey(id) && bonds.size() >= 64) {
      var least =
          Collections.min(
              bonds.entrySet(),
              Comparator.comparingInt(
                  e ->
                      e.getValue().familiarity
                          + e.getValue().resentment
                          + Math.abs(e.getValue().trust)));
      bonds.remove(least.getKey());
    }
    return bonds.computeIfAbsent(id, k -> new Bond());
  }

  boolean kin(UUID id) {
    return parents.containsKey(id)
        || partners.containsKey(id)
        || children.containsKey(id)
        || siblings.containsKey(id);
  }

  void forget(long now) {
    events.removeIf(e -> e.weight < 50 && now - e.time > 24000L * (2 + e.weight / 10));
  }

  int value(Fact e, long now) {
    return e.weight
        + (kin(e.subject) ? 24 : 0)
        + e.confidence / 10
        - (int) Math.clamp((now - e.time) / 24000, 0, 30);
  }

  // Only an unassigned incident may acquire an actor. No repeated penalty on a replay.
  boolean canLearn(Fact report) {
    for (var previous : events)
      if (previous.id.equals(report.id)) {
        return previous.kind == Kind.DEATH
            && report.kind == Kind.DEATH
            && previous.actor == null
            && report.actor != null
            && previous.subject.equals(report.subject)
            && previous.time == report.time
            && Objects.equals(previous.place, report.place);
      }
    return true;
  }

  boolean accept(Fact f, UUID self, long now) {
    forget(now);
    if (f.confidence < 30 || f.confidence > 100 || f.hops < 0 || f.hops > 3 || !canLearn(f))
      return false;
    var iterator = events.iterator();
    while (iterator.hasNext()) {
      var previous = iterator.next();
      if (previous.id.equals(f.id)) {
        if (previous.direct()) f = f.withObservation();
        iterator.remove();
        break;
      }
    }
    if (events.size() >= 48) {
      var least = Collections.min(events, Comparator.comparingInt(e -> value(e, now)));
      if (value(least, now) > value(f, now)) return false;
      events.remove(least);
    }
    events.add(f);
    if ((f.kind == Kind.DEATH || f.kind == Kind.HARM) && f.actor != null) {
      var b = bond(f.actor);
      b.lastInjury = now;
      var t = Traits.of(self);
      int shock = kin(f.subject) ? 50 : self.equals(f.subject) ? 32 : 15;
      var friend = bonds.get(f.subject);
      if (friend != null && friend.friend()) shock += 12;
      int loss = (shock + (100 - t.forgiveness) / 7 + t.empathy / 12) * f.confidence / 100;
      b.resentment = Math.min(100, b.resentment + loss);
      b.fear = Math.min(100, b.fear + loss * (150 - t.courage) / 160);
      b.trust = Math.max(-100, b.trust - loss);
      b.respect = Math.max(-100, b.respect - loss / 2);
    }
    return true;
  }

  Optional<Fact> grief(long now) {
    return events.reversed().stream()
        .filter(e -> e.kind == Kind.DEATH && kin(e.subject) && now - e.time < 168000)
        .findFirst();
  }

  int griefPenalty(long now) {
    var recent = grief(now);
    if (recent.isEmpty()) return 0;
    long since = now - recent.get().time();
    int pain = 30 - (int) Math.clamp(since / 7200, 0, 22);
    if (comfortedAt >= recent.get().time() && now - comfortedAt < 12000)
      pain = Math.max(5, pain - 12);
    return pain;
  }

  Optional<Fact> relayTo(UUID peer, long now) {
    return events.stream()
        .filter(
            f ->
                f.kind == Kind.DEATH
                    && f.hops < 3
                    && !peer.equals(f.source)
                    && !peer.equals(f.witness)
                    && now - f.time < 168000)
        .max(Comparator.comparingLong(Fact::time));
  }

  void contact(UUID other, UUID self, long now) {
    var friend = bond(other);
    if (now - friend.lastContact < 600) return;
    friend.lastContact = now;
    friend.familiarity = Math.min(100, friend.familiarity + 1);
    friend.affinity = Math.min(100, friend.affinity + 1 + Traits.of(self).social / 50);
    if (friend.familiarity % 3 == 0) friend.trust = Math.min(100, friend.trust + 1);
  }

  boolean willing(UUID self, UUID player, long now) {
    var t = Traits.of(self);
    var b = bond(player);
    int utility =
        35
            + t.discipline / 4
            + t.generosity / 5
            + b.trust / 2
            - b.resentment
            - b.fear * (50 + t.caution) / 200
            + b.respect / 10;
    return version == 2 && utility - griefPenalty(now) >= 24;
  }

  static Fact fact(Kind kind, Villager v, UUID actor, int weight) {
    return new Fact(
        UUID.randomUUID(),
        kind,
        actor,
        v.getUUID(),
        name(v),
        v.getUUID(),
        v.getUUID(),
        v.level().getGameTime(),
        v.level().dimension().identifier() + " " + v.blockPosition().toShortString(),
        100,
        weight,
        0);
  }

  void note(Villager v, Kind kind, UUID actor, int weight) {
    accept(fact(kind, v, actor, weight), v.getUUID(), v.level().getGameTime());
  }

  static void link(Map<UUID, String> map, Villager v) {
    if (map.size() < 48) map.put(v.getUUID(), name(v));
  }

  public static void birth(Villager a, Villager b, Villager child) {
    if (!VillageMind.options.social()) return;
    var x = read(a);
    var y = read(b);
    var z = read(child);
    link(x.partners, b);
    link(y.partners, a);
    link(z.parents, a);
    link(z.parents, b);
    var older = new LinkedHashMap<>(x.children);
    older.putAll(y.children);
    for (var entry : older.entrySet()) {
      if (z.siblings.size() < 48) z.siblings.put(entry.getKey(), entry.getValue());
      if (a.level() instanceof ServerLevel w
          && w.getEntity(entry.getKey()) instanceof Villager other) {
        var j = read(other);
        link(j.siblings, child);
        j.save(other);
      }
    }
    link(x.children, child);
    link(y.children, child);
    var f = fact(Kind.BIRTH, child, null, 75);
    x.accept(f, a.getUUID(), f.time);
    y.accept(f, b.getUUID(), f.time);
    x.save(a);
    y.save(b);
    z.save(child);
  }

  static void death(ServerLevel w, Villager dead, net.minecraft.world.entity.Entity attacker) {
    var incident = fact(Kind.DEATH, dead, null, 90);
    for (var v :
        w.getEntitiesOfClass(
            Villager.class,
            dead.getBoundingBox().inflate(16),
            v ->
                v != dead
                    && v.isAlive()
                    && !v.isSleeping()
                    && v.closerThan(dead, 16)
                    && v.hasLineOfSight(dead))) {
      boolean seen = attacker != null && v.closerThan(attacker, 16) && v.hasLineOfSight(attacker);
      var j = read(v);
      var id = v.getUUID();
      j.accept(
          new Fact(
              incident.id,
              Kind.DEATH,
              seen ? attacker.getUUID() : null,
              dead.getUUID(),
              name(dead),
              id,
              id,
              incident.time,
              incident.place,
              100,
              90,
              0),
          id,
          incident.time);
      j.save(v);
    }
  }

  public static void meet(Villager listener, Villager speaker, long now) {
    if (!VillageMind.options.social()
        || !listener.closerThan(speaker, 6)
        || !listener.hasLineOfSight(speaker)) return;
    var l = read(listener);
    var s = read(speaker);
    l.contact(speaker.getUUID(), listener.getUUID(), now);
    s.events.stream()
        .filter(
            f ->
                f.kind == Kind.DEATH
                    && f.hops < 3
                    && !listener.getUUID().equals(f.source)
                    && l.canLearn(f))
        .max(Comparator.comparingInt(e -> l.value(e, now)))
        .ifPresent(f -> l.accept(f.via(speaker.getUUID()), listener.getUUID(), now));
    if (VillageMind.options.autonomy() && share(listener, speaker, l, s, now)) {
      s.note(speaker, Kind.SHARED, listener.getUUID(), 42);
      s.save(speaker);
    }
    l.save(listener);
  }

  static boolean share(Villager listener, Villager speaker, Journal l, Journal s, long now) {
    var bread = net.minecraft.world.item.Items.BREAD;
    var friend = l.bond(speaker.getUUID());
    var known = s.bonds.get(listener.getUUID());
    if (l.version == 2
        && s.version == 2
        && !Job.busy(speaker)
        && !Job.busy(listener)
        && !target(speaker).hasAttached(Job.KEY)
        && !target(listener).hasAttached(Job.KEY)
        && listener.hasLineOfSight(speaker)
        && listener.closerThan(speaker, 2.5)
        && listener.wantsMoreFood()
        && speaker.getInventory().countItem(bread) >= 5
        && (s.kin(listener.getUUID())
            || known != null && known.friend()
            || Traits.of(speaker.getUUID()).generosity >= 75)
        && listener.getInventory().countItem(bread) == 0
        && Stock.move(speaker.getInventory(), listener.getInventory(), bread, 1) == 1) {
      friend.gift(now);
      l.note(listener, Kind.GIFT, speaker.getUUID(), 45);
      return true;
    }
    return false;
  }
}
