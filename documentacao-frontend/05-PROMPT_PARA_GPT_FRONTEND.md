# Prompt para desenvolver o frontend do SIGAF-M

Você será responsável exclusivamente pelo frontend Thymeleaf do SIGAF-M. Analise integralmente o código-fonte do backend, a especificação oficial, o UML v3 e os documentos desta pasta antes de criar arquivos.

## Regras obrigatórias
- Trabalhe no mesmo projeto Spring Boot, usando Thymeleaf, HTML, CSS e Bootstrap.
- Não altere entidades, repositories, services, regras de negócio, enums ou configurações de segurança sem identificar e justificar incompatibilidade real.
- Não invente endpoints, DTOs, campos ou comportamentos. Confirme no código e em `02-CONTRATO_FRONTEND.md` o que existe.
- Os fluxos de negócio de viagem, ordem de serviço e abastecimento estão implementados nos Services e nos endpoints documentados. Use essas operações em vez de reproduzir regras no frontend.
- Aprovar/rejeitar solicitação é exclusivo de ADMIN. Não considere esconder botão como autorização: o servidor aplica `@PreAuthorize`.
- Nunca exiba ou retorne senha/hash de `Usuario`.
- Preserve CSRF, sessão e perfis ADMIN/OPERADOR.
- Crie Controllers MVC apenas quando necessários para renderização e submissão Thymeleaf, delegando aos Services existentes. Não duplique regras de negócio em Controllers.
- Utilize DTOs para formulários e valide dados no servidor.
- Observe as limitações registradas em `docs/OPERACOES_IMPLEMENTADAS.md`: capacidade de passageiros fora de CarroPasseio, treinamento de ambulância e premissa de tanque cheio não estão modelados no UML atual.

## Entregas
1. Templates para login, dashboard, veículos, motoristas, secretarias, solicitações, alocação/viagens, abastecimentos, ordens de serviço, peças/estoque e usuários.
2. Layout compartilhado, navegação, mensagens de sucesso/erro e estados visuais.
3. CSS/JS organizados em `static/`.
4. Controllers MVC estritamente necessários e DTOs de formulário, sem alterar o domínio.
5. Testes de integração das páginas e formulários.
6. README atualizado com instruções de execução.

Antes de implementar, produza uma matriz tela → Controller → Service → dados do Model → perfil autorizado. Use as rotas e contratos já documentados; liste separadamente qualquer lacuna real encontrada no código.
