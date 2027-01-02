# Élyon Vesper • pacote de arte e animação para VillageMind

Esta entrega contém as fontes do módulo visual e a cena editável. Faz parte do projeto integrado. Não funciona como mod independente. A imagem de revisão foi renderizada no Blender 4.3 com duas poses geradas pela classe Java. É uma verificação de forma, cor e contatos aproximados, sem os shaders do Minecraft. A cena contém hierarquias de objetos e duas poses estáticas. A animação em tempo real está em ElyonModel.java.

## Estrutura

- build_rig.py gera rig.json, ElyonMesh.java, o modelo do item e o registro de apresentação. O corpo usa 107 nós e 484 cuboides, contando detalhes e acessórios. A escala usa 16 unidades por bloco. O eixo Y cresce para baixo, a frente aponta para −Z e os ângulos usam radianos.
- Atelier.java lê palette.tsv e sintetiza os dois atlas de 512 por 512 pixels. Os 48 materiais são compartilhados por cubos. Os mapas variam a cor e a trama dos tecidos para as apresentações de gala. As coordenadas lógicas de 256 por 256 usam duas amostras por unidade. A distribuição das faces é gerada pelo ModelPart.
- ElyonBake prepara o renderer no carregamento dos recursos. ElyonRoute consulta o identificador do aldeão e a pose ativa antes de escolher o renderer. Bebês e outros aldeões continuam no caminho preexistente. O módulo precisa de ElyonClient.Pose do projeto, Minecraft 26.4.1 e Java 25. Registrar villagemind_elyon_art.mixins.json apenas no cliente.
- Cada pulso do alaúde usa corda, traste e peso de ataque. O braço de digitação segue o eixo do braço do alaúde com distância exponencial dos trastes, o outro antebraço aponta à roseta. Os cotovelos são resolvidos por duas barras e polo lateral. A dobra das pernas usa a fase da caminhada. A capa responde ao passo e ao movimento do tronco. O rosto acompanha o olhar da entidade e o envelope vocal. Detalhes pequenos saem a partir de 28 ou 47 blocos.

## Verificações e limites

A partir de art/ com o ambiente de desenvolvimento configurado no diretório pai, executar em ordem:

    java Atelier.java
    python build_rig.py
    python catalogue.py
    bash check.sh
    bash qa.sh
    blender -b -t 2 -P studio.py

Os testes usam o client.jar e PoseQA com uma classe de entrada sintética em test/. Excluir test/ do build de produção. Os scripts precisam de um arquivo env no diretório pai definindo PATH para Java 25 e CLASSPATH para o cliente, loader, API e bibliotecas. PoseQA verifica 57 entradas, cada uma com 120 amostras, nos três níveis de detalhe. São 31 nomes de movimento e 26 entradas derivadas para discos. O teste detecta referências inválidas e valores não finitos. Não mede FPS, qualidade narrativa, colisão ou sincronismo acústico. O tempo registrado inclui a escrita das poses intermediárias.

O catálogo de 300 solicitações preserva os agrupamentos originais por ponto e vírgula. As colunas de duração, máscaras e prioridade descrevem a direção de cada base e dependem da cena que a aciona. A prioridade numérica é uma referência editorial. O cliente resolve precedências por estado. A classificação indica cobertura visual do pedido, não 300 clipes. Ainda faltam gestos em dupla, leque, muitas rotinas e reações ambientais. As poses de guardado e execução usam encaixes diretos. O apoio dos pés é aproximado. Permanecem pendentes transições completas, colisão de tecido e precisão de dedos em polifonia.

Geometria, atlas e código deste módulo foram desenvolvidos para VillageMind com base na referência fornecida por Nick. Sem peças baixadas, nem texturas ou áudio de terceiros neste módulo. Os direitos sobre a referência visual não foram verificados de forma independente.
