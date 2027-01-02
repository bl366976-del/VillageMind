# VillageMind · Élyon Vesper · fontes C106

O pacote traz o incremento completo da C106, incluindo o Java do cliente e servidor, os atlas, a cena editável, o modelo, a lógica, os textos, as partituras, os MIDIs, o banco de timbres e os testes. A compilação utiliza a C105 binária preservada. O histórico anterior continua no [repositório da C105](https://github.com/bl366976-del/VillageMind/tree/615027597d80df7fa88b93b504a302f3984b5988/candidates/c105-aurora). Consulte também as fontes anteriores em VillageMind-C105-Fontes.zip nessa pasta. A versão da raiz da main não entra na compilação.

## Compilação verificada

Em uma pasta nova, extraia o pacote e use Linux x86-64 com Bash, curl, tar e Python 3.12 disponível como python. O DevKit baixa JDK 25, Minecraft e dependências com verificação de integridade. Use com uma instalação licenciada do Minecraft. Dependências de desenvolvimento não acompanham o ZIP.

```bash
mkdir -p VillageMind-Dev
python runtime.py
python download/baixar.py
python extrair.py villagemind-0.15.6-vesper.1.jar
bash release.sh
cmp villagemind-0.15.6-vesper.1.jar out/villagemind-0.15.6-vesper.1.jar
```

O instalador do runtime exige que VillageMind-Dev/deps ainda não exista. Se já dispõe das dependências exatas, pule as duas primeiras linhas. Use o nome de um arquivo já obtido no lugar da etapa de download, se preferir. O extrator verifica 100 hashes de faixas e o da base binária recuperada em cinco partes. Ele preserva os arquivos locais que já coincidem e recusa conflito. Não desative as asserções de Python. O montador incorpora apenas entradas de produção e confere as 5.742 entradas anteriores. O aviso de API descontinuada no javac ainda precisa de revisão. Gradle, GeckoLib e Blockbench não são requisitos desta implementação. O desenho usa ModelPart, Fabric e transformação por código.

## Testes

```bash
source ./env
J="$PWD/out/villagemind-0.15.6-vesper.1.jar"
bash mind/verify.sh "$DEV/deps/client.jar"
bash qa/extended.sh "$J" novaSuite
python qa/measure.py
(cd art && bash check.sh && bash qa.sh)
bash qa/capture/build.sh "$J"
VM_SCENES=BARD bash qa/capture/run.sh "$J" novaCena > novaCena.log 2>&1
```

Escolha diretórios novos para cada execução. A suíte ampliada busca duas dependências históricas validadas pelo manifesto em kit/. A captura precisa de Linux com Mesa, SDL e OpenAL compatíveis com renderização por software. O índice de áudio vanilla do ensaio é vazio. O trecho inicial usa o bardo em posição fixa e comandos, com IA normal liberada no final. O auxiliar de captura e os testes não vão para a pasta mods de produção.

A pasta evidence contém o XML do servidor, o resultado da compilação e os recortes dos registros correspondentes aos vídeos. O conjunto de carimbos necessário ao relatório fica em qa/timings.json. O script qa/filmes_elyon.py documenta os cortes e o alinhamento das tomadas originais, com verificação dos WAVs. Os PNGs e WAVs brutos não estão neste pacote. Uma nova gravação requer novas medições e atualização dos parâmetros do editor. A câmera do recital está em qa/take2.java.txt. A da sequência principal está em qa/capture/src.

## Arquivos de trabalho

- art/ARTE.md, art/REVISAO.md e art/catalogo-animacoes.csv detalham a geometria, as poses e o que ainda falta. A cena Blender tem duas poses de estudo. O movimento no jogo é calculado em Java.
- mind/README.md documenta as regras de memória e os limites das integrações. O arquivo src/dev/villagemind/elyon/Elyon.java conecta os eventos reais ao módulo.
- music/LEIA-ME.md explica como regenerar as faixas. O comando extrair.py recupera os OGG exatos publicados, sem os duplicar neste ZIP. A referência sonora curta Elyon-Seis-Temas.mp3 e a imagem Elyon-Review.png estão na pasta pública da candidata. As sílabas e efeitos estão em resources/assets/villagemind/sounds/elyon.
- O código de apresentação e as vozes de Élyon são próprios deste incremento. A síntese é local, sem amostras comerciais. A referência visual foi fornecida pelo criador do projeto. O metadado herdado do mod indica MIT. Ver também c100/CREDITS.md para a atribuição da voz sintética anterior do Regente. As ferramentas, o jogo, suas gravações musicais e marcas continuam sob seus respectivos termos. Não foram incorporadas músicas oficiais do Minecraft. Os direitos da imagem de referência, da produção anterior e a anterioridade de cada melodia não receberam auditoria jurídica independente.
