# Laboratórios práticos iniciais da Academia

Foram realizados dois estudos independentes por especialistas de arte/animação, e o coordenador repetiu a validação de dados e a execução matemática. São material didático original e não foram incorporados ao mod ou testados no Minecraft.

## Rig
`node rig-math-lab.js` — resultado [JSON](rig-math-result.json), quatro controles matemáticos propositadamente errados (RED) e alternativas GREEN. Execução 4/4 PASS.
- Yaw 179° → −179°: lerp bruto gira −358°, delta periódico correto +2°. A representação pode cruzar ±180° sem salto físico.
- Quaternion q e −q: lerp bruto tem norma zero na metade; slerp com hemisfério mantém orientação 0° de distância e passo de 1° no meio do caso 179°/−179°.
- Troca de parent do socket: erro proposital reaproveitando matriz local anterior desloca origem 11,5556 unidades; nova matriz local inv(Q)W preserva matriz mundial com erro <1e−10 antes do arredondamento.
- Joelho 7 poses: pivot errado desloca joelho até 2,8284 unidades; pivot correto T(K) R T(−K) fixa joelho e comprimento 2 nas sete. Outro exercício com canela 8, pivot incorreto no centro e correto na junta dá gap 5,6569 a 90° versus zero, ambos preservando comprimento 8. Comprimento isolado não detecta pivô ruim.
Tolerâncias didáticas 1e−10 para posição/matriz double e 1e−5° para distância geodésica quase nula, não métricas universais para renderer float. Apenas matrizes rígidas e rotações isoladas, sem shear/escala, IK/pole, colisão, FPS ou assets reais. Aplicar mesmos invariantes em registro nativo antes de corrigir bugs reais.

## Materiais
[Prévia dos estudos 16×16](materials-preview.svg) | [fonte editável JSON](materials-16x16.json) | [resultado de validação](materials-result.json). Seis painéis originais, 3 tons D/M/L, 96 linhas de 16 caracteres e 1.536 texels; todos os RGB são válidos e três tons são usados por material. Menor diferença de padrão entre dois deles: 106 de 256 texels (barro/tecido), evidência de padrão distinto e não simples recolor; não é certificação estética. Comparar cores e luminância didática, observar forma do cluster. Madeira tem veios, aço chapas, barro fissura, areia estratos, gelo facetas, tecido dobras. Os painéis não são tiles universais e não constituem textura final. Variar luz/direção/seam conforme volume e pose, refazer no asset e comparar no cliente. 

Exercício de UV: face 8×4 com mapa 8×4 tem densidade 1:1 nos dois eixos. Checker 8×4 com quadrados de 1 texel corresponde à geometria. Mapa 16×4 na mesma face 8×4 dá 2 texels/unidade horizontal e 1 vertical, célula 0,5×1, comprimida horizontalmente. Mapa 8×4 numa face 16×4 dá célula 2×1, esticada horizontalmente. Exceções de densidade somente se intencionais e documentadas. Provar seis faces, costuras e leitura real.

Não alegar que os modelos atuais foram corrigidos, que o bardo está pronto ou que a arte foi aprovada. Próxima etapa: aplicar lições aos arquivos exatos do personagem problemático e testar no cliente.
