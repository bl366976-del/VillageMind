package br.villagemind.core;

import java.nio.file.*;
import java.util.*;

public class CoreTest {
  static int n;

  static void check(boolean b, String label) {
    if (!b) throw new AssertionError(label);
    System.out.println("PASS " + (++n) + " " + label);
  }

  public static void main(String[] args) throws Exception {
    UUID id = UUID.randomUUID(), player = UUID.randomUUID(), other = UUID.randomUUID();
    var p = new Mind.Profile(id);
    var c = new Mind.Context("agricultor", false, false, false, false, 20, 20);
    check(
        p.name.equals(new Mind.Profile(id).name) && p.trait == new Mind.Profile(id).trait,
        "identidade estável");
    check(Mind.intent("Olá!") == Mind.Intent.GREET, "acentos");
    check(Mind.intent("não me siga") == Mind.Intent.STOP, "negação");
    check(Mind.intent("coisa") == Mind.Intent.UNKNOWN, "limite de palavra");
    check(Mind.reply(p, player, "oi", c).text().contains(p.name), "primeiro contato");
    check(
        Mind.reply(p, player, "lembra de mim?", c).text().contains("1 vez"), "memória de contato");
    check(
        Mind.reply(p, other, "lembra de mim?", c).text().contains("ainda não"),
        "isolamento de jogadores");
    check(Mind.reply(p, player, "me siga", c).action() == Mind.Action.NONE, "recusa por confiança");
    Mind.reply(p, player, "obrigado", c);
    Mind.reply(p, player, "obrigado", c);
    check(
        Mind.reply(p, player, "vem comigo", c).action() == Mind.Action.FOLLOW,
        "aceitação por confiança");
    check(Mind.reply(p, player, "pare de me seguir", c).action() == Mind.Action.STOP, "parada");
    check(
        Mind.reply(
                    p,
                    player,
                    "me siga",
                    new Mind.Context("agricultor", true, false, false, false, 20, 20))
                .action()
            == Mind.Action.STOP,
        "perigo prioritário");
    check(
        Mind.reply(
                    p,
                    player,
                    "me siga",
                    new Mind.Context("agricultor", false, false, false, true, 20, 20))
                .action()
            == Mind.Action.NONE,
        "proteção de crianças");
    check(
        Mind.reply(
                p, player, "oi", new Mind.Context("agricultor", false, true, false, false, 20, 20))
            .text()
            .contains("descansando"),
        "sono");
    check(
        Mind.reply(
                p, player, "oi", new Mind.Context("agricultor", false, false, true, false, 20, 20))
            .text()
            .contains("atendendo"),
        "comércio");
    Mind.reply(p, player, "idiota", c);
    check(p.relation(player).trust == -4, "relação negativa");
    Mind.reply(p, player, "desculpa", c);
    check(p.relation(player).trust == -1, "reconciliação");
    var b = new Mind.Profile(UUID.randomUUID());
    Mind.socialize(p, b);
    check(p.relation(b.id).trust == 1 && b.relation(p.id).trust == 1, "socialização bilateral");
    for (int i = 0; i < 200; i++) p.relation(player).change(2);
    check(p.relation(player).trust == 100, "limite de confiança");
    for (int i = 0; i < 100; i++) p.relation(UUID.randomUUID());
    check(p.contacts.size() == 64, "limite de contatos");
    var dir = Files.createTempDirectory("villagemind-test");
    var file = dir.resolve("memory.properties");
    var store = new MemoryStore(file);
    var pr = store.get(id);
    Mind.reply(pr, player, "obrigado", c);
    pr.recentSocial = "Conversei com Íris";
    store.save();
    var reopened = new MemoryStore(file);
    reopened.load();
    check(
        reopened.get(id).relation(player).trust == 2
            && reopened.get(id).relation(player).meetings == 1,
        "persistência");
    check(reopened.get(id).recentSocial.equals(pr.recentSocial), "Unicode persistente");
    Files.writeString(file, "schema=999\n");
    boolean refused = false;
    try {
      new MemoryStore(file).load();
    } catch (java.io.IOException e) {
      refused = true;
    }
    check(refused, "schema desconhecido recusado");
    Files.delete(file);
    Files.delete(dir);
    System.out.println(n + " testes aprovados");
  }
}
