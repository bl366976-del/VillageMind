# VillageMind · Aurora Solar — O Primeiro Amanhecer · C105

[**Baixar o montador da C105**](https://raw.githubusercontent.com/bl366976-del/VillageMind/refs/heads/candidate/c105-aurora/candidates/c105-aurora/VillageMind-C105-Baixar.zip)

Extraia o ZIP. Abra C105-Sessao.html para assistir às reações com músicas locais. Abra Montar-C105.html no navegador e selecione o JAR, as fontes ou o vídeo. Você precisa de internet. Se a transferência automática não começar, toque em Salvar após a verificação. No computador também é possível executar python3 baixar.py com curl instalado. Use python3 baixar.py --all para baixar todos os arquivos. Nenhum download instala o mod automaticamente.

Com o jogo fechado e o mundo salvo em backup, use apenas villagemind-0.15.5-aurora.1.jar na pasta mods junto do Fabric API compatível. Requer Minecraft Java 26.4.1, Java 25 e Fabric Loader. O jogo não lê as partes .partXX.

O código, os testes e as referências internas abaixo ficam no ZIP de fontes.

[Ver a invocação e a dança no Minecraft](C105-A-Bencao-do-Sol.mp4) · [Ouvir a trilha original em estéreo](Aurora-Solar-O-Primeiro-Amanhecer.mp3)

[Fontes, recursos e testes](VillageMind-C105-Fontes.zip)

## Como receber o disco

1. Use Minecraft Java 26.4.1 com Java 25, Fabric Loader 0.20.1 e Fabric API compatível. Guarde uma cópia do mundo. No multiplayer, use o mesmo JAR no cliente e no servidor.
2. Após o juramento, coloque a jukebox a três ou quatro blocos do Regente, em paz e sob céu aberto. Fique por perto e deixe os doze blocos acima da caixa livres.
3. Deixe o mesmo Regente ouvir pelo menos cinco segundos seguidos de cada um dos 23 discos do Minecraft. Ele guarda o progresso. Na primeira vez, vale esperar a fala de descoberta inteira.
4. Retire o último disco ou deixe a faixa acabar. Mantenha a caixa livre durante a invocação. O Regente ergue o machado e pede a bênção do Sol. O presente cai sobre a jukebox. Cada Regente recebe uma única recompensa. Se houver uma interrupção antes da entrega, volte à paz e toque outro disco do Minecraft.
5. Pegue o disco azul e dourado e insira-o na jukebox. A faixa dura 2min30s. A dança começa aos 16 segundos, faz uma pausa dos 64 aos 72 segundos e termina aos 128 segundos com uma despedida.

O repertório inclui 23 discos do jogo e três do VillageMind. Os outros dois discos do mod são opcionais para a bênção. A música original da C105 usa piano, sinos, cordas, metais, percussão e um solo eletrônico. As duas novas falas em português são sintéticas. O jogo usa o áudio da instalação para os discos do Minecraft. As músicas oficiais não estão no pacote.

## O que a C105 muda

O sinal de áudio dos discos orienta os acentos de movimento. A edição usa a linha do tempo do próprio jogo e ajustes de intensidade baseados nas gravações de referência. Os discos 5, 11 e 13 mantêm a escuta cautelosa. A sincronização pode variar com pacotes de recursos que substituam o som. A invocação tem uma sequência de 160 ticks. Uma ameaça pode interromper a cena e o Regente volta à guarda. A recompensa é um item físico, sujeito à coleta e às regras normais do mundo.

A C105 inclui a faixa estéreo de divulgação, a versão posicional em Vorbis no mod, as vozes com articulação labial, o efeito da bênção e 210 marcações de tempo para a música nova. As duas vozes usam síntese local Piper com o modelo pt_BR-edresson-medium, com processamento de timbre e entonação. Créditos a Edresson Casanova pelo TTS-Portuguese Corpus sob CC BY 4.0. Consulte c100/CREDITS.md e c101/research/VOZ.md no pacote de fontes.

## Como recompilar e conferir

Monte o [Astra DevKit](https://raw.githubusercontent.com/bl366976-del/VillageMind/a1e833f7006fd1cfa78c652eebecaea28490515c/tools/astra-devkit/VillageMind-Astra-DevKit.zip) e extraia os fontes na mesma pasta. Use o [montador da C104](https://raw.githubusercontent.com/bl366976-del/VillageMind/a466f1319579adfb90f0bef4eb2fa3f31cbecc6c/candidates/c104-cadencia/VillageMind-C104-Baixar.zip) para colocar o JAR da C104 em b104r. O compilador verifica a C99 integral e a C104. Use o JDK 25 do DevKit.

```bash
python3 setup.py setup VillageMind-Dev --history
python3 c105/build.py VillageMind-Dev b104r/*.jar b105f
bash c105/regression.sh b105f reg105fin
python3 c105/story-qa/verify.py b105f/*.jar reg105fin
```

O servidor Fabric registrou 67 testes aprovados. A suíte cobre os 26 perfis, a rejeição de um trecho curto, a invocação, a queda sobre a caixa e uma segunda tentativa após recarga. Consulte c105/proof/report.xml e c105/proof/story.json. O pacote inclui os recursos sonoros finais usados na compilação. As sessões intermediárias da composição e da síntese vocal se perderam após a reinicialização do ambiente. Os fontes Java recuperados recompilam o mesmo JAR, com SHA-256 `f7bd90e69a249d76a62e72d9da881a8118ca2306a771901a08b02cdcf6967241`.


## Sobre a filmagem

O ensaio de cliente começa sem histórico e usa a interação com a jukebox para os 23 discos. A câmera é própria da demonstração. Para mostrar a queda sem a parede obstruindo a visão, 3,45 segundos da invocação vêm de outra tomada no mesmo cliente, com 22 discos pré-registrados apenas para repetir esse ângulo. O teste completo comprovou a entrega partindo de zero. Na edição da cena final, os quadros do Minecraft seguem os ticks da invocação e o cursor do disco novo. Há repetições de imagem quando a captura fica abaixo de 20 quadros por segundo. O áudio da cena foi montado com os recursos da C105. A trilha completa está em MP3 e a versão posicional usada pelo jogo fica no JAR. O pacote de fontes contém os scripts da demonstração em c105/capture e as medições em c105/proof.

## Assistir às 23 reações

O [corte de falas](C105-23-Reacoes-Vozes.mp4) tem 3min13s e mantém os mesmos pontos de entrada das danças. Para usar as suas faixas, extraia o montador, abra C105-Sessao.html no navegador e selecione as músicas com os nomes dos discos. Os vídeos são carregados do GitHub e as faixas são lidas localmente. Para usar sem internet, baixe antes os dois vídeos pelo montador e selecione ambos em “Conferir músicas e vídeos”. A sincronização pressupõe arquivos sem silêncio adicional no início. O reprodutor passa para a bênção ao terminar Ward.
