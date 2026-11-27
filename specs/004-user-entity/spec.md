# Spec: Entidade JPA `User` com Geração Automática de `UUID`

- **Slug:** `004-user-entity`
- **Data:** `2026-11-27`
- **Status:** `Concluída`

## 1. Objetivo & Escopo

- **Objetivo:** Criar a entidade JPA `User` (e o enum `UserStatus`) mapeada para a tabela `public.users` criada na migração `V2__create_users_table.sql`, garantindo validação completa pelo Hibernate (`spring.jpa.hibernate.ddl-auto=validate`) e um método de ciclo de vida (`@PrePersist`) na própria entidade responsável por gerar automaticamente um `UUID` antes de cada inserção no banco de dados.
- **Inclui:**
  - Criação do enum `UserStatus` (`ACTIVE`, `INACTIVE`) em `src/main/java/com/traceflow/traceflow/entity/UserStatus.java`.
  - Criação da entidade JPA `User` em `src/main/java/com/traceflow/traceflow/entity/User.java` anotada com `@Entity` e `@Table(name = "users")`, mapeando todas as colunas de `V2__create_users_table.sql`: `id`, `uuid`, `email`, `password`, `firstName` (`first_name`), `lastName` (`last_name`), `status`, `createdAt` (`created_at`) e `updatedAt` (`updated_at`).
  - Método de callback JPA `@PrePersist` em `User` responsável por gerar automaticamente um `UUID` (`UUID.randomUUID()`) antes de cada inserção sempre que `uuid` estiver nulo, além de definir valores padrão coerentes para `status` (`UserStatus.ACTIVE`), `createdAt` e `updatedAt` (`Instant.now()`) quando não informados.
  - Método de callback JPA `@PreUpdate` em `User` para atualizar automaticamente `updatedAt` (`Instant.now()`) antes de atualizações.
  - Boas práticas JPA: imutabilidade de `uuid` e `createdAt` (`updatable = false`), exclusão de `password` em `toString()` e construtor sem argumentos exigido pelo JPA.
  - Testes automatizados unitários (JUnit 5) e de integração/persistência JPA contra o PostgreSQL validando o mapeamento Hibernate (`ddl-auto=validate`), os callbacks `@PrePersist`/`@PreUpdate`, a persistência e as restrições da tabela `users`.
- **Fora de Escopo:**
  - Criação de `UserRepository` (Spring Data JPA), `UserService`, controllers REST, DTOs ou endpoints HTTP.
  - Autenticação, autorização, Spring Security, hashing de senha em código Java ou Bean Validation (`jakarta.validation`, não presente no `pom.xml`).
  - Alteração de migrações Flyway existentes (`V1__init.sql`, `V2__create_users_table.sql`), criação de novas migrações, ou alterações em `pom.xml`, `compose.yaml` e `application.properties`.
  - Colunas ou relacionamentos adicionais não existentes na tabela `users` (ex.: `deleted_at`, roles/permissões, verificação de e-mail).

## 2. Contratos

### Entidade & Enum
- **Pacote:** `com.traceflow.traceflow.entity`
- **Enum:** `UserStatus` com valores `ACTIVE` e `INACTIVE` (espelhando a constraint `chk_users_status` da migração `V2`).
- **Entidade:** `User` (`@Entity`, `@Table(name = "users")`).

### Mapeamento JPA ↔ Tabela `public.users`

