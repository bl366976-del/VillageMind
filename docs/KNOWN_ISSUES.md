# Limitações e reprodução

- **Corte**. A área mede 5 × 5 × 5. Um obstáculo fora do alcance, uma queda em ravina ou uma copa alta podem deixar o material no chão. A ordem pode terminar parcial. Confira o último resultado e o saldo antes de pedir o restante. A rodada de regressão usa terreno plano.
- **Cadeia de madeira**. O jogador transfere as toras recebidas para a origem e abre o pedido de serragem. Para a obra, transfere as tábuas novamente. O servidor não reserva automaticamente o material de uma ordem para a seguinte.
- **Estoque compartilhado**. A mochila pertence ao aldeão. Quem assume a oficina pode utilizar o estoque existente. Reserve estações por responsável.
- **Serraria**. O lote precisa de espaço e da receita ativa com rendimento exato de quatro tábuas sem restos. A perda da estação cancela a produção na verificação seguinte. Pedidos interrompidos podem deixar material no inventário do aldeão.
- **Escala**. Os percentis dependem da arena e do processador. Há picos acima de 50 ms. O perfil econômico pode ser testado em máquinas com picos frequentes.
- **Cliente e rede**. A busca criativa foi exercitada no evento do Fabric. Renderização, autenticação, conflitos com outros mods, multiplayer com contas distintas e tradução integral ainda precisam de validação.
- **Ferramentas**. A API de jogador simulado emite avisos de remoção futura. O ambiente de ensaio registrou falha de DNS dos serviços Minecraft e avisos de acesso nativo durante a inicialização. Os testes usam jogador simulado local.
- **Logística**. Um pedido interrompido em 18.807 abertos no teste longo. O contador agregado registra a saída sem sucesso. A causa individual precisa de registro em nova execução.
