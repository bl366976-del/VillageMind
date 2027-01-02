# Caso aplicado: recência contextual e atuação independente do Pip R6
02/01/2027. Departamentos: engenharia de software/IA e Quality Assurance.

**Evidência primária do projeto:** [provas nativas e fontes versionadas](https://github.com/bl366976-del/VillageMind/tree/289b41548388191e58eaad3ec6365f598893bd41/candidates/pip-reconstrucao/r6/qa-recencia), ZIP SHA-256 ae4cc3091d7c9751df5548fa641f31053265862a3950f8d55b4c7c94ad3453a2. Base de produção b5f4716dd625a4a64ab659419e2b95a32a43f264a680d2543de62f3b23c76709, inalterada.

## Problema e descoberta
Um teste de recência contextual supunha `IDLE` 70 ticks após uma piada. A maldição habilita uma atuação elástica independente que pode ocorrer depois de terminar a piada, durante sua recarga. Em cenário físico real com bigorna e audiência, um UUID escolhido antes da inserção para controlar a oportunidade nativa produziu RED: no elapsed70, uma única piada e uma única fala, memória e serial intactos, motion11/32 ticks e rubberSerial1. A asserção de inatividade falha embora o contrato cognitivo esteja satisfeito. Não é prova retrospectiva da causa de toda falha histórica.

## Método e resultado
Separar invariantes do domínio e estados de atuação. Recência, serial, maldição, fala e cooldown são verificados a cada tick; um gesto 11/12 legítimo deve conservar serial/cooldown próprios e recuperar até prazo, antes do mesmo save/reload. V1 esperava sobreposição até t70 e falhou em segunda execução pela agenda concorrente de percepção. V2 exige observar o gesto real em janela nativa limitada, sem semear estado; recuperação também limitada. Mantém teste aleatório e novo cenário, mesmo persistência, cooldown, nova célula física, rotação e interação manual.
- RED controlado 18/19, falha prevista. Dois diagnósticos aleatórios 19/19.
- V1 20/20 e 19/20, reprovado como definitivo por fragilidade temporal.
- V2 dois processos nativos 20/20 cada, exit0, recuperação real observada, 40 execuções sem falhas. Revisão independente aprovada.
- Nenhuma alteração de produção; não é otimização, nova funcionalidade ou aprovação artística do Pip.

## Regra reutilizável
O teste não deve assumir que um subsistema está ocioso para comprovar que outro mantém memória. Exija evidência do evento concorrente, verifique invariantes durante toda a janela, tenha prazo explícito e falhe se o cenário exigido não acontecer. Nunca transforme condição não exercitada em sucesso. Preserve RED e GREEN, fixe versão, hash e ambiente. Relacione aos capítulos [Java e arquitetura](../04-java-arquitetura.md) e [Algoritmos e IA](../05-algoritmos-ia.md).