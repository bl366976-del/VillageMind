# Sistema multiagente — coordenação, ciência e qualidade

## Papéis definidos pelo criador
| Papel | Responsabilidade primária | Entrega verificável |
|---|---|---|
| 01 Diretor executivo/chefe | visão, prioridades, integração, tarefas, dependências, versionamento e governança | checklist da versão e checkpoint |
| 02 engenheiro/software/IA | Java/Fabric, algoritmos, mecânicas, persistência, desempenho, testes | patch limitado, build, RED/GREEN e integração |
| 03 direção artística | identidade visual, personagens e materiais, texturas profissionais, conceito e referências | prancha original e atlas verificado |
| 04 modelagem e animação | rigs, articulações, transições, contatos, interpretação de peso | modelo editável, testes de pose, render e cliente real |
| 05 compositor e áudio | trilhas originais, efeitos contextuais, material e variações, acessibilidade | arquivo licenciado/original, volumes, sincronização e prova de áudio |
| 06 QA/diretor de qualidade e inovação | revisão independente, critério mensurável, crítica, balanceamento e veto | relatório aprovado/reprovado com evidência e justificativa |
| 07 P&D | pesquisa científica e técnica interdisciplinar, referências e experimentos | relatório fonte original + viabilidade, custos, riscos e validação |

O usuário também pediu um agente adicional que aponte erros e jogadores exigentes. Tratar essa especialidade como auditoria/experiência do papel 06 com revisão extra independente quando possível; não alegar um oitavo agente permanente quando não existe. O número de agentes paralelos depende do contexto real de execução. Na C18 existiram agentes reais de pesquisa, QA, programação de montagem, escudo, arte, áudio e investigação de rota, além da coordenação; na C19 os agentes de P&D, QA, material, arte, áudio, Terracota e rota trabalharam em tarefas efetivas limitadas por concorrência. A presença de um agente não significa que a funcionalidade foi implementada.

## Contrato compartilhado
Antes de cada lote: ler 01, 25, 26, 29, prompt original aplicável e a ficha específica (golem/profissão/sistema). P&D entrega fontes à auditoria primeiro, depois ao programador/artista/animador/áudio. QA verifica desenho e mecânica antes da produção. Desenvolver em cópias isoladas, informar ownership de arquivos, combinar eventos autoritativos do servidor e frames de cliente, evitar sobrepor alterações. Uma especialidade pode estar inativa; documentar a lacuna em vez de simular trabalho.

Cada worker registra resultado demonstrável, o que tentou, o que falhou, custo, hash e caminho relativo no mesmo repositório de conhecimento. Chefia integra somente as partes compatíveis e reexecuta regressões. Auditor tem poder de veto inclusive sobre design e gestão. User feedback sistêmico (“muito amador”, “NPCs duros”, “muito simples”) reabre gate, não é mera mudança cosmética. Nenhum resultado recebe nota 9 inventada, nenhum mod inteiro declarado concluído por uma única passagem de teste.

## Fluxo operacional de atualização
Recuperar → pesquisar → validar referência → especificar critérios → implementar → compilar → testes negativos/positivos → auditoria → corrigir → regressão → ensaio em cliente/servidor → documentar → preservar versão. Em consolidação documental sem autorização de implementação, só leitura, classificação e preservação; protótipos em andamento ficam isolados, nunca promovidos implicitamente.
 
## Estratégia de modelos
GPT-6.3 Astra: arquitetura, revisão profunda, bugs, otimização e ciência quando realmente selecionável. GPT-6.2 Sol Instant ou modelo normal: planejamento, implementação preliminar, pesquisa e documentação. Dot coordena as etapas e consolida. Registro histórico: chamadas do Astra via Codex em conta ChatGPT recusadas como modelo não suportado; não houve uso nem confirmação de renovação de franquia. Proibido comprar créditos adicionais. Trabalhar com recursos disponíveis, sem falsas alegações de autonomia ilimitada.

## Critérios QA
Para cada mudança: qualidade técnica, cognição, estabilidade, CPU/RAM, arte, movimento, som, imersão, originalidade, jogabilidade, compatibilidade, escalabilidade e manutenibilidade; avaliação 0–10 com evidência justificável ou “não avaliado”, a meta é 9, não um carimbo. Rejeitado: não integrar. Cliente real, screenshots e áudio de edição são explicitamente distintos de render e gameplay ao vivo.
