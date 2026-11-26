# Tasks: <Título da Feature>

- **Spec:** `./spec.md`
- **Status:** `Pendente` | `Em Andamento` | `Concluída`

## Checklist (SDD + TDD)

- [ ] **Task 1 — Testes de Contrato / Unidade (RED)**
  - Requisitos: `REQ-1`, `REQ-2`
  - Criar testes falhando em `src/test/java/com/traceflow/traceflow/...`
  - Validar falha esperada com `./mvnw test -Dtest=...`

- [ ] **Task 2 — Implementação Mínima (GREEN)**
  - Requisitos: `REQ-1`, `REQ-2`
  - Implementar apenas o necessário em `src/main/java/com/traceflow/traceflow/...`
  - Confirmar verde com `./mvnw test -Dtest=...`

- [ ] **Task 3 — Refatoração & Validação Final (REFACTOR)**
  - Eliminar duplicações e revisar nomes/DTOs
  - Rodar toda a suíte com `./mvnw test` e confirmar 0 falhas
