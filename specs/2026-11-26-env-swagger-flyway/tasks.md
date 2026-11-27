# Tasks: Configuração de .env, Swagger (OpenAPI 3) e Flyway

- **Spec:** `./spec.md`
- **Status:** `Concluída`

## Checklist (SDD + TDD)

- [x] **Task 1 — Testes de Contrato e Integração (RED)**
  - Requisitos: `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`, `REQ-6`
  - Criar testes falhando em `src/test/java/com/traceflow/traceflow/` (`EnvConfigTest`, `SwaggerOpenApiTest`, `SwaggerOpenApiDisabledTest`, `FlywayMigrationTest`)
  - Validar falha esperada com `./mvnw test -Dtest=EnvConfigTest,SwaggerOpenApiTest,FlywayMigrationTest`

- [x] **Task 2 — Dependências (`pom.xml`), `.env`, `.env.example`, `compose.yaml` e `application.properties` (GREEN)**
  - Requisitos: `REQ-1`, `REQ-2`
  - Adicionar dependências do Swagger/OpenAPI 3 e Flyway no `pom.xml`
  - Configurar carregamento nativo de `.env` e propriedades do Flyway/Swagger em `application.properties`
  - Criar `.env` local, atualizar `.env.example` e ajustar `compose.yaml` para compatibilidade Docker vs. local
  - Validar `EnvConfigTest` e `git check-ignore -v .env`

- [x] **Task 3 — Configuração Swagger / OpenAPI 3 (`OpenApiConfig`) (GREEN)**
  - Requisitos: `REQ-3`, `REQ-4`, `REQ-5`
  - Criar `OpenApiConfig` com metadados da `TraceFlow API`
  - Validar `SwaggerOpenApiTest` e `SwaggerOpenApiDisabledTest`

- [x] **Task 4 — Configuração Flyway e Migração Inicial `V1__init.sql` (GREEN)**
  - Requisitos: `REQ-6`
  - Criar migração inicial `src/main/resources/db/migration/V1__init.sql`
  - Atualizar `FlywayMigrationTest` com verificação de `Flyway` e `spring.jpa.hibernate.ddl-auto=validate`
  - Validar `FlywayMigrationTest`

- [x] **Task 5 — Refatoração, Validação de Docker Compose e Suíte Completa (REFACTOR)**
  - Requisitos: `REQ-2`, `REQ-6`, `REQ-7`
  - Revisar arquivos modificados, validar `docker compose config` e `git status --short`
  - Executar `./mvnw test` e confirmar 0 falhas
  - Atualizar status da spec e tasks para `Concluída`
