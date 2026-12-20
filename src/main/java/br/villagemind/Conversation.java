package br.villagemind;

import static br.villagemind.Journal.Kind.*;
import static br.villagemind.Order.Action.*;
import static br.villagemind.VillageMind.*;

import br.villagemind.core.Mind;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Items;

final class Conversation {
  final UUID id;
  final List<String> history = new ArrayList<>();
  long until, sequence;
  boolean consent;
  Order pending;

  Conversation(UUID id) {
    this.id = id;
  }

  static int send(ServerPlayer p, String text, boolean panel) {
    if (text.isBlank() || text.length() > 240 || text.chars().anyMatch(Character::isISOControl))
      return 0;
    var v = selected(p);
    if (v == null) return 0;
    var s = state(p);
    var pid = p.getUUID();
    var c = s.talks.get(pid);
    long now = p.level().getGameTime();
    var request = Order.parse(text);
    if (request.action() != STOP
        && request.action() != PROTECT
        && now - s.rate.getOrDefault(pid, -100L) < 8) {
      say(p, "Aguarde um instante.");
      return 0;
    }
    s.rate.put(pid, now);
    c.sequence++;
    c.until = now + 2400;
    var n = Mind.normalize(text);
    if (c.pending != null
        && n.matches("(toras?|tabuas?)( de carvalho)?( por favor)?|logs|planks")) {
      request =
          new Order(
              c.pending.field() ? STORE : FETCH,
              n.startsWith("tora") || n.equals("logs") ? Order.Goods.LOG : Order.Goods.PLANK,
              c.pending.amount(),
              false);
    }
    c.pending = request.action() == ASK ? request : null;
    var j = Journal.read(v);
    var job = s.active.get(v);
    if (request.action() == STOP && job != null && job.owner.equals(pid)) {
      job.finish("Cancelado a seu pedido.");
      s.end(v, job, p);
      if (panel) Panel.show(p, v, c.history, null);
      return 1;
    }
    if (j.version != 2) {
      say(p, "Diário indisponível. Verifique os dados da entidade.");
      return 0;
    }
    j.forget(now);
    var b = j.bond(pid);
    String answer =
        switch (request.action()) {
          case STOP -> "Você não tem um pedido ativo comigo.";
          case STATUS ->
              job == null
                  ? j.outcome(pid)
                  : job.owner.equals(pid) ? job.progress() : "Estou ajudando outra pessoa.";
          case ESTIMATE -> Carpentry.estimate(p, v, Workshop.get(v));
          case EXPERIENCE -> Carpentry.experience(j);
          case ASK -> "Você quer toras ou tábuas de carvalho?";
          case SAW_QUANTITY -> "Cada tora rende quatro tábuas. Peça um múltiplo de 4, de 4 a 64.";
          case DENY ->
              "Não iniciei uma tarefa. Peça um material de cada vez, entre 1 e 512 unidades.";
          case PROTECT, BASE -> Workshop.get(v).protect(p, v, request.action() == BASE);
          case FAMILY -> family(j);
          case NEWS -> news(j, pid);
          case GIFT -> {
            var item = p.getMainHandItem();
            if (item.getItem() != Items.BREAD || !v.closerThan(p, 3) || Job.busy(v))
              yield "Aproxime-se com pão na mão quando eu estiver livre.";
            if (Stock.insert(v.getInventory(), item, 1) != 1) yield "Minha mochila está cheia.";
            item.shrink(1);
            b.gift(now);
            j.note(v, Journal.Kind.GIFT, pid, 45);
            yield "Obrigado pelo pão. Vou guardar para depois.";
          }
          case CHAT -> c.chat(p, v, j, text, now);
          default -> {
            if (request.action() == HOME
                && job != null
                && job.owner.equals(pid)
                && job.order.action() != FOLLOW
                && job.order.action() != HOME) {
              job.homeAfter = true;
              job.persist(v);
              yield "Se eu terminar o serviço, vou procurar minha cama.";
            }
            if (job != null) yield "Já tenho uma tarefa. Pergunte pelo progresso.";
            if (Job.busy(v)) yield Outlook.busy(v);
            if (!j.willing(v.getUUID(), pid, now)) yield Outlook.refusal(j, b, now);
            if (request.action() == FOLLOW && !b.friend())
              yield "Vamos nos conhecer melhor antes de viajar juntos.";
            if (request.field()
                && request.goods() == Order.Goods.LOG
                && Workshop.get(v).loggingPaused)
              yield "O corte está suspenso. Ainda preciso saber onde fica sua base.";
            if (request.action() != HOME
                && request.action() != FOLLOW
                && (!options.work() || !Workshop.get(v).owns(p)))
              yield "Preciso que o administrador marque uma oficina para você.";
            if (request.action() == PROJECT && !options.projects())
              yield "Projetos integrados estão desativados.";
            if (s.active.size() >= options.budget() * 3) yield "A fila de trabalho está cheia.";
            s.community.cancel(v);
            var fresh = new Job(pid, request, now);
            fresh.persist(v);
            s.active.put(v, fresh);
            if (request.action() == PROJECT)
              yield request.field()
                  ? "Vou conferir o lote, buscar o estoque e cortar só o que faltar na área"
                      + " autorizada."
                  : "Vou conferir o lote e usar as tábuas e toras disponíveis. Se faltar madeira,"
                      + " aviso.";
            yield "Vou tentar. Você pode acompanhar o progresso ou cancelar.";
          }
        };
    if (job == null && !v.isSleeping() && !Job.danger(v) && v.getTradingPlayer() == null) {
      v.getLookControl().setLookAt(p, 35, 35);
      boolean hello = Mind.intent(text) == Mind.Intent.GREET || n.equals("hello") || n.equals("hi");
      Gesture.show(v, hello && b.resentment < 20 && b.fear < 40 ? Gesture.GREET : Gesture.SPEAK);
    }
    j.save(v);
    c.history.add("Você: " + text);
    c.history.add(Journal.name(v) + ": " + answer);
    while (c.history.size() > 6) c.history.removeFirst();
    say(p, "<" + Journal.name(v) + "> " + answer);
    if (panel) Panel.show(p, v, c.history, s.active.get(v));
    return 1;
  }

