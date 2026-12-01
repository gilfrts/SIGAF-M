# SIGAF-M — Sistema Integrado de Gestão de Frota e Manutenção Municipal

Aplicação acadêmica em Java 21 e Spring Boot 3.4.5, com backend REST e interface web integrada em Thymeleaf, CSS e JavaScript.

## Integrantes

- Gilberto Gabriel Constantino de Freitas — 20250029621
- Gabriel Medeiros do Nascimento — 20220037337

## Repositório

https://github.com/gilfrts/SIGAF-M

## Requisitos
- Java 21
- Maven 3.9 ou superior

## Executar
```bash
mvn spring-boot:run
```
A aplicação inicia em `http://localhost:8080`. O H2 utiliza armazenamento em arquivo no diretório `./data/sigafm`. O H2 Console fica desabilitado na configuração padrão; o banco continua sendo utilizado normalmente pela aplicação.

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
- Alocação de veículo e motorista com validação de CNH, manutenção, capacidade definida no modelo e conflitos de agenda. Reservas futuras são permitidas quando não há sobreposição de períodos; a disponibilidade física é revalidada no início da viagem.
- Início/finalização de viagem com registro, atualização de hodômetro e liberação de recursos.
- Abertura, transições, inclusão de peças, conclusão e cancelamento de OS com transações. Podem existir várias OS abertas para o mesmo veículo; uma nova OS não pode ser aberta enquanto houver viagem em andamento.
- Cadastro/entrada de estoque de peças por ADMIN e baixa sincronizada com inclusão de item e preservação do preço histórico.
- Registro de abastecimento, cálculo de km/l usando o abastecimento anterior do mesmo veículo e consulta do preço por litro.
- Consulta do custo de manutenção preventiva por subtipo de veículo e do custo total de cada ordem de serviço.

Consulte `docs/OPERACOES_IMPLEMENTADAS.md` para o resumo das operações e decisões de negócio.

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
- Cadastros de veículos, motoristas e secretarias, administração de usuários e movimentações de cadastro/entrada do estoque de peças são restritos ao perfil ADMIN. Solicitações, alocação, execução de viagens, ordens de serviço e abastecimentos exigem autenticação; aprovação e rejeição são exclusivas do ADMIN.

## Organização
- `model`: entidades, subclasses, enums e interface de domínio.
- `repository`: persistência JPA e consultas de conflito/lock.
- `service`: casos de uso e transações.
- `controller`: endpoints REST e tratamento de erros.
- `config`: autenticação, autorização e dados iniciais.
- `docs/`: diagrama UML e documentação técnica de apoio.

## Interface web (frontend)

O projeto inclui uma interface web em Thymeleaf, CSS e JavaScript, integrada aos endpoints REST da aplicação.

### Acesso
1. Execute a aplicação com `mvn spring-boot:run`.
2. Acesse `http://localhost:8080`.
3. Entre com uma das contas demonstrativas criadas pelo `DataInitializer`:
   - Administrador: `admin` / `admin123`
   - Operador: `operador` / `operador123`

### Módulos da interface
- Painel geral com indicadores de veículos, motoristas, solicitações e ordens de serviço.
- Cadastro, consulta, edição e exclusão administrativa de veículos, motoristas e secretarias.
- Solicitações de viagem, aprovação, rejeição, alocação, início e finalização.
- Ordens de serviço, transições de estado e consulta de custo total.
- Cadastro de peças, entrada de estoque e inclusão de peças em OS.
- Registro de abastecimentos, consulta de consumo médio e preço por litro.
- Administração de usuários (restrita ao perfil ADMIN no backend).

As operações são realizadas pela API da própria aplicação. O token CSRF do Spring Security é enviado nas requisições de escrita. O H2 Console não é exposto pela configuração padrão. As permissões e regras de negócio continuam sendo validadas no servidor.

> Observação: esta interface é a camada de apresentação do projeto acadêmico. As ações administrativas dependem do perfil autenticado; uma resposta 403 indica bloqueio de permissão no backend, não falha visual.
