# VCE — Inspetor cognitivo (C82)
Comando in-game em português: **/villagemind_cognition** (sem argumentos).

Como usar: como jogador operador com a permissão Minecraft de game master, aponte diretamente para a criatura a até oito blocos. O comando identifica o primeiro corpo atingido pelo raio local; se houver um bloco sólido no caminho, se o alvo estiver invisível, removido, distante, em chunk não carregado, ou houver mais de 64 candidatos na área, não mostra dados. Não usa seletores globais, não teleporta e não força carregamento de chunks. Console, command block, espectador e contas comuns não podem executar a inspeção. A execução também verifica a permissão real do jogador para rejeitar elevação sintética de `CommandSourceStack`. Mensagens de sucesso usam feedback não difundido (`sendSuccess(..., false)`).

Exibe:
- Identificador registrado da espécie, atividade nativa real da Brain (quando existe), navegação, presença de alvo e estado NoAI. Não inventa objetivo ou intenção.
- Quantidade de registros válidos da dimensão e quantidade armazenada (limite total compartilhado por criatura), separando evidência direta, relato e experiência.
- Até oito evidências mais recentes com origem, risco (tipo hostil ou desconhecido), idade em ticks e confiança de 0 a 100.
- Até oito resultados de tentativas reais com chave controlada, sucesso/falha, idade, falhas consecutivas e penalidade contextual de 0 a 100.
- Nenhum dado de memória recente não significa ausência de IA nativa.

Leitura usa `VceMemory.snapshot` e `entries` não mutáveis. Não aloca novo ledger, não envelhece/poda registros enquanto inspeciona e não exibe UUID de sujeito/origem, coordenadas individuais ou mensagens privadas de jogadores. Evidências expiradas/futuras e de outras dimensões não aparecem. Não chama a antiga API SocialWorld.snapshot (o antigo carrier materializa estado de forma lazy). O estado atual de uma decisão VCE só é afirmado quando há dado real persistido, não inferido pelo inspetor. O comando funciona offline.

## Integração
`src/br/villagemind/vce/inspector/CognitiveInspector.java` e `res/fabric.mod.json` são o overlay de produção. O snippet acrescenta apenas o novo entrypoint a Fabric; o merge mantém os anteriores. Depende do núcleo C82 `br.villagemind.vce.VceMemory` e `VceLedger`.

## QA
`qa/src/.../InspectorNativeQA.java` exercita o comando registrado no servidor por dispatcher real, com mock player autorizado/desautorizado pelo PlayerList, evidência obtida de entidade real e resultado contextual fixture, e parede/alvo distante. O harness não faz parte do mod final. O executor precisa do gametest oficial e do Java 25. O primeiro smoke de runtime rejeitou predicate lambda não serializável do Brigadier; v2 usa `Commands.hasPermission(LEVEL_GAMEMASTERS)` na árvore mais verificação da identidade e permissão na execução. Preservamos o RED e a correção.

Smoke Native v2 (VCE core + inspector, base exata C81.3): SHA-256 cc343b3bb73975c38d1c8f7b066bd9a2a5d44b191c95fad30585f52be392e53a. 4/4 execuções passaram (3 do mod + controle vanilla), EXIT0. Dados e posição/alvo/navegação da criatura permaneceram idênticos imediatamente antes/depois da execução. Sem alocação de ledger vazio. Relatórios de teste em `qa/native-lane-v2/{report.xml,exit,hash.txt,run.log}`. Harness SHA-256 33e8f328d058cd265b65b8e23d4c91beee529c907772fc100c582d2b57f5de7a. A integração completa será verificada separadamente pelo arquiteto-chefe.
