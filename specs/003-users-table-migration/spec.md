# Spec: Migração Inicial da Tabela `users`

- **Slug:** `003-users-table-migration`
- **Data:** `2026-11-27`
- **Status:** `Concluída`

## 1. Objetivo & Escopo

- **Objetivo:** Criar a primeira tabela de domínio do TraceFlow (`users`) no PostgreSQL exclusivamente por meio de uma migração Flyway versionada (`V2`), definindo a estrutura base de persistência de usuários antes da introdução de entidades JPA ou regras de aplicação.
- **Inclui:**
  - Criação da migração Flyway `src/main/resources/db/migration/V2__create_users_table.sql` para criar a tabela `public.users`.
  - Definição das colunas `id`, `uuid`, `email`, `password`, `first_name`, `last_name`, `status`, `created_at` e `updated_at`.
  - Chave primária interna `id` do tipo `BIGINT GENERATED ALWAYS AS IDENTITY` (`CONSTRAINT pk_users PRIMARY KEY (id)`).
  - Identificador público único `uuid` do tipo `UUID NOT NULL DEFAULT gen_random_uuid()` (`CONSTRAINT uq_users_uuid UNIQUE (uuid)`).
  - Coluna `status` (`VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'`) com restrição de valores permitidos (`chk_users_status`: `ACTIVE`, `INACTIVE`).
  - Garantia de unicidade case-insensitive de `email` por meio do índice único `uq_users_email_lower` em `LOWER(email)`.
  - Testes automatizados de integração validando a execução da migração `V2` pelo Flyway, o schema criado e as restrições de integridade no PostgreSQL.
- **Fora de Escopo:**
  - Criação de entidade JPA (`User`), repository, service, DTOs, validações de aplicação ou endpoints REST.
  - Autenticação, autorização, hashing de senha em código Java, validação de formato de e-mail ou políticas de complexidade de senha.
  - Trigger de banco de dados para atualização automática de `updated_at` em `UPDATE` (será tratado futuramente pela camada de aplicação/entidade ou em migração dedicada).
  - Colunas adicionais como soft delete (`deleted_at`), roles/permissões, verificação de e-mail (`email_verified_at`) ou metadados de perfil.
  - Alteração da migração já aplicada `V1__init.sql`, de dependências no `pom.xml` ou de `compose.yaml`.

## 2. Contratos

### Migração Flyway
- **Arquivo:** `src/main/resources/db/migration/V2__create_users_table.sql`
- **Tabela:** `public.users`

### Schema da Tabela `users`

| Coluna | Tipo PostgreSQL | Restrições / Default | Observação |
|---|---|---|---|
| `id` | `BIGINT` | `GENERATED ALWAYS AS IDENTITY`, `PRIMARY KEY` (`pk_users`) | Identificador numérico auto-incremental interno gerado pelo banco |
| `uuid` | `UUID` | `NOT NULL DEFAULT gen_random_uuid()`, `UNIQUE` (`uq_users_uuid`) | Identificador público único (exposto em APIs/URLs em vez do `id` sequencial) |
| `email` | `VARCHAR(255)` | `NOT NULL` | E-mail do usuário; unicidade garantida por índice case-insensitive |
| `password` | `VARCHAR(255)` | `NOT NULL` | Armazena o hash da senha (nunca senha em texto puro) |
| `first_name` | `VARCHAR(100)` | `NOT NULL` | Primeiro nome do usuário |
| `last_name` | `VARCHAR(100)` | `NOT NULL` | Sobrenome do usuário |
| `status` | `VARCHAR(30)` | `NOT NULL DEFAULT 'ACTIVE'`, `CHECK` (`chk_users_status`) | Estado da conta (`ACTIVE`, `INACTIVE`) |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT NOW()` | Data/hora de criação com timezone |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT NOW()` | Data/hora da última atualização com timezone |

### Índices & Constraints
- **Primary Key:** `CONSTRAINT pk_users PRIMARY KEY (id)`
- **Unique Constraint (`uuid`):** `CONSTRAINT uq_users_uuid UNIQUE (uuid)`
- **Check Constraint (`status`):** `CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'INACTIVE'))`
- **Índice Único Case-Insensitive (`email`):** `CREATE UNIQUE INDEX uq_users_email_lower ON users (LOWER(email));`

### Erros & Casos de Borda
- Inserção com `email` duplicado (idêntico ou diferindo apenas em maiúsculas/minúsculas, ex.: `Alice@Example.com` e `alice@example.com`) → PostgreSQL rejeita com violação de unicidade (`SQLSTATE 23505` / `DataIntegrityViolationException`).
- Inserção com `uuid` duplicado → PostgreSQL rejeita com violação de unicidade (`SQLSTATE 23505` / `DataIntegrityViolationException`).
- Inserção com `uuid`, `email`, `password`, `first_name`, `last_name` ou `status` igual a `NULL` → PostgreSQL rejeita com violação de `NOT NULL` (`SQLSTATE 23502` / `DataIntegrityViolationException`).
- Inserção com `status` fora dos valores permitidos (`ACTIVE`, `INACTIVE`) → PostgreSQL rejeita com violação de `CHECK` (`SQLSTATE 23514` / `DataIntegrityViolationException`).
- Inserção omitindo `id`, `uuid`, `status`, `created_at` e `updated_at` → PostgreSQL gera `id` sequencialmente via identity, gera `uuid` via `gen_random_uuid()`, define `status = 'ACTIVE'` e preenche `created_at` e `updated_at` com `NOW()`.
- Inserção fornecendo `id` explicitamente sem `OVERRIDING SYSTEM VALUE` → PostgreSQL rejeita (`SQLSTATE 428C9`), preservando a geração de identidade pelo banco.
- Inicialização da aplicação com `spring.jpa.hibernate.ddl-auto=validate` sem entidade JPA para `users` → o Hibernate valida apenas entidades mapeadas e inicia sem erros.
- Reexecução da aplicação com `V2` já aplicada → Flyway identifica versão `2` em `flyway_schema_history` e mantém o estado sem reaplicar.

