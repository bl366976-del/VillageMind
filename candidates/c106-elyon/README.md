# Élyon Vesper · O bardo dos corações partidos

**VillageMind 0.15.6-vesper.1 · candidata C106 · Minecraft Java 26.4.1**

[Obter o JAR e ouvir as 100 músicas](VillageMind-C106-Baixar.zip)　·　[Ver a cena no Minecraft](Elyon-Minecraft.mp4)　·　[Ouvir o recital](Elyon-Recital.mp4)　·　[Baixar as fontes](VillageMind-C106-Fontes.zip)

![Duas poses do modelo em estudo no Blender](Elyon-Review.png)

## Instalação

1. Baixe e extraia **VillageMind-C106-Baixar.zip**. Abra **Elyon.html** em um navegador atualizado. Escolha **Preparar JAR** e depois **Salvar JAR verificado**. O montador reúne as 13 partes do GitHub e valida o SHA-256 de cada parte e do arquivo final. A página também permite ouvir ou salvar um OGG por vez.
2. Como alternativa, execute **python baixar.py** na pasta extraída com Python 3.9 ou posterior. Se já tem todas as partes locais, use **python baixar.py caminho/da/pasta**. Não coloque as partes em mods.
3. Faça uma cópia do mundo. Com o jogo fechado, substitua a versão anterior em mods por **villagemind-0.15.6-vesper.1.jar**. No servidor e nos clientes use a mesma versão, com Java 25, Fabric Loader 0.20.1 e Fabric API 0.169.5+26.4.1. A edição Bedrock não carrega este mod.

O arquivo final tem 85.996.804 bytes. SHA-256 esperado

```text
e71e510b3d64b3b5ce0609cd2592899a826de38eb1e2f1131e37eb64a3083239
```

[Manifesto das partes](manifest.json) · [Hashes dos arquivos](SHA256SUMS.txt)

## Primeira serenata

Use uma etiqueta para dar a um aldeão adulto o nome **Élyon Vesper** ou **Elyon Vesper**. Aproxime-se com o Alaúde da Rosa Prateada na mão principal e use o botão direito. O aldeão precisa de espaço no inventário. Em um mundo de teste com comandos habilitados, use `/give @s villagemind:elyon_lute`.

| Bancada | Esquerda | Centro | Direita |
| --- | --- | --- | --- |
| Superior | — | — | Graveto |
| Meio | — | Linha | Pepita de ferro |
| Inferior | Tábuas | Fragmento de ametista | Tábuas |

Fique perto e no campo de visão de Élyon. Ofereça uma esmeralda para contratar uma música, linha para restaurar até 32 pontos de durabilidade, papoula para presentear ou livro e pena para pedir uma história. A memória do aldeão registra o contrato. Dano e ameaças podem interromper a apresentação.

| Ação | Comando |
| --- | --- |
| Conversar, elogiar ou brincar | `/elyon`, `/elyon compliment`, `/elyon joke` |
| Conhecer o passado ou consultar o vínculo | `/elyon story`, `/elyon diario` |
| Recusar, pedir desculpas ou se reconciliar | `/elyon reject`, `/elyon apology`, `/elyon reconcile` |
| Dançar ou encerrar | `/elyon dance`, `/elyon parar` |
| Escolher uma das 100 peças | `/elyon tocar 1` até `/elyon tocar 100` |
| Pedir uma magia | `/elyon magia 1` até `/elyon magia 7` |

As músicas dependem de segurança, estado do instrumento e disponibilidade do bardo. É possível ajustar voice, music e rhythm em `config/villagemind-elyon.properties`. O cliente inicia o áudio ao receber o início da execução nas proximidades. Quem chega depois dos 30 ticks iniciais pode precisar aguardar a próxima música.

### Magias

| Nº | Acorde | Energia | Efeito atual |
| --- | --- | ---: | --- |
| 1 | Ressonância Restauradora | 20 | Cura 4 pontos de vida |
| 2 | Acorde da Coragem | 24 | Força por 7 s |
| 3 | Dissonância Arcana | 18 | Dano e recuo |
| 4 | Valsa das Ilusões | 24 | Lentidão e partículas |
| 5 | Sinfonia Protetora | 32 | Resistência II por 5 s |
| 6 | Réquiem dos Corações Partidos | 50 | Cura, dano, recuo e lentidão |
| 7 | Último Acorde | 70 | Absorção, dano e recuo em emergência |

Durações a 20 ticks por segundo. Os acordes 3, 4, 6 e 7 exigem ameaça. O sétimo também requer no máximo 35% da vida do bardo. Há preparação, custo e recarga. As magias atingem até 16 entidades elegíveis por execução.

## Material e evidências

- [Cena real com legendas em português](Elyon-Minecraft.mp4) com alaúde, recusa, dança, proteção, Pip e Regente Solar. [Recital em outro enquadramento](Elyon-Recital.mp4). Ambos foram gravados no cliente de testes com áudio OpenAL. O palco e a câmera são dirigidos. A IA normal do bardo fica ativa apenas no trecho final da primeira cena. Os vídeos não demonstram uma rotina autônoma completa.
- [Prévia de seis temas](Elyon-Seis-Temas.mp3) e [repertório](tracks.tsv). São 100 peças instrumentais sintetizadas com acompanhamento procedural, 1 h 43 min 19 s no total, com 16.840 ataques de alaúde mapeados. O JAR inclui 36 amostras de vocalização, afinação e sete efeitos mágicos. O arquivo de fontes contém os MIDIs, as partituras, os timbres e os mapas de execução.
- [Estudo de poses no Blender](Elyon-Studio.blend). O modelo de jogo usa 107 nós e 484 cuboides, dois atlas de 512 × 512 e animação em Java. [Revisão visual](REVISAO.md) e [estado dos 300 pedidos de animação](catalogo-animacoes.csv).
- [Relatório de desempenho](Relatorio-C106.md) e [XML do servidor](report.xml). Os 70 testes passaram, sendo três específicos do bardo. Os 100 OGG foram decodificados e conferidos. A verificação audiovisual no cliente cobriu trechos da faixa 001. A amostra de captura por software registrou 19,41 quadros por segundo. A exportação em 30 fps preserva o tempo da captura repetindo quadros.
- [Guia de compilação e créditos](LEIA-ME.md), [código para revisão por linha](review) e [fontes do incremento](VillageMind-C106-Fontes.zip). A compilação foi reproduzida com a base C105. Foram preservadas 5.738 entradas byte a byte e mescladas quatro relativas ao registro do mod, sons e idiomas. A candidata tem 6.025 entradas.

## Pendências para a próxima revisão

Dos 300 pedidos agrupados, 29 têm gesto básico, 148 têm cobertura parcial e 123 estão pendentes. Faltam refinar o contato dos dedos e pés, o tecido durante a dança, a transição do alaúde e a variedade das reações aos discos. A Valsa ainda não cria cópias ilusórias. A rota afetiva, as viagens, as missões, a leitura do diário por páginas e a autonomia prolongada estão incompletas. Restam audição crítica integral, testes de sincronização com múltiplos clientes, descarregamento natural de chunks e medições no Ryzen 7 5700G. A candidata não recebeu aprovação artística ou jurídica final.
