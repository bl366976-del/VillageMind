# Élyon Vesper • parecer independente da C106 antes da reconstrução

**Reprovada para promoção artística.** A principal falha mensurável é o espaço que o instrumento ocupa. A caixa do alaúde divide volume com a manga durante a execução e com a capa quando está guardada. A apresentação corta entre essas duas posições. A mão de digitação mostra apenas um ataque por vez, mesmo com várias cordas simultâneas na partitura. São problemas distintos de modelagem, contato, transição e interpretação musical. Recolorir a malha deixaria todos em aberto.

Revisão técnica em 2 de janeiro de 2027. A análise usa o [instantâneo C106](https://github.com/bl366976-del/VillageMind/tree/fe9cfdd488ad8485c0603383b3837046406f0246/candidates/c106-elyon), a imagem conceitual apresentada pelo criador, os dois MP4 rejeitados e os testes arquivados. O JAR C106 tem SHA-256 `e71e510b3d64b3b5ce0609cd2592899a826de38eb1e2f1131e37eb64a3083239`. As referências de linhas aqui e no CSV correspondem exclusivamente aos fontes daquela revisão. C107 exige reteste e decisão próprios.

Apliquei os estudos da [Academy do VillageMind, revisão ff2ee400](https://github.com/bl366976-del/VillageMind/tree/ff2ee40099ee730a816183b430203cf379c338ce/docs/academy), em especial os capítulos 03 e 05 e a fiscalização de AAA/QA. A lição do estudo RED/GREEN do Pip R2 é manter a mesma condição de teste, medir a causa na geometria exportada, conservar a falha anterior como controle e separar a decisão estética do funcionamento binário. O histórico desse estudo alerta para uma regressão SolarCarry que não aparece entre os nomes dos 70 testes do relatório C106. Essa regressão requer seu próprio cenário.

## 1. Vídeos completos

FFmpeg decodificou todos os quadros e os canais de áudio dos dois MP4. [Métricas e hashes](C106-metricas.json) e linhas por quadro da [cena principal](C106-Minecraft.csv) e do [recital](C106-Recital.csv). A inspeção visual usa mosaicos de um quadro por segundo em ordem de leitura, começando perto de 0,5 s. Os dois últimos espaços em preto no mosaico do recital são células vazias. A inspeção visual é amostral.

| Arquivo | Quadros MP4 | Imagens de origem representadas | Maior repetição da mesma origem | Áudio útil por canal em 48 kHz | Pico decodificado |
|---|---:|---:|---:|---:|---:|
| [Minecraft](C106-Minecraft.jpg) | 967 | 605 | 7 quadros a partir de 25,33 s | 1.547.184 amostras | −6,35 dBFS |
| [Recital](C106-Recital.jpg) | 420 | 90 | 9 quadros a partir de 9,47 s | 672.000 amostras | −6,73 dBFS |

A montagem usa a imagem de tempo mais próximo de cada quadro de saída a 30 fps. Reproduzi a seleção com os carimbos dos PNGs originais, o início de cada WAV e a mesma regra de desempate do editor. As contagens são de índices de origem. Não inferi igualdade pelo aspecto de imagens comprimidas. A tomada principal gravou 626 PNGs, dos quais 605 entram no filme. O recital cobre só os primeiros 14 s de execução musical da tomada 2. A análise confirma a duração e os níveis elétricos das duas mixagens. Faltam audição crítica, ensaio de percepção vocal e medição de latência física.

| Momento aproximado no MP4 | Falha ou limite | Causa identificada | Reteste exigido |
|---|---|---|---|
| Recital, 0–14 s | A cabeça e a mão se movem. O torso, as pernas e o acompanhamento gestual variam pouco. | ElyonModel 194–217 usa um padrão por dez faixas. ElyonClient 108–113 descarta os demais ataques simultâneos para a pose. | Alternar nota, acorde, arpejo e silêncio. Verificar dedo e contato na mesma fase acústica em três ângulos. |
| Principal, 5,77–8,8 s | O alaúde aparece nas costas abruptamente. A câmera mostra quase só o topo do cabelo em duas reverências. | ElyonModel 194–225 troca Z de −4,35 para 4,89 e Y para π sem passagem. Elyon.java 119 e ElyonMind 174–177 emitem duas vezes a reverência. A calota quase plana vem de build_rig.py 72–74. | Interromper aos 10%, 50% e 90% do gesto. Gravar cabeça e instrumento de frente, por trás e de perfil sem mover a câmera. |
| Principal, 9,03–11,75 s | A coxa fica visível em meio às pregas perto de 10,5 s. | A rotação dos painéis acompanha o passo por valores prefixados. A dobra da perna, a largura da manga e a colisão do tecido não são resolvidas em conjunto. O teste geométrico confirma sobreposição para a dança. | Elevar cada joelho e girar. Confrontar limites numéricos e vídeo, separando o vão natural da saia de penetração. |
| Principal, 11,75–19,54 s | Partículas claras persistem no encontro com Pip. | Magic usa uma emissão em anel e partículas do jogo. O efeito de proteção ainda está ativo quando a próxima cena começa. | Verificar origem, raio e término sob duas distâncias, inclusive sem efeitos adicionais. |
| Principal, 19,54–24,84 s | Borda do jogador no plano aberto e pouca leitura facial do bardo. | A câmera do auxiliar ClientSolarDemo se move perto do avatar. Ao mudar para o plano próximo, corta o Regente. | Conferir o caminho completo e a legibilidade em câmera comum com os três personagens livres. |
| Principal, 24,84 s até o fim | Pouco mais de sete segundos com IA normal liberada. | ClientSolarDemo aciona eventos isolados e libera a IA somente no fim, por 85 ticks agendados. | Observar a vila por múltiplos dias, sem roteiro de ações. Registrar estímulo, decisão, execução e consequência. |

## 2. Geometria exportada

O teste [GeometryReview.java](GeometryReview.java) executa a classe de pose do JAR com o cliente do Minecraft no classpath. Os estados são artificiais, independentes do estágio do vídeo. Há sete gestos de 156 amostras a 60 Hz. A execução musical varre posições controladas de corda e traste. O ensaio lê vértices UV de ModelPart e usa as matrizes reais de PoseStack em coordenadas do modelo, 16 unidades por bloco. O verificador visita 484 cuboides, 2.904 faces, nenhuma UV degenerada. Com os atlas C106 de 512 × 512, a densidade fica entre 1,9998 e 2,0002 texels por unidade. Em 1.708 faces há ao menos uma aresta menor que um texel. Isso sinaliza detalhe suscetível a sumir em distância. Não certifica falha de textura.

A triagem usa limites alinhados aos eixos e depois o teste de eixos separadores para as caixas transformadas. A cada amostra registra o maior dos menores deslocamentos de separação entre pares de cubos. Os valores são em **unidades geométricas de modelo**, não pixels de tela. O limiar exploratório de 0,25 segue o estudo 05. [Resultado completo](geometry-C106.txt).

| Par e estado | Amostras acima de 0,25 | Máximo | Encaminhamento |
|---|---:|---:|---|
| Caixa e capa em repouso | 156/156 | 1,9051 | Reposicionar o encaixe e conferir a cauda da capa com o corpo inclinado. |
| Caixa e antebraço durante execução | 156/156 | 3,2912 | Recalcular a trajetória do cotovelo em relação ao tampo. Preservar a pegada e testar a manga separadamente. |
| Coxa e painel frontal na dança | 127/156 | 0,5336 | Acoplar a abertura da prega à posição da coxa, sem eliminar o forro. |
| Mão e mecha ao ajeitar cabelo | 142/156 | 1,2329 | O toque é intencional. Conferir se a palma invade o volume do crânio antes de liberar o contato. |

O valor da caixa identifica um candidato a falha geométrica. Cubos internos também são medidos. O ensaio não mede a superfície visível ponto a ponto nem varre o espaço entre amostras. A pose de ensaio pode diferir da captura de gameplay. O pé mais baixo na dança varia entre Y 23,5115 e 24,1035 em torno do chão local 24. Isso não prova apoio no terreno nem ausência de deslizamento.

## 3. Instrumento, voz e decisão

Conferi todos os eventos do alaúde nas 100 partituras contra os 100 mapas de ataque. As tuplas de início, corda, traste e intensidade coincidem. Entre 16.840 ataques, 261 são adicionais no mesmo milissegundo e 5.253 têm início a menos de 1/30 s do anterior na mesma peça. As duas contagens se sobrepõem. Há 14.755 ataques com pelo menos uma pressão anterior ainda ativa segundo gate_ms e até quatro cordas simultâneas. Todas as peças têm sobreposição. [Contagem por faixa](C106-acordes.csv). O problema vem de uma única tupla de pose, mesmo quando várias notas permanecem pressionadas. O reteste deve registrar dedos por corda, com início, sustentação e soltura, e o cursor do áudio no mesmo registro.

O cliente varia altura, intervalo e amostra conforme UUID, humor e tempo. O bardo usa taxa-base fixa e as mesmas famílias de amostras dos demais. A mandíbula usa uma senoide por sílaba com duração prefixada. Uma assinatura numérica pode colidir e não comprova reconhecimento. O áudio da apresentação começa só quando o pacote é observado nos primeiros 30 ticks e a distância é inferior a 30 blocos. O teste de entrada tardia deve verificar silêncio indevido ou reinício fora da fase da música.

O servidor consulta perigo, chuva, instrumentos, outros personagens e público. O núcleo seleciona intenções por relações, afetos, cansaço e traços. O adaptador procura a casa para descanso e chuva. A intenção de fuga em si dispara um gesto. A concretização da fuga depende também do cérebro de base. A rotina de encontros com Pip e o Regente exige ao menos um jogador próximo elegível como ouvinte. É necessário testar a vila sem plateia, viagens e a aprendizagem pelo resultado da própria escolha.

## 4. Fiscalização e reprodução

O [catálogo revisado](C106-300-gestos.csv) preserva os 300 grupos originais e a coluna de cobertura declarada. A inspeção reclassifica o gesto de fuga como incompleto e a reverência da conversa, o encaixe do instrumento e os acordes como defeituosos. Há 27 bases funcionais, 147 incompletas, 123 inexistentes e três defeituosas. Uma base funcional só indica um gesto identificável no código. Não há aceite visual final. A [matriz de requisitos](MATRIZ.md) contém as demais condições, as 18 áreas e os testes.

Para reproduzir o processamento dos MP4 e partituras, use Python 3.11 ou 3.12, NumPy e FFmpeg com ffprobe. Informe a pasta que contém os dois vídeos originais e VillageMind-C106-Fontes.zip. Os tempos de origem necessários foram preservados neste diretório. Para rever geometria, extraia o pacote de fontes, prepare VillageMind-Dev pelo guia da C106, copie o diretório audit para a raiz e forneça o JAR da revisão exata.

```bash
python audit/auditar106.py pasta-dos-artefatos-C106
bash audit/geometry.sh caminho/para/villagemind-0.15.6-vesper.1.jar
```

O verificador não baixa dados, não altera o mod, não inicializa um mundo e não aprova resultados automaticamente. Qualquer mudança na estrutura da pose, tamanho do atlas ou nomes de grupos deve ser registrada no novo ensaio. A comparação exige as mesmas condições, a falha anterior preservada e novo parecer.
