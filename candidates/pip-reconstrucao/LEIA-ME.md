# VillageMind / Pip — reconstrução R1
**Candidato separado, não substitui main ou mundo existente.**
Data: 02/01/2027. Foi consultada a Academy consolidada (ff2ee40099ee730a816183b430203cf379c338ce), especialmente narrativa, rig, animação, QA e áudio.

## Instalar (Java 26.4.1 + Fabric, mesma instalação do mod)
1. Faça backup do mundo. Use um JAR completo existente com SHA-256 exato de uma das duas bases abaixo. C105 Contato é a rota conservadora; C106 mantém o bardo, mas tem a regressão de SolarCarry anterior ao Pip.
2. Extraia `Pip-Atualizacao.zip` para pasta separada. Execute `python3 assemble.py caminho/do/jar/base.jar caminho/novo-villagemind-pip.jar`. O script recusa sobrescrever e recusa bases desconhecidas. Não contém músicas de Minecraft nem redistribui áudio de outros personagens.
3. Confira o SHA do arquivo montado abaixo (reconstruído byte a byte no Python 3.12 do laboratório). Se diferente, não instale; a revisão não é a mesma testada.
4. Substitua somente a cópia do mod na pasta mods do perfil de teste, nunca instale os dois JARs juntos. Use o mesmo candidato no cliente e no servidor. Invocar `/summon villagemind:masked_jester`, com livro para lore, mão vazia para piada. Os testes nativos são de servidor, não cliente.

| Base | SHA256 original | SHA256 candidato R1 |
|---|---|---|
| C105 Contato | a9d17694d5a3c5b0e7d6a51702c7bac5374aa6abf7c29bbdab4771cbfe0cffce | 338923aa265be93466c95b8ca0755f9749d46518c6112c3cc721c924b3cf7cc7 |
| C106 Élyon | e71e510b3d64b3b5ce0609cd2592899a826de38eb1e2f1131e37eb64a3083239 | 7f69361266eeab70895c8e5e03919c86bc901f219f7ce3c0eeb0d8dcf3c5fddd |

Bases preservadas: [C105 Contato](https://github.com/bl366976-del/VillageMind/tree/da3df1186e494426d7c87c2b2f03fb078795abc1/candidates/c105-aurora-contato) / [C106](https://github.com/bl366976-del/VillageMind/tree/fe9cfdd488ad8485c0603383b3837046406f0246/candidates/c106-elyon).

## O que mudou e provas
- Nova origem, seis falas de livro por estágio, 10 piadas variantes para cinco contextos e sete respostas a palavras desconhecidas; narrativa expandida e repertório futuro em `narrativa.md`.
- Modelo voxel de 103 cubos/27 partes e dois olhos emissivos, máscara reparada, traje e guizos assimétricos, novos pivôs de mãos, pernas/pés/joelhos e duas abas de casaco; atlas 256x256 e cinco estágios + base + emissivo. Rig fonte e gerador nativo editáveis.
- Mantidos mecanismo de elasticidade, golpe, atenção e identidades do Pip; novos movimentos adicionais das articulações de marcha e tecidos, preservando a sequência original de risada e rebote. 1.098 poses amostradas do ModelPart real, 276.696 números finitos, teste de alinhamento de raiz/cabeça emissivos. **Não** teste de colisão exaustiva ou garantia de zero glitches.
- 30 efeitos sonoros originais de 10 categorias, 3 variantes/categoria. 30/30 OGG decodificados; novos eventos ligados à risada, ponto e guizos, som de squash/rebound/maldição/tensão via IDs antigos. Cues restantes registrados e preservados para integração posterior. Não há dublagem humana nem música nova.
- C106 antes: 6/10, quatro falhas reais de segurança/contexto. C106 R1: 10/10; C105 Contato R1: 10/10. Inclui 9 mod + 1 vanilla, testes reais de criança presente/chegando, ancião, golem físico, placa física, contexto ambient e recarga. Cenário de rare usa cursor escolhido controladamente, não frequência natural.
- C106: 6.025 entradas de base, 6.012 idênticas, 13 modificadas e 35 adicionadas, zero removidas. C105: integridade equivalente em relatório. Não há mudança do código de aldeões, Illagers, Regente ou bardo. C106 carrega regressão anterior SolarCarry; C105 Contato mantém correção.
- Candidato montado localmente e reaberto a partir do ZIP distribuível com SHA igual ao testado. Helper lógico: 35 verificações Java isoladas, não equivalem a execução de cada regra no jogo.
- Prévia a 30 fps: 183 quadros, poses reais calculadas usando classes do Minecraft e render de estúdio separado com efeitos sonoros originais editados na prévia, não gameplay. Xorg não abriu socket local no ambiente, portanto sem captura do cliente real. Provas gráficas são de estúdio, não representam teste visual no jogo.

## Arquivos
- Pip-Atualizacao.zip: delta compilado (classes e recursos originais Pip) e montador local.
- Pip-Fontes-QA.zip: fontes Java, scripts, regressão, relatórios RED/GREEN, CSV de poses.
- Pip-Arte-Editavel.zip: gerador, atlas, JSON, blend, versões de estudo e vistas.
- Pip-Audio-Editavel.zip: fontes WAV originais, gerador, manifesto/OGG e demo de efeitos.
- Pip-Movimentos-Studio-30fps.mp4: visualização de poses em ambiente de estúdio.
- SHA256SUMS.json: manifesto da entrega. Candidato não promovido a estável. Próximos gates: captura do cliente, revisão independente das articulações/contactos em transições, visibilidade de estágios, áudio espacial em jogo, multiplayer e desempenho. Nenhum arquivo temporário é a única cópia.
