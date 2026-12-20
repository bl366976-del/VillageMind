# Histórico

## 0.7.0 · 20/12/2026 · versão de testes

- Oito rostos, quinze trajes e acessórios em camadas para os aldeões existentes. Aparência clássica configurável por cliente.
- Passos, pose no ar, respiração, pálpebras e gestos acionados por conversa, aula, trabalho e transferência real de itens.
- O companheiro acompanha mudanças de ritmo, desacelera na aproximação e olha para o jogador perto dele.
- [Ensaios](docs/TESTES-0.7.0.md) com modelo de cliente, servidor Fabric e captura em mundo plano.

## 0.6.1 · 20/12/2026 · versão de testes

- O aprendiz pode tomar a iniciativa de procurar um professor conhecido. O encontro exige uma nova conferência da mesa, do vínculo e das condições da aula.
- Orçamento e retirada compartilham o cálculo de materiais. A previsão diferencia tábuas prontas, toras para serrar, falta e sobra. Se o recipiente estiver inacessível, o orçamento considera só a mochila.
- Com insumos suficientes, o aldeão testa os lotes na cópia da mochila antes da retirada. Isso evita retirar toras que caberiam sozinhas, mas impediriam a entrada das tábuas.
- Oito novos GameTests de servidor e conferência da previsão no cenário de obra mista. [Resultados](docs/TESTES-0.6.1.md).

## 0.6.0 · 20/12/2026 · versão de testes

- Mesa de projetos, orçamento de abrigo, retirada de insumos mistos, corte opcional, serragem e obra no mesmo pedido.
- Reserva temporária de lote, revalidação do terreno, aprendizagem por prática, aulas entre adultos e lembrança do professor.
- Entregas agrupadas no corte, adiamento da parte alta de troncos bloqueados e controle de espaço na mochila.
- Registros de interrupções, trajetória da construção, ensaios de retomada e conferência do conteúdo do JAR.

## 0.5.0 · 19/12/2026 · versão de testes

- Corrige perdas no corte junto a bordas e revisita colunas bloqueadas com limite persistido. Mantém a leitura dos pedidos antigos.
- Acrescenta Bancada de serraria, receita, saque, etiqueta de machado, modelos, três texturas originais e localização pt-BR e en-US.
- Acrescenta produção de tábuas em lotes, validação da receita ativa, espera por material, retomada e entrega física. A estação é opcional por configuração.
- Amplia os GameTests e permite repetir as rodadas com `--repeat`. Isola diretórios por versão e usa extração temporária para as dependências.
- Instalar no cliente e no servidor. Manter uma cópia do mundo anterior.

## 0.4.0 · 19/12/2026 · versão de testes

- Visitas espontâneas com rota até o interlocutor, escolha entre quatro intenções, interrupção por risco e preferência por familiares e amigos.
- Luto com intensidade decrescente, consolo com vínculo e conhecimento compartilhado, reconciliação gradual e autoria de incidentes distinguida da observação da morte.
- Resultados recentes por jogador, cancelamento do acordo após agressão, respostas sobre sentimentos e intenções. Diálogo com seis botões e entrada de texto.
- Interpretação de pedidos corteses, pilhas, dúzias, desambiguação de madeira e uma área de exclusão de corte por oficina.
- Retomada após reposição, busca de pontos alternativos e rota para recolher itens em desnível.
- A partilha espontânea de pão durante encontros respeita pedidos em andamento. A carga estendida acompanha entregas e intervalos acima de 50 ms por 72.000 ticks.
- Verificação de migração de NBT da 0.3.0, ida e volta do pacote de diálogo e novas regressões sociais e de trabalho.

## 0.3.0 · 19/12/2026 · versão de testes

- Portabilidade para 26.4.1, Fabric e Java 25. Gradle Wrapper, verificação por hashes e GameTests executáveis em servidor.
- Reconstrução dos módulos experimentais da série 0.2 a partir da base disponível. Diário anexo à entidade, cópia anterior, relatos, família e confiança.
- Diálogo nativo, comandos, intenções em português e parte em inglês. Integração optativa de classificação de assuntos.
- Oficina, fila, entrega, depósito, ferramenta, corte, pedra, plantio, colheita, receitas de quatro ferramentas, abrigo, reparo e retorno ao lar.
- Verificação de estoque compartilhado e carga com até 200 aldeões. O relatório desta distribuição corresponde à versão 0.4.0.

## 0.1.0 · base anterior

Projeto original para 1.21.11, regras de conversação, contatos e persistência em arquivo de propriedades. A migração recupera os campos indicados no manual técnico.
