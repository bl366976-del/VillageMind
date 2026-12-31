# C103 — Compasso do Regente Solar — auditoria independente

Base publicada pelo autor no commit 8ee36406c184a03f6253fe90d96a271a73678b84. JAR 32.541.353 bytes, SHA-256 d8b0454d2ee6379582b6e0d39cd01d2f455c0887169d32f0c42141e0113395b8. ZIP fontes 6ceeed6b1c6c8f4f57beeb65b603529935b1eac20544803cbbe18e18481948e2. Montador 0d8bf2ac7055285a0d1d830fa38465c71db28c329e49bb16d71f266af57c60bd. Partes e inteiro validados pelo montador; CRC de fontes e JAR, rebuild byte a byte comparado com original. C102→C103: 5704 iguais,11 alterados,1 novo,0 removidos. C99→C103: todos os 5575 caminhos preservados, 5531 iguais.

## Testes repetidos
- 66/66 GameTests nativos, EXIT 0. Inclui controle vanilla, defesa, magia, espada, roteiro, vigilância, música. Dois testes C103: disputa de duas jukeboxes com jogadores sintéticos e ameaça configurada; reinstância por NBT com recarga silenciosa, novo disco após cooldown, afinidade sem repetição abusiva.
- C103 DanceQA: 2.908 amostras incluindo transições, 26 curvas (25 faixas e fallback), desvio da sola de apoio máximo 5,7549355e-6 texels no modelo matemático. DiscoveryQA: 1.993 poses. Regressões C101/C102: 4.123 amostras no motion.log e 1.915 amostras sociais no reactions.log; outros testes de malha e bindings executados, scripts exit0. Esses valores são amostras discretas, não frames reais da captura nem prova de ausência universal de problemas de animação.
- A geometria QA testa que punho e grip sobrepõem (grip negativo), posição de pés e colisões específicas; não prova orientação correta de toda a arma, trajetória da lâmina, encaixe/animação da bainha ou todas as combinações. A solicitação de corrigir o machado do Nick está em C104 separada.
- 25 perfis de disco registrados por identificadores e metadados; não foi feito teste da música oficial, sincronização com gravação, download de faixas ou recaptura de vídeo. Nenhuma nova dublagem. Não reproduzir música de terceiros em artefatos da auditoria.

## Pontos para QA futuro
Auditoria estática independente encontrou hipóteses, não bugs confirmados:
1. contact() grava descoberta e LAST antes de checar audiência. Primeiro contato sem ouvinte legítimo pode não emitir introdução ao chegar alguém; ACTIVE preserva fonte e não reavalia audiência exceto falas pendentes. Definir se uma primeira descoberta privada deve ser contada. Testar entrada/saída, proximidade, linha de visão e segurança.
2. nearest() examina até 32 jukeboxes elegíveis na ordem das BEs dos chunks; a 33ª encerra busca. Não há garantia de melhor custo global em concentração extrema. Não há limite explícito de BEs visitadas se inelegíveis. Verificar relevância de desempenho com carga representativa antes de alterar.
3. validSource() detecta replay por queda estrita do relógio e identidade do BE/key; um replay da mesma faixa no mesmo instante pode ser indistinguível. Comprovar em teste real antes de mexer.
4. calm() reavalia ameaça social a cada 5 ticks durante ACTIVE/approach; teste de ameaça aos 15 ticks não mede latência instantânea nem descobrimento orgânico ou recarga de chunk/servidor real. Não reduzir segurança ou promover patch com base em hipótese.
5. O teste de reload usa NBT/reinstância, não integração longa em mundos antigos. A dança coletiva e variações por humor/luto não foram concluídas nesta edição.

A C104-Cadência está sendo desenvolvida em outro chat a pedido do Nick; esta auditoria não altera seu código, não repete o trabalho. Não há aprovação estética implícita.
