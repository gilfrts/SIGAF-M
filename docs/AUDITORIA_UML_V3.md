# Auditoria — SIGAF-M / UML v3

## Referência adotada

O PlantUML `sigaf-m-classes-v3` enviado no chat é a referência do domínio. A implementação preserva as 13 classes de domínio, `CalculavelCusto`, os três enums, a herança de `Veiculo`, as duas implementações da interface e as associações definidas.

## Correções da base inicial

1. `Veiculo`: métodos `liberar()` e `bloquear()` alinhados ao UML; disponibilidade liberada somente após verificação de OS aberta.
2. `Veiculo`, `Motorista` e `Peca`: controle de versão otimista; operações críticas também utilizam locks pessimistas nos repositórios.
3. `Motorista`: método `ocupar()` implementado.
4. `SolicitacaoViagem`: `dataSolicitacao` e validações de datas, passageiros, destino e finalidade.
5. `UsuarioController`: DTOs de entrada/saída; o hash nunca é enviado na resposta.
6. `SecurityConfig`: `@EnableMethodSecurity` habilitado.
7. Services especializados implementam operações transacionais de viagens, manutenção, estoque e abastecimento.

## Operações implementadas

- Viagem: criar, aprovar/rejeitar (ADMIN), alocar, iniciar, finalizar e cancelar solicitação.
- Alocação: valida CNH, compatibilidade polimórfica, manutenção, ocupação, sobreposição de horários e capacidade quando disponível no subtipo.
- OS: abrir, iniciar diagnóstico, aguardar peças, iniciar execução, adicionar peça, concluir e cancelar.
- Estoque: lock de peça, baixa e criação de item histórico dentro da mesma transação.
- Abastecimento: registrar e calcular consumo médio com o abastecimento imediatamente anterior do mesmo veículo.

## Limitações relacionadas ao UML

- Apenas `CarroPasseio` possui `capacidadePassageiros`; caminhões e ambulâncias não têm capacidade no diagrama, então o sistema não inventa valores para eles.
- Categoria D/E não comprova treinamento específico para condução de ambulância; essa informação não existe no modelo.
- Consumo médio presume que litros informados correspondam ao intervalo entre abastecimentos; o UML não distingue tanque completo/parcial.
- Critérios de custo preventivo continuam demonstrativos e precisam de validação com dados oficiais.

## Validação

Foram adicionados testes unitários para polimorfismo, transição de OS, alocação/conflitos, estoque e consumo. A execução real ainda está pendente: o ambiente usado para gerar esta versão não possui Maven instalado e a tentativa de instalar dependências do sistema não foi concluída. Portanto, não declarar `mvn test` aprovado até executá-lo localmente.
