# Compatibilidade da versão 0.7.0

| Componente | Evidência |
|---|---|
| Java Edition 26.4.1 com Loader 0.20.1 e Fabric API 0.169.5+26.4.1 | Compilação e GameTests em servidor com Java 25 |
| Cliente Fabric e servidor integrado | Mundo plano automatizado com renderização real. Interação manual em mundo existente pendente |
| Servidor dedicado com contas reais | Validar autenticação, reconexão e concorrência entre jogadores |
| Dados de versões anteriores | Fixture de entidade e ensaio entre JVMs. Repetir com cópia do mundo completo |
| Mods de otimização, proteção e renderização | Testar cada combinação com o adaptador de permissão correspondente |
| Outros loaders e versões | Fora da matriz de compilação |

A serraria e a mesa registram dois blocos e seus itens. Instale o mesmo JAR, o Loader e a API em todos os lados. Para retornar a 0.5.0, restaure a cópia feita antes da atualização. FamilyMixin e MeetingMixin são comuns. ResidentRenderMixin opera apenas no cliente. Mods que também alterem o desenho dos aldeões podem conflitar. Experimente a opção classic=true. Confira os descritores sempre que mudar a versão.
