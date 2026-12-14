# Tarefas - Autenticação e Login com JWT

- [x] Criar os DTOs `LoginRequest`, `RenewTokenRequest`, `LogoutRequest` e `AuthTokenResponse` em `com.traceflow.traceflow.dto.auth`.
- [x] Criar exceção `InvalidCredentialsException` e mapear o retorno `401 Unauthorized` no `GlobalExceptionHandler`.
- [x] Adicionar extração de subject e data de expiração no `JwtService` (para uso no filtro JWT, `renew` e cálculo de TTL no `logout`) e cobrir com testes em `JwtServiceTest`.
- [x] Implementar o serviço/componente de revogação de refresh tokens com Redis e o `AuthService` com os métodos `login`, `renew` e `logout`.
- [x] Implementar `AuthController` (`/api/auth/login`, `/api/auth/renew` e `/api/auth/logout`) com documentação OpenAPI/Swagger.
- [x] Implementar `JwtAuthenticationFilter` e atualizar `SecurityConfig` (stateless, liberação das rotas `/api/auth/**`, registro do filtro).
- [x] Atualizar `docs/project-structure.md` com os novos pacotes/arquivos criados.
- [x] Criar testes unitários e de controller/segurança para `AuthService`, `AuthController` e `JwtAuthenticationFilter`.
- [x] Executar `./mvnw clean compile` e `./mvnw test` para validar a implementação.
- [x] Revisar todos os critérios de aceite definidos em `specs/auth-login-jwt/spec.md`.

## Validação

- `.\mvnw.cmd test "-Dtest=JwtServiceTest,AuthServiceTest,AuthControllerTest,SecurityConfigTest"` — **BUILD SUCCESS** (`Tests run: 28, Failures: 0, Errors: 0, Skipped: 0`).
  - `SecurityConfigTest`: 6/6 passando
  - `AuthControllerTest`: 3/3 passando
  - `AuthServiceTest`: 8/8 passando
  - `JwtServiceTest`: 11/11 passando
- Observação: testes preexistentes do repositório que dependem de Mockito inline continuam afetados pela limitação do `byte-buddy-agent` no caminho com acento (`C:\Users\João\.m2\...`) no Java 25.
