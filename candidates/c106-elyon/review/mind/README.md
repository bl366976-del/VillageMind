# Élyon Vesper • comportamento, roteiro e testes

Checkpoint de código-fonte. A lógica central roda em Java puro. A pasta gametest depende do VillageMind, Fabric e do servidor de testes de Minecraft 26.4.1. Este ZIP não contém o mod instalável.

Élyon tem 23 anos. Escreve desde menino, coleciona cartas e escolheu a saia porque adora o movimento do tecido. Sua confiança em si mesmo convive com a dificuldade de confiar em outras pessoas. Seu diário se chama *Corações que Não Deveriam Importar*. O humor protege uma ferida antiga. O destino do arco é aceitar que liberdade também inclui a escolha de ficar.

## Integração

Cada adulto habilitado recebe uma instância de ElyonMind. A configuração individual VESPER segue os 13 valores do pedido. A versão atual usa parte deles na seleção de repertório e na intensidade de reações. Não há rede, LLM nem processamento assíncrono.

O servidor entrega um evento confirmado a react(UUID, gameTime, evento) ou consulta think(gameTime, dayTime, perigo, chuva, tocando, ouvintes, saúdeRelativa). Somente gameTime mede os intervalos. O retorno Cue contém fala, vocalização, gesto, faixa solicitada e intenção. A execução efetiva, a linha de visão, o custo, o inventário e a navegação dependem do adaptador Fabric. Uma intenção musical pode ser recusada pelo mundo.

- Perigo ou saúde inferior a 28% tem prioridade. Há recuperação gradual do medo e pausa mínima para recompor-se.
- O primeiro espetáculo exige pelo menos 100 ticks de audiência. Dormir, procurar abrigo, escrever no diário ou ensaiar dependem de contexto.
- As 18 emoções coexistem e decaem exponencialmente. As memórias afetivas possuem uma cauda mais longa. Parte das emoções ainda não tem gatilhos próprios.
- Vínculos por UUID. Conversas espaçadas, consolo e ajuda podem desenvolver confiança. Presentes não a alteram. Rejeição revoga qualquer consentimento. Insulto ou agressão rompem o vínculo. A reparação exige pedido de desculpas, ao menos 2.400 ticks e uma segunda aproximação.
- A rota romântica requer confiança profunda e uma confirmação externa de que ambas as partes são adultas e consentiram. O jogo não presume essa condição. Sem confirmação, a serenata é recusada de forma gentil.
- Vozes e gestos da classe de resposta aos discos são instruções ao cliente. Há 23 respostas aos discos oficiais e 3 aos originais do VillageMind, cada qual com entrada e saída textual própria. Outras faixas recebem escuta neutra. Os sufixos dos gestos identificam variações e podem compartilhar animações.
- Memória persistente por entidade. São conservados 32 vínculos, 24 episódios e até 5 marcos espaciais. A lista descarta primeiro vínculos com menor confiança, preservando rupturas e consentimentos quando possível. Ao atingir o limite com 32 rupturas simultâneas, novos vínculos são temporários. Relatos indiretos exigem fonte e não alteram a confiança de terceiros.
- A codificação binária usa versão, limites, CRC32 e Base64 URL. Dados inválidos ou de versão desconhecida voltam intactos em save(), com as decisões suspensas.

## Roteiro e marcações de cena

A coluna de direção descreve a atuação pretendida. As marcações de luz e câmera são propostas de encenação. As entradas se referem à API do núcleo. A presença de uma entrada não garante um gatilho correspondente em jogo.

