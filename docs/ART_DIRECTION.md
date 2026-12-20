# Direção visual

## Moradores · 0.7.0

A silhueta parte de um tronco de 8 × 12 × 4, cabeça cúbica, braços separados e pernas de 12 unidades. O lenço faz a transição para a gola. Adultos usam escala 0,965. Crianças usam 0,48 e cabeça maior em proporção. O modelo do cliente acompanha o corpo da entidade original e mantém a caixa de colisão do jogo.

O rosto vem do UUID, independente do traje. Oito retratos compartilham cada atlas de 128 × 128. Os olhos, o cabelo e a boca ocupam camadas separadas. Latão, couro e linho se repetem no conjunto. O agricultor e o pescador usam aba, o bibliotecário e o cartógrafo usam óculos. Os ferreiros usam viseira. Acessórios cedem lugar a itens na cabeça. O fallback de uma profissão desconhecida é o traje comum.

- **Arte editável** · execute `java art/Wardrobe.java` na raiz com JDK 25 para regenerar os quinze PNGs originais. O mapeamento de cada caixa está em `ResidentModel.java`. Os arquivos vão em `assets/villagemind/textures/entity/resident`. Os quinze trajes incluem desempregado e simplório.
- **Locomoção** · o modelo usa a passada e o balanço dos braços do Minecraft. O tronco inclina conforme aumenta a amplitude. A pose aérea exige deslocamento vertical. A animação de ataque do braço auxiliar deixa visível o uso do machado. Dormir, montar e nadar suspendem os gestos adicionais.
- **Expressão** · em até 32 blocos, respiração e piscadas usam uma fase por indivíduo. O aceno pede a mão direita livre. O movimento de boca é estilizado. Cada gesto tem entrada e saída graduais. A recusa usa o estado de insatisfação da entidade.
- **Rede** · o servidor sinaliza a ação por um anexo temporário de 64 bits. Os quatro bits inferiores identificam o gesto e os demais guardam o instante inicial. O cliente descarta código inválido ou vencido. Manter a ordem dos valores de `Gesture` entre instalações. Ações do jogo e inventários continuam sob autoridade do servidor.
- **Companhia** · a menos de cinco blocos, o fator de ritmo é 0,53. A partir de cinco é 0,72 e passa a 0,92 com corrida ou a partir de oito. São fatores de navegação, sem garantia de velocidade em terreno irregular. A menos de três blocos com visibilidade o pedido libera a rota. O jogo pode retomar outras rotinas.
- **Compatibilidade** · o Mixin só troca o renderizador padrão dos aldeões. Outro renderizador registrado previamente tem precedência. As texturas de aldeões dos pacotes vanilla podem exigir `classic=true`. Avaliar outros equipamentos, crianças, luz baixa e recursos de terceiros em cliente real.

## Estado em 0.6.0

As três faces originais da serraria usam madeira, veios, metal e rebites de cobre. A malha é um cubo. O estudo de iluminação está em serraria.png. Os aldeões mantêm a apresentação do jogo.

A mesa de projetos usa planta azul, pergaminho e encaixes de madeira. Veja mesa.png. Recrie as faces executando `java art/DraftingTexture.java` da raiz com JDK 25.

## Ensaio proposto

Inspecionar no cliente os seis lados, a miniatura na mão, o inventário, a busca nos dois idiomas e as distâncias de leitura.

## Especificação futura · Design visual original

- Aldeões expressivos com cabeça refinada, olhos, pálpebras, sobrancelhas, piscar, expressões, cabelos, barbas, bigodes, peles, roupas, chapéus, mochilas, cintos, ferramentas, armaduras e altura moderada. Identidade por profissão, opção clássica. Animações suaves de locomoção, respiração, fala, gestos, alimentação, leitura, escrita, ensino, mineração, construção, forja, culinária, agricultura, pesca, medicina, alquimia, magia, combate, bloqueio, esquiva, transporte, montagem/reparo, animais, treino, celebração e emoções. Sincronizar com ações reais. Arte cúbica, pixel art, silhuetas, paletas, materiais, VFX e geometria otimizada. fontes editáveis. Sons originais/licenciados de profissões, ferramentas, máquinas, magia, criaturas, chefes e ambientes. vocalizações, voz opcional, áudio espacial, variação, volume e limites.

## Especificação futura · Novo design profissional dos villagers

- Crie uma bíblia visual com vistas frontal, lateral, traseira e três quartos, proporções, paleta, materiais, expressões, roupas e acessórios. Preserve leitura cúbica e identidade Minecraft, mas refine anatomia, rosto, olhos, nariz, cabelo, mãos e postura. Use atlas de textura e camadas modulares compatíveis com equipamentos. Variações de idade e personalidade sem caricaturas ofensivas. Rig com cabeça, pescoço, tronco, braços, antebraços, mãos, pernas, pés, olhos e pálpebras quando tecnicamente adequado. Estados faciais de alegria, tristeza, preocupação, surpresa, concentração, irritação e cansaço. Animações com blending, sincronização de passos, contato com ferramentas, transições, poses de trabalho e gestos de fala. Evitar clipping, deformações, deslizamento de pés e acessórios flutuantes. LOD e opção clássica. Produzir primeiro personagens representativos: agricultor, ferreiro, médico, farmacêutico, curandeiro, professor, engenheiro, criador de golems, mago, guarda e aventureiro. Validar silhueta à distância, leitura da profissão, textura em iluminação vanilla e compatibilidade com armaduras. Entregar modelos editáveis, texturas PNG, animações e exports compatíveis com versão alvo, sem depender de renders promocionais.
