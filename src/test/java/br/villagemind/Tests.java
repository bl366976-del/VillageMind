package br.villagemind;

import static br.villagemind.Order.Action.*;

import java.net.URI;
import java.util.*;

public class Tests {
  static int n;

  static void check(boolean ok, String name) {
    if (!ok) throw new AssertionError(name);
    System.out.println("PASS " + (++n) + " " + name);
  }

  public static void main(String[] args) throws Exception {
    br.villagemind.core.CoreTest.main(args);
    UUID a = new UUID(1, 1), b = new UUID(2, 2), dead = new UUID(3, 3), player = new UUID(4, 4);
    var j = new Journal();
    var child = new Journal();
    j.partners.put(dead, "João");
    child.parents.put(dead, "João");
    var f =
        new Journal.Fact(
            new UUID(1, 0),
            Journal.Kind.DEATH,
            player,
            dead,
            "João",
            a,
            a,
            100,
            "vila",
            100,
            90,
            0);
    check(j.accept(f, a, 100) && j.grief(100).isPresent(), "luto da testemunha");
    check(child.grief(100).isEmpty(), "filho ainda não informado");
    check(child.accept(f.via(a), b, 101) && child.grief(101).isPresent(), "relato à família");
    check(!child.accept(f.via(a), b, 102), "sem eco circular");
    check(!j.willing(a, player, 200), "recusa motivada");
    check(child.bond(player).resentment != j.bond(player).resentment, "reações distintas");
    check(
        j.bond(player).forgive(Journal.Traits.of(a), 30000)
            && !j.bond(player).forgive(Journal.Traits.of(a), 30001),
        "intervalo de perdão");
    check(j.bond(player).resentment > 0, "lembrança após desculpas");
    for (int i = 0; i < 50000; i++)
      j.accept(
          new Journal.Fact(
              new UUID(25, i),
              Journal.Kind.MET,
              player,
              a,
              "Maria",
              a,
              a,
              100 + i,
              "vila",
              100,
              10,
              0),
          a,
          100 + i);
    check(j.events.size() == 48 && j.events.contains(f), "50 mil eventos limitados por relevância");
    j.forget(500000);
    check(
        j.events.size() == 1 && j.grief(500000).isEmpty(),
        "esquecimento seletivo e luto temporário");
    for (int i = 0; i < 1000; i++) j.bond(new UUID(42, i));
    check(j.bonds.size() == 64, "limite social");
    check(Order.parse("Pegue 64 madeiras de carvalho para mim.").action() == ASK, "desambiguação");
    check(Order.parse("Coloque 32 pedras naquele baú").action() == STORE, "destino");
    check(Order.parse("pegue 64 toras de carvalho").amount() == 64, "quantidade");
    check(Order.parse("bring 15 oak logs").goods() == Order.Goods.LOG, "inglês");
    for (String raw :
        List.of(
            "pegue 0 pedras",
            "pegue -9 pedras",
            "pegue 513 pedras",
            "pegue 2 pedras depois corte 3 toras",
            "pegue 2 bananas",
            "não corte 6 toras aqui",
            "mine 8 cenouras",
            "pegue 1,5 pedras")) check(Order.parse(raw).action() == DENY, raw);
    for (String raw :
        List.of(
            "{\"topic\":\"build\"}", "{\"topic\":\"saude\",\"execute\":true}", "/op User", "{}"))
      check(Language.validate(raw).equals("desconhecido"), "descarta " + raw);
    check(Language.validate("{\"topic\":\"noticias\"}").equals("noticias"), "assunto permitido");
    try (var ai =
        new Language(URI.create("http://127.0.0.1:1/v1/chat/completions"), "test", null)) {
      check(ai.ask("oi").get().equals("desconhecido"), "endpoint indisponível");
    }
    check(
        Order.parse("Não corte as árvores perto da minha base").action() == PROTECT,
        "restrição explícita de corte");
    check(Order.parse("minha base fica aqui").action() == BASE, "localização da base");
    var witness = new Journal();
    witness.partners.put(dead, "João");
    var anonymous =
        new Journal.Fact(
            f.id(), Journal.Kind.DEATH, null, dead, "João", b, b, 100, "vila", 100, 90, 0);
    check(
        witness.accept(anonymous, b, 100) && !witness.bonds.containsKey(player),
        "morte com autoria desconhecida");
    var wrong =
        new Journal.Fact(
            f.id(), Journal.Kind.DEATH, player, a, "Outra", a, a, 100, "vila", 78, 90, 1);
    check(!witness.accept(wrong, b, 101), "rejeita identidade incompatível");
    check(
        witness.accept(f.via(a), b, 102) && witness.events.size() == 1,
        "atualiza autoria sem criar segundo incidente");
    var report = witness.events.getFirst();
    check(
        report.direct() && report.hops() == 1 && report.confidence() == 78,
        "testemunhou a morte, ouviu a autoria");
    int penalty = witness.bond(player).resentment;
    check(
        penalty > 0
            && !witness.accept(f.via(a), b, 105)
            && penalty == witness.bond(player).resentment,
        "relato repetido sem punição duplicada");
    check(!report.via(b).direct() && report.via(b).confidence() == 56, "testemunho não é herdado");
    check(witness.griefPenalty(101) > witness.griefPenalty(120100), "luto diminui com o tempo");
    witness.comfortedAt = 102;
    check(
        witness.griefPenalty(103) == 18 && witness.grief(103).isPresent(), "apoio ameniza o luto");
    var quiet = new Journal.Traits(20, 10, 20, 10, 20, 10, 20);
    var warm = new Journal.Traits(30, 95, 80, 95, 80, 90, 20);
    var social = new Journal();
    check(
        Community.choose(social, quiet, b, true, true, 5000) == null,
        "pouca disposição com estranho");
    check(
        Community.choose(social, warm, b, true, true, 5000).goal() == Community.Goal.SHARE,
        "generosidade com vizinho");
    check(
        Community.choose(social, warm, b, true, false, 5000) == null,
        "reserva pessoal de alimentos");
    social.children.put(b, "Pedro");
    check(
        Community.choose(social, quiet, b, true, true, 5000).goal() == Community.Goal.SHARE,
        "prioridade à família");
    check(
        Community.choose(social, warm, b, false, true, 5000).goal() == Community.Goal.VISIT,
        "visita espontânea");
    social.contact(b, a, 5000);
    social.contact(b, a, 5001);
    check(social.bond(b).familiarity == 1, "limite de frequência de contato");
    social.partners.put(dead, "João");
    social.accept(f, a, 5000);
    check(
        Community.choose(social, warm, b, false, false, 5000).goal() == Community.Goal.INFORM,
        "notícia antes de visita");
    social.bond(b).reported = f.id();
    check(
        Community.choose(social, warm, b, false, false, 5000).goal() == Community.Goal.COMFORT,
        "consolo após aviso");
    social.bond(b).fear = 80;
    check(Community.choose(social, warm, b, true, true, 5000) == null, "segurança prevalece");
    var loaded = Journal.parse(Journal.JSON.toJson(social));
    check(loaded.bond(b).reported.equals(f.id()), "relato enviado sobrevive à gravação");
    check(Journal.parse("{\"version\":2}").nextInitiative == 0, "diário 0.3 sem os campos novos");
    var repairs = new Journal.Bond();
    repairs.resentment = 84;
    repairs.lastInjury = 19;
    repairs.gift(100);
    check(repairs.resentment == 84, "presente isolado não apaga dano");
    repairs.forgive(warm, 200);
    var before = repairs.resentment;
    repairs.gift(1600);
    check(repairs.resentment == before - 4, "conduta posterior à desculpa");
    repairs.gift(3000);
    check(repairs.resentment == before - 4, "reparação limitada por dia");
    var receipts = new Journal();
    receipts.rememberWork(a, "primeiro");
    receipts.rememberWork(b, "segundo");
    check(
        receipts.outcome(a).equals("primeiro") && !receipts.outcome(player).equals("segundo"),
        "histórico por contratante");
    for (int i = 0; i < 50; i++) receipts.rememberWork(new UUID(i, 3), "pedido");
    check(receipts.outcomes.size() == 8, "limite de resultados individuais");
    check(Journal.encodedSize("Aç水🌳") == 12, "tamanho NBT com par de substitutos");
    check(
        witness.recall(player, 130).orElseThrow().id().equals(f.id()),
        "recuperação do incidente correto");
    check(
        Order.parse("Você consegue me trazer uma pilha de toras de carvalho, por favor?")
            .equals(Order.parse("pegue 64 toras de carvalho")),
        "gramática com pedido cortês");
    check(
        Order.parse("Você poderia guardar meia pilha de pedras naquele baú?")
            .equals(Order.parse("coloque 32 pedras no baú")),
        "meia pilha");
    check(
        Order.parse("Pode colher uma dúzia de cenouras?").equals(Order.parse("colha 12 cenouras")),
        "dúzia exata");
    check(
        Order.parse("Você poderia fabricar uma enxada de pedra?").goods() == Order.Goods.HOE,
        "infinitivo de fabricação");
    check(
        Order.parse("Você consegue me trazer duas pilhas de madeiras?").action() == ASK,
        "quantidade sem material específico");
    check(
        Order.parse("Ele disse que você poderia cortar 7 toras de carvalho").action() == CHAT,
        "narrativa não executa trabalho");
    check(Order.parse("Pode trazer + 64 pedras?").action() == DENY, "sinal com espaço");
    check(
        Order.parse("Não quero que você corte uma pilha de toras de carvalho").action() == DENY,
        "negação preservada em pedido longo");
    var saw = Order.parse("Você pode serrar meia pilha de tábuas de carvalho para mim?");
    check(saw.action() == SAW && saw.amount() == 32, "serraria com pedido natural");
    check(Order.parse("fabrique 64 tábuas de carvalho").action() == SAW, "lote máximo");
    check(Order.parse("saw 4 oak planks").action() == SAW, "serraria em inglês");
    check(Order.parse("serre 3 tábuas de carvalho").action() == SAW_QUANTITY, "rendimento inteiro");
    check(Order.parse("serre 68 tábuas de carvalho").action() == SAW_QUANTITY, "limite da bancada");
    check(Order.parse("não serre 12 tábuas de carvalho").action() == DENY, "negação na serraria");
    check(Order.parse("pegue 12 tábuas de carvalho").action() == FETCH, "retirada não é produção");
    var plan = Order.parse("Você pode construir uma casa pequena com a serraria e corte?");
    check(plan.action() == PROJECT && plan.field(), "projeto com corte expresso");
    check(!Order.parse("repare a casa usando a serraria").field(), "reparo não presume corte");
    check(
        Order.parse("construa uma casa com a serraria sem corte").action() == DENY,
        "não ignora restrição");
    check(
        Order.parse("seria bom se ele dissesse construa uma casa com a serraria e corte").action()
            == CHAT,
        "história não autoriza projeto");
    check(Order.parse("quanto custa uma casa?").action() == ESTIMATE, "orçamento");
    check(Order.parse("qual sua experiência?").action() == EXPERIENCE, "experiência");
    check(
        Order.parse("build a house with the sawmill and logging").action() == PROJECT,
        "projeto em inglês");
    var apprentice = new Journal();
    check(Carpentry.rank(apprentice) == 0, "novato");
    apprentice.skills.put("CARPENTRY", 64);
    check(
        Carpentry.rank(apprentice) == 7 && Carpentry.experience(apprentice).contains("Lendário"),
        "último nível");
    System.out.println("Novos testes " + n + " | total com legado " + (n + 22));
  }
}
