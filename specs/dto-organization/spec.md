# Spec: Organização de DTOs por Domínio e Unificação de UserRequest

- **Slug:** `dto-organization`
- **Data:** `2026-11-28`
- **Status:** `Concluída`

## 1. Objetivo & Escopo

- **Objetivo:** Reorganizar os DTOs do projeto em subpacotes por domínio (`com.traceflow.traceflow.dto.<dominio>`, iniciando por `com.traceflow.traceflow.dto.user`) e unificar os payloads de entrada de usuário (`CreateUserRequest` e `UpdateUserRequest`) em um único record `UserRequest`, utilizando `UserRequest` e `UserResponse` como tipagem no `UserService` e no `UserController`.
- **Inclui:**
  - Criação do subpacote `com.traceflow.traceflow.dto.user` com os records `UserRequest` e `UserResponse`.
  - Unificação de `CreateUserRequest` e `UpdateUserRequest` em `com.traceflow.traceflow.dto.user.UserRequest` e remoção dos dois records antigos da raiz `com.traceflow.traceflow.dto`.
  - Movimentação de `UserResponse` de `com.traceflow.traceflow.dto` para `com.traceflow.traceflow.dto.user`.
  - Manutenção de `ErrorResponse` na raiz `com.traceflow.traceflow.dto`.
  - Atualização das assinaturas e tipagens do `UserService` e do `UserController` para utilizar `UserRequest` e `UserResponse` de `com.traceflow.traceflow.dto.user`.
  - Atualização dos testes (`UserServiceTest` e `UserControllerTest`) para os novos pacotes e para o record `UserRequest`.
- **Fora de Escopo:**
  - Criação de subpacotes para outros domínios que ainda não possuem DTOs no projeto.
  - Alterações em `ErrorResponse`, `GlobalExceptionHandler`, entidade `User`, `UserRepository` ou migrações Flyway.
  - Novos endpoints no `UserController` ou introdução de Bean Validation (`@Valid`) / anotações OpenAPI.

## 2. Contratos

### Endpoints / Interfaces
- `GET /api/users` (`UserController.index()` → `UserService.index()`) — retorna `200 OK` com `List<UserResponse>`.
- `POST /api/users` (`UserController.store(@RequestBody UserRequest)` → `UserService.store(UserRequest)`) — retorna `201 Created` com `UserResponse`.
- `PUT /api/users/{uuid}` (`UserController.update(@PathVariable UUID, @RequestBody UserRequest)` → `UserService.update(UUID, UserRequest)`) — retorna `200 OK` com `UserResponse`.
- `DELETE /api/users/{uuid}` (`UserController.delete(@PathVariable UUID)` → `UserService.delete(UUID)`) — retorna `204 No Content`.

### DTOs / Schemas
- **Pacote `com.traceflow.traceflow.dto.user`:**
  - **Request (`UserRequest`):**
    - `email: String` (obrigatório em `store` e `update`, não vazio, formato de e-mail válido, máximo 255 caracteres)
    - `password: String` (obrigatório em `store`: não vazio, máximo 255 caracteres; opcional/ignorado em `update`)
    - `firstName: String` (obrigatório em `store` e `update`, não vazio, máximo 100 caracteres)
    - `lastName: String` (obrigatório em `store` e `update`, não vazio, máximo 100 caracteres)
    - `status: UserStatus` (opcional/ignorado em `store`, onde o usuário é criado com `UserStatus.ACTIVE`; obrigatório em `update`)
  - **Response (`UserResponse`):**
    - `uuid: UUID`
    - `email: String`
    - `firstName: String`
    - `lastName: String`
    - `status: UserStatus`
    - `createdAt: Instant`
    - `updatedAt: Instant`
    - Mantém o método de fábrica `UserResponse.fromEntity(User user)`.
- **Pacote `com.traceflow.traceflow.dto` (raiz):**
  - `ErrorResponse(int status, String error, String message)` permanece na raiz sem alterações de contrato.

### Erros & Casos de Borda
- Payload nulo, `uuid` nulo ou campos obrigatórios ausentes/inválidos conforme a operação (`store` exige `password`; `update` exige `status`) → `400 Bad Request` (`InvalidUserDataException`).
- Usuário não encontrado para o `uuid` informado em `update` ou `delete` → `404 Not Found` (`UserNotFoundException`).
- E-mail já cadastrado por outro usuário em `store` ou `update` → `409 Conflict` (`DuplicateEmailException`).
- Em `store`, caso `status` seja enviado no payload, o sistema ignora e persiste com `UserStatus.ACTIVE`.
- Em `update`, caso `password` seja nulo ou omitido no payload, o sistema aceita a requisição normalmente sem alterar a senha persistida.

## 3. Critérios de Aceitação (EARS)

- **REQ-1:** QUANDO o projeto for compilado, O SISTEMA DEVE disponibilizar `UserRequest` e `UserResponse` no pacote `com.traceflow.traceflow.dto.user`, removendo `CreateUserRequest` e `UpdateUserRequest` do pacote `com.traceflow.traceflow.dto` e mantendo `ErrorResponse` na raiz `com.traceflow.traceflow.dto`.
- **REQ-2:** QUANDO `UserController` e `UserService` forem inspecionados, O SISTEMA DEVE utilizar exclusivamente `com.traceflow.traceflow.dto.user.UserRequest` como tipo de entrada em `store` e `update` e `com.traceflow.traceflow.dto.user.UserResponse` como tipo de retorno em `index`, `store` e `update`.
- **REQ-3:** QUANDO uma requisição `POST /api/users` com `UserRequest` válido (`email`, `password`, `firstName`, `lastName`) e `email` inédito for recebida, O SISTEMA DEVE criar o usuário com `UserStatus.ACTIVE` (mesmo que `status` seja informado) e retornar `201 Created` com `UserResponse`.
- **REQ-4:** QUANDO uma requisição `POST /api/users` com `UserRequest` sem `password` válido ou com campos obrigatórios inválidos for recebida, O SISTEMA DEVE rejeitar a criação e retornar `400 Bad Request`.
- **REQ-5:** QUANDO uma requisição `PUT /api/users/{uuid}` com `UserRequest` válido (`email`, `firstName`, `lastName`, `status`) for recebida para um `uuid` existente, O SISTEMA DEVE atualizar os dados cadastrais do usuário (sem exigir `password`) e retornar `200 OK` com `UserResponse`.
- **REQ-6:** QUANDO uma requisição `PUT /api/users/{uuid}` com `UserRequest` sem `status` ou com campos obrigatórios inválidos for recebida, O SISTEMA DEVE rejeitar a atualização e retornar `400 Bad Request`.

## 4. Estratégia de Testes (Mapeamento TDD)

- **Unitários (JUnit 5 + Mockito):** `UserServiceTest` validando `index`, `store` (incluindo exigência de `password` e definição padrão de `UserStatus.ACTIVE`), `update` (incluindo exigência de `status` e opcionalidade de `password`), `delete` e erros de domínio (`REQ-1` a `REQ-6`).
- **Slices / Integração (`@WebMvcTest`):** `UserControllerTest` validando desserialização de `UserRequest`, serialização de `UserResponse` (sem expor `password`/`id`), delegação ao `UserService` e status HTTP (`200`, `201`, `204`, `400`, `404`, `409`) (`REQ-1` a `REQ-6`).
