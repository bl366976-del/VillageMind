# Corações que Não Deveriam Importar

## O caderno musical de Élyon Vesper

A coletânea reúne 100 arranjos originais para VillageMind. Cada peça tem entre 51,8 e 126,438 segundos. As 100 peças somam 1 h 43 min 19,153 s, incluindo as caudas acústicas. As referências em Ogg Vorbis mono a 32 kHz também são as versões de reprodução em jogo. O alaúde conduz a melodia. O acompanhamento é diegético, atribuído ao encantamento da Rosa Prateada. As músicas terminam com uma cadência própria, sem repetição automática.

O arquivo **Elyon-Seis-Temas.mp3** contém uma seleção com transições de 550 ms. É uma prévia da trilha original, composta a partir das faixas renderizadas em estúdio virtual. A gravação de uma partida é um documento separado.

| Entrada na prévia | Faixa | Cena musical |
|---|---|---|
| 0 s | 001 · A Balada dos Idiotas que Me Perderam | Uma resposta em ré dórico, com harpa e vocalise |
| 11,45 s | 031 · O Bobo e o Bardo | Réplicas curtas em dó mixolídio, cordas em pizzicato e percussão seca |
| 19,21 s | 041 · Chuva sobre o Veludo | Espaços entre a corda dedilhada e o arco, em mi menor |
| 26,94 s | 071 · Ressonância Restauradora | Harmônicos e sinos em dó lídio |
| 35,17 s | 062 · O Regente Solar | Marcha insistente em sol mixolídio |
| 45,53 s | 100 · A Sinfonia de Élyon | Retorno do tema de abertura com outra resolução |

### Arquivos e edição

