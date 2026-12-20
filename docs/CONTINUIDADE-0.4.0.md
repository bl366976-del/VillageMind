# Continuidade do VillageMind

## Estado recuperado em 19/12/2026

- Base: VillageMind 0.4.0, alvo Minecraft Java 26.4.1, JDK 25, Fabric Loader 0.20.1 e Fabric API 0.169.5+26.4.1.
- Código, arquitetura e validação anterior estão no ZIP original. Preserve o MIT e não inclua dependências baixadas, mundos privados ou credenciais no Git.
- O JAR do ZIP é idêntico ao publicado separadamente. Os relatórios arquivados contêm 36 casos de GameTest sem falhas em cada execução funcional e um teste de leitura após reinício. Isso é evidência anterior; não é uma execução nova.
- Esta revisão acrescenta detecção antecipada do JDK 25 em `tools/verify.py`, antes de baixar dependências. Gradle e Fabric recebem a mesma instalação. A interface e o código dos aldeões não mudaram.

## Onde manter o progresso

- Arquitetura, decisões e compatibilidade: [ENGENHARIA.md](ENGENHARIA.md).
- Relatórios, cobertura e limitações da 0.4.0: [VALIDACAO.md](VALIDACAO-0.4.0.md) e `evidencias/`.
- Tarefas e erros conhecidos: este arquivo, atualizado a cada revisão. Inclua comando, versão, resultado e caminho de log de cada nova validação.

## Próximos incrementos

1. Usar um repositório GitHub privado do Nick com escrita confirmada. Se já houver histórico, comparar a origem antes de importar; não sobrescrever a branch padrão. Revisões vão em uma branch de trabalho. O checkpoint local não é um push.
2. Automatizar, no servidor de teste, o pedido “pegue 64 toras de carvalho” começando sem estoque de toras: medir os blocos de madeira removidos, o saldo nos inventários, a entrega de exatamente 64 e o encerramento da fila. O teste anterior de entrega com 71 toras em barril e o teste de corte de uma tora são separados. Não se deve tratá-los como prova do fluxo completo.
3. Rodar o cliente gráfico Fabric 26.4.1 num mundo descartável, testar o diálogo nativo e capturar o percurso real do aldeão. O vídeo ilustrado não é uma captura do mod. Revalidar em cópia de um mundo após reiniciar.
4. Reproduzir a compilação com Fabric Loom 1.19.7. A evidência anterior compilou pela rota `server.gradle`; não comprova que Loom funciona neste ambiente.

## Validação rápida da ferramenta

```sh
python3 -m unittest discover -s tools -p 'test_verify.py' -v
python3 tools/verify.py
```

O primeiro comando não baixa nada e testa a ferramenta, não o jogo. O segundo precisa de JDK 25 e das dependências fixadas. Só declarar GameTest aprovado após o relatório da execução atual; diferenciar servidor, cliente gráfico e simulação.

## Revalidação de 19/12/2026

- JDK Microsoft OpenJDK 25.0.5.1 e Gradle 9.8.0, com arquivos comparados aos checksums dos fornecedores. O download iniciado pela JVM do Wrapper não tinha rota de rede. Usei o binário Gradle local validado com `python3 tools/verify.py --gradle /caminho/do/gradle`; a rota foi `server.gradle`, não Loom.
- 5 testes Python da nova checagem aprovados, 87 verificações Java aprovadas, 36 GameTests no servidor Fabric e 1 teste adicional de leitura em uma segunda inicialização. Consulte [a evidência desta execução](evidencias/revalidacao-2026-12-19/).
- O JAR recompilado é idêntico, byte a byte, ao JAR original da 0.4.0. Não há mudanças de jogabilidade. A captura no cliente, benchmark e a cadeia de 64 toras sem estoque inicial não foram executados nesta rodada.

## Incremento: corte e entrega de 64 toras

O cenário `harvestToDelivery` parte de um barril vazio e de inventários sem toras. O jogador simulado usa a seleção e o comando públicos do mod. O aldeão percorre o ambiente, corta 64 blocos na área autorizada, desgasta o machado em 64 pontos e deposita exatamente 64 toras no inventário do jogador. O teste exige o encerramento bem-sucedido e a preservação da tora fora da área. As árvores da arena são uma disposição artificial de teste, não uma amostra de todos os terrenos.

Na primeira execução sem correção, o aldeão entregou 5 toras, cortou 6 e interrompeu o trabalho por não alcançar a peça que caiu. A instrumentação de diagnóstico, depois removida, observou falta de linha de visão ao item. A correção se limita ao corte de madeira: o item nasce na lateral exposta do bloco cortado, sem impulso lateral inicial. Continua sendo uma entidade física sujeita à gravidade, permissões, visibilidade, distância e espaço de inventário. Sem teleporte nem geração direta no inventário. Não houve mudança em minérios, horta, texturas ou regra de autorização.

A validação é em servidor Fabric; não é captura de cliente nem teste de compatibilidade com todos os mundos. Continua pendente validar percursos com alturas, folhas, obstáculos e variações de terreno, além da rodada separada de revisão/otimização. Mantenha a cópia do mundo antes de instalar qualquer compilação de teste. Não faça alegação de FPS ou TPS a partir desse ensaio funcional.

**Resultado da tentativa, não aprovada para uso.** Na primeira rodada da alteração experimental: 37/37 GameTests no servidor, mais 1/1 após reinício. Em arena nova, o cenário de 64 falhou depois de 12 entregas, com a mesma mensagem de item inacessível; os outros 36 passaram. Portanto a posição/velocidade do item não resolve o problema de forma confiável. Status do caso de 64: vermelho e reproduzível. Veja os três XMLs correspondentes em `docs/evidencias/corte64-2026-12-19/`. Somente o código experimental vai neste checkpoint; nenhum JAR experimental é apresentado como atualização. O JAR arquivado em `dist/` continua sendo o original.

Próximo trabalho: registrar a posição final do item, as colisões e os caminhos candidatos no caso que falha. Investigar uma abordagem física por um ponto de coleta cujo alcance e linha de visão coincidam com os critérios de `Work.pickup`, inclusive a alternativa de ponto central quando só ela estiver visível. Não dar itens diretamente, não remover os limites de autorização e não ocultar o caso da suíte. Exigir ao menos três execuções em arenas novas, 64 entregas e os testes anteriores passando, antes de recomendar o JAR.
