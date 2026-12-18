# Spec - Fluxo de alteração e recuperação de senha de usuários

## Objetivo

Implementar o fluxo completo de alteração de senha para usuários autenticados e de recuperação/redefinição de senha via token temporário armazenado no Redis, garantindo armazenamento seguro com BCrypt e invalidação de sessões quando aplicável.

## Contexto

Atualmente, `UserService.update` atualiza apenas `email`, `firstName`, `lastName` e `status`, preservando a senha existente. Não existe nenhum mecanismo para um usuário alterar sua própria senha nem para redefinir uma senha esquecida.

## Requisitos

### Alteração de senha (usuário autenticado)

- Criar endpoint `PATCH /api/users/{uuid}/password` (autenticado via JWT) recebendo `ChangePasswordRequest` (`currentPassword`, `newPassword`).
- Validar que `currentPassword` confere com o hash atual via `PasswordEncoder.matches`, retornando `400` ou `401` em caso de divergência.
- Validar regras mínimas da `newPassword` em `UserValidation` (não vazia, tamanho mínimo, diferente da senha atual).
- Persistir a nova senha com hash `BCrypt` via `PasswordEncoder.encode` e retornar `204 No Content`.

### Solicitação e redefinição de senha (recuperação)

- Criar endpoint público `POST /api/auth/forgot-password` recebendo `ForgotPasswordRequest` (`email`):
  - Se o usuário existir e estiver `ACTIVE`, gerar um token seguro de uso único, armazená-lo no Redis com TTL configurável (ex.: 15 minutos) e acionar uma interface de notificação (`PasswordResetNotificationService` — com implementação inicial em log/stub para não acoplar a provedor SMTP nesta etapa).
  - Retornar sempre `202 Accepted` (ou `204 No Content`) independente de o e-mail existir ou não, evitando enumeração de usuários.
- Criar endpoint público `POST /api/auth/reset-password` recebendo `ResetPasswordRequest` (`token`, `newPassword`):
  - Validar o token no Redis, atualizar a senha do usuário com hash `BCrypt` e invalidar/consumir o token imediatamente (uso único).
  - Retornar `400 Bad Request` com `ErrorResponse` caso o token seja inválido ou expirado.
- Liberar `POST /api/auth/forgot-password` e `POST /api/auth/reset-password` em `SecurityConfig`.

### Testes

- Adicionar testes unitários e de controller para alteração de senha (`PATCH /api/users/{uuid}/password`), solicitação de recuperação e redefinição com token válido, inválido e expirado.
- Atualizar `SecurityConfigTest` validando que os endpoints de recuperação são públicos e o de alteração de senha exige autenticação.

## Regras

- Nunca retornar o token de recuperação na resposta HTTP de `POST /api/auth/forgot-password`.
- Nunca armazenar senhas em texto puro; sempre usar `PasswordEncoder`.
- Manter TTL do token configurável via `application.properties` / `.env` (com exemplo em `.env.example`).
- Seguir os padrões de código em `docs/code-standards.md` e `AGENTS.md`.

## Fora do escopo

- Integração real com servidor SMTP ou provedor externo de e-mail (SendGrid, SES, Resend) — será encapsulada atrás da interface de notificação para integração futura.
- Política avançada de histórico de senhas ou autenticação multifator (MFA).

## Critérios de aceite

- [x] `PATCH /api/users/{uuid}/password` altera a senha após validar a senha atual e persiste o novo hash BCrypt.
- [x] `POST /api/auth/forgot-password` gera token temporário no Redis com TTL configurável sem vazar se o e-mail existe na base.
- [x] `POST /api/auth/reset-password` valida e consome o token de uso único, atualizando a senha com BCrypt.
- [x] Endpoints estão documentados no Swagger/OpenAPI e protegidos adequadamente no `SecurityConfig`.
- [x] Testes automatizados cobrem todos os cenários e passam sem regressões.
