# C101 — Recuperação e validação independente (30/12/2026)

Esta etapa não altera o mod. C101, candidata 0.15.1-regente.1, foi recuperada do commit imutável aaa6b3e9cd31d6b505cf0d9ec585754dec018c56.
Todos os oito originais reconstruídos segundo o manifesto têm tamanho e SHA-256 exatos; JAR e ZIP passaram CRC, JPG aberto e os dois MP3 e dois MP4 foram decodificados integralmente via FFmpeg sem erros. A filmagem do ritual é 24 fps de saída, mas a quantidade de quadros nativos e tempo de captura documentam 10,95 fps médios nativos (1708 / 156,043 s); não se confunde com fluidez de jogo no PC do jogador. Inspeção do modelo: 201 quadros / 17,493 s, aproximadamente 11,49 fps. O áudio da cena segue a captura publicada pela equipe original, não gravação nova deste QA.

## Recuperar sem links temporários

Instale Python 3 (Linux) e execute o script `recuperar-c101.py`:

```bash
python3 recuperar-c101.py C101-Backup
# ou somente o JAR:
python3 recuperar-c101.py C101-Backup --arquivo villagemind-0.15.1-regente.1.jar
```

O script usa o manifesto de hash fixado, valida cada parte e o arquivo completo, verifica CRC de ZIP/JAR e não substitui arquivo já existente divergente. Testei a recuperação de cinco partes do JAR em uma pasta nova: comparação binária com o original passou. O script **não instala** o jogo nem modifica mundos. Para instalar, feche o jogo, faça cópia do mundo, use Minecraft Java 26.4.1 + Java25 + Fabric Loader0.20.1 e API compatível e mantenha apenas um VillageMind na pasta mods.

## Regressão nativa

No DevKit C99 fixado a1e833f7006fd1cfa78c652eebecaea28490515c, as dependências oficiais e snapshots históricos passaram validação/restauração. Executei o roteiro original C101 contra o JAR publicado, sem recompilá-lo nem alterar testes:
```bash
python3 setup.py setup VillageMind-Dev --history
mkdir exact101
# copiar o JAR C101 exato para exact101/
bash c101/regression.sh exact101 independent-reg101
python3 c100/story-qa/verify.py exact101/*.jar independent-reg101
bash c101/check.sh exact101/*.jar
bash c101/art/clearance.sh VillageMind-Dev exact101/*.jar --sweep
```
53/53 testes nativos requeridos, XML sem falhas, processo EXIT0: 16 narrativa, 13 espada, 12 artes, 8 defesa, 3 vento, 1 vanilla. Verificador narrativo conferiu 25 discos/estilos/vozes distintos e bindings, sem reproduzir os discos. O relatório de diferenças confirma 0 arquivo removido em C99→C101 e C100→C101. 76 OGG alterados foram decodificados para medição técnica sem erros; não é aprovação artística. Escala física 1,15 já aplicada; não duplicar.

Não há mudanças em produção, não é uma nova versão C102, não constitui aprovação estética, revisão geral de IA de todos os mobs, teste de migração ou benchmark de FPS.

QA geométrica: cinco verificações originais e clearance/sweep com EXIT0. 9570 poses amostradas em passos de 0,25 tick, incluindo limites de rotação de olhar. Menor separação head impressa 0.161 na unidade da QA; não prova ausência de clipping em toda condição possível.
