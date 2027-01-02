# 09 — Catálogo de golens: projeto Titã V2

## Estatuto e fontes de verdade

**Solicitação do dono:** 102 criaturas distintas com história, material, assinatura, mecânicas e utilidades próprias, expressões, anatomia e movimento profissional. Nada de cópia do golem vanilla de cobre como padrão. O ferro protege, o cobre mantém sua logística vanilla, a pedra serve pedreiros e coleta pedra real, a madeira tem anatomia orgânica inspirada na floresta pálida sem copiar o Creaking, e cada material exige contrajogo e sons coerentes. O mod inteiro deve receber o mesmo padrão de excelência.

Fontes literais preservadas: [Prompt Titã V2](prompts_originais/VillageMind_Projeto_Tita_Prompt_Mestre_V2(2).txt), [manifesto CSV C18](fontes/C18/docs/equipe/projeto-tita/Tita-102-Manifesto.csv), [JSON](fontes/C18/docs/equipe/projeto-tita/Tita-102-Manifesto.json), [validação do manifesto](fontes/C18/docs/equipe/projeto-tita/Tita-102-Validacao.json), [status histórico](fontes/C18/docs/VillageMind-102-Status.csv), [relatório C18](fontes/C18/docs/equipe/ciclo18/RELATORIO-TITA-C18.md). Não substituir as fichas completas por este índice; o prompt literal define animações individuais, custos, efeitos e contratos.
- 102 fichas, 102 assinaturas e nomes únicos, 8 famílias. C16 tem **79 conceitos visíveis aprovados só para exibição e 23 a refinar**; isto não constitui 79 entidades. C18 conta **6/102 com gameplay parcial demonstrado na linhagem experimental, 96/102 sem gameplay, zero V2 final**. O manifesto anterior registra 5 tipos históricos e 97 não jogáveis; a argila #006 foi acrescentada depois. Nenhum conceito visual C16 deve ser confundido com modelo animado ou contrato completo em jogo.
- 1.938 clipes e 2.142 gates (19 clipes e 21 gates por tipo) são **planejamento**, não resultados. O validador do manifesto é estrutural.
- Versão C18 exata experimental, não estável, SHA-256 4e834d85a21c63d9029f4d7838c288bf1b53ee37ffd754e24996eb0f65da6f54. 361/361 execuções GameTest (360 nomes únicos), não cobertura total. C19 tem componentes isolados; consolidação congela desenvolvimento, não os integra.

## Requisitos transversais por unidade (não concluídos)

1. História individual original fundamentada em folclore/cultura/material; função civil e defensiva, personalidade, porte, massa, atributos, núcleo e receita reais.
2. Uma passiva, duas ativas, uma especial com contrajogo; padrões autônomos contextuais e ordens autorizadas, custos, recargas, progressão, manutenção, fraquezas. Nada de poderes infinitos, teleporte, itens do nada ou destruíção fora das permissões.
3. Fabricar e reparar em survival a partir de recursos reais. Serviço e profissão especializada; permissões, cancelamento, conservação de estoque e persistência após save/reload. Cooperação, patrulha, defesa, transporte, resgate, construção, mineração, agricultura e indústria conforme função.
4. Baú mágico equipável em todos os tipos solicitado: 108 posições (dobro de baú duplo de 54), pilhas de 250 blocos para cargas elegíveis, entrega de quantidades exatas. Requisito de produto; armazenamento transacional, dimensionamento de slots, limites por item, queda/transferência, multiplayer e recuperação exigem validação específica. Não assumir implementado para todos.
5. Design próprio, modelo legível a distância, paleta e silhueta não intercambiáveis, rig articulado, olhos/sobrancelhas/boca coerentes, materiais visíveis, VFX e Foley por material. Chefia e auditoria exigente reprovam trabalho amador.
6. Testar interação real com blocos e entidades, contato sem colisão visual indevida, fase de antecipação/ação/recuperação, interrupção, permissão, custos, reload, desempenho com dezenas/centenas, proteção de mundos existentes. Cada gate precisa de evidência reproduzível.

