# VillageMind — perfil experimental de memória C99

O mod completo C99 foi utilizado byte por byte, sem alteração de código, modelos, efeitos, IA, sons, texturas, animações ou mundo pessoal. Ajuste exclusivamente na configuração **opcional do servidor Java 25/G1**: limitar o tamanho máximo da geração jovem a 25% do heap (`-XX:+UnlockExperimentalVMOptions -XX:G1MaxNewSizePercent=25`). Não reduz o heap máximo de 1200 MiB, não garante economia da RAM total/RSS. Não instalar o JAR de QA no jogo normal. Testes reproduzíveis no DevKit já publicado.

## Evidência comparativa nativa (4 processos, ordem A-B-B-A)

| Execução | Pico heap amostrado (MiB) | p95 ms/tick | p99 ms/tick | >50ms | Vivos/tick | Gate N500 |
| --- | ---: | ---: | ---: | ---: | ---: | --- |
| A1 padrão | 1005,50 | 47,01 | 70,97 | 26 | 250/250 | não |
| B1 limitado | 629,50 | 24,24 | 35,68 | 1 | 250/250 | sim |
| B2 limitado | 631,06 | 24,89 | 41,47 | 2 | 250/250 | sim |
| A2 padrão | 1041,50 | 23,24 | 32,94 | 3 | 250/250 | não |

Média dos picos amostrados: **1023,50 → 630,28 MiB, redução de 38,4%** neste cenário. 600 ticks contíguos por processo, todas as 250 entidades ativas, 218–225 deslocaram-se fisicamente; 222 em cada B. 4/4 processos EXIT 0, 8 GameTests (4 mod +4 controle) aprovados. Ambas B passaram todos os limites do fixture; ambas A falharam pelo menos memória. O p95 variou bastante no ambiente compartilhado (A2 foi ligeiramente mais rápido que ambas B), portanto NÃO alegamos ganho de TPS/FPS ou velocidade generalizada. As coletas foram mais frequentes em B, fração medida do tempo em GC 1,33–1,69%, dentro do limite de 10%. N500 elegível pelo gate, **não executado**; próxima fase testar isoladamente e parar se exceder guardas. A medida é heap Java amostrado a cada 20 ticks, não memória total do PC, não máximo instantâneo e não uma garantia para partidas reais. Sem novo JAR de produção.

Também executamos dois perfis JFR em processos próprios com G1 padrão. [PROFILE.md](PROFILE.md) contém diagnóstico e limites, e `profile/` as evidências. Total de seis processos válidos, doze GameTests, 3600 ticks medidos. Houve um primeiro ensaio excluído conforme PROFILE.md.

## Reproduzir

Instale DevKit C99 (link fixo em AGENTS.md), com destino `dev` ao lado do `run-immutable.sh`. Crie `qa/` e copie `stress-250-qa.jar` para ela, ou compile `src/` contra as dependências do DevKit, copie `res/` às classes e empacote. Execute em pastas novas, sequencialmente, sem outros testes pesados:

```bash
./run-immutable.sh baseline A1
./run-immutable.sh tuned B1
./run-immutable.sh tuned B2
./run-immutable.sh baseline A2
python3 analyze-native.py A1 > A1-analysis.json
# Repita para demais pastas; summarize.py recebe nomes dos quatro relatórios.
```

O script é somente de teste isolado, não instala/edita mundo pessoal. Os parâmetros experimentais opcionais estão em `JVM-PERFIL-EXPERIMENTAL.txt`. Remova as duas flags para retornar à configuração anterior; não altere automaticamente `-Xmx` ou `-Xms`. Não há indicação de usar estas flags no cliente antes de testar. Considere compatibilidade de JVM/servidor antes de adotar. Testes e registros completos filtrados preservados em `comparison/`; nenhuma fonte de terceiros ou runtime do Minecraft incluído. O JAR do mod é o original do DevKit. Aplicar ao projeto apenas após revisão, não modificar a branch main.
