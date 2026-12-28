# VillageMind C82.2 — VCE: primeira etapa cognitiva
Esta pasta é o candidato incremental testado sobre a build C81.3. NÃO aplique estes arquivos diretamente ao main 0.7.0: a versão principal histórica é anterior à base real usada. O branch de candidato preserva main e documenta uma reconstrução independente, sem merge automático. Obtenha o JAR C81.3 exato na Biblioteca de arquivos do projeto, confira SHA256 abaixo e coloque em input/villagemind-0.14.81-residents.3.jar.

- Base C81.3 SHA256 6a4ae24f07be302a8c620e533405c56652f170608c7fccc75341e81d655c9829
- C82.2 JAR testado SHA256 6ebebf9e477276f176adee2759f09655d2c83756b4606bf47186683d81fdc18e
- Minecraft Java 26.4.1 / Fabric Loader 0.20.1 / Fabric API 0.169.5+26.4.1 / Java 25

O motor VCE é uma camada determinística e offline de memória persistente NBT, evidência direta/relato com recência e confiança, experiência contextual e adaptadores sobre decisões existentes. Preserva ações físicas, limites de segurança e os ativos da C81. Os adaptadores foram efetivamente executados em testes nativos para humanos/elfos/anões, illagers, slimes companheiros e golem de ferro de aldeia. Não é civilização autônoma completa nem todos os mobs individualmente refinados. Inspetor: operador autorizado, olhar para criatura visível até 8 blocos e executar /villagemind_cognition.

Recompile com bash deps/bootstrap.sh (dependências oficiais fixadas) e bash build.sh; os metadados ZIP podem diferir de uma execução para outra, mas conteúdo dos streams deve coincidir. A entrega da Biblioteca inclui o patch binário de reconstrução exata, os harnesses nativos e relatórios. Leia docs/STATUS-VCE.md e docs/FINAL-TESTS.json para escopo e evidência por fase.
