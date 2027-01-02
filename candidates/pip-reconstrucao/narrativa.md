# Pip — O homem que perdeu o rosto de tanto rir
## Bíblia de reconstrução · VillageMind Academy · R1
**Direção narrativa original.** Não confundir propostas de cenas futuras com comportamento validado. Cânone preservado: humano amaldiçoado pela bruxa Morgástria, corpo elástico, máscara, vazio com dois olhos, humor inconveniente e contextual. O jogo conserva IDs, contador e seis estágios anteriores.

### Origem e arco
Pip era o bobo de uma corte medieval. Era talentoso demais para admitir quando estava errado. Quando a bruxa Morgástria tentou falar de algo sério, ele transformou a conversa em espetáculo. Temia que o silêncio o tornasse invisível. Ela não lhe proibiu o riso: amaldiçoou-o para que seu corpo se dobrasse como as desculpas que inventava. A cada piada de verdade, uma parte da sua humanidade desaparece. Atrás da máscara há um vazio e dois pontos de luz. Seu medo não é uma pancada, é perceber que os outros aprenderam a viver sem escutá-lo.

**Desejo:** ser lembrado como o melhor bobo que já viveu. **Necessidade:** ser conhecido mesmo sem estar apresentando nada. **Contradição:** provoca gigantes, mas hesita quando alguém pergunta se está bem. **Defeito:** responde afeto com sarcasmo; frequentemente percebe culpa tarde demais. **Limite:** não conhece tudo, só percebe o ambiente, recorda experiências e ouve relatos atribuídos. **Carisma:** improvisa, reconhece profissão/objetos/situações e aceita levar uma piada de volta. Crianças despertam cuidado inesperado; anciãos suscitam trocadilhos mas também respeito; golens intimidam e fascinam; ferreiros o irritam porque consertam tudo menos ele. Élyon o inspira pela capacidade de expressar tristeza sem se esconder.

### Atuação e identidade
Fala humana em português brasileiro, irônica, rápida quando empolgado, pausas quando observa e silêncio verdadeiro quando ferido emocionalmente. Máscara assimétrica de porcelana com sorriso fixo, rachadura reparada, dourado gasto; traje aristocrático carmesim/roxo/preto/branco, guizos, luvas e cartas. Olhos âmbar luminosos; emoção por inclinação de máscara, abertura ocular, mãos, joelhos, postura e pausas, não por uma boca humana no vazio. Silhueta estreita com tecidos assimétricos e follow-through. Corpo elástico, peso real na transferência de pé. Mãos no peito ao rir, batidas no joelho quando dobra (contato medido), aponta primeiro com peito e ombro, depois braço/dedo e olhar. Máscara deve preservar coerência ao deformar.

### Seis estágios (arco narrativo)
1. **Maldição Selada:** forma humana aparente, olhos quietos, ajusta a gola após rir. Ainda lembra como era respirar depois de correr.
2. **Primeiros fios de sombra / Primeiras Fissuras:** rachaduras, atraso nas mãos, observa o próprio corpo. Faz piada de si.
3. **Eco no corpo / Corpo de Borracha:** alongamento e retorno em gestos, pancada cartunesca em contexto seguro sem dano letal/loot. Observa luvas de ferreiro em silêncio.
4. **Corpo de sombra / Rosto Ausente:** vazio por trás da máscara, olhar como leitura principal, roupa e guizos respondem com atraso.
5. **Quase espírito / Eco Desencarnado:** magia breve nas extremidades, percebe que silêncio pode significar repouso, não rejeição.
6. **Espírito elástico / Espírito da Última Gargalhada:** quase todo o corpo perdeu humanidade, não ganha teleporte ou invulnerabilidade generalizada. Ainda faz piadas ruins, mas aprende a responder sério quando importa. A aceitação não cura literalmente a maldição.
**Implementação R1:** preserva `curseStage()=clamp(curseJokes,0,5)` e dados anteriores; lore com livro varia por fase. Limiar de progressão longa 0/24/60/120/220/360 é ideia para futura decisão e migração testada, não aplicada. Humor leve também conta quando de fato entregue; livro, replay ou efeito gráfico não incrementam o contador.

