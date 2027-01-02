# Revisão de Élyon no Minecraft • tomada 3 e JAR final

**Parecer** — A terceira tomada é a melhor opção para mostrar a dança, o encontro com Pip e o porte do Orc Solar. A câmera deixou de atravessar o jogador durante a dança. No plano aberto, o orc aparece inteiro. O jogador ainda entra brevemente pela borda esquerda no início desse plano. Para a montagem, priorizar o trecho entre 22,52 e 24,34 s.

A folha de inspeção reúne 28 quadros das sete cenas. Verifiquei os 626 PNGs por amostragem de cor em grade de 96 × 54 pontos por imagem. O mínimo foi de 1.195 cores distintas por quadro, sem a perda extrema de detalhes da segunda tomada. Esse método detecta oclusão uniforme, mas pode deixar passar interferências parciais. Tempos contados desde o marco `SONG` de 350655005400 ns, antes da edição.

| Tempo em segundos | Observação |
|---|---|
| 0,35 a 5,24 | O alaúde está à frente. A mão esquerda desloca-se ao longo do braço do instrumento. A inclinação da cabeça e a abertura da boca variam. |
| 6,00 a 8,79 | O alaúde vai direto para as costas. Duas reverências deixam o topo do cabelo em primeiro plano aos 6,75 e 7,66 s. Para destacar a resposta facial, usar o final do gesto. |
| 9,28 a 11,56 | A câmera permite acompanhar a alternância de braços e pernas. A saia deixa parte da coxa visível quando o joelho sobe. Convém revisar a sobreposição dos painéis nesse gesto. |
| 12,00 a 19,14 | A conjuração ergue ambos os braços. As partículas passam ao primeiro plano e persistem na entrada de Pip. Aos 19,14 s os dois personagens estão mais legíveis. |
| 19,92 a 24,34 | O plano aberto mostra Élyon entre o orc e Pip. A borda do avatar aparece à esquerda nas amostras de 19,92 e 21,07 s. |
| 25,32 a 31,53 | O plano aproxima Élyon e corta parte do orc. A IA foi reativada aos 24,90 s. Os poucos segundos seguintes não permitem avaliar o comportamento de longo prazo. |

## Conferência do JAR

O SHA-256 de `villagemind-0.15.6-vesper.1.jar` coincide com o mod das duas tomadas, `e71e510b3d64b3b5ce0609cd2592899a826de38eb1e2f1131e37eb64a3083239`. O auxiliar de teste é um JAR separado.

- As seis entradas de `art/resources` coincidem byte a byte com o pacote. Estão presentes as cinco classes principais de malha, pose, renderização e integração. O manifesto restringe a integração visual ao cliente. A malha-fonte tem 107 nós e 484 cuboides. O item do alaúde tem 76 elementos. Os atlas normal e de gala têm 512 × 512 pixels. A tomada usa a faixa 1 e não comprova a troca para gala.
- Reexecutei `PoseQA` e `ContactQA` diretamente contra o JAR integrado, com as entradas sintéticas dos testes. Em 6.840 poses, os 107 nós mantiveram transformações finitas. Para 2.496 amostras de cada mão, os percentis 95 das distâncias entre centros dos dedos e alvos foram 0,907 e 0,915 pixel de modelo, respectivamente à direita e à esquerda. Isso mede proximidade geométrica, sem confirmar contato de superfície ou sincronismo com o som.
- Os 100 arquivos de digitação do JAR somam 16.840 marcações, com cordas de 1 a 6 e trastes de 0 a 12. O cliente seleciona uma marcação por vez. A mão não reproduz todos os dedos de um acorde simultaneamente. A boca segue a duração das sílabas, sem articulação fonema a fonema.
- Das 300 solicitações do catálogo, 29 têm gesto básico implementado, 148 têm cobertura parcial e 123 estão pendentes. Os testes exercitam 31 nomes de movimento e 26 variantes de discos. Persistem limites no apoio dos pés, na transição do instrumento, na colisão de tecidos e em rotinas sociais a dois.

## Histórico da tomada 2

**Parecer** — A captura comprova mudanças na pose, no rosto e no manuseio do alaúde. O material bruto precisa de um corte no início da dança. A câmera atravessa o avatar do jogador.

Examinei amostras das sete cenas e contei as cores de todos os 488 PNGs de 768 × 432. Os tempos abaixo são segundos desde o marco `SONG` no registro da captura (816297651732 ns), antes da edição. O JAR usado no teste tem SHA-256 `e71e510b3d64b3b5ce0609cd2592899a826de38eb1e2f1131e37eb64a3083239`.

| Cena | Evidência visual e ressalva |
|---|---|
| Música | Aos 0,90 s, boca aberta e mão esquerda perto das cravelhas. Aos 8,69 s, olhos fechados. Aos 16,18 s, mão próxima ao corpo do alaúde. Cordas, pingente e mechas são legíveis. |
| Recusa | Aos 20,17 s a reverência mostra o topo do cabelo e esconde o rosto. Aos 22,18 s a expressão volta ao quadro. O diálogo aparece no registro do cliente, com a interface oculta durante a gravação. |
| Dança | Cinco quadros de 23,827 a 24,299 s contêm apenas 7 a 15 cores. O personagem fica totalmente encoberto. Recomendo retirar o intervalo de 23,10 a 24,95 s, incluindo a passagem parcial do avatar. Aos 25,21 e 26,21 s veem-se mudança de apoio, braços erguidos e alaúde nas costas. |
| Magia | Entre 27,79 e 30,82 s as mãos sobem e baixam. Partículas claras se espalham pelo palco e persistem na cena seguinte. |
| Pip | Aos 32,19 s há uma piscadela e parte do jogador à esquerda. Aos 36,50 s os dois personagens estão bem enquadrados. |
| Orc Solar e autonomia | Aos 37,98 e 49,09 s o topo da cabeça do orc fica fora do quadro e o jogador ocupa a lateral direita. Para nova tomada, afastar e elevar a câmera. |

O teste usa palco preparado, comandos e aldeão com IA desativada até o marco `AUTO` (43,02 s). O trecho final é curto para avaliar autonomia. A amostra não permite confirmar sincronização fonética ou contato contínuo dos dedos com cada corda. Em ensaio separado, `test/retest.txt` registra 6.840 poses e distâncias p95 de 0,907 e 0,915 pixel de modelo entre centros dos dedos e respectivos alvos das mãos direita e esquerda. Essas distâncias não medem contato de superfície.
