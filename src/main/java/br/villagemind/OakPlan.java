package br.villagemind;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Items;

/** One snapshot per decision. Prefer finished planks, then carried logs, then the source. */
record OakPlan(int takePlanks, int takeLogs, int batches, int shortLogs, int surplus) {
  static OakPlan calculate(int missing, Container bag, Container source) {
    int deficit = Math.max(0, missing - bag.countItem(Items.OAK_PLANKS));
    int planks = source == null ? 0 : Math.min(deficit, source.countItem(Items.OAK_PLANKS));
    int remaining = deficit - planks;
    int batches = (remaining + 3) / 4;
    int wanted = Math.max(0, batches - bag.countItem(Items.OAK_LOG));
    int logs = source == null ? 0 : Math.min(wanted, source.countItem(Items.OAK_LOG));
    return new OakPlan(planks, logs, batches, wanted - logs, batches * 4 - remaining);
  }

  String packingProblem(ServerPlayer p, SimpleContainer bag, Container source) {
    var preview = Stock.previewOak(source, bag, takePlanks, takeLogs);
    if (preview == null) return "Falta espaço para reservar os materiais da obra.";
    if (shortLogs == 0) {
      for (int i = 0; i < batches; i++) {
        if (!Sawmill.stageBatch(p, preview))
          return "Confira a receita e o espaço para as tábuas na mochila.";
      }
    }
    return null;
  }

  String describe(int missing, boolean marked, boolean visible) {
    String scope =
        visible
            ? "Da origem, usaria " + boards(takePlanks) + " e " + logs(takeLogs) + "."
            : marked
                ? "Origem fora de alcance ou sem acesso. Contei só a mochila."
                : "Contei só a mochila.";
    String saw = batches == 0 ? "Dispensa serraria." : "Para serrar, " + logs(batches) + ".";
    String balance =
        shortLogs == 0
            ? "Material suficiente."
            : (shortLogs == 1 ? "Falta " : "Faltam ") + logs(shortLogs) + " de carvalho.";
    String rest = surplus == 0 ? "" : " Sobra prevista de " + boards(surplus) + ".";
    return "Obra requer " + boards(missing) + ". " + scope + " " + saw + " " + balance + rest;
  }

  private static String boards(int n) {
    return n + (n == 1 ? " tábua" : " tábuas");
  }

  private static String logs(int n) {
    return n + (n == 1 ? " tora" : " toras");
  }
}