## Seis tipos demonstrados parcialmente

| ID | Evidência/limitação |
|---|---|
| 001 Ferro | Entidade vanilla remodelada; defesa/efeitos e movimento relatados em versões anteriores. Três estados de rachadura e marcas pesadas experimentais; contrato V2 inteiro não demonstrado. |
| 002 Cobre | Entidade vanilla e quatro aparências/oxidação históricas, logística preservada; rede galvânica V2 completa não validada. |
| 003 Neve | Entidade vanilla remodelada; defesa/funções V2 completas não demonstradas. |
| 004 Madeira | Entidade autoral, caminhada/agricultura e replantio autorizados, colheita real demonstrada; não floresta autônoma completa, transporte/indústria/variantes. |
| 005 Pedra | Entidade autoral, reparo explicitamente registrado, proprietário, autorização, rota e consumo real de um bloco; não reparo autônomo da cidade nem coleta ilimitada. Prioridade: minerar fora de área urbana, entregar quantidades exatas e auxiliar pedreiros. |
| 006 Argila | C18 fabricação via núcleo+4 CLAY e bancada, dono real; selagem de célula marcada com 1 CLAY, caminhada medida ~5,75766 blocos, conservação; escudo frontal limitado com 8 ticks preparação, hold até 40, cooldown 100 e redução até 45% limitada a 4 por golpe/6 total. Cliente real; 30→26,7 HP após golpe de 6, eventos form/impact únicos. Não é proteção coletiva autônoma nem todas habilidades Titã. C19 umidade é candidato isolado, não gameplay integrado. |

## Índice integral dos 102 tipos

O status visual é o **C16**, nunca aprovação V2. Os estados de gameplay são atualização até a candidata C18. Mecânica e contrajogo completos nas colunas do manifesto e no Prompt V2, inclusive rig/animação/VFX/testes por tipo.

### Classicos Minerais Metais

