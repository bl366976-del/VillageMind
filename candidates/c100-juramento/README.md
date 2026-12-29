# VillageMind C100 • O Juramento do Sol

**Candidata 0.15.0-juramento.1** para Minecraft Java 26.4.1 com Fabric, Fabric API e Java 25.

[Baixar o montador do JAR](VillageMind-C100-Baixar.zip) · [Fontes e testes](VillageMind-C100-Fontes.zip) · [Storyboard e comparação](Storyboard.md) · [Falas e visemas](Falas-e-visemas.md) · [Manifesto do jogo](C100-manifest.json)

![O Juramento do Sol no cliente Fabric](Storyboard.jpg)

## Instalação

1. Extraia VillageMind-C100-Baixar.zip. Abra Montar-C100.html em um navegador atualizado, busque as cinco partes e salve o JAR verificado. A montagem usa cerca de 30,4 MB de download. Como alternativa, execute `python3 baixar.py` com curl instalado. O pacote inclui também Baixar.cmd e Baixar.ps1 para Windows.
2. Faça uma cópia do mundo. Deixe somente `villagemind-0.15.0-juramento.1.jar` como versão do VillageMind na pasta mods. Mantenha as dependências. As partes .bin e as ferramentas de teste ficam fora da pasta mods.
3. Para começar, agache-se e use uma mesa de ferraria com quatro blocos de ouro na mão principal e um machado de ouro na outra. Deixe piso plano e espaço livre pelo menos quatro blocos adiante. Os materiais são consumidos. Em dificuldade normal e com saque de criaturas ativado, uma morte legítima do guardião pode iniciar a sucessão.
4. Aguarde o juramento e interaja de mão vazia. Experimente uma jukebox visível a até dez blocos. Para a primeira descoberta, fique a até oito blocos do Regente. Para a coroa, ofereça um elmo de ouro com Maldição do Vínculo em paz e agachado. A confiança adquirida altera o desfecho.

O pacote de fontes contém os guias de jogo e reprodução. Para reduzir a carga gráfica, experimente os argumentos Java `-Dvillagemind.solar.effects=1` e `-Dvillagemind.solar.reduceFlashes=true`.

## Capturas do cliente

| Vídeo | Duração | Média de quadros nativos por segundo | Ação observada |
|---|---:|---:|---|
| [Juramento](C100-Juramento.mp4) | 94,38 s | 15,79 | Queda do javali, escolha do machado, levitação, armadura, face e juramento de 73,6 segundos |
| [Descoberta musical](C100-Musica.mp4) | 34,38 s | 15,33 | Jukebox, primeira conversa e dança com A aldeia que respira |
| [Poderes e trégua](C100-Poderes.mp4) | 22,54 s | 18,70 | Lança, investida, guarda do eclipse, círculo de proteção, onda divina e clemência |
| [Coroa](C100-Coroa.mp4) | 25,25 s | 16,91 | Tentação, resistência, corrupção temporária e recuperação |
| [Despedida](C100-Despedida.mp4) | 72,83 s | 15,63 | Epílogo do vencedor e materialização de uma espada |
| [Espada e manto](C100-Espada.mp4) | 6,42 s | 11,54 | Ataque com a recompensa e ativação da proteção |

O cliente gravou os quadros em 768 × 432 por renderização em software. Os vídeos são ensaios dirigidos. O teste controla posição, vida, câmera e preparação dos atores. Cada poder usa uma situação própria. A coleta ocorreu entre tomadas e está registrada na telemetria. O áudio vem do OpenAL durante o jogo. Não foi acrescentada música na edição. A exportação H.264 e AAC usa 24 fps com repetição de quadros reais. O juramento segue o relógio de animação da fala para compensar o atraso da máquina de captura. Não atingimos a meta de 30 a 60 fps nativos. Os arquivos solar-video.json, cinema-video.json e arma-video.json separam os tempos nativos dos tempos exportados. Na correlação, valores baixos ou instantes discrepantes entre variantes não são confirmações de sincronismo.

