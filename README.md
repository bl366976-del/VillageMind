# VillageMind — Advanced Villager Intelligence
## 0.5.0 · versão de testes para Minecraft Java 26.4.1

VillageMind usa os aldeões do mundo. Cada um guarda seus encontros, parentes e trabalhos. Quem recebe uma notícia sabe se viu o fato ou se alguém contou. A confiança e o luto influenciam a disposição para ajudar. Um adulto pode trabalhar na sua oficina, transportar recursos, plantar trigo, preparar ferramentas e construir um abrigo.

### Atualizar a partir da 0.4.0

Feche o jogo e o servidor. Guarde uma cópia do mundo anterior à atualização. Substitua o mod em todos os clientes e no servidor. Esta versão registra um bloco e um item próprios. Para voltar, restaure a cópia com a versão antiga. Trabalhos antigos conservam a ordem anterior de varredura. O valor padrão de `sawmill` é `true`.

### Da árvore à serraria

1. Para conferir o corte, use uma área de teste plana e livre de construções. Marque uma tora de carvalho central com `/aldeao oficina corte`. Coloque um machado em bom estado no barril de origem e selecione o mesmo adulto para os dois pontos. Veja os comandos em **Primeira oficina**. Use uma mochila sem toras e um barril sem toras para observar o corte.
2. Peça **pegue 64 toras de carvalho**. A nova busca começa pelo centro, sobe por coluna e percorre o terreno em espiral. O aldeão precisa de passagem e visão. Para repetir o cenário controlado, use um perímetro quadrado de 5 × 5 com 16 colunas de quatro toras e remova a tora central depois de marcar a área. Deixe os corredores livres. Consulte a montagem exata em `RealTests.harvestToDelivery`.
3. Monte uma **Bancada de serraria** na grade 3 × 3. Na primeira linha use três barras de ferro. Na segunda, coloque uma bancada de trabalho entre duas tábuas. Na terceira, coloque uma tábua em cada canto e deixe o centro livre. No criativo procure em Blocos funcionais.
4. Feche o painel de conversa. Como operador, olhe para a bancada de serraria a até seis blocos e digite `/aldeao oficina serraria`. Deposite 16 das toras de carvalho na origem autorizada.
5. Diga **serre 64 tábuas de carvalho**. Cada tora consumida rende quatro tábuas, com intervalo mínimo de 20 ticks por operação. Deixe um espaço livre no seu inventário para receber a entrega. O aldeão busca as toras disponíveis na própria mochila ou no estoque. Corte e serragem são pedidos separados.
6. Para um abrigo, reponha 48 tábuas entregues no estoque e marque a fundação com `/aldeao oficina obra`. Peça **construa uma casa pequena**. Veja as dimensões em **Marcas e pedidos**.

A serraria aceita de 4 a 64 tábuas em múltiplos de quatro. **Pegue** pede material existente. **Serre** pede produção. Se o serviço parar, confira a mochila do aldeão e o resultado antes de abrir outro pedido. Para desligar a produção na serraria, defina `sawmill=false` e reinicie.

![Prévia da bancada feita no Blender com as texturas do mod](docs/serraria.png)

*Estudo do bloco no Blender. O cliente gráfico ainda precisa de inspeção.*

### O que experimentar na 0.5.0

| Diga ou faça | Comportamento esperado |
|---|---|
| “Como você se sente?” ou botão de sentimento | O aldeão considera perigos, ferimentos, luto, apoio recebido, amizade e comida. |
| “O que você está fazendo?” ou **Planos** | Mostra o compromisso atual. Durante uma visita pode dizer quem está procurando. |
| “Você consegue me trazer uma pilha de madeiras, por favor?” | Ele pergunta o tipo. Responda “toras de carvalho” e mantenha o estoque acessível. Uma pilha vale 64, duas valem 128. |
| “Você poderia guardar meia pilha de pedras naquele baú?” | Procura 32 pedras para o destino marcado. |
| “Pode colher uma dúzia de cenouras?” | Procura 12 unidades na horta autorizada. |
| “Como terminou meu pedido?” | Recupera o seu último resultado entre até oito contratantes recentes. |
| Deixe faltar material para uma receita | Se a origem estiver marcada e acessível, ele avisa o que falta e verifica novamente a cada 60 ticks por até 1.200 ticks. Reponha no mesmo recipiente. |
| Um familiar fica sem pão | Um adulto com cinco pães ou mais pode ir até ele e ceder uma unidade. Deixe-os próximos, livres, acordados e fora do horário de trabalho. |

**Proteção de árvores.** Como responsável pela oficina, diga “Não corte as árvores perto da minha base”. O aldeão suspende o corte da oficina imediatamente. Selecione o mesmo aldeão estando na base e diga “Minha base fica aqui”. O centro será o bloco do jogador. A faixa protegida se estende por 12 blocos de raio horizontal em todas as alturas. O registro é individual. Para outra oficina, repita a instrução com o outro aldeão. Para refazer a marca, o operador precisa revogar e configurar a oficina novamente. A proteção cobre o corte executado por este mod.

