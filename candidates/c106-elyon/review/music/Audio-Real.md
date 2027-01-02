# Élyon Vesper — áudio real do cliente Minecraft

**Tomada 3, recomendada para a montagem.** O primeiro quadro corresponde a aproximadamente 22,882 segundos do arquivo `take3/live.wav`. A primeira música começa em 23,052 s. Essa diferença de 170 ms entre quadro e música faz parte da gravação.

As duas tomadas executaram o mesmo JAR de produção com programas de captura diferentes. A conferência byte a byte da terceira tomada confirmou as 100 mixagens, os 100 mapas de ataque, o índice das músicas e os 44 arquivos de voz, afinação e magias. Também foram conferidos os registros de streaming das 100 peças. O teste dentro do jogo cobriu o início da peça 001 e a quinta magia.

| Medição | Tomada 2 | Tomada 3 |
|---|---:|---:|
| WAV gravado, PCM estéreo 48 kHz e 16 bits | 81,536 s | 57,483 s |
| Quadros nativos capturados | 488 | 626 |
| Duração entre primeiro e último quadro | 49,238 s | 32,205 s |
| Taxa média de captura | 9,89 fps | 19,41 fps |
| Mediana do intervalo entre quadros | 81,7 ms | 44,3 ms |
| Percentil 95 do intervalo entre quadros | 226,7 ms | 115,1 ms |
| Maior intervalo entre quadros | 522,5 ms | 286,3 ms |
| Maior pico de áudio | −6,77 dBFS | −6,36 dBFS |
| Marcador SONG estimado no WAV | 29,490 s | 22,819 s |
| Primeiro PNG estimado no WAV | 29,605 s | 22,882 s |
| Início da faixa 001 por correlação | 30,284 s | 23,052 s |
| Início da magia 5 por correlação | 56,694 s | 34,678 s |

As taxas medem os arquivos de captura em cada sessão. As duas execuções incluem tempos, condições de processamento e enquadramentos diferentes. A diferença entre elas não mede uma otimização do mod. Nenhuma delas comprova desempenho de 30 ou 60 fps no computador-alvo.

## Marcadores da tomada 3

O cruzamento de 215 carimbos monotônicos e horários do log com a criação do WAV situou SONG entre 22,81723 e 22,82048 s. O primeiro quadro ocorreu 63,116 ms após esse marcador. A precisão da associação com a imagem depende ainda do intervalo entre quadros, da latência do áudio e da gravação dos arquivos.

| Marcador | Tempo estimado no WAV | Atividade do áudio capturado |
|---|---:|---|
| SONG | 22,819 s | Faixa 001 em 23,05165 s. Correlação superior a 0,999 em duas janelas de um segundo |
| REJECT | 28,648 s | Fim do trecho musical perto de 28,680 s e resposta iniciada em 29,576 s |
| DANCE | 31,916 s | Atividade iniciada em 31,944 s |
| MAGIC | 34,636 s | Sinfonia Protetora em 34,67833 s, coeficiente de correlação de 0,99968 |
| PIP | 37,840 s | Atividade entre 38,080 e 38,744 s |
| SOLAR | 42,423 s | Atividade entre 43,184 e 44,488 s |
| AUTO | 47,718 s | Sem outro ataque acima do limiar |
| END | 55,097 s | Encerramento da captura |

Não houve amostra saturada. As janelas de atividade de voz não identificam por si só qual entidade emitiu o som. Os 2.049 avisos de eventos ausentes do namespace minecraft se repetiram na tomada 3, sem aviso equivalente de falta de som de Élyon. A ambiência padrão segue sem validação.

### Identificação da tomada 3

- WAV SHA-256 `a1f0f703455a8383a962eb6ca7f1da0f3f15580904079075cdb5bc729ac5bdcb`
- JAR de produção SHA-256 `e71e510b3d64b3b5ce0609cd2592899a826de38eb1e2f1131e37eb64a3083239`
- JAR auxiliar de captura SHA-256 `43de41e7e335cae80b2aea23b621d6c5ba20602d5254d1aac5d49d036ad9adfe`

