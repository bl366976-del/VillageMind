# VillageMind 0.4.0 · Validação e desempenho

19/12/2026 · Distribuição para testes de jogo

A compilação de servidor passou. O JAR distribuído é o mesmo usado nos ensaios finais, conferido por SHA-256. O uso recomendado nesta etapa é em uma cópia do mundo. Ainda faltam a avaliação visual em cliente, sessões com jogadores reais e testes de compatibilidade em instalações com outros mods.

**SHA-256 do JAR** `fc922052741a0fd306cdee8d939f0d2fa8296858bd908cffd6e813169c62484a`

## Ambientes e reprodução

Minecraft Java 26.4.1, Fabric Loader 0.20.1, Fabric API 0.169.5+26.4.1, Fabric GameTest API 4.0.55+24b2efa96b, Java Zulu 25.0.5.1 e Gradle Wrapper 9.8.0. Servidor de testes do Fabric em Linux sem renderização. O Wrapper usou a distribuição com checksum pré-carregada. A resolução do plugin Loom pela JVM falhou neste ambiente. O verificador selecionou server.gradle e compilou contra o servidor oficial com as bibliotecas verificadas. O caminho de desenvolvimento com Loom 1.19.7 continua pendente de validação.

Para repetir, abra a raiz do ZIP extraído, instale JDK 25 e Python 3.11 ou superior e siga docs/ENGENHARIA.md. Execute `python3 tools/verify.py --benchmark --soak` ou `py -3 tools/verify.py --benchmark --soak` no Windows. Na validação desta entrega, as opções foram executadas em duas compilações limpas. Os registros em docs/evidencias usam caminhos abreviados. As três repetições adicionais usaram a mesma suíte em pastas de execução independentes. Para repeti-la, rode o verificador sem opções em três extrações distintas do projeto.

## Resultados funcionais

| Ensaio | Resultado | Evidência no ZIP |
|---|---|---|
| Compilação e testes Java | 22 verificações herdadas e 65 novas, total de 87 aprovadas pelo executor Java do projeto | gradle.txt e gradle-soak.txt |
| Servidor de jogo | 36 de 36 cenários obrigatórios passaram | write.xml |
| Repetição da suíte | 36 de 36 em cada uma de três execuções adicionais | repeticao-1.xml a repeticao-3.xml |
| Reinício do processo | Uma nova JVM leu a entidade serializada pelo cenário anterior | read.xml |
| Logística | Duas durações, com inventário conferido a cada cinco ticks | traffic.xml e soak.xml |
| Populações | Quatro tamanhos em cada configuração, com verificação de atividade das entidades | baseline.xml e withmod.xml |
| Empacotamento | Integridade ZIP, classes Java 25, inicializador, dependências, dois mixins, licença e onze chaves equivalentes nos dois idiomas | jar.txt |

### O que foi exercitado

- **Sociedade.** Criação de filho pelo método de reprodução do jogo, vínculos com os pais, morte presenciada, aldeão distante sem conhecimento inicial, transmissão pelo encontro, luto, relato de autoria e apoio entre parentes. Há testes de cálculo de amizade, frequência, prioridade e reconciliação.
- **Autonomia.** O doador tem cinco pães, um familiar está a seis blocos. A prova exige uma visita em andamento, deslocamento, saldo final de quatro e um pão e episódio de partilha. A ameaça interrompe uma visita em cenário próprio. A conversa de rotina também respeita um pedido ativo.
- **Ordens e inventário.** Quantidade e esclarecimento, entrega exata de 64 toras, depósito, falta de material, reposição, mochila cheia, ferramenta, colheita, plantio, mineração, fabricação, abrigo e reparo. A suíte inclui recusa por permissão, área protegida, interrupção por dano, cancelamento, perigo, retorno ao lar e desvio de obstáculo. A entrega de uma pilha a partir do estoque e o corte de árvores são cenários diferentes. Parte das provas, como a receita de picareta, chama diretamente as etapas do serviço no servidor. Outras, como a construção do abrigo, passam pelo comando e pela fila de ticks.
- **Persistência.** A entidade de referência 0.3.0 conserva confiança 37, quatro pedras e progresso de duas entregues. A leitura 0.4.0 em outro processo verifica também a proteção da base e o resultado do contratante correto. O teste de corrupção invalida o diário principal e verifica a recuperação da cópia. O ensaio usa NBT de entidade e não cobre falha elétrica durante gravação de chunks.
- **Linguagem e controle.** As verificações em Java incluem números fora da faixa, recurso desconhecido, negação, fração, uma sequência ambígua e um pedido cortês. O filtro do interpretador rejeita campos extras e comandos. Há um teste de indisponibilidade do endpoint.
- **Interface.** O pacote de diálogo passou pela codificação e decodificação do jogo com seis ações e um campo de texto. Jogadores de teste exercitam comandos e eventos do servidor. A renderização, o teclado e o mouse reais permanecem pendentes.

