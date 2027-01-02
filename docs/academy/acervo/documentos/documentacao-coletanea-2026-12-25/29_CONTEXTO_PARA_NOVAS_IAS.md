# Handoff técnico para nova IA ou profissional autorizado

## Começar aqui (não reiniciar o mod)
Leia 01, 25, 26, 18, o prompt original de consolidação e o Titã V2 inteiro. Preserve as versões existentes antes de qualquer mudança. A versão exata de referência de desenvolvimento é C18 experimental: fonte em `fontes/C18/`, JAR `fontes/C18/dist/villagemind-0.14.18.jar`. SHA JAR 4e834d85a21c63d9029f4d7838c288bf1b53ee37ffd754e24996eb0f65da6f54. O original ZIP está no volume do acervo que contém o ID REFERENCIA_PRIVADA_OMITIDA, SHA 99f31808afeafbcf327de175b12ae7ccb6875ddbde64f5d7ebf8a0f0c0e2f93d. A C18 inclui C17 guard e C16 congelamento do ator; não apagar nem reverter silenciosamente. C19 está separado, não integrar automaticamente, nem mudar código durante consolidação.

## Ambiente alvo
Minecraft Java 26.4.1, Fabric Loader 0.20.1, Fabric API 0.169.5+26.4.1, JDK 25, Gradle 9.8.0. Não incluir binários, música ou recursos protegidos do jogo distribuídos por terceiros sem licença adequada. Para testes use dependências oficiais pinadas em `tools/artifacts.json`; a ferramenta `tools/verify.py` baixa/valida hashes e compila usando o gerenciador de receitas/registro real. Uso remoto de ferramentas é opcional; essencial continua offline. O servidor é autoridade de mundo, inventário, dano e persistência.

### Como validar
1. Trabalhe em cópia/branch da fonte exata e faça backup de mundos.
2. Configure JAVA_HOME para JDK25, Gradle 9.8.0 disponível. `python3 tools/verify.py --gradle /caminho/gradle` (confirmar comandos no arquivo e paths da sua máquina; as dependências oficiais são necessárias). O fallback de build Java usa `server.gradle` com classpath oficial, não alegar Loom completo se não usado.
3. Execute verificações de pacote, recursos, inventários, atalhos de pose e relatórios XML. C18 executou 361 execuções GameTest (360 nomes), quatro exits0. Rerun do ambiente do usuário pode variar; não recompute resultados como se fossem os atuais sem executar.
4. Teste físico em cliente real isolado, sem teletransportar entidade; registre imagens originais, logs, dados de inventário, estado antes/depois. Jogos privados em conta real e multiplayer não foram integralmente testados. 
5. Grave SHA de cada artefato e da ferramenta/harness. Uma recomposição pode gerar JAR com bytes diferentes, então repetir os testes do artefato exato distribuído. Nunca perder evidência de crash/inconclusivo ou falha anterior.
6. Compare com requisitos originais, testes negativos, recargas, permissão, cancelamento, persistência e desempenho antes de promover.

## Estado atual de desenvolvimento e riscos
- C18 demonstrou seis tipos com alguma ação ao longo das versões: ferro, cobre, neve, madeira, pedra, argila. Não dizer 102 funcionais, 96 ainda sem cliente real, zero Titã V2 completo.
- C19: material Argila 8/8 isolados, Terracota #007 13/13 servidor isolados; arte C19 rejeitada, rota C19 vetada apesar de focal GREEN. Consultar experimentos e auditoria. Não substituir C18 sem novo gate completo.
- P0: VillageBoundRandomStroll escreve WALK_TARGET durante tarefa física; MoveToTargetSink cria parcial, ator cai. Handoff C16 e proposta de lease C19 não resolvem tudo. Repetição diagnóstica demonstrou falhas nas transições CORTE, interpickup, Sawmill e construção. Reproduzir mesma arena real, conservar 12 equivalentes madeira /48 tábuas, sem teleporte, sem timeout ampliado ou apagar memória global. Investigar pontos de transferência autorizada e fatores de perigo reais.
- C18 Argila: /golem_argila meu ... para dono, bancada real survival 1 núcleo +4 CLAY, guarda sincronizada, defesa parcial, reparo de célula autorizada. Pendente núcleo completo, pá, interação material integrada, hidratação visual profissional, defesa autônoma, inventário mágico/baú, mais poderes, audição, verdadeiro reload de recarga, compatibilidade.
- P&D-first, art original, QA rigoroso. Preservar marcas de pegadas profundas só visuais e tremor leve local/configurável; não reforçar câmera ao aumentar profundidade. 
- Manter Minecraft vanilla como base de regras, sem telemetria automática por padrão. Se IA opcional externa, consentimento/privacidade, geração não manda no servidor. Sem serviços pagos.
- GitHub privado bl366976-del/VillageMind, último main verificado efc6d39f8d4c03ada2844c3fe64ee6ea0857df1f (0.7.0), não é versão atual. Enviar código somente após confirmação de autorização e identidade/escopo. Até lá arquivo versionado na Library.

## Como preservar conhecimento (obrigatório)
Registre pedido bruto e fonte com data, ID, escopo e categorias, relações entre prompts e divergências. Identifique arquivo/commit/Library e hash, estado da funcionalidade conforme taxonomia, implementação e critérios de aceite. Guarde fontes e relatórios, links para volumes e material não acessível. Toda mudança futura atualiza DELTA, changelog, matriz e auditoria, sem substituir história. Quando atualizações alterarem parte da base, salve nova versão e preserve a anterior. 
