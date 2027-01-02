# Estudos de campo: como criadores de mods estruturam projetos reais

A referência é o trabalho público dos próprios criadores, não a fama de um mod ou a promessa de que ele roda na mesma versão de Minecraft. Esta pesquisa é leitura de projetos/documentação, não execução de seus JARs ou permissão para copiar arte/código. Verifique licença e suporte a 26.4.1/Fabric antes de qualquer integração; use princípio/experimento original e preserve identidade do VillageMind.

## Estudos por problema
| Projeto dos criadores | O que estudar | Aplicação |
|---|---|---|
| [Sodium, CaffeineMC](https://github.com/CaffeineMC/sodium) | Renderer dedicado à taxa de quadros e consistência, ambiente de build com wrapper, issues de compatibilidade | Investigar render CPU/GPU, batching e foco em frame pacing com testes controlados. Não instalar renderer novo para ocultar bug de arte. |
| [Lithium wiki, CaffeineMC](https://github.com/CaffeineMC/lithium/wiki) e [config detalhada](https://github.com/CaffeineMC/lithium/blob/develop/lithium-fabric-mixin-config.md) | Otimizações com escopo documentado, configurações e exceções | Cada mudança tem invariantes de comportamento, possibilidade de reversão e ABBA. |
| [Create, Ponder](https://github.com/Creators-of-Create/Create/wiki/Internal---Ponder-UI) e [changelog do projeto](https://github.com/Creators-of-Create/Create/blob/mc1.21.1/dev/changelog.md) | Mecânicas visíveis, documentação jogável por cena e evolução de API/tags com bugs concretos | Tutorais interativos do livro de golens, oficinas/anões, montagem de máquinas; cena educacional com estado real, sem copiar Ponder e sem supor compatibilidade loader. |
| [Farmer's Delight](https://github.com/vectorwing/FarmersDelight) e [guia histórico](https://github.com/vectorwing/FarmersDelight/wiki/Old-Getting-Started) | Expansão com foco de papel, ferramentas/rusticidade, uso de ingredientes existentes, feedback | Golem galinho e profissões: produzir um ciclo completo real antes de acrescentar dezenas de sistemas; cada ferramenta tem função e custo. |
| [TerraBlender](https://github.com/Glitchfiend/TerraBlender) | API especializada, foco compatibilidade, docstrings Common/Fabric | Worldgen e biomas como módulo isolado, integrações específicas e versionadas em vez de mudar o mundo inteiro. |
| [CC: Tweaked](https://github.com/cc-tweaked/CC-Tweaked) | API pública documentada, módulos/loader, build logic, limites de dependência | Integração dos NPCs com sistemas externos via contrato/permite, sem mixin amplo ou acesso irrestrito por comando. |
| [GeckoLib](https://github.com/bernie-g/geckolib) e [documentação](https://wiki.geckolib.com/docs/geckolib5_6/) | Biblioteca de easing/keyframes/camadas/cues, contribuição e setup específico | Ajustar máquinas de estados e render nativo do VM, usando biblioteca só quando compatível e necessária. |
| [Mineflayer Pathfinder](https://github.com/PrismarineJS/mineflayer-pathfinder) | Objetivos, custo de movimento e controles de alcance em Minecraft | Estudar padrão de tarefas, não importar runtime JS para mob Java. |
| [Fabric API](https://github.com/FabricMC/fabric-api), [Loom](https://docs.fabricmc.net/develop/loom/) | Módulos públicos, hooks e ambiente | Usar APIs suportadas e ler source/tag da versão real. |

## Roteiro de auditoria de um projeto de referência
1. Ler README, LICENSE/NOTICE, changelog, guia contribuição e versões. Comparar árvore source/resources/build/CI. Registrar commit/tag consultado; não instalar versão aleatória.
2. Escolher uma feature análoga: UI informativa, animação, IA, automação, persistência. Localizar registro, dados, regra server, apresentação client, testes e caminho da criação até uso.
3. Identificar invariantes, mudanças de versão e limites, não apenas copiar nome de classe. Anotar o problema que resolve e alternativa original. Se licença incerta, somente estudo conceitual.
4. Escreva uma ficha de hipótese VillageMind, minimal reproducer, critérios positivos/negativos e desenho próprio. Implementação em candidato com fonte própria, preservar recurso existente antes de integrar.
5. Fornecer comparação jogável, regressões e feedback visual honesto. Rejeitar uma técnica popular se incompatível, lenta ou quebrar a identidade. Qualidade não depende de quantidade de plugins.
### Mini desafios de designer/programador
- Ponder-inspirado: diagrama original 4 estágios de invocação com ações reais, referência de recurso, livro de magia e feedback; instrução sem auto-gerar itens. Teste criativo e survival.
- Farmer's Delight-inspirado: um ciclo colheita/replantio/composteira/baú completo, sem recursos do nada, reserva e falhas.
- Sodium/Lithium-inspirado: validar batching/Culling cosmético sem alterar geometria/IA/dano; comparação ABBA.
- CC:T-inspirado: schema de comando autorizado com versão e erros claros, simular replay, não executar arbitrary code de placas; testes de save/multiplayer.
- GeckoLib-inspirado: duas transições de animação interrompidas, retenção de contato/pose final, prova matemática e cliente; nenhuma duplicação de som ou evento.
