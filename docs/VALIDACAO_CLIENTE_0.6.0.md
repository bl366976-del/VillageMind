# VillageMind 0.6.0: primeira tentativa de cliente gráfico

O JAR da Library é idêntico ao do ZIP e tem SHA-256
`4c99b247c11c65a4a97342962c42783fdb3a729638e24410a44fd69b6afc8dd9`.
A verificação de pacote confirmou as duas bancadas, texturas 16 × 16 e traduções.
O bundle de origem passou no `git fsck --full`.

## Execução local

- Binário de cliente e bibliotecas oficiais do Minecraft 26.4.1, metadados oficiais
  do Fabric Loader 0.20.1, Fabric API 0.169.5+26.4.1 e JDK 25.0.5.1.
- A JVM entrou no ambiente `Knot/Fabric Env=CLIENT` e listou o VillageMind
  0.6.0. Isso é detecção do mod, não inicialização gráfica bem-sucedida.
- Xvfb não conseguiu abrir sockets locais. A primeira execução do cliente
  terminou com `Unable to initialize SDL: No available video device`.
- Também houve falha de DNS na descoberta dos serviços Minecraft.
  Nenhuma conta do usuário foi usada; não se tentou entrar em servidores.
- Não foi aberto mundo, não houve inspeção de textura em jogo nem captura.
  POM do Loom 1.19.7 alcançável via HTTP; resolução completa não comprovada.

## Aceite da próxima tentativa

Usar ambiente com display funcional e drivers compatíveis: iniciar um mundo
descartável, ver os dois itens no criativo, colocar as bancadas, verificar
topo/lado e tradução PT-BR, registrar o comportamento com insumos de teste
e guardar screenshot ou vídeo do próprio Minecraft. A arte ilustrada do Work
não é captura do cliente. Deixar a base original intacta.

## Checagem independente de dados arquivados

`python3 tools/audit_evidence.py` conferiu os mesmos 60 casos em três XMLs de
servidor, três XMLs de leitura, 1.726 linhas da obra e 289 amostras de carga.
Verificou contagem, ausência de casos vazios, falhas ou pulos, conservação
e a condição final. A auditoria não executa o jogo; verifica os registros.
`python3 -m unittest discover -s tools -v`: 11 aprovados, incluindo rejeição
de teste ignorado e de saldo alterado. Os testes adicionais não alteram o JAR.
