# C102 — Verificação independente (30/12/2026)

Candidata original 0.15.2-vigilia.1 publicada em 40e15f32ea93fdba760aa91e7b18ab5af57e91bc. JAR 32.535.221 B SHA-256 91e260c14bb2a0c975a63e8cb641249d3aa63bee6f582d724b729a271f35fe68. Não é alteração de produção. Todos seis arquivos listados no SHA256SUMS original passaram a verificação; JAR, fontes e montador abriram sem erros de CRC e os dois MP4 decodificaram integralmente. Manifesto/partes verificados separadamente. A recuperação Python original foi testada e reusou o JAR válido, recusando arquivo divergente; o HTML foi executado em DOM/fetch simulados com WebCrypto real, não em aparelho Android. A variante Python funciona independentemente do navegador.

## Recompilação e QA nativos

DevKit C99 fixado a1e833f7006fd1cfa78c652eebecaea28490515c, Java 25.0.5.1, Minecraft Java 26.4.1, Fabric Loader 0.20.1. Reconstrução independente do código C102 usando C101 exata e C99 histórica reproduziu **o mesmo JAR byte por byte** (cmp=0). Executado contra o JAR publicado original, não modificado:

    python3 setup.py setup VillageMind-Dev --history
    python3 c102/build.py VillageMind-Dev deliver101/*.jar rebuilt102
    bash c102/regression.sh exact102 independent-reg102
    python3 c100/story-qa/verify.py exact102/*.jar independent-reg102
    bash c102/reactions.sh exact102/*.jar

64/64 testes originais do servidor, processo EXIT0, relatório XML zero falhas: 16 narrativa, 13 espada, 12 artes, 11 vigília, 8 defesa, 3 vento, 1 vanilla. Perfil dos 25 discos e bindings verificados sem reprodução de música. 1.915 amostras de reação passaram na QA original refeita; 15 gestos e dois estados de alerta. Teste de duas ameaças mediu deslocamento 5,00838 blocos, dois golpes, dois acertos, retorno a estado calmo/relief. Retirada da vítima durante aproximação: 0 ataques e parada; ascensão defensiva 1 hit; primeira seleção priorizou criança mais distante. Os invasores e alvos são configurados pelo fixture; isso não prova comportamento em toda situação de jogo ou migração de mundo.

## Preservação e mídia

C101→C102: 5700 entradas idênticas, sete alteradas, oito novas, zero removidas. C99→C102: 5533 iguais, 42 alteradas, 140 novas, zero removidas. Todos 3586 ativos de C101 idênticos, incluindo 567 OGG, 1155 PNG, textura/modelo estático e falas. Reações são code changes, não nova dublagem ou remalha. A defesa publicada é uma sessão real de teste, 185 frames nativos/23,683 s (7,81 FPS), 568 quadros de saída a 24 FPS. Reações é estudo 3D de 675 quadros calculados a 30 FPS, não gameplay. Não fiz nova gravação do cliente. Esta validação não certifica qualidade estética, ausência universal de bugs, estabilidade em mundos antigos ou desempenho no computador do jogador.

## Próximos gates

Ver auditoria de IA: alarme social versus elegibilidade da ameaça, validação do alvo após mudança nativa e hipótese de custo das raycasts/scan na vigília. Antes de alteração de produção, reproduzir com critérios explícitos, manter controle negativo (neutros sem dano) e preservar revalidação de autorização. Nenhum trabalho concorrente da equipe externa modificado.

## Diagnósticos adicionais: resultados e limites

Executados separadamente dos 64 testes originais, sem alterações de produção.

- V1: 20 testes, processo EXIT3, 17 controles aprovados. Um teste prospectivo verificou a regra de alarme: um Enderman com alvo nativo permaneceu visível e em condições do fixture por 102 ticks consecutivos. Durante esses 102 ticks o alarme permaneceu ativo, a rotina não patrulhou e nenhum ataque ou dano ao neutral ocorreu; após retirar o Enderman, o Regente percorreu 3,87909 blocos. Isso comprova suspensão da patrulha no cenário, mas **não demonstra defeito**: cautela perante neutral com alvo pode ser decisão intencional de design. O teste marcou RED no critério proposto de patrulhar mesmo com neutral. A próxima decisão deve separar cautela, proteção não agressiva e ameaça elegível, sem permitir ataques a neutros.
- V1 Creative/Spectator: as verificações imediatas constataram que o Minecraft limpou o target sincronamente ao mudar o modo do jogador; não houve alarme. Houve duas falhas da própria fixture na agenda aninhada do callback; não são regressões da produção. Preservada evidência V1. V2 corrigiu apenas a agenda de QA, registrando as verificações futuras fora do callback de atribuição. 19/19 testes, EXIT0, incluindo os dois novos casos e 17 controles repetidos. Nos dois casos nativos stale=false, canAttack=false, alarmAfterChange=false, guardianAlerted=false e 60 ticks sem aquisição, ataques, hits ou alteração de HP. A hipótese de alvo residual após essas duas mudanças não se reproduziu; não prova proteção para todas as integrações/mods possíveis.

Para repetir, use fontes de auditoria incluídas e a mesma raiz C102:
    python3 c102/test.py VillageMind-Dev exact102/*.jar alarm-probes c100/story-qa /caminho/audit-fixtures
    python3 c102/test.py VillageMind-Dev exact102/*.jar alarm-probes-v2 c100/story-qa /caminho/audit-fixtures-v2

Não juntar as contagens como se fossem testes únicos do produto: 64 suíte original; diagnósticos V1 17/20, V2 19/19. Nenhum novo JAR ou efeito visual produzido por esta revisão.
