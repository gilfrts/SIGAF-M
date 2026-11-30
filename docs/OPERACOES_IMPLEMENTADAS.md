# Operações de negócio — etapa de viagens, manutenção e abastecimento

## Solicitações de viagem
- Criação por DTO com referência à Secretaria existente.
- Aprovação e rejeição protegidas com `@PreAuthorize("hasRole('ADMIN')")`.
- Alocação com lock pessimista de veículo e motorista.
- Verificação de veículo em manutenção/indisponível, CNH válida, compatibilidade polimórfica, motorista ocupado e conflitos temporais de solicitações aprovadas/em andamento.
- Verificação de capacidade de passageiros para `CarroPasseio`, único subtipo que possui capacidade no UML atual.
- Início persiste registro, bloqueia veículo e marca motorista ocupado na mesma transação.
- Finalização valida hodômetro, registra retorno, atualiza quilometragem, conclui solicitação e libera motorista/veículo respeitando OS aberta.

## Ordens de serviço
- Abertura bloqueia o veículo e recusa nova OS se houver OS aberta ou viagem aprovada/em andamento alocada.
- Transições de estado continuam centralizadas na entidade `OrdemServico`.
- Cadastro e entrada de estoque de peças são operações administrativas. Adição de peça à OS utiliza lock pessimista no registro da peça, decrementa estoque e inclui item com preço histórico na mesma transação.
- Conclusão/cancelamento persiste o estado antes de verificar outras OS abertas; só libera manutenção quando não restar OS ativa.

## Abastecimentos
- Registro recebe IDs de veículo e motorista e valida CNH, data e quilometragem crescente.
- O hodômetro do veículo é atualizado na mesma transação.
- Consumo médio busca o abastecimento imediatamente anterior, por data/hora, do mesmo veículo. Sem anterior, não calcula.

## Concorrência e limites conhecidos
- Solicitação, veículo, motorista, ordem de serviço e peça usam locks pessimistas nas operações críticas; versões otimistas também existem nos agregados mutáveis (veículo, motorista, ordem de serviço e peça).
- A regra de capacidade de passageiros só pode ser verificada para `CarroPasseio`, pois o UML não define capacidade para caminhões/ambulâncias. Não foi inventado valor padrão para esses tipos.
- A compatibilidade de CNH de ambulância considera categoria D/E conforme implementação atual; treinamento especializado não está representado no UML nem armazenado no banco.
- O cálculo de consumo presume que o abastecimento atual represente o volume consumido desde o anterior; não há atributo de tanque cheio no UML.
- Os endpoints de leitura ainda retornam algumas entidades JPA. Para integração externa ou frontend desacoplado, concluir DTOs de resposta para todos os agregados.
- Testes foram adicionados, mas precisam ser executados com Maven em ambiente com dependências disponíveis.
