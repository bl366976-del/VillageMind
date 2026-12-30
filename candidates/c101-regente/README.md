# VillageMind · Regente Solar · C101

[**Baixar o montador da C101**](https://raw.githubusercontent.com/bl366976-del/VillageMind/refs/heads/candidate/c101-regente/candidates/c101-regente/VillageMind-C101-Baixar.zip)

Extraia o ZIP. Abra Montar-C101.html no navegador e selecione o JAR, as fontes ou o vídeo. Você precisa de internet. Se a transferência automática não começar, toque em Salvar após a verificação. No computador também é possível executar python3 baixar.py com curl instalado. Use python3 baixar.py --all para baixar todos os arquivos. Nenhum download instala o mod automaticamente.

Com o jogo fechado e o mundo salvo em backup, use apenas villagemind-0.15.1-regente.1.jar na pasta mods junto do Fabric API compatível. Requer Minecraft Java 26.4.1, Java 25 e Fabric Loader. O jogo não lê as partes .partXX.

O código, os testes e as referências internas abaixo ficam no ZIP de fontes.

Candidata 0.15.1-regente.1 para Minecraft Java 26.4.1 com Java 25, Fabric Loader e Fabric API compatíveis. O teste usou o Loader 0.20.1. Com o jogo fechado, faça uma cópia do mundo. Deixe somente uma versão do VillageMind na pasta mods. Use o mesmo JAR de jogo no servidor e no cliente. O mod auxiliar de gravação fica fora da instalação.

O modelo do Regente tem 268 peças, 24 materiais, crina e trança, presas articuladas com a mandíbula, orelhas móveis, mãos com movimento dos dedos e machado de lâmina segmentada. A escala física de 1,15 aplica a preparação de porte [do próprio projeto](https://github.com/bl366976-del/VillageMind/tree/b35cefd643774651c4c0af1917683c6accdb92af/candidates/c100-regente-presence-reference). A cena ajusta a folga do teto, a montagem e a ascensão. Um Regente novo mediu 2,3575 blocos de largura por 4,37 de altura, com 220 de vida. A arma e o corpo compartilham a transformação de escala. No último trecho, uma auréola de 16 raios aparece atrás da cabeça. Para reduzir a luz, use a opção de JVM `-Dvillagemind.solar.reduceFlashes=true`.

A animação segue as nove fases do áudio longo, incluindo estudo da mão, escuta do machado, luto e promessa. A boca usa janelas aproximadas e a força do som. Leia [direção de atuação](research/ATUACAO.md), [voz](research/VOZ.md) e [materiais](art/REFERENCIAS.md). A voz breve e a longa têm origens diferentes. A versão breve usa a audição Solar editada com outro ritmo. Na longa, a ressíntese ainda conserva parte da dicção da versão anterior. A música continua sendo a partitura original da C100. Existem 76 arquivos de áudio substituídos, contando três sons de esforço.

## Recompilação e testes

Os fontes da etapa anterior estão no arquivo VillageMind-C100-Fontes.zip. Extraia-o junto à pasta c101. Baixe o [Astra DevKit fixado](https://raw.githubusercontent.com/bl366976-del/VillageMind/a1e833f7006fd1cfa78c652eebecaea28490515c/tools/astra-devkit/VillageMind-Astra-DevKit.zip) e extraia os arquivos na raiz de trabalho. Execute os comandos nessa raiz em Linux. A compilação confere os hashes do JAR completo C99 e da C100.

```bash
python3 setup.py setup VillageMind-Dev --history
python3 c100/build.py VillageMind-Dev base100
python3 c101/build.py VillageMind-Dev base100/*.jar build101
bash c101/check.sh build101/*.jar
bash c101/art/clearance.sh VillageMind-Dev build101/*.jar
bash c101/regression.sh build101 reg101f
python3 c100/story-qa/verify.py build101/*.jar reg101f
python3 c101/audit.py build101/*.jar base100/*.jar
```

O último teste usa numpy e soundfile. As pastas dos testes e da captura devem ser novas. Os arquivos de prova desta edição ficam em proof. Os identificadores de alguns testes e eventos continuam com nomes históricos. Use o hash do jogo registrado para identificar a revisão.

## Registro no cliente

A cena usa uma arena de teste, cria o golem com vida reduzida para provocar a queda e usa um jogador de teste. A transformação e a fala são executadas pelo jogo. O som do registro é a saída OpenAL. A inspeção isolada do modelo é muda. A câmera programada pertence apenas ao mod de verificação. A simulação pode atrasar em renderização por software. O exportador escolhe quadros reais próximos à posição do áudio, repetindo quadros se necessário. A taxa de saída de 24 fps não representa o desempenho do computador do jogador. Não houve ensaio de migração de todos os mundos antigos ou medição em GPU dedicada.

```bash
bash c101/capture/build.sh "$PWD"/build101/*.jar
VM_RAW=true VM_SCENES=RITUAL,LOOK bash c101/capture/run.sh build101/*.jar take101f >take101f.log 2>&1
OPENBLAS_NUM_THREADS=1 python3 c101/capture/export.py take101f Juramento Modelo
```

O exportador usa FFmpeg, numpy e scipy. O launcher de teste utiliza OpenGL por software e OpenAL Wave. Consulte também as licenças e os créditos de c100/CREDITS.md.
