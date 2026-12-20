# Continuidade do VillageMind

## Estado recuperado em 19/12/2026

- Base: VillageMind 0.4.0, alvo Minecraft Java 26.4.1, JDK 25, Fabric Loader 0.20.1 e Fabric API 0.169.5+26.4.1.
- Código, arquitetura e validação anterior estão no ZIP original. Preserve o MIT e não inclua dependências baixadas, mundos privados ou credenciais no Git.
- O JAR do ZIP é idêntico ao publicado separadamente. Os relatórios arquivados contêm 36 casos de GameTest sem falhas em cada execução funcional e um teste de leitura após reinício. Isso é evidência anterior; não é uma execução nova.
- Esta revisão acrescenta detecção antecipada do JDK 25 em `tools/verify.py`, antes de baixar dependências. Gradle e Fabric recebem a mesma instalação. A interface e o código dos aldeões não mudaram.

## Onde manter o progresso

- Arquitetura, decisões e compatibilidade: [ENGENHARIA.md](ENGENHARIA.md).
- Relatórios, cobertura e limitações da 0.4.0: [VALIDACAO.md](VALIDACAO.md) e `evidencias/`.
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
