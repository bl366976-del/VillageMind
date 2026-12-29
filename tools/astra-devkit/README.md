# VillageMind — Kit de Desenvolvimento para Astra (C99)

Este kit resolve a recuperação da versão completa do **mod compilado** em uma nova sessão Linux x86-64 (incluindo as sessões de programação do ChatGPT). Não depende de arquivos temporários, autenticação em GitHub, Biblioteca, Gradle global, Java instalado no sistema ou credenciais.

## Começar

Em um terminal com Python 3.12+ e curl, extraia este ZIP em uma pasta e execute:

```bash
python3 setup.py setup VillageMind-Dev --history
```

O destino deve ser uma pasta nova. Reserve pelo menos 2 GiB para dependências, extrações e testes; o download total completo é de aproximadamente 440 MB. O comando instala as dependências **somente dentro do diretório de desenvolvimento**. Não requer sudo, não altera configurações do computador, não inicia o jogo automaticamente, não altera mundos reais, não aceita termos em nome do usuário e não redistribui Minecraft/JDK: baixa binários oficiais diretamente dos publicadores.

Para recuperar somente o JAR completo, texturas, recursos, fontes incrementais recentes e provas sem o runtime:

```bash
python3 setup.py setup VillageMind-Dev --mod-only
```

A opção `--history` baixa também os oito pacotes de fontes/provas C87 a C94, em snapshots separados, e gera o índice. Se precisar desse histórico depois, use `python3 setup.py history VillageMind-Dev`.

## O que aparece no destino

- `delivery/villagemind-0.14.99-regente-redesign.1.jar`: o JAR COMPLETO, 24.989.641 bytes, SHA-256 `bc46e8dc83c9d5984937f48285f6f20f0fbd67aa352afdf8cde6cb323524db8b`. Não é somente o Golem de ouro, nem o main antigo 0.7.0.
- `mod-unpacked/`: todos os arquivos do JAR, incluindo classes compiladas, assets, texturas, modelos, configurações, animações, sons e dados. O JAR original permanece imutável.
- `source-snapshots/`: fontes e provas incrementais C97, C98 e C99. `historical-source-snapshots/`: arquivos históricos C87–C94, se solicitado, com versões concorrentes preservadas separadamente. `source-index.json`: caminhos das classes disponíveis por nome qualificado.
- `deps/`: Java Temurin 25.0.5.1+2, Minecraft Java 26.4.1, Fabric Loader 0.20.1, Fabric API 0.169.5+26.4.1, bibliotecas, módulos e GameTest; todos fixados por hashes. Não enviar esses binários de terceiros ao repositório.
- `compile-smoke/`: compilação real da geometria do Regente Solar, sem modificar o JAR.
- `status.json`: hash do JAR, resultados de recuperação e do teste do compilador; não confundir com validação de novas funcionalidades.

As fontes históricas originais não formam uma única árvore Gradle completa da C99. Não finja que o índice contém todos os arquivos Java originais. O JAR tem toda a versão jogável e permite compilar incrementos contra ela. A árvore histórica do repositório e as fontes das fases C82–C86 estão em https://github.com/bl366976-del/VillageMind/tree/681bc3a4ca2795ec4ec7604d57b7fdaf747fadf8 . Leia o arquivo AGENTS.md do projeto para a regra de preservação. Use versões e diferenças verificadas; não recompile o main antigo por engano.

## Desenvolvimento e teste

Para compilar código editável selecionado contra **a C99 completa**, sem sobrescrever o mod:

```bash
python3 setup.py compile VillageMind-Dev caminho/para/SuaClasse.java classes-novas
```

O comando também aceita uma pasta de arquivos .java. Edite somente o snapshot que corresponde à funcionalidade ou uma cópia de trabalho. Para testar dentro do servidor real, use a suíte de exemplo já preservada:

```bash
python3 setup.py native-smoke VillageMind-Dev prova-nativa \
  VillageMind-Dev/source-snapshots/VillageMind-C98-Fontes-e-Provas/fontes-e-provas/lanes/wind_rescue/qa/wind-qa.jar
```

O script copia o JAR intacto e dependências para pasta isolada, executa GameTest real, gera report.xml e run.log. É um teste do servidor, não um cliente gráfico. Provisionamento de sessão gráfica depende dos recursos da sessão Astra. Não use este comando para abrir um mundo pessoal.

## Para a equipe Astra

Base C99 comprovada de 28/12/2026. Leia o pedido e as especificações mais recentes do usuário. Não substitua pela C87-sprint, C71, C87 externa perdida nem versão 0.7.0 por confusão de nomenclatura. Faça implementações em branch de candidato, preserve o JAR C99, valide e salve **fontes, modelos, texturas, animações, áudios autorizados, JAR completo e capturas reais** no GitHub antes de encerrar. O protocolo está em https://github.com/bl366976-del/VillageMind/blob/40d9f5086270f8d360b40f35a2a98e97b150fa33/AGENTS.md e a ferramenta de verificação de entrega em https://github.com/bl366976-del/VillageMind/tree/e142680ca708560848ca7c45c750cee1df9ec2f2/tools/delivery-verifier .
