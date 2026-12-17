# Tarefas - Fluxo de alteração e recuperação de senha de usuários

- [ ] Criar DTOs (`ChangePasswordRequest`, `ForgotPasswordRequest`, `ResetPasswordRequest`) e exceções necessárias no `GlobalExceptionHandler`.
- [ ] Implementar serviço de token temporário de recuperação no Redis (interface + implementação Redis) e interface `PasswordResetNotificationService` com implementação inicial em log.
- [ ] Implementar regras de validação e alteração de senha em `UserValidation`, `UserService` e `UserController` (`PATCH /api/users/{uuid}/password`).
- [ ] Implementar `POST /api/auth/forgot-password` e `POST /api/auth/reset-password` em `AuthService`, `AuthController` e liberar rotas em `SecurityConfig`.
- [ ] Documentar os novos endpoints no Swagger/OpenAPI e variáveis de TTL em `application.properties` / `.env.example`.
- [ ] Implementar testes unitários, de controller e de segurança para alteração e recuperação de senha.
- [ ] Executar as validações aplicáveis (`./mvnw clean compile` e `./mvnw test`).
- [ ] Revisar todos os critérios de aceite em `spec.md`.

## Validação

- Pendente de execução.