## Apêndice da tomada 2

**A música começa em 30,284 s do WAV.** Para preservar a latência do cliente, o quadro inicial do vídeo corresponde a cerca de **29,605 s** no WAV. A diferença inclui o tempo de processamento entre o pedido do servidor e o primeiro som.

### Alinhamento dos relógios da tomada 2

A saída do motor de áudio foi gravada em `take2/live.wav`, PCM estéreo de 48 kHz, 16 bits, 3.913.728 amostras por canal e duração de 81,536 s. O arquivo cobre a inicialização do cliente e toda a tomada. O maior valor absoluto observado foi de 15.036 em 32.768, equivalente a −6,77 dBFS. Não houve saturação digital no arquivo.

O arquivo foi criado às 20h16min52,7797s no relógio local do sistema. Foram cruzados 202 registros do log com os valores monotônicos dos marcadores e dos desenhos do Regente Solar. A resolução de um segundo das linhas do log restringiu o instante do marcador SONG ao intervalo de 29,484 a 29,500 s após a criação do WAV. Essa faixa descreve o alinhamento dos relógios e não mede a latência interna do dispositivo de som. O primeiro quadro tem carimbo 816.412.760.845 ns. Ele foi capturado 115,109 ms depois do marcador SONG. Os horários abaixo usam o ponto de referência de 29,490 s.

| Marcador do cliente | Tempo estimado no WAV | Evidência acústica |
|---|---:|---|
| SONG | 29,490 s | Entrada da faixa 001 em 30,284 s, primeiro ataque em 30,290 s |
| REJECT | 46,068 s | Pedido de parada nesse marcador. O final audível aparece perto de 46,192 s e a resposta vocal começa em 48,616 s |
| DANCE | 52,593 s | Início de atividade em 52,688 s |
| MAGIC | 56,543 s | Acorde da Sinfonia Protetora em 56,694 s |
| PIP | 61,093 s | Atividade entre 61,504 e 62,160 s |
| SOLAR | 66,820 s | Atividade entre 68,008 e 69,496 s |
| AUTO | 72,515 s | Sem outro ataque acima do limiar |
| END | 78,882 s | Fim da captura visual |

### Método e limites da tomada 2

A faixa 001, A Balada dos Idiotas que Me Perderam, foi decodificada de Vorbis e reamostrada de 32 kHz para 48 kHz. A média dos canais do WAV foi comparada à referência por correlação cruzada em janelas de um segundo. Nove janelas apresentaram coeficiente superior a 0,999. O desvio entre os tempos de início inferidos nessas janelas foi inferior a 0,1 ms. A mesma comparação com a magia 5, arquivo `spell/4.ogg`, resultou em coeficiente 0,99968. Os demais intervalos são indicações de atividade sonora obtidas em blocos de 8 ms, com amplitude absoluta superior a 100 em 32.768, interpretadas em conjunto com o log do jogo. Eles não comprovam separadamente o locutor, a emoção percebida ou o sincronismo dos lábios.

Há 488 quadros reais em aproximadamente 49,24 s entre o primeiro e o último carimbo. A taxa observada de captura é de 9,89 quadros por segundo em média, com intervalo de até 523 ms entre quadros. O vídeo pode preservar esses intervalos usando os carimbos dos arquivos PNG. A tomada confirma apenas o trecho inicial da primeira composição e uma magia, sem validar todas as faixas dentro do jogo. O log também apresenta 2.049 avisos de eventos sonoros ausentes no namespace minecraft. Nenhum aviso equivalente de falta de som de Élyon foi encontrado. A ambiência padrão do jogo não foi validada nesta execução.

### Identificação da tomada 2

- WAV SHA-256 `d933565e4a0e6a1464d80f56419299af5b3030627396fe432e8eddacf8c2200f`
- JAR de produção usado na tomada SHA-256 `e71e510b3d64b3b5ce0609cd2592899a826de38eb1e2f1131e37eb64a3083239`
- JAR auxiliar de captura SHA-256 `d1d69840c8611894a8dc924292998103acc972b2ecc1f6e35dc89f4a2e1fc79d`
