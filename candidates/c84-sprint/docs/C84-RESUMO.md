# C84 Sprint.1 — resultado experimental
- Profissões: a prática agrícola resulta da colheita real e replantio; memória da mesma cultura/plot decai em 1200t; não ignora permissões.
- Comunidade: ajuda real prioriza feridos elegíveis, corrige parentesco inválido e cancela intenções obsoletas. Estoques e vínculos válidos continuam obrigatórios.
- Fauna: ovelhas adultas percebem lobos selvagens visíveis e usam navegação real, incluindo alternativas após caminhos bloqueados; demais objetivos vanilla permanecem.
- Catálogo: 76 gaits genéricos refinados por 16 materiais, 28 apoios reclassificados em oito IDs. 13 sequências especiais preservadas. 89 geometrias originais preservadas.
- Áudio: 47 tipos/8 materiais usam Foley original existente em impactos reais, com camada de superfície distinta; 42 fallback nativo.
- 25 execuções nativas novas + 44 regressões (69 execuções, controles/repetições incluídos), 10 processos EXIT0. 3394 assets originais byte-idênticos, zero removidos.
- Cliente real exato: 12 registros distintos foram ligados ao dono via custo real de redstone, entraram em stay/follow e andaram fisicamente 4,21–5,08 blocos. Todos apoiados no chão na amostra, nenhum teleporte do golem. 19 eventos materiais logados, seis cenas com Foley original OpenAL efetivamente audível.
- Captura de validação, não trailer cinematográfico nem prova dos 89 caminhando. Vídeo 31,5s a 30 FPS de saída, médias nativas por cena entre 13,58 e 34,41 FPS, sem interpolação. Ambiente de teste offline com índice vanilla vazio; seis fallback sem áudio útil, não implica silêncio no jogo normal. Servidor e cliente no mesmo computador, sem alegação de desempenho comparativo.
- QA independente está em qa/proof-c84.1. Ponto de cancelamento simultâneo inseguro de caminho de ovelha documentado, correção em C85. Candidato experimental, backup de mundo.