### Correções e observações

Durante o desenvolvimento, uma rota falhou ao recolher o item depois do desvio. A navegação passou a procurar posições laterais e a adiar alvos bloqueados. Uma rodada também falhou no cenário de visita com os dois personagens livres. A versão final do teste isola o par dos demais testes e fixa a velocidade do destinatário em zero. O doador continua usando o caminho real. Isso mede a iniciativa do doador em condições controladas. A interceptação de um destinatário que se afasta ainda pode expirar.

Uma versão intermediária registrou um tick de 518,92 ms durante a logística. A medição final registra também a posição de cada amostra acima de 50 ms para investigar a distribuição. Os valores abaixo pertencem apenas ao JAR desta entrega.

## Medições do servidor

GameTest acelerado, JFR em modo profile, três processadores lógicos informados à JVM, heap inicial de 768 MiB e máximo de 1.300 MiB, perfil equilibrado. A unidade é o tempo registrado no histórico de ticks do servidor. O percentil 95 indica o tempo que 95% das amostras não ultrapassaram. A meta de 20 ticks por segundo deixa 50 ms por tick em tempo real.

### População sem pedidos

Uma passagem por configuração com a mesma arena, um jogador simulado e crescimento progressivo. Para cada tamanho, 150 ticks de preparação e 1.000 amostras. A referência inclui Fabric, API e o módulo de medição, com VillageMind ausente. Cada bloco de população terminou com todos os aldeões vivos. A coluna de memória é uma leitura instantânea da ocupação do heap da JVM completa.

| Aldeões | Ambiente | Média ms | Mediana ms | p95 ms | p99 ms | Máx. ms | Heap MiB |
|---:|---|---:|---:|---:|---:|---:|---:|
| 10 | Referência | 1,00 | 0,91 | 1,54 | 2,13 | 17,59 | 307,50 |
| 10 | VillageMind | 1,02 | 0,89 | 1,66 | 2,37 | 19,03 | 760,00 |
| 50 | Referência | 2,18 | 1,99 | 3,80 | 4,93 | 30,04 | 765,50 |
| 50 | VillageMind | 2,31 | 2,08 | 3,57 | 5,26 | 38,24 | 751,30 |
| 100 | Referência | 3,21 | 2,96 | 4,79 | 6,18 | 25,30 | 490,30 |
| 100 | VillageMind | 3,25 | 2,94 | 4,91 | 6,80 | 75,86 | 555,70 |
| 200 | Referência | 7,48 | 6,92 | 10,66 | 18,45 | 53,83 | 661,80 |
| 200 | VillageMind | 6,68 | 6,28 | 8,55 | 13,12 | 37,46 | 693,00 |