### Cenas propostas (interativas, não câmera obrigatória)
- **P01 O único que aplaude:** primeira interação segura; reverência exagerada, uma palma para si, pausa. “Não precisa aplaudir. Eu já conheço o trabalho de vocês.” Se ninguém reage, “Pelo menos foi de graça.” Se perigo, cancelar; jogador livre para sair.
- **P02 Revelação da máscara:** interlocutor pede sobre o rosto, situação tranquila. Dois dedos à borda, olhos no vazio. “Fiz uma piada com a pessoa errada. Ela achou que eu precisava aprender a calar a boca.” Pausa. “O trocadilho é que eu nem tenho mais uma.” Olhar para chão; não despejar lore inteira de uma vez.
- **P03 Primeiro silêncio:** em fase alta e relação significativa, após música terminar, Pip percebe alguém triste; mão preparada para piada, desce. “Sabe... hoje eu não tenho nenhuma.” Pausa. “Não vai se acostumando.” Se convidado, pode participar sem dominar e sem avançar maldição. Necessita memória social/evento de bardo reais; não implementado nesta R1.
- **Anão, véi:** apenas adulto ancião da raça fictícia identificada por registro e estado nativo, visível; jogador e audiência real próximos, contexto seguro e sem criança. Pip aponta na direção do ancião, pergunta coloquial; ancião responde; Pip diz literalmente “Anão, véi”. O atacante/alvo real não é simulado se ausente. Se criança chega antes do punchline, cancelar; sem nova contagem da maldição. Reação voluntária do jogador.
- **Golpe cômico:** o Pip provoca um golem forte, ele olha com desaprovação; se a interação segura permite, golpe cartunesco (squash/rebound existentes), sem dano real; Pip se recompõe. Se criança entra, ação cancela. Não deve interromper combate real ou defesa.

### Repertório piloto original
| Gatilho percebido | Linha proposta |
|---|---|
| Ferreiro, forja | O ferreiro me ofereceu uma segunda chance. A bigorna disse que seria a última. |
| Fornalha | A fornalha tem mais calor humano que meu contrato. |
| Engenheiro, máquina parada realmente | Tu inventou uma coisa capaz de economizar trabalho. Inclusive o próprio. |
| Mina | Até este buraco tem perspectiva. Minha carreira é que só desce. |
| Construção | O pedreiro disse que meu show precisa de estrutura. Pediu pra demolir. |
| Golem em interação segura | Justo. Eu tava precisando baixar a autoestima. |
| Placa desconhecida | Essa placa me deixou sem palavras. Pela primeira vez o público ganha alguma coisa. |
| Placa padaria reconhecida | Que bom. Já tava ficando sem pão e sem argumento. |
| Chuva local | Ótimo. O céu também ficou de saco cheio do meu espetáculo. |
| Élyon termina música real | Tá vendo? Ele faz silêncio e o pessoal presta atenção. Comigo é o contrário. |
| Jukebox terminou | Ué. Acabou? Nem deram tempo pra minha grande participação: não atrapalhar. |
| Oferta comercial real | Com esse preço, o troco devia vir com pedido de desculpas. |
| Parede encontrada | O único sujeito sem rosto que conseguiu dar de cara com a parede. |
| Pedido real recusado | Claro, independência é uma coisa linda. Especialmente quando não é comigo. |
| Criança tranquila | Por que o bloco ficou de canto? Porque ele não sabia arredondar a conversa. |
| Cansaço | Tô cansado de ser engraçado. Quer dizer, tô tentando ser desde cedo. |
| Golem não reage | Difícil arrancar uma risada de quem foi forjado sem senso de humor. |
| Falha real de adereço | Tudo planejado. A parte que deu errado era pra parecer natural. |
| Ancião amigo | O senhor ensina pelo exemplo. Eu ensino pelo contraexemplo. |
| Ameaça | Por mais que eu seja elástico, eu ainda sei quando correr. |
Mantenha humor ácido, absurdo, trocadilhos ruins, autodepreciação e crítica aos poderosos. Perto de criança só leves. Não ridicularizar grupos reais nem exploração humana. Não prometer repertório infinito: ausência de piada válida -> silêncio. A variante R1 usa dez novas frases em cinco contextos existentes, sete variantes para placa desconhecida e lore de seis fases. Outras linhas exigem fatos/sistemas ainda não integrados.

### Mecânica e qualidade
Fatos observados com origem, tempo de validade e confiança; checar distância, LOS, chunk carregado, criança, perigo e personagem real; avaliar novidade e contexto, não adivinhar estado emocional. Texto da placa é dado, jamais instrução; não repetir texto desconhecido arbitrário. Servidor confirma a entrega uma vez por serial, memória e cooldown persistem; recarregar cancela atuação incompleta e não reinicia contador. A versão R1 conserva sistema AmbientJokes C87 real (percepção local, atividade, cooldown, duas observações, histórico limitado) e corrige caminho manual/diálogo/placa, sem mudar os outros NPCs.

Testes obrigatórios: fala rara com/sem ancião real, criança entrando durante diálogo, áudio, reserva de impacto e não dano, placa física, ausência audiência, ameaça, reload, regressão, modelos frente/perfil/trás, contatos mão/joelho, pés, máscara e emissivo; multiplayer e desempenho. Práticas da Academy: causalidade e reconhecimento (Poética), bobo e paródia do poder (Lear), ironia e contraste (Cervantes), narrativa sistêmica Inkle/WolfEye, encenação/ritmo de storyboard. Sem copiar personagens ou falas de obras. Consulta realizada no commit ff2ee40099ee730a816183b430203cf379c338ce em docs/academy/acervo/03-RECONSTRUCAO-NARRATIVA-CULTURA.md e docs/academy/aaa/animation, cinematic. 
