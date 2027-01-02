# Pip R6 — pré-produção de áudio da transformação
Banco original procedural, 12 efeitos separados (3 variações de estalo ósseo, 3 de ruptura de superfície elástica, 3 de fibras de tecido rasgando, 3 de vocalização sintética de dor). Não são gravações de lesão real, clonagem de voz ou música. Fonte determinística incluída em gerar_foley.py, além de WAV editável e OGG Vorbis mono 48kHz para o Minecraft.
## Proposta de atuação: nove segundos
0–1,4s: tenta conter a maldição, respira com dificuldade; primeira contorção.
1,45–3,5s: estalos, pele começa a ceder e mangas rasgam, queda/pressão corporal.
3,55–5,9s: coluna e mandíbula se deformam, máscara quebra, gemido mais intenso.
5,95–7,5s: chifres e articulações se encaixam, fibras finais rompem.
7,5–9s: último gemido, respiração e dissipação das chamas. Forma demoníaca sem som de ruptura ou fogo contínuo.
A prévia MP3 é mixagem de estúdio de nove segundos, **não gameplay**. Os 12 efeitos foram decodificados e medidos; origem inteiramente sintetizada. O som de máscara do R5 é reaproveitado pela proposta de patch no tick 90, mas não consta desta prévia de novos efeitos.
## Integração
O patch proposto é contra os arquivos de fonte R5 Herald; aumenta a duração no cliente e servidor a 180 ticks e vincula os efeitos à fase de transformação. O fragmento de sounds.json deve ser mesclado no arquivo existente, sem remover os sons anteriores. Copiar resources/ para a árvore de recursos. Não instalar o ZIP como JAR.
A sequência e o patch foram validados estaticamente, **ainda sem compilação ou testes nativos desta alteração**. O modelo R6 com novas geometrias e poses não está incluído. Ajustar as marcas aos keyframes reais, testar portal físico, cancelamento e latência e gravar captura nativa com áudio antes da aprovação final.
