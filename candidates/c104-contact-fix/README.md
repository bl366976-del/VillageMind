# VillageMind C104 · correção de contato do machado

Diagnóstico e correção experimental, isolados da C104 original. A animação apresentava uma inversão abrupta da arma na transição do suporte para a mão. O problema foi reproduzido na geometria real do modelo C104. Não é uma simples troca de cores ou novo modelo.

## Prova e comparação

- Original C104 0.15.4-cadencia.1: SHA-256 4f3a0311e08f8614557823587b4b3274d38dd511ee221cae423d7d6db4c41871, commit de origem 8a4e11737f0d42bf61ce3535f6a3575fcd165846, 32.588.768 bytes. Recuperado pelas cinco partes do manifesto público, cada SHA e o inteiro verificados; recompilação idêntica ao original. C103→C104: 5702 iguais,14 alterados,14 novos,0 removidos.
- A orientação do machado na bainha converge para pitch −90°. A conversão quaternion→Euler em float perde a combinação de dois eixos na singularidade; o cabo conserva posição, mas a lâmina chega a inverter. ContactDebug mostra as rotações/centros da mesma pose.
- Corrigimos SOMENTE a conversão do quaternion do machado encaixado, em SolarCarry.turnDock. Matriz ortogonal normalizada feita com double; extração ZYX estável por atan2 e caso de singularidade. Empunhadura, demais juntas, efeitos, ritmo, IA, escala, texturas, atributos e sons não foram modificados.
- 782 pares de poses no limite de contato (u=0,3599 e 0,3601) passaram de salto máximo de 75,719093 texels e dot de eixo −1 para salto 0,000033 texel e dot mínimo 0,99999970. Em 5.382 poses de encaixe, 1.380 orientações originais erradas; corrigido: zero, dot mínimo 0,99999982 e drift máximo do centro 0,00001342 texel. O teste de interrupção/reversão, morte, retomada e reset do estado também passou.
- Suíte original AxeSuite passou no JAR corrigido, incluindo 8.460 poses de combate, caminhada, dança, gestos, guarda, descoberta e 1.092 etapas do ritual (contagem dos grupos originais), além de ClockQA 6.475 marcações ativas,35 trechos,3 discos de escuta, buffers sintéticos, replay, pausa e dois canais simulados. Não reproduzimos áudio oficial nem validamos latência real de alto-falantes.
- Diagnóstico de colisões adicionais: 1.840 poses e 3.799.600 pares, nenhuma sobreposição >0,25 texel da arma com pernas ou capa; 1.352 amostras têm sobreposição do cabo/haste/pomo com partes do próprio braço, incluindo 1.351 de grip. Nenhuma lâmina nessa categoria. Pode haver clipping do cabo que exige avaliação de encaixe/arte, e isso NÃO foi alterado neste patch. Não significa que toda animação esteja perfeita.
- Comparativo PNG e MP4 são amostras do mesmo modelo 3D real, renderização de estúdio pelo rasterizador da prévia C104; não é gameplay, não é uma nova captura nativa. O vídeo é silencioso, 8 amostras a 2 por segundo exportadas como 120 quadros/30fps repetidos, 4s.

## Recuperar o JAR corrigido

O candidato preserva a base C104; somente dois caminhos diferem: SolarCarry.class e fabric.mod.json (versão 0.15.4-cadencia.1+contato.1). 32.589.062 bytes, SHA-256 7dde9ada45af87d89a7fce2f26b07aa7a6944e7aed5598a05026c4f0d494a881.

Extraia o ZIP. No PC com Python 3 e curl, execute `python3 montar-contato.py` para recuperar o JAR completo a partir da C104 original e aplicar somente o delta verificado. Também aceita o JAR original já baixado como argumento. Verifica cada parte, o SHA completo anterior/novo, CRC e tamanho; recusa sobrescrever arquivo diferente. Os dois modos foram executados com sucesso e o resultado comparado byte a byte; recuperação repetida e recusa de overwrite também testadas. Não instala nada automaticamente. O JAR original permanece disponível. O código-fonte e build-contact.py reproduzem a alteração. Faça backup do mundo e use somente uma versão de mod em ambos cliente/servidor, com Minecraft 26.4.1, Fabric Loader/Api compatíveis e Java 25.