| ID | Material / nome e assinatura | Mecânica proposta | Visual C16 | Gameplay C18 |
|---|---|---|---|---|
| 001 | Ferro — Bastião da Vila | intercepta golpes contra aliados e ancora os pés para resistir a empurrões; executa contra-ataque após bloquear | Refinar | Parcial |
| 002 | Cobre — Rede Galvânica | conduz pulsos entre golens e dispositivos compatíveis; oxidação altera alcance e resistência; enceramento fixa estágio | Exibição | Parcial |
| 003 | Neve — Sentinela Invernal | constrói barricadas temporárias de neve e lança rajadas que retardam invasores | Exibição | Parcial |
| 004 | Madeira — Guardião dos Brotos | cria raízes de contenção e regenera partes com madeira coletada | Exibição | Parcial |
| 005 | Pedra — Muralha Ambulante | encaixa placas do próprio corpo para bloquear corredores e aplica impacto sísmico localizado | Exibição | Parcial |
| 006 | Argila — Escultor Vivo | remodela braços em ferramentas de escavação ou escudos; sela pequenas brechas com argila do inventário | Exibição | Parcial |
| 007 | Terracota — Arquiteto Rúnico | grava padrões que identificam rotas, áreas e permissões; placas cerâmicas desviam projéteis em ângulo | Exibição | Não jogável |
| 008 | Tijolos — Mestre da Alvenaria | monta cobertura modular com tijolos transportados e reforça paredes autorizadas | Exibição | Não jogável |
| 009 | Areia — Errante das Dunas | dispersa parcialmente o corpo para escapar de agarrões e cria cortina de poeira localizada | Exibição | Não jogável |
| 010 | Arenito — Guardião das Ruínas | forma escudos segmentados e detecta cavidades próximas por vibração | Exibição | Não jogável |
| 011 | Gelo — Espelho Glacial | desliza em superfícies congeladas e refrata feixes mágicos compatíveis por placas de gelo | Exibição | Não jogável |
| 012 | Quartzo — Maestro Harmônico | sincroniza máquinas por pulsos precisos e identifica falhas de frequência | Exibição | Não jogável |
| 013 | Ametista — Oráculo Sonoro | detecta passos e ameaças por ressonância, emitindo alertas direcionais | Exibição | Não jogável |
| 014 | Esmeralda — Emissário Mercantil | compara preços registrados, organiza contratos e escolta mercadorias; marca cargas roubadas observadas | Exibição | Não jogável |
| 015 | Diamante — Lâmina Prismática | concentra força em ferramentas de corte e executa bloqueios de alta precisão | Exibição | Não jogável |
| 016 | Aço — Duelista Industrial | alterna postura ofensiva, defensiva e de trabalho; acumula calor por esforço | Exibição | Não jogável |
| 017 | Ouro — Regente Solar | armazena energia luminosa e emite aura de coordenação que melhora comunicação de aliados | Exibição | Não jogável |
| 018 | Cristal genérico — Arquivista Prismático | registra eventos observados e projeta sinais visuais de rotas conhecidas | Refinar | Não jogável |
| 019 | Obsidiana — Fortaleza Abissal | fixa-se ao chão e absorve parte do impacto em placas substituíveis | Exibição | Não jogável |
| 020 | Obsidiana chorona — Guardião do Lamento | armazena energia de dano recebido e libera barreira de emergência | Refinar | Não jogável |
| 021 | Redstone — Autômato Lógico | executa rotinas condicionais configuráveis, lê sinais e aciona dispositivos autorizados | Exibição | Não jogável |
| 022 | Magma — Fornalha Viva | aquece fornos por transferência de calor e expele jatos térmicos controlados | Exibição | Não jogável |
| 023 | Netherita — Marechal Infernal | atravessa ambientes quentes e usa placas resistentes para escoltar aliados | Refinar | Não jogável |
| 024 | Mithril — Dançarino de Prata | alterna esquivas leves e ataques precisos; canaliza mana com baixa perda | Refinar | Não jogável |
| 025 | Adamantita — Colosso Inquebrável | distribui impactos entre camadas de armadura e estabiliza aliados próximos | Refinar | Não jogável |
| 026 | Oricalco — Condutor Régio | converte energia mecânica em reserva arcana com perdas e alimenta ferramentas compatíveis | Exibição | Não jogável |
| 027 | Cristal de mana — Reservatório Vivo | transfere mana armazenada a aliados e estabiliza feitiços instáveis | Exibição | Não jogável |

### Elementais Especiais

| ID | Material / nome e assinatura | Mecânica proposta | Visual C16 | Gameplay C18 |
|---|---|---|---|---|
| 028 | Fogo elemental — Coração da Chama | alterna chama concentrada e anel térmico defensivo | Exibição | Não jogável |
| 029 | Água elemental — Guardião das Marés | controla correntes locais, amortece quedas e apaga incêndios | Exibição | Não jogável |
| 030 | Terra elemental — Titã Tectônico | ergue cobertura temporária e sente vibrações no solo | Exibição | Não jogável |
| 031 | Vento elemental — Peregrino dos Céus | produz correntes ascendentes, reduz quedas e desvia projéteis leves | Exibição | Não jogável |
| 032 | Relâmpago elemental — Arauto da Tempestade | encadeia descargas entre inimigos marcados e executa avanço veloz | Refinar | Não jogável |
| 033 | Luz elemental — Farol Vivo | revela ameaças ocultas dentro do alcance e cria barreiras luminosas breves | Exibição | Não jogável |
| 034 | Sombras elemental — Vigia do Crepúsculo | camufla-se em áreas escuras e cria distrações ilusórias | Exibição | Não jogável |
| 035 | Celestial — Sentinela do Firmamento | projeta proteção orbital e orienta aliados por referências celestes | Refinar | Não jogável |
| 036 | Vazio — Carcereiro do Abismo | cria campo de contenção que reduz deslocamento de projéteis e inimigos | Exibição | Não jogável |
| 037 | Híbrido — Quimera Modular | combina dois núcleos compatíveis com troca de postura e sinergias específicas | Refinar | Não jogável |
| 038 | Ancestral — Memória da Terra | aprende técnicas a partir de artefatos e transmite padrões de trabalho registrados | Refinar | Não jogável |
| 039 | Lendário — Guardião do Juramento | desbloqueia uma técnica suprema conforme especialização e feitos comprovados | Refinar | Não jogável |
| 040 | Gelo elemental — Soberano da Geada | extrai calor de uma área e forma cristais temporários de contenção | Exibição | Não jogável |

