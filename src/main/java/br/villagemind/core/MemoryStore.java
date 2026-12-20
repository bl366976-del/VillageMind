package br.villagemind.core;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Bounded persistent social memory, one atomically replaced file per world. */
public final class MemoryStore {
  public static final int MAX_PROFILES = 4096;
  private final LinkedHashMap<UUID, Mind.Profile> profiles = new LinkedHashMap<>(16, .75f, true);
  private final Path file;

  public MemoryStore(Path file) {
    this.file = file;
  }

  public Mind.Profile get(UUID id) {
    var p = profiles.get(id);
    if (p != null) return p;
    if (profiles.size() >= MAX_PROFILES) profiles.remove(profiles.keySet().iterator().next());
    p = new Mind.Profile(id);
    profiles.put(id, p);
    return p;
  }

  public Mind.Profile find(UUID id) {
    return profiles.get(id);
  }

  public int size() {
    return profiles.size();
  }

  public void load() throws IOException {
    if (!Files.exists(file)) return;
    if (Files.size(file) > 64L * 1024 * 1024) throw new IOException("Arquivo de memória excessivo");
    Properties data = new Properties();
    try (var in = Files.newInputStream(file)) {
      data.load(in);
    }
    if (!"1".equals(data.getProperty("schema")))
      throw new IOException("Versão de memória desconhecida");
    for (String key : data.stringPropertyNames().stream().sorted().toList()) {
      if (!key.startsWith("p.")) continue;
      var parts = key.split("\\.");
      try {
        var id = UUID.fromString(parts[1]);
        var p = get(id);
        if (parts.length == 3 && parts[2].equals("social")) {
          p.recentSocial = clip(data.getProperty(key), 160);
          continue;
        }
        if (parts.length != 4 || !parts[2].equals("r")) continue;
        var rel = p.relation(UUID.fromString(parts[3]));
        var value = data.getProperty(key).split("\\|", 3);
        if (value.length != 3) continue;
        rel.trust = Math.clamp(Integer.parseInt(value[0]), -100, 100);
        rel.meetings = Math.clamp(Integer.parseInt(value[1]), 0, 1_000_000);
        rel.lastTopic = clip(value[2], 80);
      } catch (IllegalArgumentException ignored) {
      }
    }
  }

  private static String clip(String s, int n) {
    return s.substring(0, Math.min(n, s.length()));
  }

  public void save() throws IOException {
    Files.createDirectories(file.toAbsolutePath().getParent());
    var data = new Properties();
    data.setProperty("schema", "1");
    for (var p : profiles.values()) {
      String base = "p." + p.id;
      data.setProperty(base + ".social", p.recentSocial);
      for (var e : p.contacts.entrySet()) {
        var r = e.getValue();
        data.setProperty(base + ".r." + e.getKey(), r.trust + "|" + r.meetings + "|" + r.lastTopic);
      }
    }
    Path temp = file.resolveSibling(file.getFileName() + ".tmp");
    try (var out = Files.newOutputStream(temp)) {
      data.store(out, "VillageMind social memory");
    }
    try {
      Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } catch (AtomicMoveNotSupportedException e) {
      Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }
  }
}
