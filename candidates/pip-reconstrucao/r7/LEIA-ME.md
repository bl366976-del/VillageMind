# Pip R7 — reconstrução visual baseada nas referências

**Estado: protótipo artístico 3D, NÃO integrado ao Minecraft.** A versão R6 foi reprovada pelo criador nas duas formas. Este estudo não substitui a versão estável, nem altera o código de IA, transformação, animação, efeitos ou sons do R6. O JAR do R6 permanece intacto. A nova arte exige adaptação de renderização e rig antes de integrar; a prova em Blender não é gameplay.

## Diagnóstico
A comparação direta da prancha normal e da prancha Nether com a captura nativa R6 mostra uma divergência fundamental de representação: o conceito original usa superfícies facetadas, roupa com volumes diagonais, máscara expressiva e apêndices curvos. O R6 manteve a construção de cuboides e as proporções da cabeça/corpo do modelo anterior; a forma demoníaca ficou essencialmente um esqueleto reto, com a mesma linguagem corporal e olhos quadrados. A contagem de cubos, integridade UV e testes de servidor não demonstram qualidade estética.

## Alvos da reconstrução
- Normal: figura adulta esguia e elegante, cintura marcada, pernas longas, gola branca de pregas, casaca vinho/roxo com botões e debruns dourados, abas longas, botas pontudas, mãos com dedos e máscara de porcelana com sorriso aberto, bochechas e nariz esculpidos, olhos ciano; chapéu de três pontas curvadas.
- Nether: criatura de postura predatória, cabeça angulada, chifres grandes curvados e segmentados, máscara quebrada e dentes, mandíbula alongada, pescoço/coluna arqueados, caixa torácica exposta, garras grandes, tecidos rasgados e guizos herdados. Sem chamas permanentes.
- Adaptar a linguagem de baixo número de polígonos do conceito, e não impor cubos ortogonais a todas as formas. Manter a legibilidade no Minecraft. A referência visual original está na biblioteca privada do criador e não será republicada.

## Portões
1. Aprovar visual estático das duas formas em vista frontal, lateral e 3/4 antes de refazer animações.
2. Testar exportador de malhas facetadas, UV/atlas, hierarquia e composição de matrizes no cliente Fabric preservando estados e eventos.
3. Reconstruir os clipes de atuação e metamorfose com retarget explícito; validar pivôs e articulações, transformação completa, magia, gestos, continuidade, sons e latência.
4. Capturar o jogo real, sem confundir vídeo de estúdio com execução nativa. Conferir desempenho e preservar versões.
5. Apenas promover com verificação independente e aprovação estética do criador.

Academy consultada: commit ff2ee40099ee730a816183b430203cf379c338ce, documentos docs/academy/aaa/{modeling,texture,rigging,animation,qa}/README.md e 00-LEIA-PRIMEIRO.md. A publicação desta etapa é aditiva na branch candidate/pip-reconstrucao.