Com 200 aldeões, a diferença de média observada foi de -0,80 ms por tick. Na etapa com 100 aldeões, houve um pico de 75,86 ms com o mod. A ordem das execuções, o aquecimento da JVM, o coletor de lixo e a carga do ambiente influenciam os resultados. A arena usa aldeões recém-criados, com pouco histórico e sem ordens ativas. Uma passagem não permite atribuir ganho de desempenho ou prever o custo de 200 aldeões trabalhando ao mesmo tempo.

### Dez entregadores e um barril

O teste injeta pedidos de 64 toras na fila real, com dez adultos e um jogador simulado. A cada cinco ticks, o teste devolve ao barril apenas o que chegou ao jogador e verifica a soma do barril, dos inventários dos aldeões e do jogador. A cada 250 ticks grava uma linha no CSV. Ordens pendentes no corte final não entram nas concluídas.

| Ticks | Pedidos | Concluídos | Interrompidos | Ativos no fim | Unidades recirculadas | Saldo |
|---:|---:|---:|---:|---:|---:|---:|
| 6.000 | 2.806 | 2.798 | 0 | 8 | 179.072 | 640 |
| 72.000 | 19.307 | 19.300 | 0 | 7 | 1.235.200 | 640 |

| Ticks | Média ms | Mediana ms | p95 ms | p99 ms | Máx. ms | Amostras acima de 50 ms | Máx. fila e visitas ms |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 6.000 | 1,92 | 1,50 | 3,02 | 7,76 | 499,07 | 3 | 22,26 |
| 72.000 | 0,96 | 0,90 | 1,64 | 2,73 | 532,81 | 3 | 13,09 |

O tempo da fila inclui o processamento periódico de pedidos e visitas. O limite configurado é conferido entre etapas, de modo que uma etapa longa pode ultrapassá-lo. O pico de um tick inteiro inclui outros sistemas. Os arquivos spikes.csv e soak-spikes.csv identificam amostras acima de 50 ms desde a primeira leitura do histórico. A execução longa equivale a uma hora de ticks a 20 TPS, processada de forma acelerada. Ela não demonstra estabilidade por horas de relógio nem exclui vazamentos. Os resumos JFR registram contagens de eventos. As gravações brutas são geradas pelo verificador.

### Investigação da carga longa

No ensaio de 72.000 ticks, as leituras 1 e 2 atingiram 532,81 e 81,47 ms. A terceira ocorrência acima de 50 ms foi a leitura 22.778, com 53,80 ms. As duas primeiras incluem a transição para o ensaio. A causa individual dos três picos não foi isolada.

O JFR da JVM mostra 290,2 MiB após a coleta 29 e 341,9 MiB após a coleta 197, perto do fim do teste. O uso após coleta oscilou e houve aumento entre esses dois pontos. O processo inclui servidor, mundo, jogador simulado e o executor de testes. Para avaliar retenção seria necessário comparar várias sessões mais longas, com análise dos objetos retidos. Os dados por coleta estão em soak-heap.csv, incluindo inicialização e encerramento.

O próprio método GameTestInfo.tickInternal aparece em 22,67% das amostras da visão hot-methods. O iterador de Object2LongOpenHashMap aparece no topo das alocações amostradas. Isso limita a extrapolação dos tempos para uma sessão comum. Consulte soak-hot-methods.txt e soak-allocation-by-site.txt.

## Pendências de qualidade

O compilador avisou sobre a futura remoção do jogador simulado do GameTest. O processo local registrou avisos de bibliotecas nativas, indisponibilidade de serviços de autenticação e recuperação intencional do diário corrompido. O trecho servidor.txt permite conferir a inicialização e o resultado de cada rodada.

Ainda faltam medições de TPS em tempo real, FPS e RAM no Ryzen 7 5700G, um mundo de sobrevivência de longa duração, jogadores simultâneos pela rede, mods de proteção de terreno, otimização e shaders, interface gráfica em escalas diferentes e chamadas reais a modelos externos. O interpretador opcional classifica assuntos. A conversa local tem vocabulário limitado e os trabalhos dependem de autorização. A cobertura atual não permite uma nota ponderada de lançamento.
