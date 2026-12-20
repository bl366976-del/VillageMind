package br.villagemind;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.schedule.Activity;

final class Outlook {
  private Outlook() {}

  static String busy(Villager v) {
    if (Job.danger(v)) return "Tem perigo por perto. Preciso me proteger.";
    if (v.isBaby()) return "Ainda sou pequeno para esse trabalho.";
    if (v.getTradingPlayer() != null) return "Estou atendendo alguém. Podemos conversar depois?";
    if (v.isSleeping() || v.level().isDarkOutside())
      return "Preciso descansar. Volte quando amanhecer.";
    return "Não consigo sair agora.";
  }

  static String refusal(Journal j, Journal.Bond b, long now) {
    if (b.fear >= 30) return "Ainda tenho medo do que aconteceu. Preciso de espaço.";
    if (b.resentment >= 20 || b.trust < 0)
      return "Ainda estou magoado com você. Preciso de tempo para voltar a confiar.";
    return j.grief(now)
        .map(f -> "Ainda sinto falta de " + f.subjectName() + ". Hoje quero ficar com a família.")
        .orElse("Hoje não posso assumir outro compromisso.");
  }

  static String feeling(Journal j, Villager v, UUID player, long now) {
    if (Job.danger(v)) return "Preciso de abrigo! Há perigo por perto.";
    if (v.getHealth() < v.getMaxHealth() * .5) return "Estou ferido. Preciso de um lugar seguro.";
    var bond = j.bond(player);
    var grief = j.grief(now);
    if (grief.isPresent()) {
      var loss = grief.get();
      String detail =
          loss.actor() != null && loss.actor().equals(player)
              ? (loss.hops() == 0
                  ? " Vi o que você fez."
                  : " Ouvi que você teve envolvimento, mas não vi quem foi.")
              : "";
      if (j.comfortedAt >= loss.time() && now - j.comfortedAt < 12000)
        detail += " Recebi uma visita que me fez bem.";
      String lead =
          now - loss.time() < 24000 ? "Está difícil aceitar a perda de " : "Ainda sinto falta de ";
      return lead + loss.subjectName() + "." + detail;
    }
    if (bond.resentment >= 20 || bond.fear >= 30) return refusal(j, bond, now);
    if (v.isSleeping() || v.level().isDarkOutside()) return "Está na hora de descansar.";
    if (now - bond.lastKindness < 12000 && bond.lastKindness > bond.lastInjury)
      return "Fiquei feliz com o pão que você trouxe. Obrigado!";
    if (now - j.lastCompany < 1200) return "Foi bom ter companhia hoje.";
    if (v.wantsMoreFood()) return "Estou bem, mas preciso repor minha comida.";
    return bond.friend() ? "Estou bem. É bom te ver por aqui!" : "Hoje estou bem.";
  }

  static String activity(Villager v, ServerPlayer player, VillageMind state) {
    if (Job.busy(v)) return busy(v);
    var job = state.active.get(v);
    if (job != null)
      return job.owner.equals(player.getUUID()) ? job.progress() : "Estou ajudando outra pessoa.";
    String visit = state.community.status(v);
    if (!visit.isEmpty()) return visit + ".";
    if (v.getBrain().isActive(Activity.WORK)) return "É meu horário de trabalho na vila.";
    if (v.getBrain().isActive(Activity.MEET))
      return "Estou na hora de encontrar o pessoal da vila.";
    return "Estou livre agora.";
  }
}
