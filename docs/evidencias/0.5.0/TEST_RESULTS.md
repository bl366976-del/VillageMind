# Testes da versão 0.5.0 · 19 de dezembro de 2026

## Produto e ambiente

O Gradle Wrapper 9.8.0 compilou o mod em Linux com Azul Zulu JDK 25.0.5.1. O caminho de servidor usa server.gradle e artefatos com hashes em tools/artifacts.json. A suíte executou Minecraft Java 26.4.1 no Fabric Loader 0.20.1 com Fabric API 0.169.5+26.4.1. A distribuição do Gradle estava em cache. Os arquivos de evidência desta versão estão exclusivamente em docs/evidencias/0.5.0.

| Verificação | Resultado | Evidência |
|---|---|---|
| Pré-requisitos Python | 5 de 5 | python.txt |
| Gradle e código de domínio | 22 verificações herdadas e 72 complementares passaram | release.txt |
| Servidor Fabric | 45 de 45 em cada uma de três rodadas | write-1.xml a write-3.xml |
| Persistência entre JVMs | 1 de 1 por rodada | read-1.xml a read-3.xml |
| População | As duas JVMs atingiram os critérios de população e atualizações | baseline.xml e withmod.xml |
| Estoque compartilhado | Conferência a cada cinco ticks | traffic.xml e soak.xml |

## O que os ensaios verificam

- **Corte e entrega**. O cenário começa sem toras nos três inventários. A cena marca o centro da área de teste e equipa o aldeão com machado de ferro. O pedido passa pela seleção e pelo comando. Para aprovar, o aldeão precisa se deslocar mais de três blocos, cortar as 64 toras do perímetro, preservar uma tora externa, gastar 64 pontos do machado, entregar exatamente 64, limpar a ordem e registrar um trabalho. A marca inicial e a ferramenta são preparadas pelo teste.
- **Falha reproduzida e correção**. A investigação anterior registrou itens inalcançáveis. O diagnóstico encontrou queda por bordas. A primeira correção ainda deixou uma tora de pé em uma execução, arquivada em diagnostico-antes-da-espiral.xml. O corte agora percorre colunas em espiral, preserva a posição do item e usa um limite persistente de novas tentativas. Os testes logClearance e retryBudget cobrem a quina e a fila. Uma montagem inicial do teste de quina obstruía a visão e foi corrigida.
- **Serraria**. A suíte monta a receita da estação, verifica o saque com machado e executa o evento de listagem do criativo e busca. Com 17 toras, o pedido de 64 tábuas deixa uma tora no barril e a mochila vazia. Outro teste salva e recarrega a ordem depois de quatro das oito tábuas. Há casos de mochila cheia, remoção da bancada e proprietário incorreto.
- **Persistência**. Uma JVM grava o NBT de um aldeão. Outra cria a entidade e carrega o arquivo. O teste confere confiança 37, lembrança do trabalho, proteção da base, quatro pedras e duas unidades já entregues. A retomada específica da serraria é testada na mesma JVM.
- **Regressões**. A suíte também cobre movimento, estoque, plantio, colheita, ferramentas, obra, reparo, pausa, cancelamento, recusa, família, contato social e painel. Parte dos testes chama diretamente as etapas, com participantes simulados.
- **Ferramentas**. Uma execução de diagnóstico concorrente encontrou leitura incompleta de biblioteca. A extração passou a gravar em arquivo temporário e só substitui o destino após terminar. As rodadas de distribuição foram executadas sequencialmente.

## Integridade do JAR

O arquivo foi aberto como ZIP, teve o CRC conferido e contém 41 classes Java 25, dois Mixins declarados, 12 chaves correspondentes nos dois idiomas, três PNGs 16 × 16, modelos, bloco, item, receita, saque, etiqueta de ferramenta e licença. O binário foi comparado byte a byte com as cópias usadas nos ensaios com o mod. A lista completa está em jar.txt.

SHA-256 de villagemind-0.5.0.jar

```text
e3bc39d5de52e89ac872ca706af4ccd94d401821d5d4fe5c82b2070ab673adaa
```

## Reprodução

Na raiz do projeto com JAVA_HOME configurado, use Python 3.11 ou posterior e execute

```sh
python3 -m unittest discover -s tools -v
python3 tools/verify.py --repeat 3 --benchmark --soak
```

Nesta entrega a fase longa foi iniciada separadamente pelo mesmo lançador sobre o JAR já compilado. A primeira execução depende de acesso às distribuições oficiais. O comando executa o build com Gradle e as JVMs de GameTest. O cliente Loom, a conta multijogador, mods externos, provedores de linguagem, FPS e estabilidade em uso contínuo num mundo real precisam de validação própria.
