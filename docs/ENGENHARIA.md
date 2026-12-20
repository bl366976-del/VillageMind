# Engenharia · VillageMind 0.7.0

## Construir e repetir os ensaios

O alvo é Java Edition 26.4.1 com nomes oficiais disponíveis no bytecode, JDK 25, Loader 0.20.1 e Fabric API 0.169.5+26.4.1. O projeto usa Gradle 9.8.0 e inclui o Wrapper para Windows e Linux. Descompacte em um caminho curto, por exemplo C:\vm. Configure JAVA_HOME para o JDK e confirme `java -version`. Para reproduzir a verificação, instale Python 3.11 ou superior. Todos os módulos Python usados fazem parte da biblioteca padrão.

No PowerShell, dentro da pasta que contém gradlew.bat, execute

```powershell
.\gradlew.bat --version
py -3 tools\verify.py --repeat 3 --benchmark
```

No Linux ou macOS

```sh
chmod +x gradlew
./gradlew --version
python3 tools/verify.py --repeat 3 --benchmark
```

Antes de baixar dependências, o verificador exige o JDK 25 com javac e usa a mesma instalação para Gradle e o servidor. Se a checagem falhar, corrija JAVA_HOME e execute novamente. Para regredir somente a checagem, use `python3 -m unittest discover -s tools -p "test_verify.py" -v`.

A primeira execução precisa de acesso aos repositórios oficiais. Para usar um Gradle 9.8.0 já instalado, passe `--gradle` seguido do caminho do executável. Retire `--benchmark` para executar só a compilação, verificações Java e os GameTests funcionais. A execução de testes usa pastas próprias em `.verification`. Reserve-as exclusivamente ao verificador. Ele reinstala os mods de teste ali, grava logs e mundos descartáveis e rejeita JARs extras.

O verificador confere SHA-256 dos artefatos de `tools/artifacts.json`, extrai as bibliotecas do servidor e módulos da API, define o classpath da compilação e executa `clean build gameTestJar benchJar`. O caminho `server.gradle` usa o plugin Java do Gradle sobre os binários oficiais. A saída instalável fica em `build/libs/villagemind-0.7.0.jar`. Os ensaios usam KnotServer, Loader, Mixin e o módulo público Fabric GameTest 4.0.55+24b2efa96b. O programa lê os relatórios XML e exige a quantidade de casos prevista. A segunda JVM carrega o NBT escrito pela primeira. Os testes adicionais criam três processos com JFR, com os resultados em `.verification/0.7.0/traffic`, `.verification/0.7.0/baseline` e `.verification/0.7.0/withmod`. Exemplos de inspeção local

```sh
jfr summary .verification/0.7.0/traffic/run.jfr
jfr print --events jdk.ExecutionSample --stack-depth 30 .verification/0.7.0/traffic/run.jfr
```

Acrescente `--soak` a `python3 tools/verify.py` para executar a carga adicional de 72.000 ticks. Aceita também `--benchmark --soak` na mesma execução. O ensaio longo grava os arquivos em `.verification/0.7.0/soak`. A coluna sample de spikes.csv indica a ordem de leitura do tick anterior no histórico do servidor. O limite de registro é 50 ms.

Use `python3 tools/verify.py --repeat 3 --benchmark --soak --trace` para reproduzir a rodada completa. O último cenário gera `.verification/0.7.0/trace/forest.csv`. Cada linha registra posição relativa real, itens, desgaste do machado, duas máscaras hexadecimais e a etapa. Na área de corte o índice é 4(x−7) + 2(y−2) + (z−2). Na obra a posição relativa ao canto é x + 4z + 16y. Use a contagem de bits para obter toras em pé e blocos postos. O mapa animado acompanha essa série num mapa ilustrado em velocidade dupla em relação a 20 ticks por segundo.

A alternativa de desenvolvimento usa `build.gradle` com Fabric Loom 1.19.7. Em uma rede que permita a resolução Maven pela JVM, execute `./gradlew clean build` e `./gradlew runClient`, ou substitua o prefixo por `.\gradlew.bat` no Windows. A resolução de plugins pela JVM deste ambiente falhou. O POM do plugin foi conferido no Maven do Fabric por HTTP. A compilação e a execução verificadas usaram o caminho do servidor descrito acima. O Wrapper funcionou após pré-carregar o ZIP original do Gradle com o checksum configurado.

## Decisões de projeto

O público é quem joga sobrevivência e administra vilas em mundos persistentes. O princípio de aceitação é que uma fala sobre um resultado físico dependa de um resultado conferido pelo servidor.

