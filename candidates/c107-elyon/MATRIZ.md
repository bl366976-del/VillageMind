# Matriz de requisitos e testes • C106

**Decisão de QA em 2 de janeiro de 2027 — bloquear a promoção.** Este é o diagnóstico da base anterior à reconstrução. O [parecer](README.md) fixa revisão, hashes e método de ensaio. A documentação e o XML de [C106](https://github.com/bl366976-del/VillageMind/tree/fe9cfdd488ad8485c0603383b3837046406f0246/candidates/c106-elyon) são registros históricos. Apenas a análise de mídia, o cotejo de partituras e os ensaios geométricos deste diretório foram executados pelo revisor nesta rodada.

**Inexistente** significa ausência de implementação identificada no módulo examinado. **Incompleta** indica cobertura ou evidência parcial. **Defeituosa** exige correção de falha identificada. **Funcional** identifica operação existente com validação ainda restrita. **Validada** fica reservada à afirmação específica demonstrada. Os termos se aplicam a requisitos de escopo delimitado. O estado de cada área segue seu principal bloqueio.

## Avaliação por área

A escala interna vai de 0 a 100 em cada área, com meta de **95 em cada uma**. A régua da Academy orienta o exame e a meta do protocolo atual prevalece. A ficha futura deve registrar testes prévios de presença e fidelidade (20 pontos), resultado em condição normal (25), comportamento nos limites e interrupções (20), comparação em cliente real sob condições iguais (20) e revisão independente de identidade ou adequação técnica (15). A fração de pontos por bloco exige lista fechada de casos e critérios antes da execução. Nenhuma área recebe nota numérica com blocos sem evidência. Corrupção, perda de funcionalidade, falha de integridade, descompasso ou defeito visual crítico vetam o aceite à parte da nota. Nenhuma média entre áreas.

| ID e área responsável | Estado | Evidência principal C106 e bloqueio | Critério verificável antes da reavaliação |
|---|---|---|---|
| A01 Modelagem | Defeituosa | A vista superior reduz a leitura das mechas. A caixa do alaúde ocupa parte da capa. | Comparar silhuetas em frente, perfil, costas e três quartos, volta completa, escalas 32/64/128 e jogo a 2/8/16 blocos. Reconhecer cabelo, capa assimétrica, saia e alaúde sem efeitos. |
| A02 Texturas | Incompleta | UV mensurável, pouca separação da calota. Atelier usa ruído e variação periódica comuns a peças distintas. | Verificar faces do modelo e do item, densidade, emendas e orientação. Amostras de seis materiais a cores e em cinza, dia, noite e interior. |
| A03 Rigging | Defeituosa | Sobreposição da caixa com antebraço e capa. Troca direta de encaixe. | Medir mãos, caixa, punho, manga, cabelo e apoio. Testar transição abortada e troca de alvo sem salto. |
| A04 Animações | Defeituosa | 123 grupos sem pose própria. Duas reverências sucessivas na recusa. | Executar cada [grupo](C106-300-gestos.csv) em isolamento, combinação, interrupção e retomada. Cobrir progressão do apoio e arcos de ação. |
| A05 Expressões faciais | Incompleta | Rosto acionado por estados e curva de sílaba. Sem leitura cega. | Ensaios aleatórios sem texto, áudio ou partículas com alegria, tristeza, paixão, irritação, vergonha, sarcasmo e medo. Registrar confusão por emoção e observador. |
| A06 Física das roupas | Defeituosa | Coxa e painel frontal ultrapassam a tolerância em 127 de 156 poses de dança. | Confrontar rotação, salto, escada, corrida e pausa por três ângulos. Inspecionar cruzamentos por contato, inclusive entre quadros. |
| A07 Instrumentação | Defeituosa | Todas as partituras têm sobreposição de notas. Pose seleciona uma nota. | Acompanhar seis cordas e até quatro pressões simultâneas. Conferir afinação, ruído, ataque, sustentação e soltura com cursor real. |
| A08 Composição musical | Incompleta | 100 peças com dados musicais e dez famílias recorrentes. Ausência de áudio adaptativo pleno e aprovação de escuta. | Verificar cada arranjo fora do jogo, tema reconhecível, cadência, mixagem e transições por contexto dentro do jogo. |
| A09 Vocalizações | Incompleta | 36 amostras e diferenças de taxa por UUID. Compartilhamento de famílias sonoras entre personagens. | Reconhecer Élyon e aldeões diferentes em escuta cega, testar distância, língua inventada e preempção sem duplicar o Regente. |
| A10 IA | Incompleta | O auxiliar controla a cena. O núcleo possui intenções e percepção parcial. | Vila funcional sem comandos por vários dias. Registrar estímulo, memória, emoção, escolha, execução, consequência e alteração futura. |
| A11 Personalidade | Incompleta | Traços influenciam humor e decisão musical. Regras isoladas não testam consistência longitudinal. | Submeter perfis distintos ao mesmo evento, observar resposta persistente, reconciliação e mudança por experiência. |
| A12 Interações sociais | Incompleta | Contrato e reações isoladas funcionam. Encontros especiais dependem da presença de jogador. | Conversas entre NPCs com e sem jogador, aproximação, recusa, ressarcimento quando aplicável e consentimento revogável. |
| A13 Efeitos visuais | Incompleta | Partículas do jogo e anel compartilhado. A Valsa não instancia ilusões. | Distinguir sete efeitos por silhueta e tempo, identificar área e impacto mesmo com partículas reduzidas. |
| A14 Cinematografia | Defeituosa | A câmera elimina a leitura do rosto e admite o avatar na borda. O recital repete até nove vezes uma origem. | Tomada contínua com taxa real declarada, atuação legível em câmera fixa e movimento sem obstrução nem cortes de contato. |
| A15 Estabilidade | Incompleta | 70 casos registrados na suíte. Histórico de SolarCarry exige reprodução separada. | Testar cancelamento e morte, mudança de mundo, reinício, interação concorrente e caso SolarCarry sem excluir regressões. |
| A16 Desempenho | Incompleta | Medição curta com renderização por software. Sem perfil do Ryzen 7 5700G. | Protocolo pareado ABBA, mesmas condições, ticks e tempos entre quadros p50/p95/p99, CPU, GPU, RAM, heap, GC e custo por entidade. |
| A17 Compatibilidade | Incompleta | Cliente e servidor de teste na versão-alvo. Falta migração e rede multicliente. | Carregar cópias de mundos anteriores e testar dois clientes dedicados com entrada tardia e reconexão. |
| A18 Organização do código | Funcional | Incremento compilável separado da base, manifesto e testes. Registro de gestos mantém correspondências manuais. | Recompilar em pasta limpa, conferir hashes e validar por código a ligação entre catálogo, gatilho e registros do cliente. |

## Funcionalidades transversais

| ID | Requisito | Estado | Evidência e falta principal |
|---|---|---|---|
| R01 | Modelo e traje da referência | Incompleta | Rig, acessórios e atlas existem. Rever vestido, fecho, presilha, gola, broche, capa e instrumento individualmente com a referência. |
| R02 | Vistas de revisão equivalentes | Inexistente | A C106 conserva duas poses em Blender. Faltam série ortogonal, volta completa e comparação pareada. |
| R03 | Articulação secundária | Funcional | ElyonModel 245–289 move cabelo, painéis e capa. Não há demonstração de resposta física ao ambiente. |
| R04 | Biblioteca de todos os movimentos | Incompleta | CSV independente com 300 entradas, linhas da classe, lacunas e roteiro positivo e adverso. |
| R05 | Eventos do alaúde correspondem à partitura | Validada | 16.840 tuplas verificadas em 100 pares de arquivos de fonte. A correspondência visual ainda falha. |
| R06 | Banco de técnicas instrumentais | Incompleta | 111 notas em três ataques. Faltam amostras isoladas de acordes, arpejos e ruídos de execução. |
| R07 | Metadados e composição | Funcional | music/metadata.json, scores, MIDI, tracks.tsv e audit.csv. A identidade artística requer ouvintes. |
| R08 | Alterar andamento e camadas em tempo real | Inexistente | O cliente reproduz o arranjo pronto e ajusta ganho. A escolha de faixa por contexto é distinta de rearranjo. |
| R09 | Perfis vocais por aldeão | Incompleta | ElyonClient 86–95 varia altura e ritmo. A impressão digital não garante distinção auditiva. |
| R10 | Fala humana em personagens especiais | Funcional | Regente herdado. Modulação de aldeões em ConversationVoice. Testar preempção em aglomeração. |
| R11 | Percepção, afeto e decisão | Funcional | Elyon.java 236–309 e ElyonMind 231 em diante. A lógica considera risco, tempo e plateia. |
| R12 | Viagens e busca ativa de companhia | Inexistente | Nenhum planejamento de itinerário próprio identificado em Elyon.java. A busca limitada de casa não cobre viagem. |
| R13 | Diário acessível por páginas | Inexistente | O comando diario devolve vínculo e confiança. |
| R14 | Aprendizado, amizade e consequências | Incompleta | Núcleo registra encontros e atualiza vínculos. Faltam observação prolongada e comparação entre perfis. |
| R15 | Sete magias | Incompleta | Magic contém sete identificadores. Cura e recarga testadas em servidor, escudo visível em captura. Outras combinações sem prova. |
| R16 | Planejamento das cenas | Incompleta | Auxiliar de câmera e roteiro de captura presentes. Storyboard visual completo e revisão de todos os enquadramentos ausentes. |
| R17 | Carga e otimização | Incompleta | Detalhe por distância, mapa LRU de quatro partituras, streaming e escalonamento parcial. Medir filas, memória, som simultâneo e percepção antes de otimizar. |
| R18 | Preservação e licenças | Incompleta | SHA, fontes, créditos e materiais locais rastreáveis. Verificar autorização da referência e acervo legado, licenças e reconhecimento humano antes de aprovar redistribuição ampla. |

## Ensaios obrigatórios em Minecraft

A coluna de resultado se restringe à C106. O rótulo “não executado” significa ausência de prova no conjunto auditado. “Parcial” exige reteste e também bloqueia aprovação. Um caso validado não substitui os demais.

| ID | Ensaio | Resultado | Evidência e próximo teste |
|---|---|---|---|
| T01 | Compilação | Validada na base | evidence/build.txt e JAR presente. Repetir com cópia limpa das fontes novas. |
| T02 | Inicialização cliente e servidor | Validada na base | MP4, identificação do JAR e evidence/report.xml. Repetir incluindo recarga de recursos. |
| T03 | Locomoção | Parcial | Captura inicia com IA inibida. Testar curvas, terrenos, corrida, queda, marcha e parada. |
| T04 | Animações e transições | Parcial | Sete gestos em geometria offline e cenas dirigidas. Faltam transições exaustivas em cliente. |
| T05 | Expressões faciais | Parcial | Visíveis em cenas dirigidas. Sem identificação cega das sete emoções. |
| T06 | Colisões | Falha geométrica | Sobreposição em pose nativa offline. Verificar hitbox, mundo e contato visível em cliente. |
| T07 | Física de roupas | Falha geométrica | Repetir dança de frente, lado e trás e testar mudança de velocidade. |
| T08 | Sincronização do instrumento | Falha estrutural | Uma única nota selecionada. Repetir com acordes e três ou mais âncoras de transientes. |
| T09 | Reprodução musical | Parcial | Trechos da peça 001 em cliente. Faixa 100 iniciada em servidor. Verificar as demais, pausa e interrupção. |
| T10 | Vocalização | Parcial | Eventos de voz no ensaio da jukebox. Medir identificação e sincronia com fala e música simultâneas. |
| T11 | Autonomia | Parcial | 85 ticks agendados após AUTO. Testar vários dias sem controlar decisões. |
| T12 | Interações sociais | Parcial | Contrato e registro de dano exercitados. Testar outros aldeões, festival, ausência de espectadores e rejeições. |
| T13 | Magia | Parcial | Cura com atraso e recarga, proteção filmada. Testar todas, ameaças que somem e limitação de alvo. |
| T14 | Combate | Parcial | Dano interrompe apresentação. Testar dano letal, sobrevivência e reação com vários adversários. |
| T15 | Memória persistente | Validada no caso | Mesmo UUID após reinserção com contrato e ruptura. Cruzar sessões e UUIDs diferentes. |
| T16 | Salvar e carregar mundo | Parcial | Reinserção de entidade apenas. Encerrar processo e reabrir o mundo. |
| T17 | Descarregamento de chunk | Não executado | Afastamento natural, contagem, retorno e integridade de inventário. |
| T18 | Mundos anteriores | Não executado | Comparar cópias com recursos e entidades antigas antes e depois. |
| T19 | Multiplayer real | Não executado | Dois clientes no dedicado. Entrada tardia, reconexão, latência 0/50/100/200 ms, ações concorrentes. |
| T20 | Desempenho multi-entidade | Parcial | Microbenchmark isolado e cena breve. Executar 1/25/100 entidades em mundo, RAM, GPU e tempo por sistema, com e sem gravador. |
| T21 | Regressões | Parcial | XML com 70 casos, três do bardo. Adicionar a reprodução SolarCarry e testar o conjunto exato distribuído. |

**Critério de saída.** Cada revisão candidata deve preservar a falha de controle, identificar o teste, hash do mod e auxiliar, hardware, versão, cenário, amostras, revisor e resultado. Exigir nova verificação artística e funcional com os mesmos ângulos e sem recursos para esconder falhas. Um bloqueio em qualquer área impede aprovação final. A entrega de progresso permanece identificada como candidata.
