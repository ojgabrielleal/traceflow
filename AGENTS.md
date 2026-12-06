# AGENTS.md

## Projeto

O **traceflow** é uma API backend em Java/Spring Boot para gerenciamento de usuários e fluxos, com persistência em PostgreSQL, cache em Redis e documentação OpenAPI/Swagger.

## Stack

- **Backend**: Java 21, Spring Boot 4.2.0 (WebMVC, Data JPA, Data Redis, Actuator), Lombok, Springdoc OpenAPI, JUnit 5 + Mockito
- **Banco e infra**: PostgreSQL, Flyway (`src/main/resources/db/migration/`), Redis, Docker Compose (`compose.yaml`)

## Validação

- **Compilar**: `./mvnw clean compile`
- **Testes**: `./mvnw test` (ou `./mvnw test -Dtest=NomeDaClasse`)

## Regras

- Limite as mudanças ao escopo solicitado. Não remova funcionalidades, altere versões ou adicione dependências sem autorização.
- Mantenha segredos em `.env` e exemplos em `.env.example`.
- Ao alterar código, leia `docs/code-standards.md`.
- Ao alterar banco ou migrations, atualize `docs/database-schema.dbml`.
- Ao mudar a estrutura do projeto, leia e atualize `docs/project-structure.md`.
- Antes de concluir, execute as validações aplicáveis e informe pendências.
- Não crie commits automaticamente; aguarde a revisão do usuário.
