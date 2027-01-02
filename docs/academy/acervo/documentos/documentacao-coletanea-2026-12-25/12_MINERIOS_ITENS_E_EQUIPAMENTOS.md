# 12 | Minérios, itens, materiais e equipamentos
## Registro C18
O [manifesto fonte](fontes/C18/src/main/resources/villagemind/frontier.json) contém **47 materiais** (24 metais, 13 cristais, 10 ligas), ID, nome, cor, faixa Y, frequência, tamanho, nível coleta, durabilidade, velocidade, tipo, item e drop conforme a entrada. Ferramentas de cada material, cinco tipos pickaxe/axe/hoe/shovel/sword, tags de reparo, bloco compactado, ingredientes, minério comum/ardósia quando aplicável, modelos e receitas. Contagem de catálogo não prova balanceamento ou cada combinação testada.
- [Geology](fontes/C18/src/main/java/br/villagemind/Geology.java) registra estanho, prata, bronze e lupa de campo; [Frontier](fontes/C18/src/main/java/br/villagemind/Frontier.java) expande registros/ToolMaterial/tags/geração, [Minerals](fontes/C18/src/main/java/br/villagemind/Minerals.java) e [MiningLexicon](fontes/C18/src/main/java/br/villagemind/MiningLexicon.java) integram prospecção e pedidos. 
- Bronze histórico 280 durabilidade na forja, custo 3 cobre+1 estanho→4 barras; lupa 3 pratas+vidro+bronze. Materiais gerados novos no mundo principal, sem retrogeração por padrão. Fonte [material catalog](fontes/C18/docs/MATERIAL_CATALOG.md), [ofícios](fontes/C18/docs/OFICIOS-0.14.0.md). Forno e receita ativa governam transformação. [FieldKit](fontes/C18/src/main/java/br/villagemind/FieldKit.java) retorna ao trabalho após buscar equipamento, [Temper](fontes/C18/src/main/java/br/villagemind/Temper.java) custo tardio, valida componentes e preserva itens ao cancelar.
- Equipamentos de viagem (capuz/túnica/calça/botas e tecido), ferramentas das ligas/cristais, blocos de profissão, componentes (pó, mistura, placa, engrenagem, transmissão, fio, runa, gema, núcleo, molde), baú mágico e receitas reais. [Catalog](fontes/C18/src/main/java/br/villagemind/Catalog.java), [receitas](fontes/C18/src/main/resources/data/villagemind/recipe), [assets](fontes/C18/src/main/resources/assets/villagemind).

