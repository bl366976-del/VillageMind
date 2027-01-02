# Pip R6 candidato 3 — O Bobo da Corte Amaldiçoado
Atualização independente para Minecraft Java 26.4.1/Fabric, montada sobre o C105 R5 Herald. R5 e main intactos. SHA-256 completo b5f4716dd625a4a64ab659419e2b95a32a43f264a680d2543de62f3b23c76709.
## Instalação
Extraia VillageMind-Pip-R6-Baixar-e-Montar.zip em uma pasta durável e execute `python3 montar-pip-r6.py`. O instalador obtém a base R5 por link fixo e a reconstrói; se já tiver o JAR C105 R5 Herald exato, passe o caminho. A montagem usando a base exata produziu bytes idênticos ao JAR nativo testado. Não sobrescreve JAR. Faça backup do mundo e instale apenas um JAR VillageMind.
## Evidência e escopo
- Novos modelos 3D editáveis 483 cuboides, 120 grupos e atlas 512×512; normal vinho/roxo, forma Nether esquelética e distinta; máscara, mandíbula e membros articulados; transformação de 180 ticks com 12 Foley originais + máscara; chamas apenas durante transformação.
- Vídeo real do cliente: Pip-R6-Nativo-Com-Som.mp4, 21,5s, duas travessias físicas, áudio do jogo. Exportação 30 FPS com repetição de quadros nativos (taxa média 17,3). Sem interpolações ou música externa.
- Testes: duas primeiras execuções C3 18/19 (recência ambiente da forja), terceira diagnóstica 19/19, exit0, sem relaxar assert. QA geométrico amostrado GREEN; prova detalhada em QA-ARTISTICO.md. Preservado C2 RED com o defeito visual corrigido.
- As atuações normais pré-existentes e o novo braço curvo foram verificadas offline em amostras nativas; o vídeo C3 é focado em metamorfose física e retorno, não uma demonstração de todas as habilidades planejadas. A sombra viva e rastejo quadrúpede das artes conceituais ainda não foram implementados como novos sistemas nesta entrega. Aprovação artística final de Nick pendente; não substituir release principal.