| Unidade | Responsabilidade e limites |
|---|---|
| VillageMind, Panel, Conversation | Comandos Brigadier, interação de entidade e diálogo nativo. O jogador envia só texto. O servidor resolve o UUID selecionado, dimensão, visibilidade, distância, validade, limite de caracteres e proprietário. O painel usa controles, escala e renderização vanilla. |
| Journal, FamilyMixin, MeetingMixin | Registra os pais após o retorno de VillagerMakeLove.breed e usa a transferência vanilla de GossipContainer como ocasião para uma conversa. Eventos de dano e morte vêm do Fabric. Não substitui a classe da criatura. |
| Order, Job, Route | Interpretação de intenções por gramática, ordem persistente, escolha de subobjetivos por pré-condições e navegação com WALK_TARGET temporário. Se o Brain trocar o alvo, a limpeza preserva o novo alvo. A busca amostra posições próximas e tenta caminho para conjuntos de posições. |
| Workshop, Stock, Work, WorkPermission | Marcas, limites espaciais, veto, regras de itens, receitas e projeto do abrigo. As mutações ocorrem na thread do servidor. Uma falha interrompe o pedido e gera diagnóstico. |
| Options, Language | Orçamento, chaves de configuração e classificação opcional em uma thread dedicada. A resposta volta pela fila do servidor, com revalidação da conversa e do participante. |

O Brain continua tratando profissões, trabalho habitual, reprodução, fuga, comércio e sono. A camada nova lê HOME, HURT_BY e NEAREST_HOSTILE e entrega trechos de navegação à IA do jogo. O alcance de um bloco é de até 3,5 blocos do olho com raio livre até a face acessível ou centro. A entrega ao jogador exige distância menor que três e visão. Um objetivo fixo sem aproximação por 300 ticks encerra o pedido. O planejador verifica mochila, origem autorizada, coleta compatível, entrega e destino novamente após cada etapa. Um serviço de construção confere as 64 posições do volume e o piso, monta as paredes inferiores, usa um apoio traseiro para o teto e completa a camada superior. Esse ordenamento evita fechar cedo o acesso às quinas.

As verificações de consentimento e utilidade precedem a execução. A decisão de aceitar considera disciplina, generosidade, confiança, medo ponderado pela cautela, ressentimento, respeito e luto. Coragem, sociabilidade, empatia e capacidade de perdoar também influenciam as relações. Os sete traços derivam do UUID. Uma habilidade aumenta em um por serviço concluído, até 100. Na procura de material, cada quatro êxitos do mesmo tipo permitem examinar uma posição a mais por etapa, de oito a dezesseis. O custo da ferramenta e a produção continuam sujeitos às regras físicas. A modelagem toma ideias de utilidade, crenças individuais e planejamento por pré-condições. As sequências disponíveis são finitas. A busca GOAP geral e a aprendizagem por modelos treinados estão fora desta versão.

## Dados e simulação social

- O UUID identifica o indivíduo. Nome de etiqueta ou nome estável acompanhado de um fragmento do UUID. Idade, ocupação e inventário vêm da entidade. As famílias registram nascimentos presenciados pelo mod. O vínculo de coparentalidade não implica casamento. Irmãos já carregados recebem o novo parentesco no nascimento.
- Quem estava acordado a menos de 16 blocos e viu a vítima registra a morte. A identidade do agressor só é atribuída com proximidade e visão dele. Um encontro a menos de seis blocos e com visão transfere no máximo um relato de morte inédito. O registro guarda UUID do evento e da testemunha, origem imediata, vítima, possível autor, tick, posição, dimensão, peso, confiança e saltos. Cada repasse perde 22 pontos, até três saltos. Uma informação posterior sobre o autor pode complementar o registro se o UUID do caso, a vítima, o local e o tick coincidirem. O aldeão distingue a própria observação da morte da autoria relatada. Um relato repetido ou incompatível não volta a penalizar a relação. Um desconhecido que ouvir um boato pode reagir menos que um parente direto.
- O luto afeta a decisão por 168.000 ticks. O peso inicial é de 30 pontos e diminui em um ponto por 7.200 ticks, com redução adicional de até 12 pontos durante 12.000 ticks após receber consolo pela mesma perda. Ressentimento a partir de 48 pode impedir trocas. Perdão exige intervalo de 24.000 ticks e depende também da gratidão. Em uma conversa vanilla pode haver partilha de um pão com quem precisa, se o doador tiver pelo menos cinco e reconhecer parentesco, amizade ou tiver generosidade alta. Quando recebe uma desculpa após o dano, uma gentileza posterior pode reduzir o ressentimento mais uma vez por dia de jogo.
- Attachments persistentes da entidade armazenam diário v2, cópia anterior, oficina e pedido v3. O diário limita 48 episódios, 64 vínculos e até 48 entradas em cada lista de irmãos, filhos e parceiros. O descarte considera peso, família, confiança e idade. A cópia anterior é recuperada se o registro falhar na leitura. Com duas cópias ilegíveis, o diário recusa escrita. A lista de mensagens e o consentimento do painel são temporários.
- Na atualização de 0.1, o arquivo `villagemind/memory.properties` do mundo permite importar confiança e contagem de encontros como familiaridade no primeiro contato. Os nomes e o reconhecimento de frases usam código reaproveitado de 0.1. A função antiga de respostas é exercitada apenas por regressões. O histórico antigo em texto livre e associações familiares prévias não são reconstruídos. Faça cópia do mundo antes de atualizar ou remover o mod, especialmente ao migrar de 1.21.11. Faça a migração primeiro numa cópia, confira o diário e guarde o mundo original para reversão.

