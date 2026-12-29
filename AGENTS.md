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
