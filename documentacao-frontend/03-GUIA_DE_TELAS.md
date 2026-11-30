# Guia de telas — SIGAF-M

| Tela | Conteúdo | Acesso/ação | Integração |
|---|---|---|---|
| Login | Usuário e senha | Público | Spring Security `/login`; CSRF |
| Dashboard | Indicadores de frota, motoristas, solicitações e OS | ADMIN e OPERADOR | Controller MVC `/` (template ainda será criado) |
| Veículos | Lista, detalhes e cadastro | Consultar conforme sessão; permissões de manutenção cadastral a formalizar | `/api/veiculos` para consulta; formulários MVC recomendados |
| Motoristas | Lista, CNH, validade e cadastro | Consultar conforme sessão; permissões de manutenção cadastral a formalizar | `/api/motoristas` |
| Secretarias | Nome, sigla e centro de custo | Conforme matriz de permissões a formalizar | `/api/secretarias` |
| Solicitações | Secretaria, destino, finalidade, período, passageiros e estado | Criar/consultar autenticado; aprovar/rejeitar somente ADMIN | `/api/solicitacoes` e ações descritas no contrato |
| Alocação | Seleção de veículo e motorista | Autenticado, após aprovação | `POST /api/solicitacoes/{id}/alocar` |
| Viagem | Início, km inicial, retorno, km final e observações | Autenticado | `POST .../{id}/iniciar` e `POST .../{id}/finalizar` |
| Abastecimentos | Veículo, motorista, posto, data, litros, valor e km | Autenticado | `/api/abastecimentos`; consumo médio em `/{id}/consumo-medio` |
| Ordens de serviço | Veículo, problema, responsável, estado e custos | Autenticado | `/api/ordens-servico` e ações de estado |
| Peças/estoque | Código, descrição, preço e quantidade | Cadastro/edição conforme matriz a formalizar | `POST /api/pecas` e entrada `POST /api/pecas/{id}/entrada-estoque` (ADMIN); adicionar peça à OS em `POST /api/ordens-servico/{id}/pecas` |
| Usuários | Nome de usuário, perfil e ativo | ADMIN | `/api/usuarios`; senha/hash nunca deve ser exibido |

## Estados visuais
- Solicitação: `PENDENTE`, `APROVADA`, `REJEITADA`, `CANCELADA`, `EM_ANDAMENTO`, `CONCLUIDA`.
- Ordem de serviço: `CRIADA`, `EM_DIAGNOSTICO`, `AGUARDANDO_PECAS`, `EM_EXECUCAO`, `CONCLUIDA`, `CANCELADA`.

## Padrões de interface
Usar formulários com mensagens de validação, confirmação antes de ações irreversíveis, tabelas com estados legíveis e menus condicionados ao perfil. A autorização real permanece no servidor. Não permitir que a interface altere estado diretamente: chamar os endpoints de ação correspondentes.
