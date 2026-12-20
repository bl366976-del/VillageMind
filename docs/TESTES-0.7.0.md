# VillageMind 0.7.0 · personagens e movimento

Versão de testes de 20/12/2026. Minecraft Java 26.4.1, Java 25, Fabric Loader 0.20.1 e Fabric API 0.169.5+26.4.1. O mesmo JAR esteve presente nas três arenas de servidor e na captura do cliente.

SHA-256 do arquivo `villagemind-0.7.0.jar`

```
435e41cb984e7760f0fb866977af7b29333f10d26c26322201523602a491127c
```

## Evidências

| Ensaio | Resultado | Registro |
|---|---|---|
| Gradle 9.8.0, compilação limpa | Sucesso. 103 verificações Java do núcleo e 11 do modelo | [Saída](evidencias/0.7.0/gradle.txt) |
| Modelo e texturas | 8 rostos × 15 trajes com coordenadas e geometria válidas. Conferência de poses e troca de escala | [PoseChecks](../src/test/java/br/villagemind/client/PoseChecks.java) |
| GameTest em servidor | Mesmos 72 cenários nas três execuções. Mais 1 leitura entre JVMs a cada rodada | [Seis XML](evidencias/0.7.0/) |
| Ferramentas | 15 casos, incluindo textura inválida e Mixin ausente | [Saída](evidencias/0.7.0/tools.txt) |
| Cliente integrado | Três aldeões com ResidentRenderer, aceno recebido e acompanhamento até a parada | [Extrato do cliente](evidencias/0.7.0/cliente.txt) |
| Configuração clássica | Três instâncias com VillagerRenderer após reiniciar o cliente | [Extrato clássico](evidencias/0.7.0/classico.txt) |

Os quatro novos GameTests cobrem expiração do aceno e bloqueio por perigo, ritmo e olhar, aproximação contínua até o jogador e gesto de colocação condicionado à mudança do bloco. A auditoria compara as listas de casos entre rodadas. A verificação das 120 combinações é geométrica. A inspeção em jogo usou três adultos, incluindo um com machado.

## Captura do cliente

Mundo plano de teste, servidor integrado, OpenGL Mesa 4.5 em software, SDL fora da tela e câmera do jogador em primeira pessoa. Uma ferramenta de teste externa ao mod posicionou a câmera e montou o cenário antes da gravação. Os figurantes permaneceram parados. A ferramenta preparou o vínculo de amizade e a seleção do bibliotecário. Enviou “oi” e “venha comigo” pelo método de conversa do servidor, ativou a IA de locomoção do bibliotecário ao iniciar o pedido e acionou a tecla de recuo em dois intervalos. O aldeão fez o trajeto pela navegação do jogo. As legendas foram incluídas na edição.

| Tick da captura | Z do jogador | Z do bibliotecário | Etapa |
|---|---:|---:|---|
| 98 | −6,50 | −3,00 | Avaliando |
| 120 | −7,13 | −3,80 | Acompanhando |
| 170 | −15,78 | −12,73 | Acompanhando |
| 220 | −21,56 | −16,23 | Acompanhando |
| 260 | −24,41 | −22,23 | Ao seu lado |
| 294 | −24,41 | −22,23 | Ao seu lado |

Os 269 quadros foram solicitados um por tick de cliente e codificados a 20 quadros por segundo. Essa taxa de reprodução não mede o FPS. O ambiente isolado iniciou sem o índice externo de recursos, ícone, áudio funcional ou autenticação dos serviços de conta e Realms. Os extratos preservam as linhas de erro correspondentes. Os modelos e as texturas do mod carregaram. O ensaio clássico conferiu a classe de renderização após reinício.

## Reprodução

Siga [Engenharia](ENGENHARIA.md). Na raiz execute `python3 tools/verify.py --repeat 3`, `python3 -m unittest discover -s tools` e `python3 tools/audit_evidence.py`. A última etapa audita os registros arquivados. O ensaio gráfico é separado e exige um cliente Java.

Para conferir manualmente, instale os arquivos indicados no [manual](../README.md). Em um mundo de teste, converse de dia com um adulto livre, diga “oi” e ganhe a confiança dele. Peça “venha comigo”. Caminhe de costas em um trecho livre, pare, retome e pare novamente. Observe o balanço de braços e pernas, a aproximação e o olhar. Cancele o pedido. Troque para `classic=true`, reinicie o cliente e observe a aparência do mesmo aldeão.

## Limites

A locomoção continua sujeita ao terreno e às rotinas do aldeão. O companheiro pode ficar para trás. A cena não mede comportamento em cavernas, água ou escadas. Faltam testes de servidores com dois usuários reais, mundos antigos completos, equipamentos, shaders e pacotes de terceiros. Ficam pendentes as medições de FPS, RAM e impacto em vilas densas no Ryzen 7 5700G. As medições de carga [da 0.6.1](TESTES-0.6.1.md) pertencem àquela compilação. O compilador sinaliza APIs depreciadas de anexo e jogador de teste. Conferir ao mudar de versão.