## Autonomia, intenções e planejamento

A classe Community acompanha a entrada e a saída de aldeões carregados. O servidor só considera iniciar visitas entre adultos livres, em IDLE ou MEET, próximos a um jogador em até 48 blocos ou menos conforme o perfil. Há um intervalo de 160 ticks entre avaliações de um indivíduo ocioso. A fila de trabalho consome primeiro o orçamento. As visitas compartilham o tempo restante. No perfil equilibrado há até oito pares simultâneos e quatro avanços de visita por ciclo. O custo de uma etapa indivisível pode superar o orçamento.

A seleção compara até oito candidatos próximos entre os adultos disponíveis em um raio inferior a dez blocos, com diferença vertical limitada pela busca espacial e verificação de visão. A pontuação depende de vínculo, generosidade, empatia, sociabilidade, medo, ressentimento, cautela e distância. Um par é reservado para evitar duas abordagens simultâneas. O alvo mantém sua rotina. O iniciador tenta acompanhá-lo por até 180 ticks. Perigo, início de trabalho, afastamento e descarregamento podem encerrar a visita. Nenhum encontro gera um item.

| Objetivo | Condição e consequência |
|---|---|
| Partilhar | Falta de pão e necessidade alimentar observada. Revalida proximidade, reserva e espaço antes de mover uma unidade. |
| Informar | Última morte conhecida e transmissível, preferencialmente a uma pessoa próxima. Registra o último evento anunciado por vínculo. |
| Consolar | Parentes com a mesma perda conhecida. Ao chegar, confirma os dois diários e reduz temporariamente o custo emocional. |
| Visitar | Tempo sem companhia e sociabilidade suficiente. O contato tem limite de frequência para o mesmo par. |

Outlook descreve sinais do estado atual. O diário conserva um resultado por UUID, para até oito contratantes recentes. Uma agressão percebida do responsável encerra sua ordem. A lembrança de um encontro considera importância, idade, parentesco, confiança da fonte e mágoa. O formato de leitura de 0.3 continua aceito. A amostra de NBT em `src/gameTest/resources/fixture/` veio do teste de persistência real da versão anterior. A fila de visitas é temporária. O efeito dos contatos, as notícias, as relações e os períodos de espera permanecem nos dados da entidade.

O reconhecimento de texto funciona localmente com uma gramática restrita. O pedido de madeira guarda a quantidade durante a próxima resposta. A proteção de corte usa suspensão imediata e confirmação de posição pelo responsável, com um centro por oficina e raio horizontal de 12 blocos. A verificação é aplicada na seleção e na quebra. Uma origem válida sem material pode disparar nova consulta após 60 ticks, até 1.200 ticks. Estoque protegido ou trocado por outro tipo de bloco encerra o pedido. Na coleta, um ponto sem posição de acesso é adiado após uma segunda avaliação. A fila persistente guarda até 12 posições. Cada posição tem uma revisão extra e, nos novos cortes, uma segunda revisão se persistir o bloqueio. O alvo móvel recebe busca por células alternativas visíveis após 35 ticks sem mudança de posição de bloco. As transferências continuam condicionadas à distância e à visão reais.

## Cliente e servidor