| Atributo Java | Tipo Java | Coluna PostgreSQL (`V2`) | Anotações JPA / Regras |
|---|---|---|---|
| `id` | `Long` | `id` (`BIGINT GENERATED ALWAYS AS IDENTITY`) | `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)` |
| `uuid` | `UUID` (`java.util.UUID`) | `uuid` (`UUID NOT NULL UNIQUE`) | `@Column(name = "uuid", nullable = false, unique = true, updatable = false)` |
| `email` | `String` | `email` (`VARCHAR(255) NOT NULL`) | `@Column(name = "email", nullable = false, length = 255)` |
| `password` | `String` | `password` (`VARCHAR(255) NOT NULL`) | `@Column(name = "password", nullable = false, length = 255)`; excluído de `toString()` |
| `firstName` | `String` | `first_name` (`VARCHAR(100) NOT NULL`) | `@Column(name = "first_name", nullable = false, length = 100)` |
| `lastName` | `String` | `last_name` (`VARCHAR(100) NOT NULL`) | `@Column(name = "last_name", nullable = false, length = 100)` |
| `status` | `UserStatus` | `status` (`VARCHAR(30) NOT NULL`) | `@Enumerated(EnumType.STRING)`, `@Column(name = "status", nullable = false, length = 30)` |
| `createdAt` | `Instant` | `created_at` (`TIMESTAMPTZ NOT NULL`) | `@Column(name = "created_at", nullable = false, updatable = false)` |
| `updatedAt` | `Instant` | `updated_at` (`TIMESTAMPTZ NOT NULL`) | `@Column(name = "updated_at", nullable = false)` |

### Callbacks de Ciclo de Vida JPA
- **`@PrePersist` (`protected void prePersist()`):**
  - Se `this.uuid == null`, gera e atribui `UUID.randomUUID()`.
  - Se `this.status == null`, define `UserStatus.ACTIVE`.
  - Captura `Instant now = Instant.now()`; se `this.createdAt == null`, atribui `now`; se `this.updatedAt == null`, atribui `now`.
- **`@PreUpdate` (`protected void preUpdate()`):**
  - Atualiza `this.updatedAt = Instant.now()`.

### Erros & Casos de Borda
- Persistência de `User` com `uuid == null` → `@PrePersist` gera `UUID.randomUUID()` antes do comando `INSERT` SQL, garantindo que o `uuid` já esteja preenchido pela entidade antes de chegar ao banco.
- Persistência de `User` com `uuid` explicitamente preenchido → `@PrePersist` preserva o `uuid` fornecido sem sobrescrevê-lo.
- Persistência de múltiplos usuários com `uuid == null` → cada inserção gera um `UUID` único e distinto.
- Persistência de `User` com `status == null`, `createdAt == null` ou `updatedAt == null` → `@PrePersist` atribui `UserStatus.ACTIVE` e `Instant.now()`, evitando que o Hibernate envie `NULL` no `INSERT` e dispare violação de `NOT NULL` (`SQLSTATE 23502`).
- Atualização de `User` já persistido → `@PreUpdate` atualiza `updatedAt`, enquanto `uuid` e `createdAt` permanecem inalterados no banco (`updatable = false`).
- Persistência de `User` com `email`, `password`, `firstName` ou `lastName` nulos → rejeitada na persistência com erro de integridade (`NOT NULL`).
- Persistência de `User` com `email` duplicado (mesmo diferindo em maiúsculas/minúsculas, via índice `uq_users_email_lower`) ou `uuid` duplicado (`uq_users_uuid`) → rejeitada pelo PostgreSQL com erro de violação de unicidade (`SQLSTATE 23505`).
- Inicialização da aplicação com `spring.jpa.hibernate.ddl-auto=validate` → Hibernate valida o mapeamento de `User` contra `public.users` sem divergências de coluna ou tipo.
- Invocação de `user.toString()` → nunca expõe o conteúdo do campo `password`.

## 3. Critérios de Aceitação (EARS)

