# VillageMind — Protocolo obrigatório de entrega e preservação

Aplicável a qualquer agente, colaborador ou conversa que trabalhe neste projeto.

1. Use este repositório como fonte de referência. Antes de modificar o mod, identifique a versão de base e preserve as alterações existentes.
2. Ao final de cada etapa, salve permanentemente o código-fonte, modelos 3D editáveis, texturas, animações, efeitos, áudios originais/licenciados, documentação, testes e artefatos gerados que façam parte da entrega. Preserve o JAR e os vídeos de teste, quando disponíveis.
3. Publique as novas implementações em uma branch de candidato identificada, mantendo as versões anteriores. Nunca sobrescreva uma versão estável sem autorização.
4. Se o tamanho exigir divisão, publique todas as partes, um manifesto com SHA-256 e instruções de reconstrução verificadas. Não dependa exclusivamente de links sandbox, arquivos temporários, memória de uma conversa ou da Biblioteca.
5. Antes de declarar uma etapa concluída, verifique que os arquivos publicados podem ser recuperados, que correspondem à versão testada e que os testes afirmados realmente passaram. Registre a revisão/commit e as limitações reais. Se a publicação falhar, não declare a entrega concluída: preserve os arquivos localmente e informe o bloqueio.
6. Não inclua segredos, credenciais, dados pessoais, arquivos de terceiros não autorizados ou material protegido sem permissão de distribuição.
7. Preserve a qualidade e a identidade do projeto. Demonstrações devem ser capturas reais da versão indicada; não substitua uma versão nova por vídeo de uma antiga.

Este protocolo é uma exigência de desenvolvimento do projeto; não altera as permissões de acesso de nenhum agente.

## Ambiente de desenvolvimento recuperável (sessões novas)

Antes de trabalhar a partir de uma versão antiga, consulte as branches de candidatos e identifique a revisão completa mais recente validada. O kit de referência de 28/12/2026 é **C99 — 0.14.99-regente-redesign.1**. Baixe o [VillageMind-Astra-DevKit.zip](https://raw.githubusercontent.com/bl366976-del/VillageMind/a1e833f7006fd1cfa78c652eebecaea28490515c/tools/astra-devkit/VillageMind-Astra-DevKit.zip), extraia e execute `python3 setup.py setup VillageMind-Dev --history` em Linux x86-64. Recupera e verifica o JAR completo, snapshots incrementais de fontes, Java 25, Minecraft 26.4.1, Fabric e dependências oficiais; não exige acesso à Biblioteca. O teste de compilação de geometria e os quatro GameTests nativos passaram. A árvore original integral das fontes não está consolidada; preserve os snapshots e compile extensões contra o JAR exato. Não substitua uma versão posterior por C99. Consulte o [manual e as provas](https://github.com/bl366976-del/VillageMind/tree/a1e833f7006fd1cfa78c652eebecaea28490515c/tools/astra-devkit). Atualize o apontador a cada candidato validado mais recente.

## Base atual de desenvolvimento — 01/01/2027

O candidato completo mais recente é **C105 Aurora Solar + Contato 1 (0.15.5-aurora.1+contato.1)**, commit `da3df1186e494426d7c87c2b2f03fb078795abc1`, SHA-256 `a9d17694d5a3c5b0e7d6a51702c7bac5374aa6abf7c29bbdab4771cbfe0cffce`. [Central organizada](https://github.com/bl366976-del/VillageMind/tree/da3df1186e494426d7c87c2b2f03fb078795abc1/candidates/c105-aurora-contato). [Montador C105 Contato](https://raw.githubusercontent.com/bl366976-del/VillageMind/da3df1186e494426d7c87c2b2f03fb078795abc1/candidates/c105-aurora-contato/VillageMind-C105-Contato-Baixar.zip), HTML ou Python. Use o DevKit C99 apenas como ambiente de compilação; não use seu JAR antigo como base de novos recursos. O original C105 do Astra permanece intocado em `615027597d80df7fa88b93b504a302f3984b5988`, SHA-256 `f7bd90e69a249d76a62e72d9da881a8118ca2306a771901a08b02cdcf6967241`. Recompilado byte a byte; as duas versões passaram 67/67 testes nativos no servidor. A correção preserva todos os recursos e não altera as regras da IA. A prova de poses não substitui nova captura do cliente. Não publique músicas oficiais ou as gravações privadas do usuário; os discos do Minecraft devem vir da própria instalação. Consulte a central e as branches antes de avançar.