O verificador usa também o binário do cliente para compilar e exercitar o modelo. A execução de servidor usa o classpath dedicado. O Mixin de renderização fica na lista `client`. A tarefa `poseTest` roda com `test`. O parâmetro opcional `-PvmCapture=CAMINHO` exporta amostras de vértices para inspeção externa. Consulte [direção visual](ART_DIRECTION.md).

## Fluxo de produção 0.6.1

- `Order` separa retirada e serragem e verifica o lote. `Job` guarda o cursor, as tentativas restantes, a quantidade produzida e a entregue. Uma ordem sem o campo `columns` mantém a interpretação antiga do cursor. O percurso novo visita colunas do centro até o perímetro para liberar espaço de trabalho. A fila rotativa termina mesmo quando nenhum caminho é viável.
- `Work` confina o ponto de queda à face acessível sem impulso horizontal. A margem de 0,18 bloco acomoda metade da largura da entidade de item. A posição central serve de alternativa. A coleta exige proximidade e visão. `Route` inclui posições de apoio abaixo de toras altas. O alvo continua sujeito às verificações de alcance.
- `Workstations` registra as duas estações, itens, interação da mesa e evento de aba criativa. `Sawmill` controla a produção. A cada lote, o servidor exige a estação marcada e autorizada. A mochila de trabalho é copiada. Uma tora é retirada da cópia e o gerenciador de receitas consulta a grade 1 × 1. Só quatro tábuas de carvalho sem restos e com espaço garantido permitem confirmar a cópia. A entrega soma as unidades que entraram no inventário do jogador. O bloco não guarda itens.
- O comando de serragem depende de `work` e `sawmill`. Desligar a produção mantém o registro do bloco para preservar o mundo. As texturas e os modelos estão em `assets/villagemind`. A receita da estação, o saque e a etiqueta de ferramenta estão em `data`.

## Projetos e prática profissional

`Carpentry` guarda o número inicial de posições ausentes, a inspeção do estoque, o teto de extração e as toras efetivamente derrubadas. O pedido persiste em `job_v3` junto com o cursor, a serragem e a colocação. `BuildSite` examina os 16 apoios e 64 células do volume carregado. Verifica permissões no planejamento e antes de derrubar uma tora, além de validar o alvo da colocação. Um aumento inesperado no saldo de blocos em falta interrompe a obra.

A mochila física representa a reserva de insumos. O plano prioriza tábuas, calcula o teto da divisão do saldo por quatro e subtrai as toras disponíveis. Verifica espaço com pilhas reais antes de retirar bens do barril. Os casos de 7 tábuas mais 14 toras e de 12 toras em pé estão em `mixedProject` e `forestToHouse`. O encaixe final consome somente as tábuas colocadas. Um erro no meio do serviço pode deixar materiais na mochila ou no chão.

`PlotBook` mantém uma reserva por UUID na thread do servidor. A interseção considera dimensão, base e altura, inclusive o piso. O prazo de 240 ticks se renova durante a execução. A reserva é temporária e o retorno da entidade exige nova disputa pelo lote. Ela impede duas obras simultâneas do mod no mesmo espaço, sem bloquear outras ações do jogador.

Quando o aldeão colhe diretamente para entregar, agrupa até 64 toras por viagem. Uma base bloqueada adia a parte alta do mesmo tronco. Se a aproximação a um item falhar por 85 ticks, o aldeão pode tentar abrir passagem cortando a próxima tora autorizada do próprio pedido. Cada tentativa conserva os UUIDs dos itens e desconta as unidades pendentes antes de decidir. O orçamento permite até três novas tentativas por item. O prazo normal da ordem continua valendo. A coleta continua exigindo distância inferior a 2,25 blocos e linha de visão.

O diário registra no máximo 100 pontos práticos e oito aulas, com pontuação total limitada a 100. Níveis começam em 0, 1, 3, 6, 10, 20, 36 e 64. O estudo do lote leva de 40 a 12 ticks e o exame do terreno passa de 8 até 15 posições por chamada no projeto. A prática só aumenta após sucesso com produção ou colocação. A aula exige professor com seis pontos práticos, vantagem de experiência, amizade ou parentesco, acesso de ambos à mesa, medo inferior a 40 e ressentimento inferior a 20. O contato é verificado de novo na chegada. A lembrança da aula entra nos dois diários. O aluno guarda o nome do professor e ganha dois pontos de respeito pelo mentor. A próxima aula exige mais prática e intervalo mínimo de 24.000 ticks.

## Administração e orçamento

