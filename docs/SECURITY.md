# Permissões e configuração do servidor

Comece com uma cópia do mundo. Restrinja as marcas a operadores e delegue trabalho apenas em áreas próprias. O responsável pode movimentar os bens disponíveis para aquele aldeão. Revogue as permissões e retire os itens antes de trocar o responsável. Mantenha as chaves do provedor fora do projeto.

## Administração e orçamento

| mode | Máximo por ciclo | Intervalo em ticks | Alcance em blocos | Orçamento em µs |
|---|---:|---:|---:|---:|
| economico | 4 | 10 | 32 | 1.000 |
| equilibrado | 12 | 5 | 64 | 2.000 |
| alto ou avancado | 24 | 5 | 80 | 3.000 |
| ultra ou experimental | 48 | 4 | 96 | 4.000 |
| personalizado | agents 1–64 | period 3–40 | range 12–96 | micros 200–5.000 |

Fila rotativa, admissão de até três vezes o limite por ciclo. O limite de tempo é verificado **depois** de cada etapa. Uma busca de caminho isolada pode ultrapassá-lo. Mesmo sem pedidos, uma fila rotativa avalia iniciativas locais em intervalos espaçados. Os episódios de nascimento, dano e morte entram por eventos. Ao descarregar a entidade ela sai da fila e pode ser reinserida quando carregada. Somente os ensaios fixam chunks de uma arena temporária. Perto de outras pessoas, as rotinas vanilla continuam independentes do alcance dos pedidos.

`autonomy=false` desliga a escolha espontânea de visitas e a partilha extra de pão. `social=false` desliga essas ações e nascimentos, dano, notícias, encontros e veto social de troca. Interação direta e memória do jogador continuam. `work=false` bloqueia trabalhos da oficina. `harvest=false` bloqueia extração, plantio e colheita. `build=false` bloqueia construção e reparo. Companhia e retorno à cama são independentes da oficina.

`projects=false` desativa orçamento, obra integrada e aulas. `mentoring=false` desativa aulas. `sawmill=false` desativa a transformação de toras. Os blocos continuam registrados. Para cortar na obra, o texto deve pedir corte explicitamente e a oficina deve ter uma área autorizada.

O operador autoriza regiões por aldeão. Há validação de dimensão, fronteira, dono, permissão de construir, mayInteract, mobGriefing e estado do bloco. A quebra consulta ainda BLOCK_DROPS e PlayerBlockBreakEvents.BEFORE. Um integrador de territórios pode registrar um veto em `br.villagemind.WorkPermission.CHECK` com jogador, aldeão, posição e nome da marca. A integração é cooperativa. Não há detecção universal de terrenos privados. Em um servidor com proteção não integrada, mantenha `work=false` até validar o adaptador. O modo offline de linguagem também funciona com os trabalhos desativados.

## Linguagem opcional

Por padrão nenhum texto é enviado a modelos. Para testar, copie `config/villagemind-language.properties.example` para o mesmo nome sem .example. Em modo `local`, a URL HTTP deve ter host literal 127.0.0.1. O exemplo usa a API compatível com Chat Completions do Ollama e requer um modelo instalado à parte. Em modo `externo`, informe uma URL HTTPS sem parâmetros, um modelo e `consent=true`. Defina VILLAGEMIND_API_KEY no ambiente do processo do servidor. Mantenha segredos fora do projeto. Reinicie o servidor.

O jogador precisa ainda usar `/aldeao ia true` na conversa selecionada. `/aldeao ia false` revoga o consentimento para novos envios. Só segue ao serviço a pergunta não reconhecida, com instruções fixas e nome do modelo. O texto que o jogador digitar pode incluir dados pessoais. O modelo classifica família, notícias, amizade, saúde ou profissão. O servidor monta a resposta com dados locais. Uma solicitação de cada vez, intervalo global de 200 ticks, limite de 32 tokens solicitados, leitura de até 16 KiB e tempo de espera da resposta de 12 segundos. Saídas inválidas voltam ao diálogo nativo. Não há permissão para o modelo solicitar alterações físicas.
