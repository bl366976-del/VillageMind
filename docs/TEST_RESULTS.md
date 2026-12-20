# VillageMind 0.6.0 · testes de 20 de dezembro de 2026

O Gradle Wrapper 9.8.0 compilou o mod em Linux com JDK 25 e o caminho de servidor `server.gradle`. Os artefatos do jogo e do Fabric têm hashes fixados em `tools/artifacts.json`. O servidor de GameTest executou Minecraft Java 26.4.1 com Fabric Loader 0.20.1 e Fabric API 0.169.5+26.4.1. Os registros desta rodada ficam em `docs/evidencias/0.6.0` no ZIP.

| Verificação | Resultado | Evidência |
|---|---|---|
| Pré-requisitos e falhas no pacote | 8 de 8 em Python | python06.txt |
| Gradle e lógica de domínio | 22 verificações anteriores e 81 complementares | finalpass.txt |
| Servidor Fabric | 60 de 60 em cada uma de três rodadas | write-1.xml a write-3.xml |
| Persistência em outra JVM | 1 de 1 em cada rodada | read-1.xml a read-3.xml |
| Trajetória da construção | 1 cenário adicional gravado em 1726 amostras | trace.xml e forest.csv |
| População em arena | 10, 50, 100 e 200 aldeões com e sem VillageMind | baseline.xml e withmod.xml |
| Saldo do estoque compartilhado | 640 toras, conferência a cada cinco ticks | traffic.xml e soak.xml |

## Do pedido ao último bloco

O jogador simulado selecionou o aldeão e enviou “construa uma casa com a serraria e corte”. O cenário preparou a oficina, uma fundação, doze blocos de tronco e um machado de ferro no barril. O teste exigiu 12 pontos de desgaste, ausência das 12 toras na área, mochila e barril vazios, 48 posições preenchidas por tábuas de carvalho, encerramento da ordem e um ponto de prática.

| Marco na execução registrada | Tick |
|---|---:|
| Primeiro corte | 500 |
| Doze toras na mochila | 855 |
| Primeiro lote de tábuas | 905 |
| Todas as 48 tábuas na mochila | 1185 |
| Primeiro bloco colocado | 1200 |
| Último bloco colocado | 1720 |
| Tarefa encerrada | 1725 |

O vídeo desenha um mapa isométrico com a posição medida, a mochila, os cortes e a obra a cada dois ticks. O marcador verde representa o trabalhador. A câmera e a arte são ilustrativas. O vídeo tem trilha e efeitos sintetizados para destacar cada corte, lote e colocação. A velocidade de referência é o dobro de 20 ticks por segundo. O CSV preserva cada tick. Em todas as linhas, o desgaste confere com os cortes. A soma em tábuas equivalentes das toras em pé e na mochila, tábuas na mochila e blocos colocados ficou em até 48. A soma pode cair durante a coleta de itens no chão.

## Casos adicionais

- **Estoque misto.** Com 7 tábuas e 14 toras na origem, foram colocadas 48 tábuas. Restaram 3 toras no barril e 3 tábuas na mochila. O teste sem autorização de corte exigiu que a árvore e o machado fossem preservados até a reposição do estoque.
- **Interrupções.** Os ensaios cobriram mochila cheia, perda da serraria, cancelamento, lote alterado, proibição territorial, pedidos parcialmente atendidos e sobreposição de lotes. A reserva foi testada diretamente com dois aldeões, inclusive expiração.
- **Mentoria.** O ensaio preparou dois parentes adultos próximos à mesa com movimento limitado e professor com seis pontos práticos. O aluno registrou a aula e o nome do professor, atingiu Aprendiz e aumentou o respeito. O teste também verificou os limites de medo, prática e intervalo.
- **Reabertura.** Uma segunda JVM carregou o NBT gravado pela primeira. Foram conferidos confiança 37, lembrança do pedido, área protegida, pedras e entregas parciais. Para a carpintaria foram recriados três estados com 0, 4 e 48 tábuas, toras restantes, nome da mentora e marca de projeto. A retomada após um lote também foi testada dentro da mesma JVM.
- **Corte.** O pedido de 64 toras começou sem toras nos inventários. A aprovação exigiu deslocamento superior a três blocos, 64 cortes, desgaste de 64, uma tora externa preservada, entrega exata e encerramento registrado. Outros testes exercitaram desnível, item inacessível, tronco adiado e saldo insuficiente.
- **Regressões.** A suíte cobre família, testemunhas, partilha, navegação, inventários, fabricação, plantio, colheita, reparos, painel e recusa. Parte dos casos chama diretamente as funções do servidor. Os participantes são simulados.

## Falhas observadas antes da compilação final

Os XML com prefixo `diagnostico-` registram execuções anteriores. Houve parada após entregar 49 toras e falhas de aproximação após cortar 28 e 37. A revisão agrupou o transporte e adiou toras sobre bases bloqueadas. A nova tentativa conserva o item rastreado e limita o corte ao saldo. O teste de aula excedeu a janela original de 20 ticks. O limite passou a 640 para cobrir a avaliação periódica de visitas, preservando as verificações de aprendizagem. A inspeção também localizou texturas fora do pacote. A rotina de verificação passou a abrir o JAR e conferir recursos das duas bancadas.

## Integridade e reprodução

As três rodadas funcionais registraram um aviso de atraso na execução de testes em conjunto, com 43, 41 e 64 ticks de atraso respectivamente. O teste de recuperação provoca a leitura de um diário corrompido de propósito. Os trechos de inicialização e os avisos estão em servidor.txt.

O JAR contém 46 classes de Java 25, dois Mixins, 15 chaves correspondentes em cada idioma, seis PNGs 16 × 16, modelos, blocos, itens, receitas, saques, etiqueta de ferramenta e licença. Verificamos CRC, entradas únicas, JSON e igualdade byte a byte com as cópias nas JVMs que carregaram o mod. A lista está em jar.txt.

SHA-256 de villagemind-0.6.0.jar

```text
4c99b247c11c65a4a97342962c42783fdb3a729638e24410a44fd69b6afc8dd9
```

Com o JDK 25 configurado em JAVA_HOME e Python 3.11 ou posterior, execute na pasta do projeto

```sh
python3 -m unittest discover -s tools -v
python3 tools/verify.py --repeat 3 --benchmark --soak --trace
```

A primeira montagem precisa das distribuições oficiais. Esta execução usou artefatos em cache. A validação em cliente gráfico, dois usuários autenticados, mundo completo atualizado e reiniciado, outros mods e provedores opcionais de linguagem continua pendente. Os resultados sustentam uma versão de testes de servidor. A nota final de distribuição depende dessas verificações.