  static String family(Journal j) {
    var groups = new ArrayList<String>();
    if (!j.parents.isEmpty()) groups.add("Pais: " + String.join(", ", j.parents.values()));
    if (!j.children.isEmpty()) groups.add("Filhos: " + String.join(", ", j.children.values()));
    if (!j.partners.isEmpty())
      groups.add("Com quem tive filhos: " + String.join(", ", j.partners.values()));
    if (!j.siblings.isEmpty()) groups.add("Irmãos: " + String.join(", ", j.siblings.values()));
    return groups.isEmpty() ? "Ainda não tenho parentesco registrado." : String.join(". ", groups);
  }

  static String describe(Journal.Fact fact, UUID player) {
    String account =
        (fact.direct() ? "Vi a morte de " : "Me contaram da morte de ") + fact.subjectName() + ". ";
    if (fact.actor() == null) return account + "Não sei quem causou isso.";
    if (fact.hops() > 0)
      return account
          + (fact.actor().equals(player)
              ? "Disseram que foi você. Não vi quem fez isso."
              : "Só conheço a autoria por relatos.");
    return account + (fact.actor().equals(player) ? "Vi o que você fez." : "Vi quem foi.");
  }

  static String news(Journal j, UUID pid) {
    return j.events.stream()
        .filter(f -> f.kind() == DEATH)
        .max(Comparator.comparingLong(Journal.Fact::time))
        .map(f -> describe(f, pid))
        .orElse("Ainda não recebi notícias sobre uma morte.");
  }

  static String info(String topic, Journal j, ServerPlayer p, Villager v) {
    var b = j.bond(p.getUUID());
    return switch (topic) {
      case "familia" -> family(j);
      case "noticias" -> news(j, p.getUUID());
      case "amizade" ->
          b.resentment > 20
              ? "Ainda estou magoado."
              : b.friend() ? "Eu confio em você. Quer companhia?" : "Estamos nos conhecendo.";
      case "saude" -> Outlook.feeling(j, v, p.getUUID(), v.level().getGameTime());
      case "profissao" ->
          "Minha ocupação na vila: "
              + v.getVillagerData()
                  .profession()
                  .unwrapKey()
                  .map(k -> k.identifier().getPath())
                  .orElse("desconhecida");
      default -> "Não entendi. Pode perguntar da família, do trabalho ou das notícias?";
    };
  }

