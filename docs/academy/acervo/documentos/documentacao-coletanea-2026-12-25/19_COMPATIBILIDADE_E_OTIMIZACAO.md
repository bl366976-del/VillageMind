# Compatibilidade e otimização

## Ambiente congelado / evidência
Alvo C18 Minecraft Java26.4.1, JDK25, Fabric Loader0.20.1, Fabric API0.169.5+26.4.1. JAR SHA4e834d85a21c63d9029f4d7838c288bf1b53ee37ffd754e24996eb0f65da6f54, fonte SHA99f31808afeafbcf327de175b12ae7ccb6875ddbde64f5d7ebf8a0f0c0e2f93d. Gradle passou e 4 servidores exit0; cliente exato montagem/defesa/reparo (53 frames). Laboratório não garante PC do usuário, rede real, modpacks, Create/Mekanism, versões diferentes. Não há confirmação FPS/MSPT/TPS/RAM/GC de C18/C19 em escala real.

## Medições históricas reais
`fontes/C18/docs/PERFORMANCE_REPORT.md` 0.14.0: arena curta 10 transportadores, 6.000 ticks, 2.611 pedidos/2.603 entregues/0 interrompidos/8 ainda em curso, 166.592 unidades de entrega recicladas, 640 toras conservadas em amostras, mediana1,7503 ms/tick, p95 4,2430ms; 3 amostras>50ms, máximo764,2973ms. Sem derrubar árvores. Populações 10/50/100/200 em arena fechada, 1.000 amostras pós aquecimento, 3 CPUs lógicas, JFR, mediana/p95 sem e com mod:
| Entidades | Mediana s/ | Mediana c/ | p95 s/ | p95 c/ | Max c/ |
|---:|---:|---:|---:|---:|---:|
|10|1,0545|1,1707|2,3307|2,4430|7,1833|
|50|2,5645|2,2832|4,1368|4,7127|22,7612|
|100|3,5864|3,6755|6,5297|5,8975|29,3521|
|200|8,5695|8,9107|13,2740|13,7800|81,4240|
Heap amostrado logística 289,0–825,2MiB. Não prova vantagem de desempenho, hardware real, FPS, TPS sustentado, carga de 200 serviços simultâneos. Dados originais em `fontes/C18/docs/metricas-0.14.0/`; repetir em C18/futura.

## Restrições atuais
Trajetória real, autoridade servidor, contato sem teleporte, sem recurso mágico. C19 material protótipo synced int0–100 padrão50, amostra20 ticks contínuos, máximo6 células previamente loaded, não force chunk/catchup offline, rates água/calor±5, chuva+2, ar−1/60ticks acima50, sem HP/cargo alteração. Cliente 3 atlas128², 52 vs36 cubos,67 vs51 partes (44% mais cubos), custo não medido; sem shader obrigatório. Áudio debounce80t WeakHashMap por entidade, som original, medir mapa após unload. Terracota replaneja até1/20ticks quando precisa, 4 candidatos cardinais, TTL1200, lease dimensão/expiração/rechecks; auditar custo entity scans. C19 rota lease curto só escritor vanilla, VETO caminho.

## Protocolo de compatibilidade e benchmark futuro
1. Mesmo seed/mundo/arquitetura, JDK, flags, view/sim distance, memória/mods; 60–120s warmup, 5min medição ≥3 amostras, registrar hardware/OS. Populações0/25/50/100/200 e mistura real de jobs, perigo e chunks. MSPT p50/p95/p99, TPS, CPU, heap/GC, path plans, chunks/network per entity, FPS/frame time. 50ms é orçamento de20TPS, meta comparada ao baseline e hardware; resultados não inventar. Overload em teste paralelo não é benchmark.
2. Singleplayer, servidor dedicado e 2 players survival non-op reais e operador, logout/rejoin e restart, cópia C18→novo candidato, mudança de gamerule/mayBuild/claim durante ação e concorrência. Mods Create/Mekanism e proteção opcionais apenas com versão/API/teste, sem dependência obrigatória. Ler codecs/IDs, rollback por BACKUP; não garantir abrir mundo com entidades novas em versão antiga.
3. Modelos/áudio em ≥20 entidades, LOD, z-fighting, sincronização pose/estado, toggles/volume, efeito material, legibilidade. AI LOD/event scheduler e HTN são propostas pesquisadas, não recursos completos. Sem telemetria externa sem consentimento e sem LLM obrigatório. C18 experimental, C19 material e #007 isolados, arte e rota vetadas.