| mode | Máximo por ciclo | Intervalo em ticks | Alcance em blocos | Orçamento em µs |
|---|---:|---:|---:|---:|
| economico | 4 | 10 | 32 | 1.000 |
| equilibrado | 12 | 5 | 64 | 2.000 |
| alto ou avancado | 24 | 5 | 80 | 3.000 |
| ultra ou experimental | 48 | 4 | 96 | 4.000 |
| personalizado | agents 1–64 | period 3–40 | range 12–96 | micros 200–5.000 |

Fila rotativa, admissão de até três vezes o limite por ciclo. O limite de tempo é verificado **depois** de cada etapa. Uma busca de caminho isolada pode ultrapassá-lo. Mesmo sem pedidos, uma fila rotativa avalia iniciativas locais em intervalos espaçados. Os episódios de nascimento, dano e morte entram por eventos. Ao descarregar a entidade ela sai da fila e pode ser reinserida quando carregada. Somente os ensaios fixam chunks de uma arena temporária. Perto de outras pessoas, as rotinas vanilla continuam independentes do alcance dos pedidos.

`autonomy=false` desliga a escolha espontânea de visitas e a partilha extra de pão. `social=false` desliga essas ações e nascimentos, dano, notícias, encontros e veto social de troca. Interação direta e memória do jogador continuam. `work=false` bloqueia trabalhos da oficina. `harvest=false` bloqueia extração, plantio e colheita. `build=false` bloqueia construção e reparo. Companhia e retorno à cama são independentes da oficina.

`projects=false` desativa orçamento, obra integrada e aulas. `mentoring=false` desativa aulas. `sawmill=false` desativa a transformação de toras. Os blocos continuam registrados. Para cortar na obra, o texto deve pedir corte explicitamente e a oficina deve ter uma área autorizada.

O operador autoriza regiões por aldeão. Há validação de dimensão, fronteira, dono, permissão de construir, mayInteract, mobGriefing e estado do bloco. A quebra consulta ainda BLOCK_DROPS e PlayerBlockBreakEvents.BEFORE. Um integrador de territórios pode registrar um veto em `br.villagemind.WorkPermission.CHECK` com jogador, aldeão, posição e nome da marca. A integração é cooperativa. Não há detecção universal de terrenos privados. Em um servidor com proteção não integrada, mantenha `work=false` até validar o adaptador. O modo offline de linguagem também funciona com os trabalhos desativados.

## Linguagem opcional

Por padrão nenhum texto é enviado a modelos. Para testar, copie `config/villagemind-language.properties.example` para o mesmo nome sem .example. Em modo `local`, a URL HTTP deve ter host literal 127.0.0.1. O exemplo usa a API compatível com Chat Completions do Ollama e requer um modelo instalado à parte. Em modo `externo`, informe uma URL HTTPS sem parâmetros, um modelo e `consent=true`. Defina VILLAGEMIND_API_KEY no ambiente do processo do servidor. Mantenha segredos fora do projeto. Reinicie o servidor.

O jogador precisa ainda usar `/aldeao ia true` na conversa selecionada. `/aldeao ia false` revoga o consentimento para novos envios. Só segue ao serviço a pergunta não reconhecida, com instruções fixas e nome do modelo. O texto que o jogador digitar pode incluir dados pessoais. O modelo classifica família, notícias, amizade, saúde ou profissão. O servidor monta a resposta com dados locais. Uma solicitação de cada vez, intervalo global de 200 ticks, limite de 32 tokens solicitados, leitura de até 16 KiB e tempo de espera da resposta de 12 segundos. Saídas inválidas voltam ao diálogo nativo. Não há permissão para o modelo solicitar alterações físicas.

## Fronteiras desta versão

A oficina precisa de marcação explícita. Há um único projeto, quatro ferramentas de pedra e uma operação de serraria e um conjunto fechado de frases. Cavernas, fundição de ferro, contratação entre aldeões, oferta e demanda de vila, projetos conjuntos, autorreparo comunitário, expansão urbana, proibições além da zona de exclusão de corte e construção junto a rios não são suportados. Não há simulação completa de dezesseis emoções, necessidades fisiológicas próprias, casamento, genealogia retrospectiva ou conversação generativa livre. As mensagens de controle e respostas são predominantemente em português. A interface usa o diálogo nativo e não inclui um modelo 3D novo, narração própria, tela gráfica de configurações ou transcrição permanente.

