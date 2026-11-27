# Tasks: Migração Inicial da Tabela `users`

- **Spec:** `./spec.md`
- **Status:** `Concluída`

## Checklist (SDD + TDD)

- [x] **Task 1 — Preparação do Ambiente e Testes de Integração (RED)**
  - Requisitos: `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`
  - Garantir PostgreSQL e Redis ativos via `docker compose up -d postgres redis`
  - Criar `src/test/java/com/traceflow/traceflow/db/UsersTableMigrationTest.java` cobrindo `REQ-1`..`REQ-5`
  - Executar `./mvnw test -Dtest=UsersTableMigrationTest` e confirmar falha pelo motivo esperado (migração `V2` e tabela `users` ainda inexistentes)

- [x] **Task 2 — Migração Flyway `V2__create_users_table.sql` (GREEN)**
  - Requisitos: `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`
  - Criar `src/main/resources/db/migration/V2__create_users_table.sql` conforme schema e constraints da spec
  - Executar `./mvnw test -Dtest=UsersTableMigrationTest` e confirmar verde

- [x] **Task 3 — Refatoração & Validação Final (REFACTOR)**
  - Requisitos: `REQ-6`
  - Revisar SQL da migração e testes quanto a clareza, nomes e ausência de duplicação
  - Executar toda a suíte `./mvnw test` e confirmar 0 falhas
  - Conferir `git status --short` (sem alterações em `V1__init.sql`, `pom.xml` ou `compose.yaml`) e atualizar `spec.md` e `tasks.md` para `Concluída`
