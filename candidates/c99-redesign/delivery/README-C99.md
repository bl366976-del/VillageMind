# VillageMind C99 — nova armadura, atuação e efeitos do Regente Solar

JAR experimental exato 0.14.99-regente-redesign.1, SHA-256 bc46e8dc83c9d5984937f48285f6f20f0fbd67aa352afdf8cde6cb323524db8b. Base C98 geral, todos os sistemas de servidor byte-idênticos salvo versão de manifesto. Sem remoções. Não é uma versão estável universal.

## Mudanças realmente visíveis
- A malha nativa passou de 188 para 222 cubos. Peitoral esculpido cobrindo o torso anteriormente exposto, ombreiras tridimensionais elevadas, placas segmentadas dos braços e pernas e manto traseiro dividido com maior volume. Novas peças e UVs, não troca de paleta. Mantidas anatomia suína, rosto, altura física, pivôs e machado.
- Nove gestos corporais originais alinhados à fala real: braço livre examina mão/corpo, expressa descoberta, luto e determinação. Deslocamento de mão até 20,697 pixels (~1,29 bloco) na malha nativa; tronco, ombro, cotovelo e pulso também atuam. Pegada do machado e plantio dos pés preservados.
- Montagem ritual nova: cinco grupos reais de armadura escalonados com trajetórias próprias e encaixes, selos solares sólidos, espirais localizadas e flashes moderados. Não muda o gatilho ou a duração do ritual; preserva a arma e rosto. Lâminas de ataque, arcos, aviso e onda de impacto mais volumétricos; sem alterar áreas de dano, tempos ou IA.
- O antes/depois está gravado dentro do Minecraft: mesma câmera e luz, frontal e traseira, sem imagem sintética. A comparação real de projeção de silhueta superior encontrou diferença de 8,65% frontal e 10,72% traseira. Vídeo candidato 27,467s, captura nativa média39,616 FPS, exportação30 sem interpolação; trecho de fala real, quatro segmentos correlacionados ao áudio >.9999996, sem substituir o som.
- A nova versão foi executada no cliente real: reconhecimento de fala e gestos, ritual completo, três ataques sincronizados, recompensa única, Espada do Sol e Manto Solar, EXIT0 em todas as cenas.

## Validação
Arte 1.665 poses reais do modelo, 518.810 verificações SAT e zero novos contatos externos na suíte original. Atuação final com geometria V3: 1.629 poses reais e 3.921.372 verificações adicionais; nenhum novo contato externo entre cabeça e ombreiras; três contatos pequenos de juntas de armadura documentados. 1.230 poses legadas idênticas no mesmo novo modelo. Ritual 1.092 amostras/600.800 vértices e encaixe final exato. Efeitos 669 lotes nativos em três ângulos; dimensões de alerta preservadas, sem dano extra. C98 anterior tem 109 execuções de teste aprovadas; C99 altera somente classes do cliente e atlas, e a validação do cliente é exata, não uma alegação de ter repetido todos109 nesta revisão.

Esta é uma reconstrução substancial da armadura e da atuação, não um personagem anatomicamente inteiramente novo. Não se afirma rig fonético, nem conclusão integral dos demais ramos do Prompt Mestre. A comparação e a gravação são reais.

## Instalação
Use Minecraft Java 26.4.1, Fabric Loader 0.20.1, Fabric API 0.169.5+26.4.1, Java25. O patch incremental parte exclusivamente do JAR C97.2 exato e produz C99 exato, incluindo o C98 geral. Java/Python reconstrução validada. Para quem não possui o JAR anterior, use o ZIP Windows: extrair e abrir Baixar-Montar.bat; baixa quatro partes, confere hashes e monta em pasta nova, sem alterar mods ou mundos. O BAT foi inspecionado; não foi executado no Windows nesta sessão. Faça backup do mundo e mantenha um único JAR do VillageMind.
