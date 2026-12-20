# Continuidade · 0.6.0 de testes

O histórico parte do código 0.4.0 e da investigação de corte registrada em 4e6d86a. A correção de navegação está em cad438c. A serraria e a verificação ampliada estão em e14a890. O ponto de partida da 0.6.0 é a revisão 943a0c0. A implementação de projetos e aulas está em 41a443a. O Git local guarda o código, o binário e os ensaios. O pacote inclui um bundle independente do acesso à rede.

## Recuperação

Na pasta do bundle, execute

```sh
git clone -b main VillageMind-0.6.0.bundle VillageMind-local
cd VillageMind-local
git log --oneline -6
```

Para desenvolver, abra uma branch a partir de main. Use o [manual de engenharia](ENGENHARIA.md) para compilar e verificar. O histórico antigo está em CONTINUIDADE-0.4.0.md e VALIDACAO-0.4.0.md. Os diretórios de evidência fora de 0.6.0 pertencem às rodadas anteriores.

## Próxima revisão

Prioridade VM-01. Em mundo de cópia com um operador e um segundo usuário, confirmar marcação, negação antes da delegação, troca de responsável, cancelamento, reentrada, estoque e autorização após reinício. Guardar logs e capturas com a identificação da compilação. Depois executar VM-02 e VM-03 da [fila de engenharia](../TODO.md). A aprovação de distribuição continua pendente.
