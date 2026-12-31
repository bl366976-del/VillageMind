# C104 Contato — defesa e jukebox próprias no cliente Minecraft

Este ensaio usa o JAR corrigido **exato** do VillageMind C104 Contato, SHA-256 7dde9ada45af87d89a7fce2f26b07aa7a6944e7aed5598a05026c4f0d494a881. Fonte original C104 SHA247b0835b114402ebee2f655a144b5e1549ddbf18490684aedda2bfb38b7dc08. Candidato e montador preservados no commit 27f89fd2548b0d34e9a3d8686c2d9dad9f56506c. Não alteramos nenhuma entrada do JAR.

## Vídeos reais
- C104-Defesa-Nativa.mp4: o cliente reproduz a guarda com machado nas costas, saque, caminho físico, dois golpes reais contra dois vingadores, retorno à paz e guarda da arma. Inimigos e aldeão posicionados, inimigos parados com 9 HP; não é encontro espontâneo. Câmera programada. O Regente percorreu 5,482733 blocos, maxStep 0,160570, dois acertos nativos; aldeão ficou com 20 HP e sem splash; 42 ticks de paz. 210 imagens distintas em 13,079 s, 15,98 FPS nativos; exportação 393 quadros a 30 FPS com repetição, sem interpolação.
- C104-Disco-Proprio-Nativo.mp4: novo ator do mesmo tipo carregado no mesmo mundo de teste (não é a continuação do primeiro personagem). Caminhada de 3,1113 blocos até a jukebox a sete blocos, contato gap 3,9564, escuta e dança com a arma nas costas, remoção real do disco e estilo zerado após 16 ticks. Disco do próprio projeto, A Aldeia que Respira. 437 imagens distintas em 25,161 s, 17,33 FPS nativos, 755 quadros exportados a 30 FPS (435 imagens usadas). Sem áudio na distribuição. O índice de assets externos foi vazio; nenhum disco oficial foi baixado, carregado ou tocado. O próprio mod contém suas músicas originais.
- As duas gravações são do framebuffer nativo, referência PNG comparada byte a byte; sem animação artificial, sem velocidade inventada (relógio de parede). Os FPS medem a captura com renderização por software, não o PC do jogador. Os arquivos de entrega foram recodificados com limite de bitrate, sem alteração da quantidade de frames ou inclusão de áudio.

## Medição do relógio do disco próprio
A junção do personagem ocorreu durante a faixa. O cliente reportou 323 amostras locais pelo relógio do canal OpenAL, 311 ativas. Primeira observação 6.969 ms; quadro de escuta em 7.043 ms; primeira amostra ativa em 7.105 ms, fase 9,0117655. O limite de entrada para essa junção no mapa próprio é 7.095 ms, diferença observada de 10 ms entre a marca e a primeira amostra ativa. É resolução de amostragem do relógio lógico do cliente, não medida de latência de alto-falantes. Não generalizar para todas as 23 faixas oficiais ou para hardware diferente. A remoção real parou a dança. Nenhuma música oficial foi redistribuída, nem foi usada para esta prova.

## Revisão de braço e cabo
QA-only ReachableAxeProbe amostra o estado entregue ao renderer nativo (posição de saque, ação, idade, caminhada, fase, dança), usando uma instância independente do mesmo modelo para checar OBBs. Não modifica a malha exibida, IA ou lógica do jogo. Escopo: próprio antebraço/ombro sem a hierarquia do punho, separando contato do grip com fist (intencional) de interseção do cabo com armadura/braço (não intencional).

| Estado | Amostras | Cabo cruza braço >0,25 texel | Lâmina cruza braço |
|---|---:|---:|---:|
| Embainhado | 281 | 0 | 0 |
| Alcançando cabo | 6 | 2 | 0 |
| Transferência | 8 | 8 | 0 |
| Guarda empunhada | 20 | 20 | 0 |
| Combate | 38 | 27 | 0 |

Total 353 amostras nativas; 57 cruzamentos do cabo observados, nenhum da lâmina nessa categoria. Pior −5,795612 texels em transferência grip/forearmR. Punho e dedos excluídos: não confundir com contato legítimo. Conferência visual de quadros próximos (9,0/7,2/3,7 ms de diferença no pior estado de transferência/combate/guarda) confirma a necessidade de trabalhar o cabo. Não declarar todas as animações perfeitas.

Três experimentos somente em réplicas reduzidas de estados nativos, sem alterar produção:
1. Rotacionar o polo do cotovelo em torno de ombro→punho preservando posição/orientação do machado. 57 réplicas (52 dentro de 0,25 texel do resultado nativo), 42 melhoraram mas somente 3 eliminaram a interseção; ângulos até 60°, algumas tentativas vetadas por desvio ou colisão. VETO.
2. Deslocar o grip para distal após o contato, até 4 texels. 66 réplicas empunhadas, 55 sobreposições. 2,5 texels melhoram 55, mas só 11 resolvem; 3+ desloca contato da mão e gera veto em 63 poses. VETO.
3. Limite de flexão do punho: com 30° 44/55 resolvem, mas a correção pode alcançar 128° e alterar drasticamente a trajetória da arma; com 20° 51 resolvem, um veto, até 138°. VETO por não preservar a atuação. Não promovemos nenhuma dessas soluções superficiais.

Próximo refinamento: redesenhar trajetórias da empunhadura e do antebraço juntas, com pose de guarda ergonômica e transição de saque, reanalisar VFX da ponta da lâmina, verificar contato, orientação assinada da bainha e impacto, preservar o código de combate e a identidade. Fazer QA de poses e duas vistas nativas antes de promover. Não mudar tamanho do personagem ou dano para mascarar clipping.

## Reprodução
1. Preparar Astra DevKit em VillageMind-Dev (fixado a1e833f...). Recuperar o candidato C104 Contato via montador verificado do commit 27f89fd...; manter o SHA. Extrair harness/ deste pacote em c104/capture/ (em pasta nova).
2. Rodar bash c104/capture/build.sh /caminho/JAR e VM_SCENES=GUARD,OWNDISC VM_RAW=true LP_NUM_THREADS=4 bash c104/capture/run.sh /caminho/JAR prova >native.log 2>&1. O índice vazio não faz nenhuma requisição de assets musicais. Não rodar scripts antigos que baixam ou reproduzem música oficial.
3. python3 export-native-proof.py tmp104/demo/prova native.log output. Exporta só imagens do framebuffer, sem áudio, e gera relatório. O áudio da faixa própria, se capturado localmente pela API, não integra o pacote ou o vídeo. ETAPA de recodificação de entrega: ffmpeg -i vídeo -c:v libx264 -preset slow -crf 24 -maxrate 850k -bufsize 1700k -pix_fmt yuv420p -movflags +faststart -an vídeo-entrega.
4. Os estudos ElbowPoleStudy.java, GripOffsetStudy.java e WristLimitStudy.java compilam contra a mesma base, com SolarMotionQA.java e dependências do DevKit; executam com argumento native.log. Nenhum patch de produção nesses estudos.
