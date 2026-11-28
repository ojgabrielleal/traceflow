# Tasks: Organização de DTOs por Domínio e Unificação de UserRequest

- **Spec:** `./spec.md`
- **Status:** `Concluída`

## Checklist (SDD + TDD)

- [x] **Task 1 — Atualizar testes para o contrato de `dto.user.UserRequest` e `dto.user.UserResponse` (RED)**
  - Requisitos: `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`, `REQ-6`
  - Atualizar `UserServiceTest` e `UserControllerTest` para importar `com.traceflow.traceflow.dto.user.UserRequest` e `com.traceflow.traceflow.dto.user.UserResponse`, cobrindo unificação de `UserRequest` (com `status` ignorado em `store` e `password` opcional em `update`).
  - Validar falha esperada com `./mvnw test -Dtest=UserServiceTest,UserControllerTest`.

- [x] **Task 2 — Reorganizar DTOs e atualizar `UserService` e `UserController` (GREEN)**
  - Requisitos: `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`, `REQ-6`
  - Criar `src/main/java/com/traceflow/traceflow/dto/user/UserRequest.java` e mover `UserResponse.java` para `com.traceflow.traceflow.dto.user`.
  - Remover `CreateUserRequest.java` e `UpdateUserRequest.java` de `com.traceflow.traceflow.dto`, mantendo `ErrorResponse.java` na raiz.
  - Atualizar `UserService` e `UserController` para usar `UserRequest` e `UserResponse`.
  - Confirmar verde com `./mvnw test -Dtest=UserServiceTest,UserControllerTest`.

- [x] **Task 3 — Refatoração & Validação Final (REFACTOR)**
  - Revisar conformidade com `docs/code-standarts.md`, imports e javadocs.
  - Rodar toda a suíte com `./mvnw test` e confirmar 0 falhas.
