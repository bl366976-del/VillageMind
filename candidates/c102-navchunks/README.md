# C102 — diagnóstico das consultas de chunks durante FollowBoundOwner

Objetivo: determinar se consultas repetidas na margem de cada nó de caminho representam custo real antes de propor otimização. Sem mudança no JAR de produção, frequência da IA, comportamentos ou recursos.

## Método
Reutiliza o fixture N250 documentado em candidate/c99-nav-origin: 250 atores reais (50 golens de catálogo, 50 slimes, 75 aldeões etc.), 300 ticks de aquecimento, 600 ticks consecutivos observados, donos sintéticos por interação real, 15 adereços excluídos da população. C102 exata. Mixin QA não cancela chamadas nem muda resultados.

- HEAD/RETURN de FollowBoundOwner.tick delimitam uma invocação. INVOKE de loadedBetween no loop de nós delimita a região medida. O redirect em loadedBetween chama getChunkNow exatamente uma vez e retorna seu resultado.
- Dentro desse escopo, conta chamadas e coordenadas repetidas por invocação de Follow. Se a chamada nativa alcança getVisibleChunkIfPresent, conta um miss do cache nativo. A consulta central loaded() não está incluída; nonNodeLookups conta outras chamadas de loadedBetween durante Follow, fora do loop de nós.
- validated = invocações que chegaram a pelo menos uma consulta da margem; não implica caminho aceito. scopeNs é tempo de todo o Follow.tick para invocações que fizeram consultas, não só validação. nativeNs e duplicateNs são tempos observados, incluem custos da instrumentação e temporização. Não medir ganho por esses números; não extrapolar a outras cargas/hardware.
- Contexto sintético, servidor único, mesma thread principal. Nenhuma prova de equivalência para cache novo. Guardas originais permanecem.
- Rodar em ambiente normal sem o JAR QA.

## Reproduzir
Recupere DevKit C99 fixado a a1e833f7006fd1cfa78c652eebecaea28490515c em ./dev (python3 setup.py setup dev). Baixe e valide C102 via montador fixado a 40e15f32ea93fdba760aa91e7b18ab5af57e91bc e deixe o JAR em c102/.
Compile somente o QA:
```bash
D="$PWD/dev/deps"
J="$PWD/c102/villagemind-0.15.2-vigilia.1.jar"
mkdir classes
"$D/jdk25/bin/javac" -proc:none -g:none -encoding UTF-8 -cp "$J:$D/client.jar:$D/libs/*:$D/api-jars/*:$D/loader.jar" -d classes $(find src -name '*.java')
"$D/jdk25/bin/jar" cf nav-chunk-qa.jar -C classes . -C res .
bash run.sh native1
python3 analyze-native.py native1 >native1/native-analysis.json
python3 analyze-chunks.py native1 >native1/chunks.json
```
O pacote inclui o JAR QA e as fontes, não o runtime Minecraft, JDK, ou o JAR completo do VillageMind. As provas incluem janelas sanitizadas de log e XML.

## Resultado: não promover alteração

Dois processos nativos EXIT 0; quatro execuções de teste (o mesmo fixture e controle em cada execução), 250/250 ativos e 600 ticks por janela, sem mobs estrangeiros. 225 e 223 atores moveram-se mais de 0,25 bloco.

| Execução | Invocações com margem | Chamadas | Coordenada repetida | Miss nativo | Repetida + miss | Ausência |
|---|---:|---:|---:|---:|---:|---:|
| 1 | 742 | 7.716 | 6.194 | 445 | 3 | 0 |
| 2 | 768 | 8.080 | 6.465 | 492 | 5 | 0 |
| Total | 1.510 | 15.796 | 12.659 | 937 | 8 | 0 |

80,14% das chamadas repetiram uma coordenada dentro de Follow.tick. Mas 12.651/12.659 (99,94%) dessas repetições já retornaram pelo cache vanilla, sem lookup do holder. Nenhuma consulta da margem retornou null, nem houve mudança de resposta observada para uma coordenada da mesma invocação. Isso não prova segurança para caminhos com chunks ausentes. Máximos observados: 21 chamadas e 4 chunks distintos por invocação. As consultas de loadedBetween fora do loop de nós, 34.268, não estão incluídas no resultado principal.

Tempo instrumentado agregado das consultas da margem: 1.038.133 ns em 1.200 ticks, cerca de 0,000865 ms/tick; repetições: 441.136 ns, cerca de 0,000368 ms/tick. O tempo inclui hooks de medição; não é economia prevista nem limite universal. Mesmo com muita repetição lógica, a consulta já é barata nesta carga. VETO à deduplicação: custos e efeitos colaterais de cache próprio não justificam mudança. Nenhum patch de produção, novo JAR de mod ou ganho de FPS alegado.

Ambas as execuções ficaram fora do gate N500: p95 59,176 e 43,562 ms; heap amostrado máximo 638 e 640 MiB. A instrumentação e condições computacionais não permitem comparação direta com C99. Não avançar para N500 a partir destes resultados. Próxima investigação: medir C102/C103 sem hooks em ambiente controlado, com JFR delimitado e foco em CPU de colisões/Brain/AcquirePoi e decisões próprias de IA. Só alterar um hot path material, com testes de equivalência e ABBA.

Sem alteração do Regente Solar ou dos discos, que constituem outra frente de desenvolvimento. C102 e versões anteriores intactas.