Há um único responsável por oficina, sem reserva global entre jogadores ou transação atômica entre salvamentos de chunks. Mudanças simultâneas do mundo, itens recolhidos por terceiros, inventário cheio e desconexões podem interromper um pedido. Ações já executadas não são desfeitas. Nenhum adaptador específico para mods de terrenos foi certificado. Mods que substituem a classe de aldeão, alteram breed/gossip, assumem a mão secundária ou controlam WALK_TARGET podem disputar esses pontos. NeoForge, Forge, outras versões do jogo, shaders e pacotes de otimização não foram homologados.

## Referências e escolhas

- [MineColonies, sistema de pedidos](https://minecolonies.com/wiki/systems/request/) serviu de referência para separar necessidade e atendimento. Aqui o próprio aldeão executa uma cadeia limitada e só reserva o que já retirou fisicamente.

- [Game AI Pro, capítulo 10](https://www.gameaipro.com/GameAIPro/GameAIPro_Chapter10_Building_Utility_Decisions_into_Your_Existing_Behavior_Tree.pdf) orientou a escolha por utilidade relativa. [Generative Agents](https://arxiv.org/abs/2304.03442) motivou a seleção de episódios por tempo e relevância. A implementação usa regras locais e dados limitados por entidade.

- [Mojang 26.4.1](https://www.minecraft.net/pt-br/article/minecraft-java-edition-26-4-1), [manifesto de versões](https://piston-meta.mojang.com/mc/game/version_manifest_v2.json), [Fabric 26.4](https://www.fabricmc.net/2026/12/08/264.html), [API](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/), [Loom](https://maven.fabricmc.net/net/fabricmc/fabric-loom/), [anexos](https://docs.fabricmc.net/develop/data-attachments), [testes](https://docs.fabricmc.net/develop/automatic-testing). O bytecode do servidor local, consultado por javap, orientou descritores de métodos, nomes do Brain e chamadas às receitas. Evita-se a mistura com Yarn de 1.21.11.
- [MCA Reborn](https://github.com/Luke100000/minecraft-comes-alive), [MineColonies](https://github.com/ldtteam/minecolonies) e [Baritone](https://github.com/cabaletta/baritone) motivaram relações persistentes, oficinas e planejamento de acesso. Aqui a autoridade é do servidor e a unidade de trabalho é o aldeão vanilla.
- [Mineflayer](https://github.com/PrismarineJS/mineflayer), [Voyager](https://arxiv.org/abs/2305.16291) e [Orkin, GDC](https://pages.cs.wisc.edu/~dyer/cs540/handouts/gdc2006_orkin_jeff_fear.pdf) inspiraram validação por estado, repertório de habilidades e replanejamento limitado. O mod evita depender de um cliente robô ou de código produzido por modelos.
- As referências de design foram a vida cotidiana de GTA e Red Dead Redemption, as necessidades de The Sims, as relações e histórias emergentes de [RimWorld](https://store.steampowered.com/app/294100/), Dwarf Fortress e Kenshi, o peso de encontros passados em Shadow of Mordor, o custo de rotinas em [Kingdom Come](https://gdcvault.com/play/1035718/) e os rumores em [Bannerlord](https://www.taleworlds.com/en/Games/Bannerlord/Blog/107). São analogias de design. Nenhum componente desses jogos é distribuído.

## Licenças e atualização

Código do projeto sob MIT, conforme LICENSE. Gradle Wrapper sob Apache-2.0, com texto em gradle/wrapper. Minecraft é de seus titulares e é baixado separadamente. Fabric Loader e API são projetos Apache-2.0, Loom é ferramenta de desenvolvimento sob MIT, Mixin é MIT e ASM usa licença BSD. As bibliotecas do jogo, Fabric e modelos de linguagem não estão no JAR. [Gradle](https://github.com/gradle/gradle) · [Fabric](https://github.com/FabricMC/fabric) · [Loader](https://github.com/FabricMC/fabric-loader) · [Loom](https://github.com/FabricMC/fabric-loom) · [Mixin](https://github.com/SpongePowered/Mixin) · [ASM](https://asm.ow2.io/).

Antes de mudar a versão, atualize a matriz de dependências e hashes, revise as duas injeções e os codecs, mantenha testes de leitura de dados antigos e repita a validação. Para uma distribuição posterior, publique somente o JAR principal, declare a dependência de Fabric API e a versão exata do jogo. O repositório de trabalho deve permanecer privado até autorização de distribuição.

Veja os critérios de [escolha de professor e cálculo do estoque](ARCHITECTURE.md#decisões-de-carpintaria-na-061).
