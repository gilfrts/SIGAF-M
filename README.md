# SIGAF-M — Sistema Integrado de Gestão de Frota e Manutenção Municipal

Backend acadêmico em Java 21 e Spring Boot 3.4.5. O frontend Thymeleaf será desenvolvido separadamente; os templates de login e dashboard ainda não estão incluídos.

## Requisitos
- Java 21
- Maven 3.9 ou superior

## Executar
```bash
mvn spring-boot:run
```
A aplicação inicia em `http://localhost:8080`. O H2 utiliza armazenamento em arquivo no diretório `./data/sigafm`.

## Usuários de demonstração
- `admin` / `admin123` — perfil ADMIN
- `operador` / `operador123` — perfil OPERADOR

As senhas são codificadas com BCrypt. Essas credenciais são exclusivamente para demonstração acadêmica; altere-as antes de qualquer implantação.

## Testes
```bash
mvn clean test
```
Os testes cobrem polimorfismo, estados de ordem de serviço, alocação/conflito de viagem, baixa de estoque e cálculo de consumo médio. A execução precisa ser feita em ambiente com Maven e acesso às dependências configuradas no `pom.xml`.

## Operações implementadas nesta etapa
- Aprovação e rejeição de solicitações exclusivamente por ADMIN.
- Alocação de veículo e motorista com validações de CNH, manutenção, capacidade disponível no modelo e conflitos de agenda.
- Início/finalização de viagem com registro, atualização de hodômetro e liberação de recursos.
- Abertura, transições, inclusão de peças, conclusão e cancelamento de OS com transações.
- Cadastro/entrada de estoque de peças por ADMIN e baixa sincronizada com inclusão de item e preservação do preço histórico.
- Registro de abastecimento e cálculo de km/l usando o abastecimento anterior do mesmo veículo.

Consulte `documentacao-frontend/02-CONTRATO_FRONTEND.md` para rotas e formatos de requisição e `docs/OPERACOES_IMPLEMENTADAS.md` para regras, decisões e limitações.

## Situações de risco identificadas

| Situação | Problema | Impacto | Mitigação no sistema |
|---|---|---|---|
| Dois operadores tentam alocar o mesmo veículo em viagens sobrepostas | Conflito de agenda e concorrência | Dupla reserva e interrupção do serviço | Consulta de intervalos sobrepostos, estados que reservam recursos e lock pessimista do veículo/motorista (`SolicitacaoViagemService`) |
| Peça é incluída na OS, mas o estoque não é atualizado | Atualização parcial de dados | Estoque incorreto e compras desnecessárias | Transação única, lock pessimista e versão da peça (`OrdemServicoService`, `Peca`) |
| OS é concluída por transição inválida ou veículo é liberado indevidamente | Estado operacional inconsistente | Veículo em condição inadequada para uso | Máquina de estados na entidade e verificação de outras OS antes de liberar (`OrdemServico`, `Veiculo`) |
| Arquivo H2 é perdido ou corrompido | Falha de armazenamento/backup | Perda do histórico de frota, viagens e manutenção | H2 em arquivo; procedimento de backup e restauração deve ser executado pelo responsável pelo ambiente e testado periodicamente |
| OPERADOR tenta aprovar/rejeitar solicitação sem permissão | Acesso indevido à função administrativa | Aprovação não autorizada de deslocamento | `@PreAuthorize("hasRole('ADMIN')")` nos endpoints e `@EnableMethodSecurity` (`SecurityConfig`, `SolicitacaoViagemController`) |

## Regras e limitações conhecidas
- O UML v3 só define capacidade de passageiros em `CarroPasseio`. Para caminhões e ambulâncias, a capacidade ainda precisa ser modelada antes de validar quantitativamente a regra de passageiros nesses tipos.
- A CNH de ambulância é verificada pela categoria D/E, mas habilitação/treinamento específico para emergência não está representado no UML atual.
- O consumo médio usa o abastecimento anterior do mesmo veículo. A fórmula presume que os litros informados correspondam ao consumo entre as duas leituras; o UML não possui indicador de tanque completo.
- Os custos de manutenção preventiva usam critérios demonstrativos implementados nas subclasses; não representam tabela oficial de custos da Prefeitura.
- A API ainda retorna algumas entidades JPA em consultas. Para exposição externa, finalizar DTOs de resposta e revisar todos os limites de dados.
- A política completa de permissões de cada operação de cadastro ainda deve ser acordada; a aprovação/rejeição está definida como ADMIN-only.

## Organização
- `model`: entidades, subclasses, enums e interface de domínio.
- `repository`: persistência JPA e consultas de conflito/lock.
- `service`: casos de uso e transações.
- `controller`: endpoints REST e tratamento de erros.
- `config`: autenticação, autorização e dados iniciais.
- `documentacao-frontend/`: contrato e orientações para a implementação das telas.