## Inventário de materiais extraído do código, não promessa
| ID | Nome | Grupo | Y | Frequência | Tamanho | Nível | Vida | Vel. |
|---|---|---|---|---|---|---|---|---|
| tin | estanho | metal | -10…82 | 7 | 6 | 1 | 170 | 4.8 |
| silver | prata | metal | -48…28 | 3 | 4 | 2 | 245 | 7.5 |
| zinc | zinco | metal | -12…90 | 4 | 6 | 1 | 154 | 4.5 |
| aluminum | alumínio | metal | 12…124 | 3 | 7 | 1 | 190 | 6.3 |
| nickel | níquel | metal | -44…40 | 3 | 5 | 2 | 350 | 5.8 |
| lead | chumbo | metal | -36…50 | 3 | 4 | 1 | 195 | 4.1 |
| chromium | cromo | metal | -54…12 | 2 | 4 | 2 | 450 | 6.2 |
| manganese | manganês | metal | -60…28 | 2 | 5 | 2 | 380 | 5.7 |
| bismuth | bismuto | metal | -30…40 | 2 | 4 | 2 | 265 | 7.3 |
| platinum | platina | metal | -60…-12 | 1 | 4 | 2 | 580 | 7.9 |
| cobalt | cobalto | metal | -56…16 | 3 | 5 | 2 | 525 | 7.1 |
| titanium | titânio | metal | -60…-8 | 2 | 4 | 2 | 850 | 7.3 |
| tungsten | tungstênio | metal | -62…-24 | 2 | 4 | 3 | 1200 | 6.7 |
| mithril | mithril | metal | -54…-4 | -2 | 5 | 3 | 1300 | 8.4 |
| adamantite | adamantita | metal | -61…-26 | -3 | 5 | 3 | 1820 | 7.7 |
| orichalcum | oricalco | metal | -48…8 | -2 | 5 | 3 | 1350 | 8.2 |
| aetherium | aetherium | metal | 70…180 | -2 | 6 | 3 | 1100 | 9.0 |
| draconium | draconium | metal | -62…-38 | -5 | 5 | 3 | 1920 | 8.7 |
| astralite | astralita | metal | 48…135 | -3 | 5 | 3 | 1070 | 9.1 |
| nocturite | nocturita | metal | -60…-22 | -3 | 4 | 3 | 1510 | 8.1 |
| luminium | luminium | metal | 24…100 | -2 | 4 | 3 | 900 | 8.8 |
| arcanite | arcanita | metal | -44…2 | -3 | 4 | 3 | 1400 | 8.6 |
| celestium | celestium | metal | 96…202 | -2 | 6 | 3 | 1480 | 8.9 |
| umbrium | umbrium | metal | -62…-32 | -4 | 5 | 3 | 1730 | 8.3 |
| mana_crystal | cristal de mana | gem | -42…30 | 3 | 5 | 2 | 320 | 7.5 |
| sun_crystal | cristal solar | gem | 44…122 | -2 | 5 | 3 | 343 | 7.61 |
| moon_crystal | cristal lunar | gem | 0…84 | -2 | 5 | 3 | 366 | 7.72 |
| life_crystal | cristal vital | gem | -28…66 | -2 | 5 | 3 | 389 | 7.83 |
| elemental_crystal | cristal elemental | gem | -38…24 | -2 | 5 | 3 | 412 | 7.94 |
| fire_crystal | cristal de fogo | gem | -60…-40 | -2 | 5 | 3 | 435 | 8.05 |
| ice_crystal | cristal de gelo | gem | 56…148 | -2 | 5 | 3 | 458 | 8.16 |
| wind_crystal | cristal de vento | gem | 68…165 | -2 | 5 | 3 | 481 | 8.27 |
| earth_crystal | cristal de terra | gem | -32…48 | 1 | 5 | 2 | 504 | 8.38 |
| storm_crystal | cristal elétrico | gem | 22…124 | -2 | 5 | 3 | 527 | 8.49 |
| spirit_crystal | cristal espiritual | gem | -46…-6 | -3 | 5 | 3 | 550 | 8.6 |
| void_crystal | cristal do vazio | gem | -62…-42 | -4 | 5 | 3 | 573 | 8.71 |
| sky_crystal | cristal celestial | gem | 80…168 | -3 | 5 | 3 | 596 | 8.82 |
| bronze | bronze | alloy | —…— | — | — | 2 | 280 | 5.5 |
| steel | aço | alloy | —…— | — | — | 2 | 620 | 6.7 |
| reinforced_steel | aço reforçado | alloy | —…— | — | — | 2 | 1050 | 7.2 |
| dark_steel | aço negro | alloy | —…— | — | — | 3 | 1380 | 7.9 |
| mithril_alloy | liga de mithril | alloy | —…— | — | — | 3 | 1620 | 8.8 |
| arcane_alloy | liga arcana | alloy | —…— | — | — | 3 | 1570 | 9.0 |
| celestial_alloy | liga celestial | alloy | —…— | — | — | 3 | 1720 | 9.3 |
| dragon_alloy | liga dracônica | alloy | —…— | — | — | 3 | 2000 | 9.0 |
| redstone_alloy | liga de redstone | alloy | —…— | — | — | 2 | 490 | 7.6 |
| golem_alloy | liga estrutural de golems | alloy | —…— | — | — | 3 | 1500 | 7.0 |

Dados fictícios de balanceamento, não mineralogia física. Geradores reproduzíveis históricos [tools](fontes/C18/tools), data e texturas. Testes [RealTests](fontes/C18/src/gameTest/java/br/villagemind/RealTests.java) forgeMiner/forgeTags/forgeCatalog/forgeMithril/forgeAlloy/survey/extract/tooWeak/stockOnly/ores, ferramentas e smith*. 
## Não concluído
Validação distribuição multi-seed/y, economia de raridade, desempenho worldgen e antigas gravações, ferramentas/armas avançadas específicas (espadas curtas/longas, arcos, escudos, armaduras, cajados, grimórios), lapidação/refino com máquina contínua, ligas dinâmicas, explorações e mapas geológicos, progressão de equipamento extensiva, textura/renderização/sons de cada item. Sistemas de magia não vêm prontos pelo nome do minério. Cada item futuro exige ID estável, custo, receita, função, interação, textura, som/durabilidade conforme tipo e teste de conservação. 