### Rochas

| ID | Material / nome e assinatura | Mecânica proposta | Visual C16 | Gameplay C18 |
|---|---|---|---|---|
| 041 | Granito — Martelo da Montanha | acumula impulso em investidas curtas e rompe obstáculos autorizados | Refinar | Não jogável |
| 042 | Diorito — Escudo Mosaico | reorganiza placas claras e escuras para proteger pontos atingidos | Refinar | Não jogável |
| 043 | Andesito — Operário de Precisão | ajusta força de cada braço para montagem delicada e usa contrapesos | Refinar | Não jogável |
| 044 | Ardósia profunda — Vigia Subterrâneo | detecta vibrações profundas e reforça a postura contra desabamentos simulados | Exibição | Não jogável |
| 045 | Basalto — Sentinela Vulcânica | usa colunas articuladas para escalar desníveis e estabilizar-se no calor | Exibição | Não jogável |
| 046 | Pedra-negra — Guardião da Cidadela | camufla-se em fortalezas escuras e bloqueia ataques em corredores | Exibição | Não jogável |
| 047 | Calcita — Purificador Mineral | utiliza filtros substituíveis para tratar água e neutralizar efeitos ácidos do mod | Exibição | Não jogável |
| 048 | Tufo — Amortecedor de Impacto | estrutura porosa absorve quedas e protege cargas frágeis | Refinar | Não jogável |

### Madeiras Fungos

| ID | Material / nome e assinatura | Mecânica proposta | Visual C16 | Gameplay C18 |
|---|---|---|---|---|
| 049 | Carvalho — Protetor do Pomar | espalha sementes do estoque e usa galhos como escudo articulado | Exibição | Não jogável |
| 050 | Carvalho escuro — Vigia da Floresta | embosca ameaças em vegetação e protege aliados sob copa | Exibição | Não jogável |
| 051 | Bétula — Mensageiro Branco | corre por rotas memorizadas e sinaliza perigo com placas refletivas | Exibição | Não jogável |
| 052 | Pinheiro — Guardião Boreal | resiste ao frio e usa resina para reparar juntas e prender inimigos brevemente | Exibição | Não jogável |
| 053 | Acácia — Corredor da Savana | mantém velocidade em terrenos secos e executa esquivas laterais | Exibição | Não jogável |
| 054 | Selva — Guardião das Copas | usa braços flexíveis para subir em suportes válidos e recolher frutos | Exibição | Não jogável |
| 055 | Mangue — Engenheiro dos Pântanos | ancora raízes em lama e forma apoio temporário para aliados | Exibição | Não jogável |
| 056 | Cerejeira — Jardineiro das Pétalas | dispersa pétalas sinalizadoras e cria zonas de descanso que reduzem estresse simulado dos aldeões | Exibição | Não jogável |
| 057 | Bambu — Acrobata Modular | usa segmentos elásticos para saltos controlados e monta andaimes com estoque | Exibição | Não jogável |
| 058 | Carvalho pálido — Vigia Silencioso | detecta movimento quando imóvel e sinaliza ameaças sem som | Exibição | Não jogável |
| 059 | Carmesim — Guardião Micelial Rubro | cria conexões fúngicas temporárias para compartilhar alertas | Exibição | Não jogável |
| 060 | Distorcida — Navegador Turquesa | emite sinais de orientação e produz distrações visuais para afastar ameaças | Exibição | Não jogável |

