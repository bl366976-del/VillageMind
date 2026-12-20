package br.villagemind.core;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

/** Deterministic, bounded, Minecraft-independent cognition. */
public final class Mind {
  public enum Trait {
    ACOLHEDOR,
    RESERVADO,
    CURIOSO,
    PRATICO,
    CAUTELOSO
  }

  public enum Intent {
    GREET,
    NAME,
    JOB,
    HEALTH,
    MEMORY,
    FRIEND,
    THANKS,
    INSULT,
    APOLOGY,
    FOLLOW,
    STOP,
    TRADE,
    HELP,
    VILLAGE,
    UNKNOWN
  }

  public enum Action {
    NONE,
    FOLLOW,
    STOP
  }

  public record Context(
      String profession,
      boolean danger,
      boolean asleep,
      boolean trading,
      boolean child,
      float health,
      float maxHealth) {
    public boolean safe() {
      return !danger && !asleep && !trading;
    }
  }

  public record Reply(String text, Action action, boolean openEnded) {}

  private static final String[] NAMES = {
    "Bento", "Lina", "Tomás", "Clara", "Nina", "Hugo", "Rosa", "Davi", "Léo", "Mila", "Olívia",
    "Theo", "Íris", "Nilo", "Elisa", "Gael", "Lia", "Ravi", "Cora", "Otávio", "Eva", "Noa", "Ivo",
    "Maia"
  };
  public static final int MAX_CONTACTS = 64;

  public static final class Relation {
    public int trust, meetings;
    public String lastTopic = "";
    public long lastGreeting = Long.MIN_VALUE;

    public void change(int n) {
      trust = Math.clamp(trust + n, -100, 100);
    }
  }

  public static final class Profile {
    public final UUID id;
    public final String name;
    public final Trait trait;
    public final LinkedHashMap<UUID, Relation> contacts = new LinkedHashMap<>(16, .75f, true);
    public String recentSocial = "";

    public Profile(UUID id) {
      this.id = id;
      var r = new Random(id.getMostSignificantBits() ^ id.getLeastSignificantBits());
      name = NAMES[r.nextInt(NAMES.length)] + "-" + id.toString().substring(0, 4);
      trait = Trait.values()[r.nextInt(Trait.values().length)];
    }

    public Relation relation(UUID other) {
      var found = contacts.get(other);
      if (found != null) return found;
      if (contacts.size() >= MAX_CONTACTS) contacts.remove(contacts.keySet().iterator().next());
      var rel = new Relation();
      contacts.put(other, rel);
      return rel;
    }
  }

  private static final Pattern MARKS = Pattern.compile("\\p{M}+");

