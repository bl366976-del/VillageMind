# VillageMind — C100, preparação verificável de sincronização labial

Auditoria independente em 29/12/2026. Base compilada C99 inteira: SHA-256 `bc46e8dc83c9d5984937f48285f6f20f0fbd67aa352afdf8cde6cb323524db8b`. Produção C100 preservada no commit `2ca9248fb15131de5adabb06f2ca3b5c7000e35b`: [66 falas PT-BR](https://raw.githubusercontent.com/bl366976-del/VillageMind/2ca9248fb15131de5adabb06f2ca3b5c7000e35b/candidates/c100-juramento/producao/VillageMind-C100-Falas.zip), ZIP SHA-256 `664fbead409665841c2f3c0c908bb748e914b024c6be8e2e3deb5c8b32f2b678`. Não alteramos áudio, animações ou JAR de origem. A licença e créditos da produção permanecem no README original.

## Resultado
- 66/66 OGG integralmente decodificados, 359,97 s de voz. A publicação original continha 66 OGG e README; nenhuma curva separada.
- 7.235 amostras de abertura da mandíbula com passo de 50 ms, calculadas a partir do PCM de cada OGG e vinculadas ao SHA256 de origem. 66 curvas distintas por conteúdo real.
- `DialogueJawCurves.java`: leitor imutável e amostrador interpolado; vincule uma vez ao áudio real por hash, amostre pelo cursor de playback a cada frame. Não confunde ticks do servidor com áudio nem permite curvas de arquivo trocado.
- 6 testes Python; 66 vínculos Java reais, 86.421 amostras avaliadas a 240Hz, 66 arquivos adulterados rejeitados, limites e dados inválidos testados.
- O DevKit reinstalou a C99 completa em ambiente vazio, compilou a geometria original e passou 3/3 GameTests de notícias (2 VillageMind, 1 controle do jogo) no servidor Minecraft Java 26.4.1. Isso é regressão da base, NÃO prova de uso das novas falas no jogo.

## Uso na continuação pelo Astra

`python3 prepare_voice_envelopes.py VillageMind-C100-Falas.zip curvas.json` (Python 3, FFmpeg; arquivo de destino precisa ser novo). Compile `src/.../DialogueJawCurves.java` contra Java 25 e Gson fornecidos pelo DevKit. O JSON de produção já está pronto. Leia uma vez via `read(Reader)`, vincule `bind(id, bytesOgg)` uma vez durante carregamento do recurso e reutilize o `Curve` retornado. Passe segundos do **cursor real** a `sample`, que retorna -1 fora de um áudio ativo, não uma posição facial. Não faça IO ou hash no render. Preserve o controlador `SolarVoiceCursor` da C99 e associe ao evento e à entidade corretos. Deve fechar a boca em silêncio / fim e cancelar em interrupção, troca de mundo e desaparecimento do ator. Não use esta biblioteca como prova de fonemas reais: amplitude de voz não identifica visemas. Não substitua a narrativa ou as falas originais; integrar em branch separada e seguir com testes de mixin, áudio nativo, sincronização e captura real de cliente. A integração do roteiro C100, eventos, renderer, sincronização labial em jogo, novo JAR e filmagem não fazem parte desta entrega de preparação; não é uma nova versão jogável.

Os arquivos de prova e código permanecem aqui mesmo. Reprodução QA Java:

```bash
javac -cp "$GSON" -d classes $(find src qa -name '*.java')
java -cp "classes:$GSON" br.villagemind.client.DialogueJawCurvesQA C100-voice-envelopes.json pasta-dos-ogg
```
