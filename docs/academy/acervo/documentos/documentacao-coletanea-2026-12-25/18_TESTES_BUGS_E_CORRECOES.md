# Testes, relatórios e erros — registro verificável

## C18 experimental congelada
JAR `4e834d85a21c63d9029f4d7838c288bf1b53ee37ffd754e24996eb0f65da6f54`. Relatório `fontes/C18/docs/equipe/ciclo18/regression-frozen-audit.json`: 257 gerais +1 reinício +72 golens +31 clay =361/361 execuções, 360 pares classe/nome, quatro processos exit0. Reinício duas fases. fabricação9/9, escudo10/10, reparo12/12. Cliente exato real 53 frames, montagem, ataque6→3,3, reparo físico deslocamento x5,757662b e argila real; trace1 forma,1 impacto,9 passos,1 commit. Contato sintético: C17 31.428/54.648 fora tolerância .5px envelope estendido; C18 54.648/54.648 dentro, gap.4800px, zero penetração/não finitos. Evidências: `QA-C18.md`, `client-frozen-audit.json`, `geometry-frozen-audit.json`, `audio-frozen-audit.json`, `contact-c18-frozen*.log` em `fontes/C18/docs/equipe/ciclo18/`. Resultados históricos adicionais: pasta `fontes/C18/docs/` TESTES-0.6.1 até 0.14.11, C12–C18 em docs/equipe, volumes originais do acervo. Nunca somar diferentes rodadas como se fossem única suite nem ignorar falhas.

## C19 protótipos separados
| Área | Evidência | Situação |
|---|---|---|
| Argila material | RED8 API ausente, exit137 shutdown; GREEN8 exit0: água, calor, apagado/recuperação, ar, 3 guardas reais, persistência e snapshot | Validada isolada; sem regressão integral C19 |
| Argila render | 3 atlas128²,52 cubos/67 partes,312 faces,4530 texels; zero OOB/overlap;54.648 mãos gap.4800;31.994 guard/9.027 nominal | VETO z-fighting real V2, estética e contato não equivalentes |
| Áudio | 4 OGG mono32kHz, .34/.44s, SHA, integridade, debounce80t | Ativo/metadata; integração e audição não demonstradas |
| Rota | Focal RED1/GREEN1; duas físicas baseline falham, duas candidatas falham (12/12 corte,4 serra,0 colocar;7/12 corte,0 serra,0 colocar) | VETO, recorte escritor corrigido não obra |
| Terracota | RED13 esperado exit13 / GREEN13 exit0; real walk, exato bloco+orientação, negativas/refund/restart snapshot | Validada isolada servidor; sem client/renderer/Brigadier específico |

## Backlog de erros, reproduções e critérios
- P0 **ROTA**: conflito VillageBoundRandomStroll vs trabalho e MoveToTargetSink parcial. Lease local bloqueia passeio no foco, física falha. Reproduzir com mesma arena e log Brain/WALK_TARGET/PATH, material conservado, transições corte/serra/construção, 12 toras equivalentes/48 tábuas e casa terminada. ≥2 runs comparáveis + suite361. Não misturar perigo, fuga, sono ou comércio; sem teleporte/timeouts.
- P1 **ARTE**: V2 coplanar waist_coil/belly z=-3.25, faixa preta e colar/costas; possíveis pares loop_top/side Z e side/base Y+Z. Corrigir sem alterar envelope, render todas vistas e guard/livre em game, LOD, SHA exact e repetir54.648 amostras. V1 estética também rejeitada.
- P1 **MATERIAL/ÁUDIO**: água/chuva, lava/fogo, transições e NBT clamp/falha/cooldown/gap/reload, hits dianteiro/lateral/ambiental, cancelamento. Logs únicos seca/molhada, audição real, atlas sync, regressão361. 
- P1 **TERRACOTA**: reparar 1 célula vidrada anterior com orientação cardinal, autorização, não-op, owner, recurso pago, cancel/morte e renderer/UV/pose/audio/cliente. 13 testes isolados são só servidor.
- P2 **GLOBAL**: benchmarks, multiplayer/modpacks, IA global, skins e 96 restantes; zero V2 final. Não alegar conclusão só por compilar.

Cada entrada futura identifica SHA, nome do caso, fixture, XML/log, exit code, data, resultado, versão e próximos gates. Diferencie falha esperada RED de crash, resultado parcial ou inconclusivo. ZIP e fontes anteriores preservados em volumes.
