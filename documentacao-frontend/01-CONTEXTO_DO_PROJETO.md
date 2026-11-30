# Contexto do projeto SIGAF-M

O SIGAF-M gerencia frota municipal: veículos, motoristas, secretarias, solicitações e registros de viagem, abastecimentos, ordens de serviço, peças e usuários.

## Stack
Java 21, Spring Boot 3.4.5, Spring MVC, Spring Data JPA, Hibernate, H2 em arquivo, Spring Security, Thymeleaf (templates pendentes), Bootstrap a ser definido pelo frontend.

## Arquitetura
O backend está organizado em `model`, `repository`, `service`, `controller`, `config` e `exception`. Há endpoints JSON em `/api/**` e um controller MVC inicial para `/` e `/login`. O frontend deverá ser implementado no mesmo projeto Spring Boot, preferencialmente com Controllers MVC que retornem nomes de templates e adicionem dados ao `Model`.

## Domínio
13 entidades: Veiculo (abstrata), Caminhao, Ambulancia, CarroPasseio, Motorista, Secretaria, SolicitacaoViagem, RegistroViagem, Abastecimento, OrdemServico, Peca, ItemPecaOS e Usuario. Enums: EnumStatusSolicitacao, EnumEstadoOS, EnumPerfil. Interface: CalculavelCusto.

## Importante
A especificação funcional é a fonte de requisitos, mas a implementação atual ainda possui pendências listadas em `docs/PENDENCIAS_TECNICAS.md`. O frontend não deve inventar regras nem expor campos internos como hash de senha.
