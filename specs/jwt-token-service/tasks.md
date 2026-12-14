# Tarefas - Serviço de JWT

- [x] Adicionar a dependência da biblioteca JWT no `pom.xml` e validar a resolução de dependências.
- [x] Configurar as propriedades de JWT em `src/main/resources/application.properties` e documentar os exemplos em `.env.example`.
- [x] Implementar a classe `JwtService` com os métodos `generateAccessToken`, `generateRefreshToken`, `validateAccessToken` e `validateRefreshToken`, garantindo separação entre access token e refresh token.
- [x] Atualizar `docs/project-structure.md` caso um novo pacote seja criado para a classe de JWT. *(Não aplicável: `JwtService` foi criado no pacote existente `com.traceflow.traceflow.service`.)*
- [x] Criar testes unitários para `JwtService` cobrindo geração, validação, expiração, assinatura inválida, token malformado e validação cruzada entre access e refresh token.
- [x] Executar `./mvnw clean compile` e `./mvnw test` para validar a implementação.
- [x] Revisar todos os critérios de aceite definidos em `specs/jwt-token-service/spec.md`.

## Validação

- `.\mvnw.cmd clean compile` — **BUILD SUCCESS** (35 arquivos compilados em Java 25).
- `.\mvnw.cmd test -Dtest=JwtServiceTest` — **BUILD SUCCESS** (`Tests run: 10, Failures: 0, Errors: 0, Skipped: 0`).
- `.\mvnw.cmd test` — **BUILD FAILURE** (`Tests run: 98, Failures: 0, Errors: 64, Skipped: 0`) devido a falha preexistente do Mockito no ambiente Java 25 (`IllegalStateException: Could not initialize plugin: interface org.mockito.plugins.MockMaker`) em testes existentes que utilizam mocks. Nenhum erro relacionado à implementação de `JwtService`.
