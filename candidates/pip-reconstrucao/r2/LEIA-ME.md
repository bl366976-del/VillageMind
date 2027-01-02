# Pip R2 — nova direção visual e refinamento de movimento
Este candidato **não substitui automaticamente** o R1, a base anterior nem main. O R1 está reprovado artisticamente. Consulte a comparação e o registro da aplicação da Academy.
- Modelo de 153 cubos e 29 partes com pivôs de mãos, pernas, pés, caudas, guizos, olhos e máscara; atlas físico 512². Comparativo de vértices/UVs baked de três revisões; render de estúdio, não gameplay.
- 918/918 faces baked verificadas. Transições em sequência a 30/60 fps, 1.998 amostras; redução de 53,92% no salto máximo do braço apontando na amostra de estágio 3/30fps. Não é prova de colisão universal.
- Testes nativos de servidor 10/10 em cada uma das duas bases candidatas; sem modificar IA ou conteúdo de outros personagens.
- Preserva melhorias funcionais e 30 sons do R1. Não há nova dublagem nem novo conteúdo de narrativa além do R1. Resolução e autoria referenciadas na pesquisa; revisão independente e aprovação do criador pendentes no cliente real.
## Montar (a partir do JAR completo já autorizado do próprio VillageMind)
Extraia Pip-R2-Atualizacao.zip e execute em Python 3.12: python3 assemble.py caminho/da/base.jar caminho/novo-pip-r2.jar
O montador recusa hash desconhecido e sobrescrita; não baixa músicas. Não instale dois JARs juntos. Faça backup do mundo. Confira os hashes.
- C105 Contato base a9d17694d5a3c5b0e7d6a51702c7bac5374aa6abf7c29bbdab4771cbfe0cffce → R2 4fb99c6742a36ee976816b30b98ceff18dfac32cb4bc89bf963c76ae1ce06841
- C106 base e71e510b3d64b3b5ce0609cd2592899a826de38eb1e2f1131e37eb64a3083239 → R2 f146d44593c527a36b0d114afda3ea956a4ed806b36ba8f713c83c8fc0422092
C105 Contato mantém a correção de SolarCarry. C106 conserva o material do bardo, mas já continha a regressão de SolarCarry antes deste trabalho. Não promover sem validação do cliente.
