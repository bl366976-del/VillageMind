# Verificador de entregas VillageMind

O repositório GitHub é o arquivo permanente do projeto. Este verificador baixa a entrega de commits imutáveis, compara tamanho e SHA-256 de cada parte, testa CRC dos ZIPs, reconstrói o JAR e valida seu manifesto Fabric. Não executa JARs nem scripts baixados, não toca na pasta mods, não instala nada e não substitui pastas existentes. Uma entrega incompleta ou inválida falha com código 1; o diretório novo dessa tentativa é removido.

## Recuperação C99 (Python 3.10+)

Baixe `verify_delivery.py` e `C99-manifest.json` do mesmo commit de publicação. Em uma pasta de trabalho:

```sh
python3 verify_delivery.py C99-manifest.json recuperado-C99
```

No Windows, também é possível usar `py -3` no lugar de `python3`. A pasta de destino precisa ser nova. A recuperação preserva as quatro partes originais, o JAR reconstruído, os três ZIPs de fontes/provas incrementais C97/C98/C99, o patch, o instalador, a imagem comparativa, os dois vídeos nativos e o relatório do sprint. Não confundir as fontes incrementais com uma árvore Git integral de todo o histórico.

## Evidência e limites

- Em 28/12/2026, 22h BRT, 13 arquivos foram baixados novamente dos commits fixados. Total de entrada: 45.726.463 bytes. JAR recuperado: 24.989.641 bytes, SHA-256 `bc46e8dc83c9d5984937f48285f6f20f0fbd67aa352afdf8cde6cb323524db8b`. Os ZIPs passaram no teste CRC. Os dois MP4 foram decodificados integralmente com FFmpeg e sem erros (32,277 s e 38,6 s); o relatório do sprint anterior documenta a prova de Minecraft.
- 12 testes Python passaram, incluindo ausência de mídia, corrupção de mesmo tamanho, arquivo grande demais, manifesto inválido, ZIP inválido, hash do JAR incorreto, duplicidade de partes, nomes/caminhos indevidos e destino existente preservado.
- Um hash não prova sozinho que o vídeo é gameplay fiel; o teste de gameplay e a revisão de qualidade continuam separados. Não foi feita uma nova captura ou adição ao código do Minecraft nesta etapa. A recuperação comprova a disponibilidade do C99, não recupera o C87 externo do Astra.
- A ferramenta usa apenas Python padrão; não requer assinatura, créditos, API de IA, tokens ou bibliotecas externas. O download real foi testado em Linux; não houve execução em Windows.

## Gate para próximas entregas

1. Publicar fontes, modelos/rigs, animações/texturas, JAR (dividido se necessário), mídia original/autorizada e prova dos testes em branch de candidato identificada.
2. Somente depois de todos os arquivos estarem em commits, criar manifesto seguindo o formato C99. Preencher cada hash e tamanho **a partir do original validado**; não usar endereços de branch ou links temporários. Registrar o SHA do JAR reunido e as partes em ordem.
3. Executar o verificador em um diretório vazio, de preferência numa sessão independente. Anexar o JSON e o log à entrega. Confirmar a reprodução/decodificação dos vídeos separadamente.
4. Escrever e publicar os commits na branch apropriada; preservar cada candidato anterior. Não declarar concluído se qualquer categoria prometida não estiver disponível. Se falhar, manter arquivos disponíveis e explicar o bloqueio.
