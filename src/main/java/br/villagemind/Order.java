package br.villagemind;

import static br.villagemind.core.Mind.normalize;

import java.util.regex.*;

record Order(Action action, Goods goods, int amount, boolean field) {
  enum Action {
    FETCH,
    STORE,
    BUILD,
    PROJECT,
    ESTIMATE,
    EXPERIENCE,
    REPAIR,
    FOLLOW,
    HOME,
    CRAFT,
    SAW,
    SAW_QUANTITY,
    WHEAT,
    STOP,
    STATUS,
    GIFT,
    FAMILY,
    NEWS,
    ASK,
    PROTECT,
    BASE,
    DENY,
    CHAT
  }

  enum Goods {
    LOG,
    PLANK,
    STONE,
    CARROT,
    COBBLE,
    PICK,
    AXE,
    HOE,
    SHOVEL,
    NONE
  }

  static Order of(Action a) {
    return new Order(a, Goods.NONE, 0, false);
  }

  private static final Pattern SAW_REQUEST =
      Pattern.compile(
          "(?:serre|fabrique|prepare|saw|craft) ([0-9]{1,5}) (?:tabuas? de carvalho|oak planks?)(?:"
              + " para mim| pra mim| for me)?");
  static final Pattern DIRECT =
      Pattern.compile(
          "(pegue|pega|traga|traz|colha|corte|mine|extraia|coloque|guarde|deposite|fetch|bring|store|harvest|cut)"
              + " ([0-9]{1,5}) (.+)");

  // Recognise whole polite requests. Do not search for a command inside a story.
  private static String request(String text) {
    String phrase =
        text.replaceFirst("^(por favor |please )", "").replaceFirst(" (por favor|please)$", "");
    if (phrase.matches("((voce|tu) )?(pode|poderia|consegue|conseguiria|podes) .*")) {
      phrase =
          phrase.replaceFirst("^((voce|tu) )?(pode|poderia|consegue|conseguiria|podes) (me )?", "");
      int split = phrase.indexOf(' ');
      if (split > 0) {
        String verb =
            switch (phrase.substring(0, split)) {
              case "trazer", "pegar", "buscar" -> "pegue";
              case "guardar", "depositar", "colocar" -> "guarde";
              case "serrar" -> "serre";
              case "cortar" -> "corte";
              case "colher" -> "colha";
              case "minerar", "extrair" -> "mine";
              case "construir" -> "construa";
              case "reparar" -> "repare";
              case "fabricar", "preparar" -> "fabrique";
              case "plantar" -> "plante";
              case "seguir" -> "me siga";
              default -> phrase.substring(0, split);
            };
        phrase = verb + phrase.substring(split);
      } else if (phrase.equals("seguir")) return "me siga";
    }
    return phrase
        .replaceFirst("^me (traga|traz|busca|pegue|pega) ", "pegue ")
        .replaceFirst("^busque ", "pegue ")
        .replaceFirst("^([a-z]+) (uma pilha|um pack) de ", "$1 64 ")
        .replaceFirst("^([a-z]+) meia pilha de ", "$1 32 ")
        .replaceFirst("^([a-z]+) duas pilhas de ", "$1 128 ")
        .replaceFirst("^([a-z]+) uma duzia de ", "$1 12 ");
  }

