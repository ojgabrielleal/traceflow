# Tasks: Entidade JPA `User` com Geração Automática de `UUID`

- **Spec:** `./spec.md`
- **Status:** `Concluída`

## Checklist (SDD + TDD)

- [x] **Task 1 — Testes Unitários e de Persistência JPA (RED)**
  - Requisitos: `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`, `REQ-6`
  - Criar `src/test/java/com/traceflow/traceflow/entity/UserTest.java` e `src/test/java/com/traceflow/traceflow/entity/UserPersistenceTest.java`
  - Executar `./mvnw -o -Daether.syncContext.named.factory=noop test -Dtest=UserTest,UserPersistenceTest` e confirmar falha pelo motivo esperado (classes `User` e `UserStatus` ainda inexistentes)

- [x] **Task 2 — Implementação de `UserStatus` e `User` (GREEN)**
  - Requisitos: `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`, `REQ-6`
  - Criar `src/main/java/com/traceflow/traceflow/entity/UserStatus.java` e `src/main/java/com/traceflow/traceflow/entity/User.java` com mapeamento JPA para `users` e callbacks `@PrePersist` / `@PreUpdate`
  - Executar `./mvnw test -Dtest=UserTest,UserPersistenceTest` e confirmar todos os testes verdes

- [x] **Task 3 — Refatoração & Validação Final (REFACTOR)**
  - Requisitos: `REQ-7`
  - Revisar código de produção e testes quanto a clareza, nomes e aderência à spec
  - Executar toda a suíte `./mvnw test` e confirmar 0 falhas
  - Atualizar status de `spec.md` e `tasks.md` para `Concluída`