## O que foi verificado

- O comando `python3 setup.py setup VillageMind-Dev --history` recuperou a base completa e oito arquivos históricos. A compilação usa diretamente o JAR C99 de SHA-256 `bc46e8dc83c9d5984937f48285f6f20f0fbd67aa352afdf8cde6cb323524db8b`. A versão antiga de main não foi usada como base do jogo.
- Das 5.575 entradas anteriores, 5.545 ficaram byte a byte iguais e 30 foram atualizadas. Foram adicionadas 128. O índice de mudanças e os relatórios acompanham os fontes. Preservar entradas não comprova todos os comportamentos antigos em qualquer mundo.
- O JAR final tem 30.397.549 bytes e SHA-256 `fc026dea60faffb58adab004fa4b282c9058790ef171784ba195e42351737b11`. As cinco partes estão fixadas no commit 4972ed602ed5aa32a8ae0280fb5d1535b0b23bb0. A reconstrução em Python e a recompilação reproduziram o mesmo arquivo. O teste com uma parte adulterada falhou como esperado. O Chromium montou o mesmo JAR com requisições encaminhadas por curl devido ao certificado do proxy de teste. Os scripts do Windows não foram executados.
- O servidor Fabric concluiu 53 de 53 casos obrigatórios com código de saída zero. Foram 16 de narrativa e música, 13 da espada, 12 de combate, 8 de defesa, 3 de resgate e 1 controle nativo. O teste da coroa passou a aguardar o fim da fala. O cenário de troca de alvo foi estabilizado para impedir que a IA mudasse de vítima antes do golpe. O modo de proteção foi adaptado à nova regra de proteger também o jogador pacífico que não testemunhou a queda. Os testes anteriores seguem disponíveis no DevKit.
- A jukebox foi testada no servidor com 23 discos do Minecraft e dois do VillageMind. Só um foi filmado. A validação do cliente abrangeu 3.031 poses, 26 coreografias incluindo a genérica, 9.621 amostras de efeitos e 1.092 poses de montagem para 232 cubos. Não equivale a uma revisão artística de cada quadro.
- O cliente registrou uma única espada, coleta legítima, alvo com 12,128 de vida após o ataque, carga em 70 e depois em 30 com o manto. Resistência e resistência ao fogo atingiram 99 ticks no teste. Os três processos de demonstração registraram C71_ALL_PASS, nome histórico do teste do cliente.

## Produção e limites

A geometria, o rig, a animação e os efeitos são editáveis em Java. A C100 preserva as texturas-base da C99. A partitura original O sol sobre a bigorna tem cinco peças e 24 efeitos. As 70 novas falas PT-BR foram sintetizadas com Piper e o modelo pt_BR-edresson-medium de Edresson Casanova. Consulte os créditos no pacote de fontes, o [corpus](https://github.com/Edresson/TTS-Portuguese-Corpus) e a [licença CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). O arquivo producao/VillageMind-C100-Falas.zip registra uma etapa intermediária de 66 falas. A versão completa está no JAR e nos fontes finais.

As estimativas de articulação por palavra cobrem o juramento e a frase final. Nas demais falas, a mandíbula acompanha a intensidade. A precisão fonética de 50 ms não foi atestada. Permanecem pendentes a validação de todas as ramificações em vídeo, a patrulha social completa, as relações de facções, a avaliação de rede em multiplayer externo e os testes de desempenho em hardware de jogador. As rotinas de luto, o memorial e a atuação em algumas cenas secundárias são parciais. O acabamento dos demais golens continua em etapas próprias. A versão estável foi mantida.

O [pacote de fontes](VillageMind-C100-Fontes.zip) inclui código, manifesto de mudanças, arquivos de áudio, síntese, configuração dos testes, registros de captura e relatório XML. Confira os artefatos distribuídos em [SHA256SUMS.txt](SHA256SUMS.txt).
