# Pendências técnicas após a etapa de operações

As principais operações de viagem, manutenção e abastecimento foram implementadas nos Services e documentadas em `docs/OPERACOES_IMPLEMENTADAS.md`. Permanecem os seguintes itens antes de considerar o sistema completamente validado:

1. Executar `mvn clean test` em ambiente com Maven 3.9+ e Java 21; corrigir qualquer falha de compilação/teste que aparecer.
2. Adicionar testes de integração com H2 para confirmar persistência, transações, locks e rollback em falhas.
3. Criar DTOs de leitura para todos os agregados REST; hoje alguns endpoints ainda retornam entidades JPA.
4. Definir capacidade de passageiros para caminhões e ambulâncias no UML e no domínio; por enquanto, validação quantitativa só é possível para `CarroPasseio`.
5. Decidir como representar treinamento especializado para condução de ambulância, além da categoria da CNH.
6. Definir se abastecimentos precisam indicar tanque completo; a fórmula atual utiliza quilometragem atual, quilometragem anterior e litros do abastecimento atual.
7. Formalizar os critérios e parâmetros de custo preventivo com referência à realidade municipal, substituindo os valores demonstrativos se necessário.
8. Definir a matriz completa de permissões de cadastro/edição para ADMIN e OPERADOR; aprovação/rejeição de viagens já está restrita a ADMIN.
9. Implementar Controllers MVC e templates Thymeleaf após a etapa do frontend.
10. Implementar rotina documentada de backup/restauração do banco H2 e testar recuperação.
11. Incorporar o arquivo `.puml` oficial em `docs/` quando for possível disponibilizar o artefato como arquivo; o conteúdo v3 foi recebido no chat e utilizado como referência.
12. Avaliar política de estorno de peças quando uma OS com peças consumidas for cancelada. No comportamento atual, o consumo é mantido como histórico.
