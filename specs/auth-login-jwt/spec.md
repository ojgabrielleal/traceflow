# Spec - Autenticação e Login com JWT

## Objetivo

Implementar o fluxo de autenticação da API do **traceflow** com endpoints de login (`POST /api/auth/login`), logout (`POST /api/auth/logout`) e renovação de access token (`POST /api/auth/renew`), validação de credenciais via `PasswordEncoder`, revogação de refresh token no logout e filtro de autenticação JWT integrado ao `SecurityFilterChain`.

## Contexto

O projeto já possui `User`, `UserRepository` (`findByEmail`), `SecurityConfig` (com `BCryptPasswordEncoder` e rotas autenticadas por padrão), `spring-boot-starter-data-redis` configurado e `JwtService` (`generateAccessToken`, `generateRefreshToken`, `validateAccessToken`, `validateRefreshToken`). Falta expor os endpoints de autenticação, emitir e renovar tokens, invalidar o refresh token no logout e autenticar requisições protegidas via header `Authorization: Bearer <token>`.

## Requisitos

### DTOs de autenticação

- Criar pacote `com.traceflow.traceflow.dto.auth` com records explícitos:
  - `LoginRequest(String email, String password)`
  - `RenewTokenRequest(String refreshToken)`
  - `LogoutRequest(String refreshToken)`
  - `AuthTokenResponse(String accessToken, String refreshToken, String tokenType)` (com `tokenType = "Bearer"`)

### Serviço de autenticação (`AuthService`)

- Criar `AuthService` em `com.traceflow.traceflow.service` utilizando `@RequiredArgsConstructor`, `UserRepository`, `PasswordEncoder`, `JwtService` e controle de revogação de refresh tokens (via Redis com TTL equivalente ao tempo restante/expiração do refresh token).
- Método `login(LoginRequest request)`:
  - validar entrada (email e senha obrigatórios);
  - buscar usuário por email em `UserRepository`;
  - verificar se o usuário existe, está com status `ACTIVE` e se a senha confere via `passwordEncoder.matches(...)`;
  - em caso de credenciais inválidas ou usuário inativo, lançar `InvalidCredentialsException` (mapeada para `401 Unauthorized` no `GlobalExceptionHandler`);
  - gerar `accessToken` e `refreshToken` via `JwtService` usando o email do usuário como subject e retornar `AuthTokenResponse`.
- Método `renew(RenewTokenRequest request)`:
  - validar se `refreshToken` foi informado, é válido via `jwtService.validateRefreshToken(...)` e **não foi revogado** no logout;
  - extrair o subject do refresh token e confirmar que o usuário existe e está `ACTIVE`;
  - caso o refresh token esteja inválido, expirado ou revogado, retornar `401 Unauthorized` com mensagem orientando o usuário a fazer login novamente (ex.: `"Refresh token inválido ou expirado. Faça login novamente."`);
  - gerar novo `accessToken` e retornar `AuthTokenResponse`.
- Método `logout(LogoutRequest request)`:
  - validar se `refreshToken` foi informado e é um refresh token válido;
  - registrar o `refreshToken` como revogado no Redis (com TTL até sua expiração), impedindo que seja reutilizado em `POST /api/auth/renew`.

### Controller de autenticação (`AuthController`)

- Criar `AuthController` em `com.traceflow.traceflow.controller` mapeado em `/api/auth`, com documentação OpenAPI/Swagger (`@Tag`, `@Operation`, `@ApiResponses`):
  - `POST /api/auth/login` → retorna `200 OK` com `AuthTokenResponse` (`400` para payload inválido, `401` para credenciais inválidas).
  - `POST /api/auth/renew` → retorna `200 OK` com `AuthTokenResponse` (`400` para payload inválido, `401` para refresh token inválido, expirado ou revogado, indicando necessidade de novo login).
  - `POST /api/auth/logout` → retorna `204 No Content` após revogar o refresh token (`400` para payload inválido, `401` para refresh token inválido).

### Segurança e filtro JWT

- Atualizar `SecurityConfig`:
  - configurar sessão como stateless (`SessionCreationPolicy.STATELESS`);
  - liberar `/api/auth/login`, `/api/auth/renew` e `/api/auth/logout` com `permitAll()`;
  - registrar filtro JWT (`JwtAuthenticationFilter` estendendo `OncePerRequestFilter`) antes de `UsernamePasswordAuthenticationFilter`.
- `JwtAuthenticationFilter`:
  - ler o header `Authorization` quando começar com `Bearer `;
  - validar o token com `jwtService.validateAccessToken(token)`;
  - quando válido, extrair o subject e popular o `SecurityContextHolder` com a autenticação do usuário;
  - quando ausente ou inválido, não autenticar e deixar o Spring Security aplicar a regra de autorização da rota.

### Testes

- Criar testes unitários para `AuthService` cobrindo:
  - login válido, senha incorreta, usuário inexistente e usuário inativo;
  - `renew` válido, refresh token inválido/expirado e refresh token revogado após logout;
  - `logout` revogando refresh token válido e rejeitando token inválido.
- Criar testes de controller/segurança (`AuthControllerTest` / atualização de `SecurityConfigTest`) cobrindo `POST /api/auth/login`, `POST /api/auth/renew`, `POST /api/auth/logout` e acesso a rota protegida com/sem Bearer token válido.

## Regras

- Seguir os padrões de código em `docs/code-standards.md` e usar Lombok (`@RequiredArgsConstructor`) nas classes de serviço e controller.
- Não expor detalhes que diferenciem "email não encontrado" de "senha incorreta" na mensagem de erro de login.
- Atualizar `docs/project-structure.md` caso novos pacotes (como `dto/auth` ou `security`) sejam adicionados.
- Não alterar migrations ou schema de banco de dados nesta spec.

## Fora do escopo

- Cadastro público de usuários (`POST /api/auth/register`) — criação de usuários segue em `UserController`.
- Controle de permissões por perfis/roles (`ADMIN`, `USER`, etc.) ou `@PreAuthorize`.
- Recuperação de senha / envio de email.
- Revogação antecipada de `accessToken` já emitido (o `accessToken` expira naturalmente em 5 minutos).

## Critérios de aceite

- [x] `POST /api/auth/login` autentica usuário ativo com credenciais válidas e retorna `200 OK` com `accessToken`, `refreshToken` e `tokenType: "Bearer"`.
- [x] `POST /api/auth/login` retorna `401 Unauthorized` para email inexistente, senha incorreta ou usuário inativo.
- [x] `POST /api/auth/renew` retorna `200 OK` com novo `accessToken` para refresh token válido e não revogado de usuário ativo.
- [x] `POST /api/auth/renew` retorna `401 Unauthorized` com mensagem indicando necessidade de novo login quando o refresh token for inválido, expirado, revogado ou for um access token.
- [x] `POST /api/auth/logout` revoga o refresh token informado (retornando `204 No Content`), impedindo renovações posteriores com o mesmo token.
- [x] Requisições a rotas protegidas com `Authorization: Bearer <accessToken válido>` são autenticadas pelo filtro JWT; sem token ou com token inválido, são bloqueadas pelo Spring Security.
- [x] Endpoints de autenticação estão documentados no Swagger/OpenAPI.
- [x] Projeto compila com `./mvnw clean compile` e os testes da spec passam com `./mvnw test`.
