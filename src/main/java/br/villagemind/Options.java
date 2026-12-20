package br.villagemind;

import java.nio.file.*;
import java.util.*;

record Options(
    boolean social,
    boolean autonomy,
    boolean work,
    boolean harvest,
    boolean build,
    boolean sawmill,
    boolean projects,
    boolean mentoring,
    int budget,
    int period,
    int range,
    int micros) {
  static Options load(Path path) {
    var p = new Properties();
    try {
      if (!Files.exists(path)) {
        Files.createDirectories(path.getParent());
        Files.writeString(
            path,
            "mode=equilibrado\n"
                + "social=true\n"
                + "autonomy=true\n"
                + "work=true\n"
                + "harvest=true\n"
                + "build=true\n"
                + "sawmill=true\nprojects=true\nmentoring=true\n");
      }
      try (var in = Files.newInputStream(path)) {
        p.load(in);
      }
    } catch (Exception ex) {
      VillageMind.LOG.warn("Configuração indisponível", ex);
      p.setProperty("work", "false");
    }
    int[] limits =
        switch (p.getProperty("mode", "equilibrado")) {
          case "economico" -> new int[] {4, 10, 32, 1000};
          case "alto", "avancado" -> new int[] {24, 5, 80, 3000};
          case "ultra", "experimental" -> new int[] {48, 4, 96, 4000};
          case "personalizado" ->
              new int[] {
                value(p, "agents", 12, 1, 64),
                value(p, "period", 5, 3, 40),
                value(p, "range", 64, 12, 96),
                value(p, "micros", 2000, 200, 5000)
              };
          default -> new int[] {12, 5, 64, 2000};
        };
    return new Options(
        flag(p, "social"),
        flag(p, "autonomy"),
        flag(p, "work"),
        flag(p, "harvest"),
        flag(p, "build"),
        flag(p, "sawmill"),
        flag(p, "projects"),
        flag(p, "mentoring"),
        limits[0],
        limits[1],
        limits[2],
        limits[3]);
  }

  static int value(Properties p, String k, int d, int min, int max) {
    try {
      return Math.clamp(Integer.parseInt(p.getProperty(k)), min, max);
    } catch (NumberFormatException e) {
      return d;
    }
  }

  static boolean flag(Properties p, String k) {
    return Boolean.parseBoolean(p.getProperty(k, "true"));
  }
}