### Metais Avancados

| ID | Material / nome e assinatura | Mecânica proposta | Visual C16 | Gameplay C18 |
|---|---|---|---|---|
| 061 | Estanho — Reparador de Juntas | aplica soldas consumíveis e substitui conexões danificadas | Exibição | Não jogável |
| 062 | Prata — Exorcista Lunar | dissipa efeitos sombrios compatíveis e marca mortos-vivos para aliados | Exibição | Não jogável |
| 063 | Zinco — Escudo Galvânico | protege componentes metálicos contra corrosão consumindo revestimento | Exibição | Não jogável |
| 064 | Alumínio — Explorador Leve | reduz dano de queda com superfícies articuladas e carrega equipamentos leves rapidamente | Exibição | Não jogável |
| 065 | Níquel — Guardião Anticorrosivo | mantém funcionamento em ambientes úmidos e protege juntas de desgaste | Exibição | Não jogável |
| 066 | Chumbo — Cofre Ambulante | atenua interferência arcana e protege cargas sensíveis em compartimento blindado | Exibição | Não jogável |
| 067 | Cromo — Espelho Blindado | desvia ataques luminosos compatíveis quando orientado corretamente | Exibição | Não jogável |
| 068 | Manganês — Triturador Adaptativo | endurece temporariamente placas após impactos repetidos, com limite | Exibição | Não jogável |
| 069 | Bismuto — Geômetra Iridescente | reorganiza placas em degraus e prismas para suporte temporário | Exibição | Não jogável |
| 070 | Platina — Catalisador Nobre | reduz perdas de processos alquímicos compatíveis sem criar reagentes | Refinar | Não jogável |
| 071 | Cobalto — Motor Azul | mantém torque estável em ferramentas e acumula impulso mecânico | Exibição | Não jogável |
| 072 | Titânio — Cavaleiro Aerodinâmico | combina armadura leve com avanços defensivos e recuperação rápida | Exibição | Não jogável |
| 073 | Tungstênio — Punho de Alta Densidade | concentra massa em golpes lentos e resiste a calor extremo | Exibição | Não jogável |

### Fantasticos

| ID | Material / nome e assinatura | Mecânica proposta | Visual C16 | Gameplay C18 |
|---|---|---|---|---|
| 074 | Aetherium — Pastor das Alturas | reduz temporariamente peso aparente de cargas e estabiliza plataformas compatíveis | Exibição | Não jogável |
| 075 | Draconium — Dragão Encouraçado | canaliza sopro elemental conforme núcleo e abre placas dorsais para dissipar calor | Refinar | Não jogável |
| 076 | Astralita — Cartógrafo Estelar | calcula rotas conhecidas por observação celeste e marca destinos | Exibição | Não jogável |
| 077 | Nocturita — Caçador Noturno | acumula energia no escuro e executa investida silenciosa contra ameaças | Exibição | Não jogável |
| 078 | Luminium — Engenheiro Fotônico | distribui luz armazenada em balizas e projeta sinais codificados | Exibição | Não jogável |
| 079 | Arcanita — Tecelão de Runas | combina runas em feitiços utilitários autorizados e interrompe conjurações instáveis | Exibição | Não jogável |
| 080 | Celestium — Escudo das Constelações | conecta pequenos escudos em formação geométrica ao redor de aliados | Exibição | Não jogável |
| 081 | Umbrium — Guardião do Eclipse | absorve parte da energia luminosa recebida e converte em cobertura sombria breve | Refinar | Não jogável |

### Cristais Magicos

