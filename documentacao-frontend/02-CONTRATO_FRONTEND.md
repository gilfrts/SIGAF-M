# Contrato de integração frontend — SIGAF-M

## Estratégia
O frontend será implementado com Thymeleaf no mesmo processo Spring Boot. Os endpoints `/api/**` documentados abaixo oferecem operações JSON; páginas Thymeleaf podem chamar os mesmos Services por Controllers MVC. Não acesse Repository diretamente a partir de Controllers ou templates.

## Autenticação e autorização
- Login: `GET/POST /login` com campos `username` e `password`.
- Logout: `POST /logout` (CSRF obrigatório).
- Todas as rotas internas exigem autenticação.
- `ADMIN` e `OPERADOR` são os perfis existentes.
- Aprovar e rejeitar solicitações são operações exclusivas de `ADMIN`, protegidas no servidor com `@PreAuthorize`.
- O frontend pode ocultar ações conforme o perfil, mas isso é apenas apresentação: a autorização real permanece no backend.
- CSRF permanece habilitado. Formulários Thymeleaf POST devem incluir o token.

## Solicitações de viagem
Base: `/api/solicitacoes`

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/api/solicitacoes` | Autenticado | Lista solicitações |
| GET | `/api/solicitacoes/{id}` | Autenticado | Consulta solicitação |
| POST | `/api/solicitacoes` | Autenticado | Cria solicitação |
| POST | `/api/solicitacoes/{id}/aprovar` | ADMIN | Aprova solicitação pendente |
| POST | `/api/solicitacoes/{id}/rejeitar` | ADMIN | Rejeita solicitação pendente |
| POST | `/api/solicitacoes/{id}/cancelar` | Autenticado | Cancela solicitação pendente/aprovada |
| POST | `/api/solicitacoes/{id}/alocar` | Autenticado | Aloca veículo e motorista |
| POST | `/api/solicitacoes/{id}/iniciar` | Autenticado | Inicia viagem e cria registro |
| POST | `/api/solicitacoes/{id}/finalizar` | Autenticado | Finaliza viagem e atualiza hodômetro |

Corpo para criar solicitação:
```json
{
  "secretariaId": 1,
  "dataHoraPrevistaSaida": "2026-12-05T08:00:00",
  "dataHoraPrevistaRetorno": "2026-12-05T12:00:00",
  "destino": "Natal",
  "finalidade": "Atendimento administrativo",
  "quantidadePassageiros": 3
}
```

Corpo para alocação:
```json
{ "veiculoId": 1, "motoristaId": 2 }
```

Corpo para finalizar:
```json
{ "quilometragemRetorno": 15230.5, "observacoesDanos": "Sem ocorrências" }
```

A alocação verifica manutenção, disponibilidade, CNH, compatibilidade polimórfica, conflitos de horário e capacidade quando o tipo de veículo possui capacidade de passageiros cadastrada. O UML atual só define esse atributo em `CarroPasseio`; caminhões e ambulâncias ainda não têm capacidade de passageiros modelada.

## Ordens de serviço
Base: `/api/ordens-servico`

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/ordens-servico` | Lista ordens |
| GET | `/api/ordens-servico/{id}` | Consulta ordem |
| POST | `/api/ordens-servico` | Abre ordem e bloqueia veículo |
| POST | `/api/ordens-servico/{id}/diagnostico` | Inicia diagnóstico |
| POST | `/api/ordens-servico/{id}/aguardar-pecas` | Marca espera por peças |
| POST | `/api/ordens-servico/{id}/execucao` | Inicia execução |
| POST | `/api/ordens-servico/{id}/pecas` | Adiciona peça e baixa estoque |
| POST | `/api/ordens-servico/{id}/concluir` | Conclui ordem e avalia liberação do veículo |
| POST | `/api/ordens-servico/{id}/cancelar` | Cancela ordem e avalia liberação do veículo |

Criar ordem:
```json
{
  "veiculoId": 1,
  "mecanicoResponsavel": "Responsável técnico",
  "descricaoProblema": "Revisão preventiva",
  "valorMaoDeObra": 250.00
}
```

Adicionar peça:
```json
{ "pecaId": 4, "quantidade": 2 }
```

As operações de inclusão de peça e baixa de estoque são executadas na mesma transação. A abertura de OS é recusada se o veículo já tiver OS aberta, estiver indisponível ou tiver viagem aprovada/em andamento alocada.

## Peças e estoque
Base: `/api/pecas`

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/api/pecas` | Autenticado | Lista peças |
| GET | `/api/pecas/{id}` | Autenticado | Consulta peça |
| POST | `/api/pecas` | ADMIN | Cadastra peça e estoque inicial |
| POST | `/api/pecas/{id}/entrada-estoque` | ADMIN | Registra entrada de estoque |

Cadastro:
```json
{ "codigo": "P-001", "descricao": "Filtro de óleo", "valorUnitario": 45.90, "quantidadeEstoque": 10 }
```
Entrada:
```json
{ "quantidade": 5 }
```

A baixa de estoque ocorre exclusivamente ao adicionar a peça a uma OS, dentro da transação da ordem de serviço.

## Abastecimentos
Base: `/api/abastecimentos`

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/abastecimentos` | Lista abastecimentos |
| GET | `/api/abastecimentos/{id}` | Consulta abastecimento |
| POST | `/api/abastecimentos` | Registra abastecimento |
| GET | `/api/abastecimentos/{id}/consumo-medio` | Calcula km/l usando abastecimento anterior do mesmo veículo |

Corpo para registrar:
```json
{
  "veiculoId": 1,
  "motoristaId": 2,
  "nomePosto": "Posto Central",
  "dataHora": "2026-12-01T10:30:00",
  "quantidadeLitros": 40.0,
  "valorTotal": 240.00,
  "quilometragem": 15300.0
}
```

O consumo é `(quilometragem atual - quilometragem do abastecimento anterior) / litros do abastecimento atual`. Se não houver abastecimento anterior, a API informa que ainda não há dados suficientes. A quilometragem deve ser crescente.

## Erros
- `400`: validação ou regra de negócio violada; corpo contém `erro` e, para Bean Validation, `detalhes`.
- `404`: recurso inexistente.
- `403`: usuário autenticado sem permissão.
- `401`/redirecionamento de login: usuário não autenticado, conforme fluxo de sessão.

## Observações de integração
- Controllers REST de `Usuario` usam DTOs e não devem retornar senha/hash.
- As entidades operacionais ainda são retornadas diretamente por alguns endpoints de consulta; para uma API pública/externa, criar DTOs de leitura antes de expor fora do ambiente acadêmico.
- Templates Thymeleaf não fazem parte desta entrega do backend.
