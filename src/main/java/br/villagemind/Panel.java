package br.villagemind;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.*;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.server.dialog.*;
import net.minecraft.server.dialog.action.*;
import net.minecraft.server.dialog.body.*;
import net.minecraft.server.dialog.input.TextInput;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;

final class Panel {
  static final ParsedTemplate INPUT =
      ParsedTemplate.CODEC
          .parse(JsonOps.INSTANCE, new JsonPrimitive("/aldeao responder $(mensagem)"))
          .getOrThrow();

  static Component tr(String key, String pt) {
    return Component.translatableWithFallback("villagemind." + key, pt);
  }

  static ActionButton button(String key, String label, Action action) {
    return new ActionButton(new CommonButtonData(tr(key, label), 126), Optional.ofNullable(action));
  }

  static void show(ServerPlayer player, Villager villager, List<String> lines, Job job) {
    player.connection.send(packet(player, villager, lines, job));
  }

  static ClientboundShowDialogPacket packet(
      ServerPlayer player, Villager villager, List<String> lines, Job job) {
    var bond = Journal.read(villager).bond(player.getUUID());
    var visit = VillageMind.state(player).community.status(villager);
    var profession =
        villager
            .getVillagerData()
            .profession()
            .unwrapKey()
            .map(k -> k.identifier().getPath())
            .orElse("none");
    var body = new ArrayList<DialogBody>();
    body.add(
        new PlainMessage(
            Component.translatableWithFallback(
                    "entity.minecraft.villager." + profession, profession)
                .append("   ·   ")
                .append(tr("trust", "Confiança"))
                .append(" " + bond.trust),
            294));
    body.add(
        new PlainMessage(
            job == null
                ? visit.isEmpty() ? tr("idle", "Na rotina da vila") : Component.literal(visit)
                : job.owner.equals(player.getUUID())
                    ? Component.literal(job.progress())
                    : tr("busy", "Em outro trabalho"),
            294));
    for (var line : lines) body.add(new PlainMessage(Component.literal(line), 294));
    var field =
        new Input(
            "mensagem",
            new TextInput(290, tr("message", "Mensagem"), true, "", 216, Optional.empty()));
    var data =
        new CommonDialogData(
            Component.literal(Journal.name(villager)),
            Optional.empty(),
            true,
            false,
            DialogAction.CLOSE,
            body,
            List.of(field));
    var dialog =
        new MultiActionDialog(
            data,
            List.of(
                button("send", "Enviar", new CommandTemplate(INPUT)),
                button(
                    "feeling",
                    "Como se sente?",
                    new StaticAction(new ClickEvent.RunCommand("/aldeao responder humor"))),
                button(
                    "plans",
                    "Planos",
                    new StaticAction(new ClickEvent.RunCommand("/aldeao responder planos"))),
                button(
                    "status",
                    "Progresso",
                    new StaticAction(new ClickEvent.RunCommand("/aldeao responder status"))),
                button(
                    "stop",
                    "Cancelar pedido",
                    new StaticAction(new ClickEvent.RunCommand("/aldeao responder cancele"))),
                button(
                    "estimate",
                    "Orçamento",
                    new StaticAction(new ClickEvent.RunCommand("/aldeao responder orcamento"))),
                button(
                    "career",
                    "Carpintaria",
                    new StaticAction(new ClickEvent.RunCommand("/aldeao responder carreira"))),
                button(
                    "family",
                    "Família",
                    new StaticAction(new ClickEvent.RunCommand("/aldeao responder familia")))),
            Optional.of(button("close", "Fechar", null)),
            2);
    return new ClientboundShowDialogPacket(Holder.direct(dialog));
  }
}