| ID | Material / nome e assinatura | Mecânica proposta | Visual C16 | Gameplay C18 |
|---|---|---|---|---|
| 082 | Cristal solar — Helióforo | carrega ao sol e concentra energia em feixe sinalizador ou aquecimento | Exibição | Não jogável |
| 083 | Cristal lunar — Selênico | armazena energia noturna e sincroniza efeitos com fases da lua | Exibição | Não jogável |
| 084 | Cristal vital — Médico Esmeraldino | estabiliza feridos e acelera recuperação usando reagentes e mana | Exibição | Não jogável |
| 085 | Cristal elemental — Afinador dos Elementos | alterna um elemento equipado por vez e estabiliza reações entre núcleos | Exibição | Não jogável |
| 086 | Cristal de fogo — Lança Rubra | focaliza calor em linha estreita com intensidade regulável | Exibição | Não jogável |
| 087 | Cristal de gelo — Conservador Criogênico | armazena frio e libera pulsos precisos de congelamento temporário | Refinar | Não jogável |
| 088 | Cristal de vento — Flautista dos Ventos | emite pulsos de pressão direcionados e sinais acústicos codificados | Exibição | Não jogável |
| 089 | Cristal de terra — Sismógrafo Vivo | interpreta vibrações e identifica instabilidade de blocos próximos | Exibição | Não jogável |
| 090 | Cristal elétrico — Capacitor Ambulante | armazena carga e entrega pulsos regulados a máquinas ou aliados compatíveis | Exibição | Não jogável |
| 091 | Cristal espiritual — Guardião das Memórias | registra ecos de acontecimentos presenciados e acalma aliados afetados por medo mágico | Exibição | Não jogável |
| 092 | Cristal do vazio — Âncora Dimensional | estabiliza portais e interrompe deslocamentos mágicos hostis dentro de uma zona limitada | Exibição | Não jogável |
| 093 | Cristal celestial — Prisma do Zênite | refrata energia celeste em pequenos escudos direcionais e balizas de navegação | Exibição | Não jogável |

### Ligas

| ID | Material / nome e assinatura | Mecânica proposta | Visual C16 | Gameplay C18 |
|---|---|---|---|---|
| 094 | Bronze — Centurião Mecânico | coordena formação de golens comuns e alterna ferramentas robustas | Refinar | Não jogável |
| 095 | Aço reforçado — Engenheiro de Cerco | instala escoras, transporta módulos pesados e protege equipe de construção | Exibição | Não jogável |
| 096 | Aço negro — Cavaleiro da Penumbra | alterna postura de guarda silenciosa e contra-ataque pesado | Exibição | Não jogável |
| 097 | Liga de mithril — Arauto Veloz | canaliza mana enquanto se desloca e executa esquivas com proteção breve | Refinar | Não jogável |
| 098 | Liga arcana — Mestre das Engrenagens Mágicas | traduz comandos rúnicos em ações mecânicas compatíveis | Refinar | Não jogável |
| 099 | Liga celestial — Paladino do Horizonte | intercepta ataques contra aliados e distribui energia de escudo por prioridade | Exibição | Não jogável |
| 100 | Liga dracônica — Titã do Sopro | combina armadura térmica e ataque elemental canalizado, com módulos intercambiáveis | Refinar | Não jogável |
| 101 | Liga de Redstone — Maestro da Automação | distribui tarefas entre máquinas, detecta congestionamentos e desliga circuitos defeituosos | Exibição | Não jogável |
| 102 | Liga estrutural de golems — Engenheiro dos Titãs | utiliza braços modulares para montar, diagnosticar e substituir componentes de outros golens | Exibição | Não jogável |

**Próxima decisão:** manter C18 como referência experimental, consolidar evidências, obter autorização para resolver vetos e retomar desenvolvimento por lotes distintos (sem recomeçar por suposição). Pesquisa de terracota e gelo ainda não implica jogabilidade.
