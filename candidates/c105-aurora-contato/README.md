# VillageMind · C105 Aurora Solar + Contato 1

**Atualização mais recente validada em 01/01/2027.** Integra o Regente Solar finalizado pelo Astra e mantém a correção de orientação da bainha introduzida na C104 Contato. É um candidato testado, não uma substituição automática do mundo ou da branch main.

## Jogador
- [Baixar C105 Contato](VillageMind-C105-Contato-Baixar.zip): extraia e abra Montar-C105-Contato.html ou execute montar-contato105.py (Python 3 + curl).
- [C105 original do Astra](https://github.com/bl366976-del/VillageMind/tree/615027597d80df7fa88b93b504a302f3984b5988/candidates/c105-aurora): versão intacta; instruções de invocação e vídeos.
- [Montador original C105](https://raw.githubusercontent.com/bl366976-del/VillageMind/615027597d80df7fa88b93b504a302f3984b5988/candidates/c105-aurora/VillageMind-C105-Baixar.zip), com sessão de reações usando músicas locais.
- Minecraft Java 26.4.1 + Java 25 + Fabric Loader 0.20.1 + Fabric API compatível. Faça backup do mundo. Instale apenas um JAR VillageMind na pasta mods. Mesmo arquivo no cliente e servidor.

## Desenvolvedor
- [Fontes C105 Astra](https://raw.githubusercontent.com/bl366976-del/VillageMind/615027597d80df7fa88b93b504a302f3984b5988/candidates/c105-aurora/VillageMind-C105-Fontes.zip).
- [Fontes da correção e provas independentes](VillageMind-C105-Contato-Fontes-e-Provas.zip).
- [DevKit recuperável C99](https://github.com/bl366976-del/VillageMind/tree/a1e833f7006fd1cfa78c652eebecaea28490515c/tools/astra-devkit): ambiente de compilação; a base jogável agora é C105, não C99.
- [Integridade e diferenças por arquivo](integrity.json); [checksums](SHA256SUMS.txt).

## Status verificado
- Original: 67/67 testes do servidor Fabric; recompilação idêntica ao JAR do Astra.
- Contato: 67/67 testes do servidor Fabric; 5.742 arquivos, só 2 alterados (classe de orientação do machado e versão); todos os 3.594 assets preservados. 5.382 poses de bainha sem inversões, 782 pares de contato, 1.281 amostras da nova curva de invocação com 161 pares de contato.
- O gesto da bênção, a descoberta dos 23 discos, a memória persistente e a entrega única após recarga permanecem testados. As poses são testes geométricos, não uma nova captura nativa. O cruzamento haste/antebraço em outros gestos continua pendente.
- Vídeos, faixa original e fontes do Astra preservados e verificados por hash; os vídeos existentes são da versão C105 original, não da variante. Discos oficiais não são redistribuídos.
- Nenhuma versão removida, nenhum merge de código em main.

JAR original SHA-256: `f7bd90e69a249d76a62e72d9da881a8118ca2306a771901a08b02cdcf6967241`
JAR Contato SHA-256: `a9d17694d5a3c5b0e7d6a51702c7bac5374aa6abf7c29bbdab4771cbfe0cffce`

## Histórico técnico recuperável
[C99](https://github.com/bl366976-del/VillageMind/tree/candidate/c99-sprint/candidates/c99-sprint/delivery) · [C100](https://github.com/bl366976-del/VillageMind/tree/candidate/c100-juramento) · [C101](https://github.com/bl366976-del/VillageMind/tree/candidate/c101-regente) · [C102](https://github.com/bl366976-del/VillageMind/tree/candidate/c102-vigilia) · [C103](https://github.com/bl366976-del/VillageMind/tree/candidate/c103-compasso) · [C104 original](https://github.com/bl366976-del/VillageMind/tree/candidate/c104-cadencia) · [C104 Contato](https://github.com/bl366976-del/VillageMind/tree/candidate/c104-contact-fix) · [C104 testes nativos](https://github.com/bl366976-del/VillageMind/tree/candidate/c104-native-proof) · [C104 discos provas visuais](https://github.com/bl366976-del/VillageMind/tree/candidate/c104-discs-user-final-visual) · [C104 estudo de braço não promovido](https://github.com/bl366976-del/VillageMind/tree/candidate/c104-arm-kinematics) · [C105 original](https://github.com/bl366976-del/VillageMind/tree/candidate/c105-aurora).