## 3. Critérios de Aceitação (EARS)

- **REQ-1:** QUANDO a aplicação iniciar conectada ao PostgreSQL, O SISTEMA DEVE executar automaticamente a migração `V2__create_users_table.sql` via Flyway e registrar a versão `2` em `flyway_schema_history` com estado `SUCCESS`, mantendo `spring.jpa.hibernate.ddl-auto=validate` sem falhas.
- **REQ-2:** QUANDO a migração `V2__create_users_table.sql` for aplicada, O SISTEMA DEVE criar a tabela `public.users` com as colunas `id` (`BIGINT GENERATED ALWAYS AS IDENTITY`, chave primária `pk_users`), `uuid` (`UUID NOT NULL DEFAULT gen_random_uuid()`, constraint única `uq_users_uuid`), `email` (`VARCHAR(255) NOT NULL`), `password` (`VARCHAR(255) NOT NULL`), `first_name` (`VARCHAR(100) NOT NULL`), `last_name` (`VARCHAR(100) NOT NULL`), `status` (`VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'`, constraint `chk_users_status` aceitando `ACTIVE` e `INACTIVE`), `created_at` (`TIMESTAMPTZ NOT NULL DEFAULT NOW()`) e `updated_at` (`TIMESTAMPTZ NOT NULL DEFAULT NOW()`), além do índice único `uq_users_email_lower` sobre `LOWER(email)`.
- **REQ-3:** QUANDO um registro válido for inserido em `users` informando apenas `email`, `password`, `first_name` e `last_name`, O SISTEMA DEVE gerar automaticamente o `id` sequencial, um `uuid` não nulo, definir `status` como `'ACTIVE'` e preencher `created_at` e `updated_at` com timestamps não nulos.
- **REQ-4:** QUANDO houver tentativa de inserir um usuário com `email` já existente na tabela `users` (independentemente de maiúsculas/minúsculas) ou com `uuid` já existente, O SISTEMA DEVE rejeitar a inserção com erro de violação de unicidade.
- **REQ-5:** QUANDO houver tentativa de inserir um usuário com `uuid`, `email`, `password`, `first_name`, `last_name` ou `status` igual a `NULL`, ou com `status` fora dos valores permitidos em `chk_users_status`, O SISTEMA DEVE rejeitar a inserção com erro de violação de integridade.
- **REQ-6:** QUANDO o desenvolvedor executar `./mvnw test`, O SISTEMA DEVE executar toda a suíte de testes automatizados (incluindo os testes da migração `V2` e sem regressões nos testes existentes) com 0 falhas.

## 4. Estratégia de Testes (Mapeamento TDD)

- **Integração / Persistência (`@SpringBootTest` + `Flyway` + `JdbcTemplate` em `src/test/java/com/traceflow/traceflow/db/UsersTableMigrationTest.java`):**
  - `REQ-1`: Verificar no bean `Flyway` (`flyway.info().applied()`) e em `flyway_schema_history` que a migração versão `2` foi aplicada com `MigrationState.SUCCESS`.
  - `REQ-2`: Consultar `information_schema.columns`, `pg_indexes` e metadados de constraints/identity do PostgreSQL para confirmar tabela, colunas (incluindo `uuid` e `status`), tipos, tamanhos, `NOT NULL`, `GENERATED ALWAYS AS IDENTITY`, defaults (`gen_random_uuid()`, `'ACTIVE'`, `NOW()`), constraints `uq_users_uuid` e `chk_users_status` e índice `uq_users_email_lower`.
  - `REQ-3`: Inserir registro válido (com rollback via `@Transactional`) omitindo `id`, `uuid`, `status`, `created_at` e `updated_at`, confirmando geração automática desses campos e `status = 'ACTIVE'`.
  - `REQ-4`: Inserir dois registros com e-mails equivalentes diferindo apenas em caixa (ex.: `Alice@Traceflow.com` e `alice@traceflow.com`) e testar também inserção de `uuid` duplicado dentro de transações revertidas, validando lançamento de `DataIntegrityViolationException`.
  - `REQ-5`: Tentar inserir registros com cada coluna obrigatória (`uuid`, `email`, `password`, `first_name`, `last_name`, `status`) nula e com um valor inválido de `status` (ex.: `'INVALID'`), validando lançamento de `DataIntegrityViolationException`.
- **Regressão (`REQ-6`):** Executar `./mvnw test` ao final para confirmar 0 falhas em toda a suíte.
