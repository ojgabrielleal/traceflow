# Tasks: Camada Service e Controller de Usuários (CRUD)

- **Spec:** `./spec.md`
- **Status:** `Concluída`

## Checklist (SDD + TDD)

- [x] **Task 1 — Testes Unitários do `UserService` (RED)**
  - Requisitos: `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`, `REQ-6`, `REQ-7`
  - Criar `src/test/java/com/traceflow/traceflow/service/UserServiceTest.java`
  - Executar `./mvnw test -Dtest=UserServiceTest` e confirmar falha pelo motivo esperado (`UserService` e DTOs ainda inexistentes)

- [x] **Task 2 — Implementação de DTOs, Exceções, `UserRepository` e `UserService` (GREEN)**
  - Requisitos: `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`, `REQ-6`, `REQ-7`
  - Atualizar `UserRepository` com `existsByEmail` e `findByEmail`
  - Criar DTOs (`CreateUserRequest`, `UpdateUserRequest`, `UserResponse`, `ErrorResponse`) e exceções (`UserNotFoundException`, `DuplicateEmailException`, `InvalidUserDataException`)
  - Criar `src/main/java/com/traceflow/traceflow/service/UserService.java` com `index`, `store`, `update` e `delete`
  - Executar `./mvnw test -Dtest=UserServiceTest` e confirmar todos os testes verdes

- [x] **Task 3 — Testes de Slice Web do `UserController` (RED)**
  - Requisitos: `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`, `REQ-6`, `REQ-7`, `REQ-8`
  - Criar `src/test/java/com/traceflow/traceflow/controller/UserControllerTest.java` com `@WebMvcTest(UserController.class)`
  - Executar `./mvnw test -Dtest=UserControllerTest` e confirmar falha pelo motivo esperado (`UserController` ainda inexistente)

- [x] **Task 4 — Implementação de `UserController` e `GlobalExceptionHandler` (GREEN)**
  - Requisitos: `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`, `REQ-6`, `REQ-7`, `REQ-8`
  - Criar `src/main/java/com/traceflow/traceflow/exception/GlobalExceptionHandler.java`
  - Criar `src/main/java/com/traceflow/traceflow/controller/UserController.java` delegando `index`, `store`, `update` e `delete` ao `UserService`
  - Executar `./mvnw test -Dtest=UserControllerTest` e confirmar todos os testes verdes

- [x] **Task 5 — Refatoração & Validação Final (REFACTOR)**
  - Requisitos: `REQ-1` a `REQ-8`
  - Revisar código de produção e testes quanto a clareza, nomes e aderência à spec
  - Executar toda a suíte `./mvnw test` e confirmar 0 falhas
  - Atualizar status de `spec.md` e `tasks.md` para `Concluída`