  public static String normalize(String text) {
    return MARKS
        .matcher(Normalizer.normalize(text, Normalizer.Form.NFD))
        .replaceAll("")
        .toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9 ]", " ")
        .replaceAll(" +", " ")
        .trim();
  }

  static boolean contains(String n, String word) {
    return (" " + n + " ").contains(" " + word + " ");
  }

  static boolean any(String n, String... words) {
    for (String w : words) if (contains(n, w)) return true;
    return false;
  }

  public static Intent intent(String input) {
    String n = normalize(input);
    if (any(
        n,
        "pare de me seguir",
        "nao me siga",
        "pode parar",
        "fique aqui",
        "volte ao trabalho",
        "pare")) return Intent.STOP;
    if (any(n, "me siga", "vem comigo", "venha comigo", "me acompanhe", "me segue"))
      return Intent.FOLLOW;
    if (any(n, "desculpa", "desculpe", "perdao")) return Intent.APOLOGY;
    if (any(n, "idiota", "burro", "imbecil")) return Intent.INSULT;
    if (any(n, "lembra", "lembra de mim", "me conhece", "nos conhecemos", "memoria"))
      return Intent.MEMORY;
    if (any(n, "seu nome", "teu nome", "como se chama", "quem e voce", "quem e tu"))
      return Intent.NAME;
    if (any(n, "profissao", "trabalho", "trabalha", "faz da vida", "seu emprego"))
      return Intent.JOB;
    if (any(n, "como vai", "tudo bem", "como esta", "saude", "como voce esta", "como tu ta"))
      return Intent.HEALTH;
    if (any(n, "amigo", "amiga", "amizade", "confia")) return Intent.FRIEND;
    if (any(n, "obrigado", "obrigada", "valeu")) return Intent.THANKS;
    if (any(n, "troca", "trocar", "comprar", "vender", "esmeraldas", "comercio"))
      return Intent.TRADE;
    if (any(n, "ajuda", "socorro", "perigo", "zumbi", "monstro")) return Intent.HELP;
    if (any(n, "vila", "aldeia", "vizinho", "vizinhos")) return Intent.VILLAGE;
    if (any(n, "oi", "ola", "bom dia", "boa tarde", "boa noite", "e ai")) return Intent.GREET;
    return Intent.UNKNOWN;
  }

  public static Reply reply(Profile p, UUID player, String input, Context c) {
    var i = intent(input);
    if (c.danger())
      return new Reply("Tem perigo por perto! Preciso me proteger.", Action.STOP, false);
    if (c.asleep()) return new Reply("Estou descansando. Falamos depois.", Action.NONE, false);
    if (c.trading())
      return new Reply("Estou atendendo alguém. Volte daqui a pouco.", Action.NONE, false);
    var r = p.relation(player);
    int before = r.meetings;
    String old = r.lastTopic;
    String text;
    Action act = Action.NONE;
    switch (i) {
      case GREET ->
          text = before == 0 ? "Olá! Sou " + p.name + "." : "Olá de novo! Que bom que voltou.";
      case NAME -> text = "Meu nome é " + p.name + ".";
      case JOB ->
          text =
              c.child()
                  ? "Ainda estou crescendo; não tenho profissão."
                  : "Minha profissão é " + c.profession() + ".";
      case HEALTH ->
          text =
              c.health() < c.maxHealth() * .5
                  ? "Estou ferido e preciso ficar em segurança."
                  : "Estou bem por enquanto. E você?";
      case MEMORY ->
          text =
              before == 0
                  ? "Acho que ainda não conversamos."
                  : "Já conversamos "
                      + before
                      + " vez(es). O último assunto foi "
                      + (old.isBlank() ? "uma saudação" : old)
                      + ".";
      case FRIEND ->
          text =
              r.trust >= 8
                  ? "Sim, confio em você."
                  : r.trust < 0
                      ? "Ainda não me sinto à vontade com você."
                      : "Podemos nos conhecer melhor.";
      case THANKS -> {
        r.change(2);
        text = "De nada!";
      }
      case INSULT -> {
        r.change(-8);
        text = "Prefiro que fale comigo com respeito.";
      }
      case APOLOGY -> {
        r.change(3);
        text = "Obrigado por pedir desculpas.";
      }
      case FOLLOW -> {
        if (c.child() || r.trust < 4) {
          text = "Prefiro ficar por aqui até conhecer você melhor.";
        } else {
          act = Action.FOLLOW;
          text = "Posso tentar acompanhar você por um pouco, se o caminho for seguro.";
        }
      }
      case STOP -> {
        act = Action.STOP;
        text = "Tudo bem, vou voltar à minha rotina.";
      }
      case TRADE ->
          text =
              c.child()
                  ? "Ainda não posso negociar."
                  : "Clique em mim sem agachar para ver as trocas disponíveis.";
      case HELP -> text = "Se houver monstros, procure abrigo. Não consigo lutar como um jogador.";
      case VILLAGE ->
          text =
              p.recentSocial.isBlank()
                  ? "Ainda não conversei com meus vizinhos recentemente."
                  : p.recentSocial;
      default ->
          text =
              switch (p.trait) {
                case ACOLHEDOR -> "Quero entender melhor. Pode explicar?";
                case RESERVADO -> "Não sei bem o que responder.";
                case CURIOSO -> "Interessante! Pode me contar mais?";
                case PRATICO -> "O que exatamente você precisa?";
                case CAUTELOSO -> "Não tenho certeza. Prefiro não inventar.";
              };
    }
    r.meetings = Math.min(1_000_000, r.meetings + 1);
    r.lastTopic = i == Intent.UNKNOWN ? "outro assunto" : topicLabel(i.name());
    return new Reply(text, act, i == Intent.UNKNOWN);
  }

  public static void socialize(Profile a, Profile b) {
    if (a.id.equals(b.id)) return;
    var ar = a.relation(b.id);
    var br = b.relation(a.id);
    ar.change(1);
    br.change(1);
    ar.meetings = Math.min(1_000_000, ar.meetings + 1);
    br.meetings = Math.min(1_000_000, br.meetings + 1);
    a.recentSocial = "Conversei com " + b.name + " sobre a vila.";
    b.recentSocial = "Conversei com " + a.name + " sobre a vila.";
  }

  public static String socialLine(Profile p, boolean danger) {
    if (danger) return "Cuidado! Vamos procurar abrigo.";
    return switch (p.trait) {
      case ACOLHEDOR -> "Espero que todos estejam bem hoje.";
      case RESERVADO -> "Está tranquilo por aqui.";
      case CURIOSO -> "Será que teremos visitantes hoje?";
      case PRATICO -> "Ainda temos trabalho na vila.";
      case CAUTELOSO -> "É melhor ficarmos atentos aos arredores.";
    };
  }

  public static String topicLabel(String s) {
    try {
      return switch (Intent.valueOf(s.toUpperCase(Locale.ROOT))) {
        case GREET -> "saudação";
        case NAME -> "nome";
        case JOB -> "profissão";
        case HEALTH -> "saúde";
        case MEMORY -> "memória";
        case FRIEND -> "amizade";
        case THANKS -> "agradecimento";
        case INSULT -> "desentendimento";
        case APOLOGY -> "desculpas";
        case FOLLOW, STOP -> "companhia";
        case TRADE -> "comércio";
        case HELP -> "ajuda";
        case VILLAGE -> "vila";
        default -> "outro assunto";
      };
    } catch (Exception e) {
      return "outro assunto";
    }
  }
}
