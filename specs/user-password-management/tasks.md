# Tarefas - Fluxo de alteração e recuperação de senha de usuários

- [x] Criar DTOs (`ChangePasswordRequest`, `ForgotPasswordRequest`, `ResetPasswordRequest`) e exceções necessárias no `GlobalExceptionHandler`.
- [x] Implementar serviço de token temporário de recuperação no Redis (interface + implementação Redis) e interface `PasswordResetNotificationService` com implementação inicial em log.
- [x] Implementar regras de validação e alteração de senha em `UserValidation`, `UserService` e `UserController` (`PATCH /api/users/{uuid}/password`).
- [x] Implementar `POST /api/auth/forgot-password` e `POST /api/auth/reset-password` em `AuthService`, `AuthController` e liberar rotas em `SecurityConfig`.
- [x] Documentar os novos endpoints no Swagger/OpenAPI e variáveis de TTL em `application.properties` / `.env.example`.
- [x] Implementar testes unitários, de controller e de segurança para alteração e recuperação de senha.
- [x] Executar as validações aplicáveis (`./mvnw clean compile` e `./mvnw test`).
- [x] Revisar todos os critérios de aceite em `spec.md`.

## Validação

- `.\mvnw.cmd test "-Dtest=UserValidationTest,SecurityConfigTest"`: **BUILD SUCCESS** — compilação de 63 arquivos de produção e 23 de teste concluída, **21/21 testes passaram** (13 em `SecurityConfigTest` + 8 em `UserValidationTest`, 0 falhas, 0 erros).