  static Order parse(String raw) {
    String s = request(normalize(raw));
    if (s.matches(
        "pare|cancele|cancelar|nao me siga|pare de me seguir|pare o que estiver fazendo e venha"
            + " conversar comigo|stop|cancel")) return of(Action.STOP);
    if (s.matches(
        "nao corte (as )?arvores perto da minha base|nao corte madeira perto da minha base"))
      return of(Action.PROTECT);
    if (s.matches("minha base fica aqui|aqui e minha base")) return of(Action.BASE);
    if (s.equals("por que parou")) return of(Action.CHAT);
    if (s.matches("por que nao|por que nao quer ajudar|por que voce nao quer me ajudar"))
      return of(Action.CHAT);
    if (raw.matches(".*[-+−/;:.,][0-9].*")
        || raw.contains("-")
        || raw.contains("+")
        || raw.contains("−")
        || s.matches(".*\\b(nao|sem|exceto|depois|menos|nunca|never|dont|not)\\b.*"))
      return of(Action.DENY);
    if (s.matches(
        "quando terminar (seu |o )?trabalho volte para (sua )?casa|volte para (sua )?casa|go home"))
      return of(Action.HOME);
    if (s.matches(
        "progresso|status|quanto falta|como esta o trabalho|como vai o pedido|ja terminou|como esta"
            + " meu pedido")) return of(Action.STATUS);
    if (s.matches("me siga|vem comigo|venha comigo( ate minha base)?|me acompanhe|follow me"))
      return of(Action.FOLLOW);
    if (s.matches("orcamento|quanto custa (a|uma) casa|quantas tabuas faltam|house estimate"))
      return of(Action.ESTIMATE);
    if (s.matches("carreira|carpintaria|qual sua experiencia|carpentry"))
      return of(Action.EXPERIENCE);
    if (s.matches(
        "(construa (uma )?(pequena casa|casa pequena|casa)|repare a casa) (usando a |com a |com"
            + " )serraria( e corte)?|build a house with the sawmill( and logging)?"))
      return new Order(
          Action.PROJECT, Goods.PLANK, 0, s.endsWith(" e corte") || s.endsWith(" and logging"));
    if (s.matches("(construa|faca) uma (pequena casa|casa pequena|casa)|build a small house"))
      return of(Action.BUILD);
    if (s.matches("(repare|conserte) a casa|repair the house")) return of(Action.REPAIR);
    if (s.matches("(fabrique|faca|prepare) uma picareta de pedra|craft a stone pickaxe"))
      return new Order(Action.CRAFT, Goods.PICK, 1, false);
    if (s.matches("(fabrique|faca|prepare) um machado de pedra|craft a stone axe"))
      return new Order(Action.CRAFT, Goods.AXE, 1, false);
    if (s.matches("(fabrique|faca|prepare) uma enxada de pedra|craft a stone hoe"))
      return new Order(Action.CRAFT, Goods.HOE, 1, false);
    if (s.matches("(fabrique|faca|prepare) uma pa de pedra|craft a stone shovel"))
      return new Order(Action.CRAFT, Goods.SHOVEL, 1, false);
    if (s.matches("faca uma plantacao de trigo|plante trigo|plant wheat")) return of(Action.WHEAT);
    if (s.matches("presente|te trouxe um presente|aceita um presente|gift")) return of(Action.GIFT);
    if (s.matches(".*\\b(familia|pais|filhos|irmaos|family)\\b.*")) return of(Action.FAMILY);
    if (s.matches(".*\\b(morte|morreu|aconteceu|noticias|news)\\b.*")) return of(Action.NEWS);
    var saw = SAW_REQUEST.matcher(s);
    if (saw.matches()) {
      int count = Integer.parseInt(saw.group(1));
      return Sawmill.validQuantity(count)
          ? new Order(Action.SAW, Goods.PLANK, count, false)
          : of(Action.SAW_QUANTITY);
    }
    var m = DIRECT.matcher(s);
    if (!m.matches()) return of(Action.CHAT);
    int n = Integer.parseInt(m.group(2));
    if (n < 1 || n > 512) return of(Action.DENY);
    boolean store = m.group(1).matches("coloque|guarde|deposite|store");
    String material =
        m.group(3)
            .replaceFirst(
                store
                    ? " (naquele bau|no bau|no barril|in the chest)$"
                    : " (para mim|pra mim|for me)$",
                "");
    Goods g =
        switch (material) {
          case "tora de carvalho", "toras de carvalho", "oak logs", "oak log" -> Goods.LOG;
          case "tabua de carvalho", "tabuas de carvalho", "oak planks" -> Goods.PLANK;
          case "pedra", "pedras", "stone" -> Goods.STONE;
          case "cenoura", "cenouras", "carrots" -> Goods.CARROT;
          case "pedregulho", "pedregulhos", "cobblestone" -> Goods.COBBLE;
          default -> Goods.NONE;
        };
    if (g == Goods.NONE)
      return material.matches("madeiras?( de carvalho)?|wood")
          ? new Order(Action.ASK, g, n, store)
          : of(Action.DENY);
    boolean field = m.group(1).matches("corte|colha|mine|extraia|cut|harvest");
    if (field
        && !switch (m.group(1)) {
          case "corte", "cut" -> g == Goods.LOG;
          case "colha", "harvest" -> g == Goods.CARROT;
          default -> g == Goods.COBBLE;
        }) return of(Action.DENY);
    return new Order(store ? Action.STORE : Action.FETCH, g, n, field);
  }
}