## Reprodução QA

Compilação original conforme README C104 fixado; a fonte C104 omitiu três arquivos de arena que faziam parte do pacote C103. Os 49 erros originais ocorreram no tick 0 por falta de estrutura, antes de executar a mecânica. Duas tentativas com origem aleatória e fixa reproduziram a falha; um ensaio menor também (18 erros de estrutura, 1 controle passou). Nenhuma conclusão de regressão de produção com essas execuções. Recuperamos somente os três arquivos SNBT exatos do ZIP C103 verificado (mesmo SHA 26f948a10fb72fe1545d50ee44c7544f176617ae207f29676f2e6d70483d24ac), verificamos que os 13 arquivos Java/manifestos dos cinco grupos QA são idênticos à C103, adicionamos os recursos aos JARs QA, sem mudar os testes ou regras. As estruturas e os JARs QA restaurados ficam em qa-fixture-restoration/. O mixin FixedTestAnchor define exclusivamente a origem da arena de GameTest a 4096,4096 e seed 85170023. Nunca instalar os JARs QA em mundo normal.

```bash
python3 build-contact.py /caminho/C104.jar VillageMind-Dev candidate-contact/villagemind-0.15.4-cadencia.1+contato.1.jar
bash c104/axe-qa/check.sh candidate-contact/*.jar
bash c104/rhythm-qa/check.sh candidate-contact/*.jar
```

Compile os fontes CarryContinuityQA.java, DockOrientationQA.java, ContactDebug.java e ForearmDiagnostic.java junto de c104/axe-qa/SolarMotionQA.java contra o JAR a verificar, cliente e dependências do DevKit. Execute separadamente com C104 original e corrigida. Código e provas anexos. C104 original tem a quebra reproduzível, candidata passa. Para montagem visual, ContactBake.java usa BakePerformance.java do pacote original, render.cjs usa rig.js para rasterização e compare.py monta as imagens. Não é um teste em equipamento do jogador.

## Resultado dos testes nativos com arena restaurada
No candidato corrigido, o primeiro replay restaurado executou 66 testes, 65 aprovados, 1 RED. O teste antigo dos discos exigia a fala ainda ativa exatamente no tick 44 após inserir o disco. Com o novo aviso imediato da C104, Chirp já terminara: a asserção observou null, sem demonstrar ausência da fala. Preservamos o RED. Para verificar a hipótese, o novo QA story104-cuewindow observa a fala real a cada tick da janela e mantém os demais critérios de disco físico, perfil único, relógio ativo, cancelamento e 25 faixas.
O replay isolado (19/19 aprovado) confirmou as 25 falas esperadas: Chirp começou no tick relativo 1, observada em 39 ticks, terminou antes do 44; Wait também terminou em 33 ticks. Não é bug de fala ausente. As demais ações narrativas, dupla jukebox, interrupção de ameaça e recarga foram verificadas. Alteração apenas no teste (nenhum áudio ou código de produção adicional).

## Integridade do delta
5.730 entradas no JAR corrigido, 5.728 idênticas à C104, 3.587/3.587 assets idênticos (567 OGG preservados). Não há novos áudios. A pequena entrega de recuperação é suficiente para reconstituir o JAR inteiro byte a byte; não depende de arquivos temporários nem do cache local. A versão original e o main não foram alterados.
Replay integral final, código de produção corrigido idêntico ao candidato do primeiro ensaio, com as três arenas recuperadas e a nova janela de observação de voz: 66/66 testes nativos aprovados, EXIT 0; 25 entradas reais de disco e falas registradas, nenhum teste obrigatório falhou. Não ocultamos as execuções anteriores. Não é teste de áudio dos discos, nem aprova toda a estética, nem prova ausência de colisões em toda combinação. A correção exclusivamente do machado está tecnicamente validada.
