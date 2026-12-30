# VillageMind C99 — experimento isolado de alocação na navegação

Módulo Fabric opcional, limitado ao Minecraft 26.4.1 e VillageMind 0.14.99-regente-redesign.1. O JAR original fica intacto (SHA-256 bc46e8dc83c9d5984937f48285f6f20f0fbd67aa352afdf8cde6cb323524db8b). Remova somente o JAR opcional para voltar à base. Nenhuma mudança em saves, IA, física, intervalos ou classificação de blocos. Não é uma release integrada.

A alteração substitui exclusivamente a chamada PathType.values() dentro de WalkNodeEvaluator.getPathTypeFromState(BlockGetter,BlockPos) por array privado e imutável por convenção, lido no laço existente. O método original não altera nem retorna o array. A ordem de enumeração e a API pública permanecem idênticas. `require=1`, `expect=1`, `allow=1`, Mixin obrigatório; falha de aplicação não deve passar silenciosamente. A compatibilidade com outros mods que transformem o mesmo método ainda não foi testada. Nenhum cache de posições, blocos ou caminhos.

Validação nativa, JDK25, Fabric, C99 exato:
- RED inicial: teste de contrato ausente falhou como esperado; 38.268 estados classificados em 1.510 blocos; controles passaram. Exit 1.
- RED-v2: classificação ampliada passou, corredor falhou por falta de estado inicial grounded do animal no fixture. Exit 2. Falha preservada.
- RED-v3: setOnGround(true) apenas no fixture, corredor real em 4 etapas [true,false,true,true] PASS; único RED esperado, contrato ausente. Exit 1.
- GREEN: 4/4 testes nativos PASS incluindo controle vanilla. Exit 0. Digest de classificação idêntico a RED-v3: bb6843f22d890f72742acf76c1efb906685185e040feb6dd62c5d7fc399ed690. Inclui estados válidos do registro por proxy de BlockGetter, alterações reais de portas, portões, água/lava e bloco waterlogged. Caminho real do navegador de ovelha abre, bloqueia, reabre e atravessa portão aberto. API pública values() preserva cópia defensiva. Cache privado, estável, 27 elementos.
- Verificação de bytecode transformado: hook presente no local exato, sem redistribuir classes vanilla. Veja `proofs/hook.txt`.

Compilação original: DevKit C99 verificado, comando `python3 kit/setup.py compile dev overlay/src overlay/classes`, seguido por `dev/deps/jdk25/bin/jar cf navcache.jar -C overlay/classes . -C overlay/res .`. QA análogo com `qa/src`, `qa/classes-v3`, `qa/res`; execute `bash run-qa.sh red-v3 true` ou `bash run-qa.sh green true "$PWD/navcache.jar"` em diretórios novos. O relatório do benchmark separado deve estabelecer o efeito em desempenho; esses testes provam equivalência funcional no cenário, não um ganho de FPS/TPS.