- **catalogue.txt** registra, na ordem dos títulos fornecidos, o pulso, o modo, o motivo em graus da escala e a sequência de acordes. A última composição retoma o início da primeira e cita o Regente na seção C. Os motivos foram escritos individualmente. O desenvolvimento, as respostas, o acompanhamento, o fraseado e a síntese usam regras determinísticas em Python. As peças compartilham padrões de escrita e instrumentação por categoria.
- **metadata.json** contém a forma, os limites de seção, o compasso, o modo e os instrumentos usados. O pulso representa semínimas por minuto, inclusive em 6/8, com os acentos agrupados em três colcheias. A e a apresentam e variam o tema. B e b invertem partes do contorno. C muda a distribuição da melodia e dá espaço ao segundo timbre. D e d reordenam o tema e mudam a dinâmica. Z indica o fecho. A peça 062 repete respostas com alterações rítmicas para marcar a marcha do Regente.
- **tracks.tsv** fornece ID, título, pulso, compasso e duração em milissegundos. **ogg/** contém as mixagens. **cues/** limita o pacote do cliente a ataques do alaúde com tempo inicial em milissegundos, corda, traste e intensidade MIDI.
- **scores/** contém as partituras de todas as vozes. `onset_ms` marca o ataque. `duration_ms` inclui a sustentação acústica nominal. `gate_ms` indica o tempo de pressão da mão. A ressonância da caixa pode continuar após a soltura. `string_1_high` e `fret` indicam a digitação do alaúde. Os outros instrumentos recebem zeros nessas duas colunas.
- **midi/** traz arquivos SMF tipo 1, 960 pulsos por semínima, com canais por corda, mapa de tempo, marcadores de seção e instrumentos General MIDI aproximados. Para revisar a sonoridade, use o OGG. O áudio do MIDI depende do sintetizador utilizado por quem o reproduz.
- **bank/** contém 111 notas em Vorbis. Cada uma das 37 alturas de sol2 a sol5 tem ataque suave, brilhante e abafado. Afinação da corda 1 à 6 em sol4, ré4, lá3, fá3, dó3, sol2. Trastes de 0 a 12. O arquivo `index.tsv` apresenta as posições alternativas. O banco serve à edição e ao desenvolvimento futuro. O jogo transmite o arranjo pronto por streaming.
- **preview.tsv** relaciona cada corte da prévia ao respectivo trecho de origem.

### Técnica e verificação

A síntese do alaúde usa parciais inarmônicos com amortecimento por frequência, corpo ressonante, pares de cordas ligeiramente desafinadas, ruído de ataque e pequenos ruídos de troca de posição. Acompanham síntese de arco, flauta, vocalise, pizzicato, harpa, sinos e percussão conforme o tema. Não há gravações de artistas, vozes clonadas, SoundFonts, loops externos nem cópias dos discos do jogo. O balanço foi produzido para reprodução mono espacial. O ganho final usa saturação suave e margem de pico. O modelo acústico é estilizado. A avaliação completa de naturalidade e distinção entre as 100 peças ainda exige audição humana.

**audit.csv** registra a decodificação, SHA-256 dos OGG, picos em dBFS, níveis RMS, contagem de ataques, alcance da mão e assinatura da sequência de intervalos melódicos. Assinaturas diferentes comprovam sequências diferentes. Não comprovam originalidade jurídica, ausência de semelhanças com obras externas ou aprovação artística. A verificação de alcance limita a quatro trastes a distância entre posições mantidas, com uma nota por corda. A geometria e a velocidade das mãos no modelo em jogo exigem validação visual. **voice_audit.csv** cobre as 36 sílabas, 7 magias e a afinação produzidas pelo motor de voz do projeto. Os valores de frequência fundamental são estimativas por autocorrelação em 19%, 43% e 75% da duração da sílaba. A classificação emocional não foi validada com ouvintes.

### Regeneração local

Execute a partir da pasta music, em uma cópia de trabalho. Os dois primeiros comandos recompõem os arquivos e substituem os resultados locais. Requer Python 3, NumPy, FFmpeg com libvorbis e libmp3lame, libsndfile.so.1 e JDK 21 ou superior. A simulação dispensa internet. O Ogg pode usar identificadores de fluxo distintos entre execuções. Compare os eventos e o sinal decodificado quando o arquivo binário mudar.

```bash
JOBS=3 python3 compose.py
python3 midi.py
python3 audit.py
java CheckMidi.java
python3 sampler.py
python3 voice_qa.py
```

Para conferir a cópia dos áudios, mapas de ataque e registros de streaming no JAR final, execute `python3 check_jar.py /caminho/para/o/mod.jar`. O script de síntese de voz e de magias `synth.py` usa SciPy, NumPy e FFmpeg e deve ser executado na raiz do pacote, mantendo os diretórios de recursos extraídos.

### Procedência

Títulos e direção musical fornecidos por Nick para VillageMind. Motivos, programação, regras de arranjo, partituras e síntese criados para esta entrega com assistência de IA. Os programas de geração e verificação são scripts do projeto. As bibliotecas e aplicativos mencionados são ferramentas de execução e possuem suas próprias licenças. Nenhum binário dessas ferramentas acompanha a trilha. Os termos de publicação das composições cabem ao responsável pelo VillageMind. Não foi feita pesquisa de anterioridade musical.

### Resultado técnico desta edição

A leitura integral das 100 mixagens via libsndfile identificou 100 sequências melódicas com assinaturas distintas. Foram conferidos 28.167 eventos de nota, incluindo 16.840 ataques de alaúde. Os picos decodificados ficaram entre −3,03 e −1,77 dBFS e os valores RMS entre −17,33 e −16,94 dBFS. São níveis elétricos da mixagem mono antes do processamento do cliente. A polifonia máxima observada no alaúde foi de quatro cordas. Nenhuma combinação de trastes pressionados ultrapassou quatro posições de distância no mapa de solturas. O leitor Java Sound confirmou o compasso, o andamento e a contagem de notas dos 100 MIDI. Permanecem pendentes uma revisão musical humana das 100 peças e a validação de cada gesto no cliente gráfico.