| Cena | Entrada | Interpretação e som | Direção visual |
| --- | --- | --- | --- |
| Chegada | encounter, talk | Cumprimenta pelo título e pede o nome | Plano médio, olhar para o visitante |
| Estreia | first | Dedicatória atrevida seguida de 001 | Deixar espaço à frente da reverência |
| Rejeição no festival | story, parte 1 | Recorda a leitura pública da carta. A voz cai | Manter rosto e mãos à vista |
| Decisão | story, parte 2 | Ajeita a saia antes de afirmar a própria escolha | Segurar a pausa entre as duas frases |
| Nascimento da balada | story, parte 3 | Transforma a risada em pulso, faixa 001 | Aproximar a rosa prateada no primeiro ataque |
| Revelação | story, partes 4 e 5 | Troca o orgulho por uma admissão vulnerável | Evitar efeitos sobre os olhos |
| Taverna | tavern | Palmas e pedido de participação, faixa 025 | Luz lateral em tom âmbar |
| Pip | pip, dois encontros | Réplica à máscara, depois humor em 031 | Plano aberto para dois atores |
| Regente Solar | solar, dois encontros | Primeiro a vestimenta, depois o machado, faixa 062 | Manter distância do gume |
| Desafio | duel | Chamada de quatro compassos, faixa 092 | Alternar foco entre os improvisadores |
| Festival | festival | Roda e faixa 023, depois 029 | Plateia fora do arco da capa |
| Defesa | defense ou perigo | Alerta e proteção. A música cede prioridade | Não cortar a visão do combate |
| Serenata | serenade | Faixa 096 somente após confirmação mútua | Sem encenação de contato forçado |
| Reconciliação | apology, reconcile | Espera e retorno cuidadoso em 094 | Silêncio antes da resposta |
| Despedida | goodbye | A letra da despedida depende do vínculo | Preservar distância para quem parte |
| Espetáculo coletivo | collective | Convite ao coro, faixa 098 | Abrir o quadro à vila |

## Limites de escopo

A personalidade é um controlador de eventos com avaliação numérica e memória limitada. O texto usa roteiro contextual em português. Parte das cenas só tem marcações de roteiro e respostas locais. A simulação completa de taverna, viagens, compras, profissão de bardo, duetos, sincronização de parceiros, transmissão automática de rumores e diário consultável por página ainda depende de integração adicional. A leitura de marcos e o registro de boatos estão disponíveis por API.

## Verificação

Execute `bash verify.sh /caminho/para/client.jar` em Java 21 ou 25. Sem o argumento opcional, o teste usa apenas a lista local e deixa de verificar a cobertura da instalação. O resultado de uma execução com o cliente está em results.txt. O teste lê nomes de entradas do arquivo ZIP. Não extrai gravações.

Os testes nativos em gametest dependem do mod, do Fabric GameTest e da arena do módulo de testes vmc100story, que integra a suíte C105. A suíte cria jogadores locais com conexão simulada e fixa a velocidade de caminhada em zero para isolar distância e visão. A IA fica ativa, pois VceMemory.canObserve, recent e noteOutcome rejeitam entidades com a marca NoAI. A primeira execução usava NoAI e falhou na verificação de memória do encontro. A correção mantém a asserção e modifica apenas o preparo da cena. A transferência do instrumento e o pagamento usam o callback Fabric, o dano é aplicado pelo servidor e o teste de persistência serializa e reinsere a mesma identidade. O teste de discos insere e ejeta itens da jukebox. Ele mede estados no servidor. A sincronização audiovisual e o descarregamento natural do chunk requerem avaliação separada. A execução nativa não faz parte deste checkpoint. Consulte o relatório XML da execução da candidata.

### Medição isolada

`bash bench.sh` compila e executa `test/MindBench.java`. O resultado da amostra em `microbench.txt` inclui 1.500 rodadas de aquecimento antes das séries medidas e 1.400 rodadas por população. Cada rodada simula uma decisão por bardo, aproximadamente uma por segundo do jogo, sem esperar o relógio real. A carga mistura conversa, chuva, ameaça, descanso, reprodução sinalizada e serialização enquanto não há apresentação. O programa não abre o Minecraft e não mede som, renderização, navegação, tráfego, TPS ou FPS. Os percentis de parede são por rodada inteira em microssegundos. A CPU vem da thread de execução e a alocação representa bytes temporários estimados por decisão. O host compartilhado também executava outros trabalhos durante a amostra, afetando especialmente os extremos. Os números não equivalem a uma previsão para o Ryzen 7 5700G.