  String chat(ServerPlayer p, Villager v, Journal j, String input, long now) {
    var pid = p.getUUID();
    var b = j.bond(pid);
    var traits = Journal.Traits.of(id);
    var s = state(p);
    String n = Mind.normalize(input);
    if (n.matches(
        "o que voce esta fazendo|o que esta fazendo|qual seu plano|planos|what are you doing"))
      return Outlook.activity(v, p, s);
    if (n.matches("como se sente|como voce se sente|humor|como esta se sentindo|how do you feel"))
      return Outlook.feeling(j, v, pid, now);
    if (n.matches("por que|por que nao|por que nao quer ajudar|por que voce nao quer me ajudar"))
      return Job.busy(v)
          ? Outlook.busy(v)
          : !j.willing(id, pid, now) ? Outlook.refusal(j, b, now) : Outlook.activity(v, p, s);
    if (n.matches(
        "como terminou meu pedido|e o meu pedido|qual foi meu ultimo pedido|por que parou|o que"
            + " fizemos juntos")) return j.outcome(pid);
    if (n.equals("perfil"))
      return "Confiança "
          + b.trust
          + " · familiaridade "
          + b.familiarity
          + " · gratidão "
          + b.gratitude
          + " · ressentimento "
          + b.resentment
          + " · medo "
          + b.fear
          + " · trabalhos "
          + j.jobs;
    if (n.equals("hello") || n.equals("hi")) input = "oi";
    if (n.equals("how are you")) input = "como vai";
    if (n.equals("remember me")) input = "lembra de mim";
    return switch (Mind.intent(input)) {
      case GREET -> {
        String answer =
            b.familiarity == 0 && b.resentment < 20 && !b.friend()
                ? "Prazer, sou " + Journal.name(v) + "."
                : b.resentment >= 20
                    ? "Ainda preciso de tempo."
                    : b.friend() ? "Que bom te ver, meu amigo!" : "Olá de novo!";
        if (now - b.lastVisit >= 1200) {
          b.lastVisit = now;
          b.familiarity = Math.min(100, b.familiarity + 1);
          b.affinity = Math.min(100, b.affinity + 1 + traits.social() / 60);
          b.trust = Math.min(100, b.trust + 1);
          j.note(v, MET, pid, 10);
        }
        yield answer;
      }
      case MEMORY ->
          j.recall(pid, now)
              .map(
                  f ->
                      switch (f.kind()) {
                        case GIFT -> "Lembro do pão que você me deu.";
                        case WORK ->
                            j.outcomes.containsKey(pid) || pid.equals(j.lastOwner)
                                ? j.outcome(pid)
                                : "Já trabalhamos juntos.";
                        case HARM -> "Lembro de quando você me machucou.";
                        case DEATH -> describe(f, pid);
                        case APOLOGY -> "Lembro do seu pedido de desculpas.";
                        default -> "Já conversamos antes.";
                      })
              .orElse("Não me lembro de outro encontro nosso.");
      case APOLOGY -> {
        if (!b.forgive(traits, now)) yield "Vamos com calma.";
        j.note(v, APOLOGY, pid, 35);
        yield "Ouvi seu pedido. Recuperar a confiança leva tempo.";
      }
      case INSULT -> {
        b.trust = Math.max(-100, b.trust - 5);
        b.resentment = Math.min(100, b.resentment + 4);
        yield "Fale comigo com respeito, por favor.";
      }
      case HELP ->
          Job.danger(v)
              ? "Cuidado, há perigo por perto!"
              : v.wantsMoreFood()
                  ? "Estou precisando de comida. Pode trazer pão?"
                  : b.friend() ? "Quer que eu vá com você?" : "Posso ajudar na oficina da vila.";
      case HEALTH -> info("saude", j, p, v);
      case FRIEND -> info("amizade", j, p, v);
      case JOB -> info("profissao", j, p, v);
      case NAME -> "Sou " + Journal.name(v) + ".";
      case THANKS -> "De nada!";
      case TRADE -> "Clique sem agachar para ver as ofertas.";
      case VILLAGE -> news(j, pid);
      default -> {
        if (!consent || s.language == null || now - s.lastQuery < 200) yield info("", j, p, v);
        long seq = sequence;
        s.lastQuery = now;
        var server = p.level().getServer();
        s.language
            .ask(input)
            .thenAccept(
                topic ->
                    server.execute(
                        () -> {
                          var online = server.getPlayerList().getPlayer(pid);
                          if (online == null
                              || worlds.get(server) != s
                              || s.talks.get(pid) != this
                              || seq != sequence
                              || !consent
                              || !valid(online, v)) return;
                          String line =
                              Journal.name(v) + ": " + info(topic, Journal.read(v), online, v);
                          say(online, line);
                          if (!history.isEmpty()) history.set(history.size() - 1, line);
                        }));
        yield "Deixe-me pensar.";
      }
    };
  }
}
