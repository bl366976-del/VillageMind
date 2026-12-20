# Continuidade · VillageMind 0.7.0

O ponto de partida para o próximo ciclo é a branch `main` do [repositório privado](https://github.com/bl366976-del/VillageMind). A migração encadeou nove revisões após o primeiro commit do proprietário, `5317e337`. Cada árvore Git foi comparada pelo identificador completo antes da criação do respectivo commit. Como o pai mudou, os commits têm novos identificadores. As mensagens registram os originais.

| Histórico local | GitHub |
|---|---|
| `de00c0e0` | [`0205f7ea`](https://github.com/bl366976-del/VillageMind/commit/0205f7eaeaea57ef86f052420eeb54d9097bd52c) |
| `6bfbf7ca` | [`28a4d2e4`](https://github.com/bl366976-del/VillageMind/commit/28a4d2e44cb657c7aaacc50db8fb8af2a460d2a2) |
| `4e6d86a6` | [`b916c7ed`](https://github.com/bl366976-del/VillageMind/commit/b916c7edb230a4f68f34ec3d36d66730082231da) |
| `cad438c1` | [`76af7b2e`](https://github.com/bl366976-del/VillageMind/commit/76af7b2e9d7ea1607451d54c98523584c70c8d40) |
| `e14a890c` | [`f5fe9089`](https://github.com/bl366976-del/VillageMind/commit/f5fe9089c0eacf314f0ce0088fa2949e78dd6a37) |
| `943a0c03` | [`89bfe5bb`](https://github.com/bl366976-del/VillageMind/commit/89bfe5bb14800a40044f4378ef64ca7ac0446b48) |
| `41a443a1` | [`16dc43bd`](https://github.com/bl366976-del/VillageMind/commit/16dc43bd4ae91abe49c8c59a5786bebb0ea356ac) |
| `a15a7c55` | [`d0bfde1e`](https://github.com/bl366976-del/VillageMind/commit/d0bfde1e922e4ba0b2d3d0f93ef633e1035225b9) |
| `5b29a211` | [`3a72c3da`](https://github.com/bl366976-del/VillageMind/commit/3a72c3da36c2b577915a902af948b78688bcfd49) |

A [revalidação independente da 0.6.0](evidencias/0.6.0/revalidacao/) inclui a leitura em outra JVM. O relatório de compilação usa caminhos relativos para preservar a privacidade. A revisão de oficina está em [0.6.1](TESTES-0.6.1.md). A revisão de personagens está em [0.7.0](TESTES-0.7.0.md).

## Histórico local da 0.6.0

O histórico parte do código 0.4.0 e da investigação de corte registrada em 4e6d86a. A correção de navegação está em cad438c. A serraria e a verificação ampliada estão em e14a890. O ponto de partida da 0.6.0 é a revisão 943a0c0. A implementação de projetos e aulas está em 41a443a. O Git local guarda o código, o binário e os ensaios. O pacote inclui um bundle independente do acesso à rede.

## Recuperação da cópia antiga

Na pasta do bundle, execute

```sh
git clone -b main VillageMind-0.6.0.bundle VillageMind-local
cd VillageMind-local
git log --oneline -6
```

Para desenvolver, abra uma branch a partir de main. Use o [manual de engenharia](ENGENHARIA.md) para compilar e verificar. O histórico antigo está em CONTINUIDADE-0.4.0.md e VALIDACAO-0.4.0.md. Cada versão tem um diretório próprio de evidências.

## Próxima revisão

Prioridade VM-01. Em mundo de cópia com um operador e um segundo usuário, confirmar marcação, negação antes da delegação, troca de responsável, cancelamento, reentrada, estoque e autorização após reinício. Guardar logs e capturas com a identificação da compilação. Depois executar VM-02 e VM-03 da [fila de engenharia](../TODO.md). A aprovação de distribuição continua pendente.
