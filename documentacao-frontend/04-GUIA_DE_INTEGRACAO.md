# Guia de integração Thymeleaf

1. Criar templates em `src/main/resources/templates/` e CSS/JS em `src/main/resources/static/`.
2. Criar Controllers MVC (`@Controller`) para cada fluxo; chamar Services, nunca Repository diretamente.
3. Usar DTOs de formulário com Bean Validation. Evitar binding direto de formulários em entidades JPA.
4. Após POST bem-sucedido, aplicar Post/Redirect/Get e `RedirectAttributes.addFlashAttribute`.
5. Manter CSRF ativo e incluir o token em formulários POST.
6. Usar `sec:authorize` apenas para controlar a apresentação; o backend já protege a aprovação/rejeição de viagens com perfil ADMIN.
7. Não serializar nem exibir senha/hash de `Usuario`.
8. Para operações de negócio, chamar os Services `SolicitacaoViagemService`, `OrdemServicoService` e `AbastecimentoService`.
9. Não chamar diretamente métodos de transição em entidades a partir de controllers: use os Services para que persistência e alterações relacionadas sejam atômicas.
10. Tratar mensagens 400/404/403 e apresentar erros de validação próximos aos campos.

## Fluxos implementados
- Solicitação: criar → ADMIN aprova/rejeita → alocar veículo/motorista → iniciar → finalizar.
- Manutenção: abrir OS → diagnóstico → aguardar peças (se necessário) → execução → adicionar peças → concluir/cancelar.
- Abastecimento: registrar leitura → consultar consumo médio, desde que exista abastecimento anterior do mesmo veículo.

## Execução
Requer Java 21 e Maven 3.9+. Executar `mvn spring-boot:run`. URL: `http://localhost:8080`. Os templates de login e dashboard ainda precisam ser criados pelo frontend.

## Segurança
Todas as rotas internas exigem login. `ADMIN` e `OPERADOR` têm authorities `ROLE_ADMIN` e `ROLE_OPERADOR`. Somente `ADMIN` pode aprovar/rejeitar solicitações. CSRF está habilitado; logout padrão é POST `/logout`. A console H2 está liberada para desenvolvimento e deve ser desabilitada em uma implantação fora do ambiente acadêmico.
