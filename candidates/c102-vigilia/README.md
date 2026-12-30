# VillageMind · Vigília do Regente Solar · C102

[**Baixar o montador da C102**](https://raw.githubusercontent.com/bl366976-del/VillageMind/refs/heads/candidate/c102-vigilia/candidates/c102-vigilia/VillageMind-C102-Baixar.zip)

Extraia o ZIP. Abra Montar-C102.html no navegador e selecione o JAR, as fontes ou o vídeo. Você precisa de internet. Se a transferência automática não começar, toque em Salvar após a verificação. No computador também é possível executar python3 baixar.py com curl instalado. Use python3 baixar.py --all para baixar todos os arquivos. Nenhum download instala o mod automaticamente.

Com o jogo fechado e o mundo salvo em backup, use apenas villagemind-0.15.2-vigilia.1.jar na pasta mods junto do Fabric API compatível. Requer Minecraft Java 26.4.1, Java 25 e Fabric Loader. O jogo não lê as partes .partXX.

O código, os testes e as referências internas abaixo ficam no ZIP de fontes.

Candidata para Minecraft Java 26.4.1 com Java 25, Fabric Loader 0.20.1 e Fabric API. O JAR é completo. Faça backup do mundo e use apenas uma versão do VillageMind, a mesma no cliente e no servidor. Os mods de gravação e os testes ficam fora da pasta mods.

## Duas maneiras de ver o Regente

- [Defesa no Minecraft com o som do jogo](C102-Defesa.mp4) · 23,67 s. Um aldeão entre dois vingadores, a defesa e o alívio quando termina a ameaça. Observe a mudança de alvo após o primeiro golpe, aos 10 s. Os invasores da arena foram posicionados com velocidade zero e 9 pontos de vida. O orque usa a IA do JAR. A câmera programada, o controle dos adversários e as verificações pertencem à arena de teste.
- [Nove reações em estúdio](C102-Reacoes.mp4) · 22,5 s. A câmera acompanha sentinela, ouro, tempestade, trégua, amizade, alerta, impacto, alívio e descanso. A visualização calcula 675 quadros com o modelo, a textura e as curvas do JAR. O estúdio define as poses de entrada e usa iluminação própria e um trecho da música do juramento. É uma prévia 3D separada da simulação.

A captura do jogo usa OpenGL por software e o áudio OpenAL da sessão. Houve 185 quadros nativos, média de 7,81 fps. O vídeo de 24 fps repete quadros para acompanhar o áudio. O estudo de 30 fps permite inspecionar os gestos. Nenhum desses números mede o desempenho do computador do jogador.

## Como experimentar

1. Acompanhe um Regente pacífico nascido do ritual completo. Em segurança, ele visita postos ao redor da origem, observa o caminho e volta para descansar. Se receber uma papoula, tenta levá-la ao lugar da queda do golem. Ele guarda a flor quando o caminho está bloqueado.
2. Quando uma criatura hostil visível a até 14 blocos mira um aldeão ou jogador elegível, o Regente avalia a vítima, a distância e a urgência. Uma criança em perigo e ferimentos graves aumentam a prioridade. A vigilância só começa com alvo real. O orque caminha até o alcance do golpe e reavalia a ameaça. Se o agressor perder o alvo, ele pode interromper a investida.
3. Dois invasores do grupo dos illagers ameaçando aldeões disparam o aviso de cerco. Após uma noite, ao amanhecer em segurança, ele procura um ferido. A ajuda consome um pão do inventário do próprio aldeão, recupera três pontos de vida e só ocorre uma vez por vigília.
4. Se o Regente perguntar pela queda do golem, o jogador envolvido pode responder com a mão vazia. Após um segundo, interaja novamente em pé para alegar acidente ou agachado para alegar defesa. A memória preserva o relato e a causa da queda separadamente. Mostrar ouro também desperta uma reação. Isso não gasta a barra nem concede confiança repetida.

Os gestos usam o tempo de cada personagem. Orelhas, sobrancelhas, dedos, cabeça e tronco reagem com atrasos diferentes. Durante um ataque, o aperto da mão e a expressão seguem o instante de contato. A C102 preserva a trilha, o modelo, a voz processada e as falas gravadas da [C101](https://github.com/bl366976-del/VillageMind/tree/3160c3a25d15b5a0981468310b18edca3263136d/candidates/c101-regente). Algumas respostas novas usam texto no jogo. Não há nova sessão de dublagem.

## Verificação

O JAR foi recompilado com resultado idêntico em bytes. Os 5.575 caminhos de arquivo da C99 continuam presentes, 5.533 com conteúdo idêntico. Comparada à C101, esta revisão preserva 5.700 arquivos idênticos, atualiza sete e acrescenta oito.

O servidor Fabric passou em 64 de 64 testes, incluindo 11 desta revisão. A verificação narrativa cobre 16 casos e confere os perfis de 25 discos. O teste de amanhecer avança o relógio por código. No cliente, a defesa percorreu 5,48 blocos com dois acertos, sem dano colateral e com 20 pontos de vida restantes para o aldeão. Os testes isolados de reação examinaram 1.915 amostras de 15 gestos e dois estados de alerta. A pasta c102/proof inclui o XML, resumos e trechos de log destas execuções. O ensaio de servidor usa arenas locais. Não houve teste prolongado em mundos antigos, servidores públicos ou hardware gráfico dedicado.

## Reproduzir no Linux

Extraia o ZIP de fontes e o [Astra DevKit](https://raw.githubusercontent.com/bl366976-del/VillageMind/a1e833f7006fd1cfa78c652eebecaea28490515c/tools/astra-devkit/VillageMind-Astra-DevKit.zip) na mesma raiz. Obtenha o JAR da C101 pelo [montador verificado](https://raw.githubusercontent.com/bl366976-del/VillageMind/3160c3a25d15b5a0981468310b18edca3263136d/candidates/c101-regente/VillageMind-C101-Baixar.zip) e coloque-o em deliver101. A compilação valida o SHA-256 das duas bases. Use uma pasta nova para cada sessão de teste ou de captura.

```bash
python3 setup.py setup VillageMind-Dev --history
python3 c102/build.py VillageMind-Dev deliver101/*.jar b102f
bash c102/regression.sh b102f reg102f
python3 c100/story-qa/verify.py b102f/*.jar reg102f
bash c101/check.sh b102f/*.jar
bash c102/reactions.sh b102f/*.jar
bash c102/studio/reel.sh b102f/*.jar estudio.mp4
bash c102/studio/phone.sh estudio.mp4 C102-Reacoes.mp4
bash c102/capture/build.sh "$PWD"/b102f/*.jar
VM_RAW=true VM_SCENES=GUARD bash c102/capture/run.sh b102f/*.jar guard102f >guard102f.log 2>&1
OPENBLAS_NUM_THREADS=1 python3 c102/capture/export.py guard102f --dest final102
```

Os vídeos requerem FFmpeg, ffprobe, unzip e um ambiente com fontes, NumPy, SciPy, Mesa e OpenAL. O pacote inclui os testes complementares da C100 e da C101. Os demais fontes das edições anteriores estão nos respectivos pacotes no GitHub.
