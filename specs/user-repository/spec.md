# Spec: Repositório JPA `UserRepository` com Busca por `UUID`

- **Slug:** `user-repository`
- **Data:** `2026-11-27`
- **Status:** `Concluída`

## 1. Objetivo & Escopo

- **Objetivo:** Criar o repositório Spring Data JPA `UserRepository` para a entidade `User`, expondo as operações padrão de persistência (`JpaRepository<User, Long>`) e um método dedicado para buscar um usuário pelo seu identificador público `UUID` (`findByUuid(UUID uuid)`), garantindo compatibilidade com o mapeamento JPA existente e com a tabela `public.users` no PostgreSQL.
- **Inclui:**
  - Criação da interface `UserRepository` em `src/main/java/com/traceflow/traceflow/repository/UserRepository.java`, estendendo `JpaRepository<User, Long>`.
  - Declaração do método `Optional<User> findByUuid(UUID uuid)` em `UserRepository` para busca de usuário pelo atributo `uuid`.
  - Testes automatizados de slice/persistência JPA (`@DataJpaTest` com `@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)` contra o PostgreSQL configurado e rollback automático por teste) validando o registro do bean `UserRepository`, a persistência via repositório e os cenários de busca de `findByUuid(UUID uuid)`.
- **Fora de Escopo:**
  - Outros métodos customizados de consulta ou verificação (ex.: `findByEmail`, `findByEmailIgnoreCase`, `existsByEmailIgnoreCase`, `existsByUuid`, `deleteByUuid`, buscas paginadas ou filtros por `UserStatus`).
  - Criação de `UserService`, controllers REST, DTOs, mappers ou endpoints HTTP.
  - Cache em Redis para consultas de usuário.
  - Alterações na entidade `User`, no enum `UserStatus`, nas migrações Flyway existentes (`V1__init.sql`, `V2__create_users_table.sql`), em `pom.xml`, `compose.yaml` ou `application.properties`.

## 2. Contratos

### Endpoints / Interfaces
- Não há endpoints HTTP nesta spec.
- **Pacote:** `com.traceflow.traceflow.repository`
- **Interface:** `public interface UserRepository extends JpaRepository<User, Long>`
- **Método customizado:**
  - `Optional<User> findByUuid(UUID uuid)` — consulta um `User` cujo campo `uuid` (mapeado para a coluna `users.uuid`, constraint única `uq_users_uuid`) seja igual ao `UUID` informado.

### DTOs / Schemas
- **Request / Response HTTP:** Não aplicável nesta spec.
- **Persistência / Cache:**
  - Opera sobre a entidade JPA `com.traceflow.traceflow.entity.User` (chave primária `Long id` e identificador único `UUID uuid` na tabela `public.users`).
  - Sem integração com Redis/cache nesta etapa.

### Erros & Casos de Borda
- `findByUuid(uuid)` com `UUID` existente na tabela `users` → retorna `Optional.of(user)` com todos os atributos persistidos (`id`, `uuid`, `email`, `firstName`, `lastName`, `status`, `createdAt`, `updatedAt`).
- `findByUuid(uuid)` com `UUID` inexistente na tabela `users` → retorna `Optional.empty()` sem lançar exceção.
- `findByUuid(null)` → retorna `Optional.empty()` (a coluna `users.uuid` é `NOT NULL`, portanto nenhum registro corresponde) sem retornar registros indevidos.
- `findByUuid(uuid)` com múltiplos usuários persistidos na tabela `users` → retorna exclusivamente o usuário cujo `uuid` corresponde exatamente ao informado (reforçado pela constraint `uq_users_uuid`).
- `saveAndFlush(user)` com `uuid == null` → preserva o callback `@PrePersist` de `User`, gerando `uuid` automaticamente antes do `INSERT` e permitindo a busca imediata por `findByUuid(saved.getUuid())`.
- Violação de integridade do banco ao persistir via `UserRepository` (ex.: `uuid` duplicado ou `email` duplicado case-insensitive) → propaga exceção de integridade de dados do Spring Data (`DataIntegrityViolationException`).

## 3. Critérios de Aceitação (EARS)

- **REQ-1:** QUANDO o contexto Spring Boot (ou o slice `@DataJpaTest`) for inicializado, O SISTEMA DEVE registrar automaticamente o bean `UserRepository` estendendo `JpaRepository<User, Long>`, pronto para injeção e validado contra a tabela `public.users`.
- **REQ-2:** QUANDO um `User` for salvo via `UserRepository` (com `uuid` gerado automaticamente via `@PrePersist` ou informado explicitamente) e `findByUuid(uuid)` for invocado com o `UUID` desse usuário, O SISTEMA DEVE retornar um `Optional<User>` presente contendo o registro correspondente com seus dados persistidos íntegros.
- **REQ-3:** QUANDO múltiplos usuários existirem na tabela `users` e `findByUuid(uuid)` for invocado com o `UUID` de um deles, O SISTEMA DEVE retornar apenas o usuário associado exatamente àquele `UUID`.
- **REQ-4:** QUANDO `findByUuid(uuid)` for invocado com um `UUID` inexistente na tabela `users`, O SISTEMA DEVE retornar `Optional.empty()`.
- **REQ-5:** QUANDO `findByUuid(null)` for invocado, O SISTEMA DEVE retornar `Optional.empty()` sem retornar nenhum usuário existente.
- **REQ-6:** QUANDO o desenvolvedor executar `./mvnw test`, O SISTEMA DEVE executar toda a suíte de testes automatizados (incluindo os testes do `UserRepository` e sem regressões nos testes existentes) com 0 falhas.

## 4. Estratégia de Testes (Mapeamento TDD)

- **Unitários (JUnit 5 + Mockito):** Não aplicável nesta spec, pois `UserRepository` não contém regras de negócio próprias e a consulta derivada por `uuid` é gerada pelo Spring Data JPA e validada diretamente contra o PostgreSQL no teste de slice.
- **Slices / Integração (`@DataJpaTest` + `@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)` em `src/test/java/com/traceflow/traceflow/repository/UserRepositoryTest.java`):**
  - `REQ-1`: Validar injeção do bean `UserRepository` e inicialização do slice JPA contra `public.users` (`spring.jpa.hibernate.ddl-auto=validate`).
  - `REQ-2`: Persistir `User` via `userRepository.saveAndFlush(...)` (tanto com `uuid` gerado automaticamente quanto com `uuid` explícito), limpar o contexto de persistência (`entityManager.clear()`), buscar com `userRepository.findByUuid(uuid)` e validar o `Optional` presente e os campos persistidos.
  - `REQ-3`: Persistir múltiplos usuários, limpar o contexto e validar que `findByUuid(uuid)` retorna exclusivamente o usuário correspondente.
  - `REQ-4`: Invocar `userRepository.findByUuid(UUID.randomUUID())` para um `UUID` não cadastrado e validar retorno `Optional.empty()`.
  - `REQ-5`: Persistir ao menos um usuário válido, invocar `userRepository.findByUuid(null)` e validar retorno `Optional.empty()`.
- **Regressão (`REQ-6`):** Executar `./mvnw test` ao final da implementação para confirmar 0 falhas em toda a suíte.