- **REQ-1:** QUANDO a aplicação iniciar conectada ao PostgreSQL com a migração `V2__create_users_table.sql` aplicada e `spring.jpa.hibernate.ddl-auto=validate`, O SISTEMA DEVE validar o mapeamento JPA da entidade `User` contra a tabela `public.users` sem erros.
- **REQ-2:** QUANDO uma nova instância de `User` com `uuid` nulo for preparada para inserção (`@PrePersist` / `EntityManager.persist`), O SISTEMA DEVE executar o método de geração da entidade e atribuir automaticamente um `UUID` não nulo (`UUID.randomUUID()`) ao campo `uuid` antes do `INSERT` no banco de dados, gerando valores distintos para cada registro inserido.
- **REQ-3:** QUANDO uma nova instância de `User` já possuir `uuid` preenchido antes da inserção, O SISTEMA DEVE preservar o `uuid` fornecido sem sobrescrevê-lo durante o `@PrePersist`.
- **REQ-4:** QUANDO uma nova instância de `User` for persistida informando apenas `email`, `password`, `firstName` e `lastName`, O SISTEMA DEVE preencher automaticamente `uuid`, `status` (`UserStatus.ACTIVE`), `createdAt` e `updatedAt` via `@PrePersist`, e popular o `id` sequencial gerado pela coluna identity do PostgreSQL.
- **REQ-5:** QUANDO uma instância persistida de `User` for atualizada e sincronizada (`flush`) no banco de dados, O SISTEMA DEVE atualizar automaticamente `updatedAt` via `@PreUpdate` e manter `uuid` e `createdAt` inalterados (`updatable = false`).
- **REQ-6:** QUANDO houver tentativa de persistir `User` com `email`, `password`, `firstName` ou `lastName` nulos, ou com `email` (case-insensitive) ou `uuid` já existentes na tabela `users`, O SISTEMA DEVE rejeitar a operação com exceção de integridade/persistência; E QUANDO `toString()` for chamado em `User`, O SISTEMA DEVE omitir o valor do campo `password`.
- **REQ-7:** QUANDO o desenvolvedor executar `./mvnw test`, O SISTEMA DEVE executar toda a suíte de testes automatizados (incluindo os testes unitários e de persistência JPA da entidade `User` e sem regressões nos testes existentes) com 0 falhas.

## 4. Estratégia de Testes (Mapeamento TDD)

- **Unitários (JUnit 5 em `src/test/java/com/traceflow/traceflow/entity/UserTest.java`):**
  - `REQ-2`, `REQ-3`: Invocar o callback `@PrePersist` em instâncias de `User`, validando geração automática de `uuid` quando `null`, unicidade entre instâncias distintas e preservação quando `uuid` já estiver preenchido.
  - `REQ-4`, `REQ-5`: Validar atribuição de `status = UserStatus.ACTIVE`, `createdAt` e `updatedAt` no `@PrePersist`, preservação de `status = UserStatus.INACTIVE` quando informado, e atualização de `updatedAt` sem alterar `createdAt` ou `uuid` no `@PreUpdate`.
  - `REQ-6`: Validar que `toString()` não inclui `password`.
- **Integração / Persistência JPA (`@SpringBootTest` + `EntityManager` + `TransactionTemplate` em `src/test/java/com/traceflow/traceflow/entity/UserPersistenceTest.java`):**
  - `REQ-1`: Confirmar inicialização do contexto Spring com `spring.jpa.hibernate.ddl-auto=validate` validando `User` contra `public.users`.
  - `REQ-2`, `REQ-3`, `REQ-4`: Persistir instâncias de `User` via `EntityManager` (em transações revertidas via rollback), confirmando que `uuid` é preenchido antes do `INSERT`, `id` é atribuído via `IDENTITY`, `status` padrão é `ACTIVE`, timestamps são persistidos e `uuid` pré-definido é preservado.
  - `REQ-5`: Persistir, atualizar, fazer `flush`/`clear` e recarregar via `EntityManager.find`, confirmando atualização de `updatedAt` e imutabilidade de `uuid` e `createdAt` no banco.
  - `REQ-6`: Tentar persistir `User` com campos obrigatórios nulos, `email` duplicado (case-insensitive) e `uuid` duplicado, validando lançamento de exceção de persistência/integridade.
- **Regressão (`REQ-7`):** Executar `./mvnw test` ao final para confirmar 0 falhas em toda a suíte.