**Convivência.** Quem presencia a morte de um parente pode ficar de luto. Se a autoria vier de terceiros, o aldeão distingue o que viu do que ouviu. Pergunte “O que aconteceu?”. Se o contratante o ferir e for visto, o aldeão interrompe o acordo. Desculpas e atitudes positivas posteriores podem ajudar a recuperar a relação. Uma visita de consolo requer que os dois conheçam a mesma perda familiar.

### Instalar no Windows

1. Faça uma cópia do mundo. Para a primeira experiência, crie um mundo com comandos permitidos, de dia, perto de uma vila.
2. Instale o perfil de **Minecraft Java 26.4.1** pelo [instalador Fabric](https://fabricmc.net/use/installer/) com **Loader 0.20.1** e Java 25. Execute o perfil uma vez e feche o jogo.
3. Em **Win + R**, abra `%appdata%\.minecraft\mods`. Se seu launcher usar outra pasta, abra `mods` nessa instalação. Copie [Fabric API 0.169.5+26.4.1](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.169.5+26.4.1/fabric-api-0.169.5+26.4.1.jar) e **villagemind-0.5.0.jar**. Há uma cópia do mod em `dist/` no ZIP. Use só uma cópia. Os arquivos de teste e o ZIP ficam fora da pasta de mods.
4. Abra o perfil Fabric. Em um servidor dedicado de teste, instale os mesmos dois JARs em `mods/` do servidor e nos clientes. O servidor é responsável pelas regras e pelos dados.
5. Aponte para um aldeão visível a menos de oito blocos e digite `/aldeao conversar`. Outra entrada é agachar e clicar com o botão direito com a mão principal vazia. O clique comum permite o comércio, sujeito à reação social. O cliente gráfico ainda precisa de validação manual.

### Primeiro encontro

Diga **Olá, como você está?** e pergunte **Quem é você?**. A etiqueta de nome tem prioridade sobre o nome gerado. Pergunte **Como está sua família?**, **O que aconteceu?** ou **Você lembra de mim?**. Cada conversa mostra até três pares de mensagens. Fechar o painel mantém a seleção por até 2.400 ticks de inatividade. Para encerrar a conversa, use `/aldeao sair`.

Para oferecer pão, segure-o a menos de três blocos do adulto livre já selecionado e envie `/aldeao falar te trouxe um presente`. Ele recebe uma unidade. Repetir o presente antes de 1.200 ticks ainda entrega o pão, sem repetir o ganho social. Experimente **venha comigo** depois de conquistar a amizade. A companhia usa a navegação do jogo e dura até 2.400 ticks. Há pausas por perigo, distância, comércio, sono ou noite.

| Comando | Uso |
|---|---|
| `/aldeao falar <mensagem>` | Conversar pelo chat com o aldeão selecionado. Aguarde oito ticks entre as mensagens. |
| `/aldeao perfil` | Ver confiança, familiaridade, gratidão, ressentimento, medo e trabalhos. |
| `/aldeao tarefa` | Ver andamento ou o último resultado disponível para você. |
| `/aldeao cancelar` | Encerrar o seu pedido. As alterações feitas no mundo continuam e itens em trânsito ficam com o aldeão. |
| `/aldeao equipar` | Entregar um machado ou picareta da mão principal ao adulto autorizado, livre e próximo. Use de mão vazia para recuperar a ferramenta. |
| `/aldeao diagnostico` | Operadores consultam fila, ciclos e tempos acumulado e máximo do processamento. |

### Primeira oficina e entrega de 64 toras

1. Como operador ou em mundo com comandos, ponha 71 toras de carvalho em um barril. Escolha um adulto próximo e deixe passagem livre. Mantenha a regra `mobGriefing` ativa.
2. Use `/aldeao conversar` e feche a janela. Continue a menos de oito blocos do aldeão, olhe para o barril a até seis blocos e digite `/aldeao oficina origem`.
3. O primeiro operador que marca o local se torna responsável. Para delegar a um jogador online, use `/aldeao oficina responsavel NomeDoJogador`. O responsável precisa poder construir. Ele próprio deve selecionar o aldeão.
4. Peça **pegue 64 madeiras** e responda **toras**. Também funciona `/aldeao falar pegue 64 toras de carvalho`. Se a mochila estava vazia e ninguém mexeu no estoque, devem restar sete. Só contam as unidades transferidas. Se faltar estoque, o aldeão poderá procurar mais na área de corte autorizada.
5. Para desativar as autorizações dessa entidade, use `/aldeao oficina revogar`. Recupere ferramentas e materiais antes de trocar o responsável. O estoque e a mochila são físicos e não possuem contas separadas por jogador.

### Marcas e pedidos

Cada marca pertence à oficina do aldeão selecionado. Use `/aldeao oficina` seguido da palavra da primeira coluna. A escolha do operador autoriza **toda a área** indicada, inclusive blocos colocados por jogadores. Reserve áreas próprias, livres de construções e de reivindicações de terceiros. Marcas valem para as coordenadas, inclusive após substituir um recipiente.

| Marca | Aponte para | Exemplo |
|---|---|---|
| origem | Barril ou baú simples acessível, já aberto se tiver saque pendente | Pegue 12 tábuas de carvalho |
| destino | Outro barril ou baú simples | Coloque 32 pedras naquele baú |
| corte | Tora de carvalho, centro da base de 5 × 5, cinco níveis para cima incluindo a base | Corte 3 toras de carvalho |
| pedreira | Pedra comum, centro de 3 × 3 no mesmo nível com apoio sólido inferior | Mine 3 pedregulhos |
| horta | Cenoura, trigo ou terra arada, centro de 5 × 5 no mesmo nível | Colha 20 cenouras / Plante trigo |
| bancada | Bancada de trabalho real | Fabrique uma picareta de pedra |
| serraria | Bancada de serraria | Serre 8 tábuas de carvalho |
| obra | Bloco de fundação do canto noroeste de uma superfície firme 4 × 4 | Construa uma casa pequena / Repare a casa |

- **Materiais.** Pedra é `minecraft:stone`, pedregulho é `minecraft:cobblestone`. Corte exige machado. Para obter pedregulho, escolha uma picareta que produza esse item. A coleta só toma os drops rastreados. Itens excedentes podem ficar no chão. A horta exige cenouras maduras ou terra arada livre e sementes de trigo na mochila ou na origem.
- **Bancada.** Peça “fabrique um machado de pedra”, “fabrique uma enxada de pedra” ou “fabrique uma pá de pedra”. Cada ferramenta leva dois gravetos e, respectivamente, três, dois ou um pedregulho. A picareta usa três. A receita ativa do servidor deve aceitar a montagem. A ferramenta fabricada é entregue ao jogador.
- **Abrigo.** Disponibilize 48 tábuas de carvalho, espaço livre de quatro blocos de altura acima da fundação e acesso pelos lados. O lote cresce em +X e +Z, com entrada para o norte, duas aberturas e teto plano. O reparo preenche lacunas do mesmo projeto. Cama, porta, vidros, iluminação e decoração ficam a cargo do jogador.
- **Sequência.** Durante um serviço seu, peça “Quando terminar seu trabalho, volte para sua casa”. O aldeão usa a memória da própria cama na dimensão carregada. A chegada é confirmada ao alcance dela. O pedido também aceita “Volte para casa”.
- **Interrupções.** Pontos de coleta inacessíveis podem ser adiados. A busca guarda até 12 pontos adiados. Nas novas ordens de corte, cada ponto pode voltar à fila uma vez durante a revisão. Um pedido por aldeão, até 512 unidades por solicitação e prazo de 12.000 ticks, incluindo pausas. Permaneça na mesma dimensão e dentro do alcance do perfil. Se a aproximação ficar bloqueada, libere espaço e consulte o resultado antes de repetir. Um pedido novo usa a quantidade solicitada novamente.

### Ajustes

O arquivo `config/villagemind.properties` é criado no primeiro uso. Reinicie depois de editar. Comece no modo equilibrado. Use `mode=economico` para reduzir o trabalho por ciclo. Os exemplos e a descrição dos limites estão em `config/` e `docs/ENGENHARIA.md`. A conversa padrão funciona offline. O interpretador opcional é desativado na instalação.

### English quick start

Use Minecraft Java 26.4.1, Java 25, Fabric Loader 0.20.1 and Fabric API 0.169.5+26.4.1. Install VillageMind and Fabric API on the client and server and use a test world. Look at a villager and run `/aldeao conversar`. The dialog has English labels. The Plans and How do you feel? buttons show intent and mood. Some inputs work in English, including “hello”, “family”, “bring 64 oak logs”, “follow me”, “plant wheat”, “craft a stone axe”, “saw 8 oak planks” and “cancel”. Most replies are in Brazilian Portuguese. An operator must assign a workshop before physical work.

### Conteúdo do projeto

- `docs/ENGENHARIA.md` descreve compilação, dados, permissões, integração opcional, compatibilidade e limites.
- `docs/VALIDACAO.md` registra cenários, medições e pendências. `docs/evidencias/` contém as saídas das ferramentas.
- `src/main` implementa o mod. As pastas `test`, `gameTest` e `bench` contêm testes separados. O pacote inclui Gradle Wrapper e `tools/verify.py`.

- [Roteiro e catálogos](ROADMAP.md) · [Próximas tarefas](TODO.md) · [Limitações](docs/KNOWN_ISSUES.md) · [Histórico](CHANGELOG.md)
