# Spec: Configuração de .env, Swagger (OpenAPI 3) e Flyway

- **Slug:** `002-env-swagger-flyway`
- **Data:** `2026-11-26`
- **Status:** `Concluída`

## 1. Objetivo & Escopo

- **Objetivo:** Habilitar o carregamento nativo de variáveis locais a partir de `.env` (sem quebrar o ambiente Docker), adicionar documentação interativa da API via Swagger/OpenAPI 3 (`springdoc-openapi`) e integrar o Flyway para versionamento de schema no PostgreSQL.
- **Inclui:**
  - Criação do arquivo `.env` local na raiz do projeto (não versionado; mantido em `.gitignore` e `.dockerignore`) e ajuste de `.env.example` e `compose.yaml` para compatibilidade entre execução local (`localhost`) e execução em containers (`postgres`/`redis`).
  - Carregamento nativo de `.env` em `src/main/resources/application.properties` via `spring.config.import=optional:file:.env[.properties]` com mapeamento de `server.port`, `spring.datasource.*` e `spring.data.redis.*` usando defaults seguros para desenvolvimento local.
  - Adição do Swagger / OpenAPI 3 no `pom.xml` com `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1` (branch 3.x compatível com Spring Boot 4.2.0), classe de configuração `OpenApiConfig` com metadados da API (`TraceFlow API`) e propriedades configuráveis via variáveis de ambiente (`SWAGGER_UI_ENABLED`, `API_DOCS_ENABLED`).
  - Adição do Flyway no `pom.xml` com `org.springframework.boot:spring-boot-starter-flyway`, `org.flywaydb:flyway-database-postgresql` (`runtime`) e `org.springframework.boot:spring-boot-starter-flyway-test` (`test`) — versões gerenciadas pelo Spring Boot 4.2.0 BOM (`flyway` 12.11.0).
  - Configuração do Flyway em `application.properties` (`spring.flyway.enabled=true`, `spring.flyway.locations=classpath:db/migration`, `spring.flyway.baseline-on-migrate=true`, `spring.jpa.hibernate.ddl-auto=validate`) e criação da migração inicial estrutural `src/main/resources/db/migration/V1__init.sql` (sem tabelas de domínio, apenas validação inicial idempotente como `SELECT 1;` para confirmar o pipeline e inicializar `flyway_schema_history`).
- **Fora de Escopo:**
  - Criação de tabelas, entidades JPA ou endpoints REST de domínio de negócio.
  - Autenticação/autorização (Spring Security, JWT, OAuth2) para proteger Swagger UI ou endpoints da API.
  - Uso de bibliotecas externas para leitura de `.env` (ex.: `dotenv-java`), utilizando exclusivamente o recurso nativo `spring.config.import` do Spring Boot.
  - Commitar o arquivo `.env` ou qualquer credencial real no Git.

## 2. Contratos

### Endpoints / Interfaces
- `GET /v3/api-docs` — retorna o documento OpenAPI 3 em JSON (`application/json`, HTTP `200`).
- `GET /swagger-ui.html` — redireciona (`302`) para `/swagger-ui/index.html` e exibe a interface Swagger UI (`text/html`, HTTP `200`).
- `GET /actuator/health` — continua respondendo HTTP `200` com status `UP` após a inclusão do Flyway e Swagger.

### Configurações / Variáveis de Ambiente / Migrações
- **Variáveis de Ambiente (`.env` / `.env.example`):**
  - `APP_PORT`, `POSTGRES_HOST`, `POSTGRES_PORT`, `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `REDIS_HOST`, `REDIS_PORT`, `SWAGGER_UI_ENABLED`, `API_DOCS_ENABLED`, além das variáveis existentes de `pgAdmin` e `node`.
  - Remoção ou ajuste de `SPRING_DATASOURCE_URL` e `SPRING_DATA_REDIS_HOST` no `.env.example`, garantindo que `compose.yaml` injete os hosts internos (`postgres:5432` e `redis`) diretamente no serviço `app` sem que o `.env` local os sobrescreva.
- **Metadados OpenAPI (`OpenApiConfig`):**
  - `title = "TraceFlow API"`, `version = "v1"`, `description = "API do TraceFlow"`.
- **Dependências novas no `pom.xml` (requer aprovação explícita):**
  - `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1`
  - `org.springframework.boot:spring-boot-starter-flyway`
  - `org.flywaydb:flyway-database-postgresql` (`scope: runtime`)
  - `org.springframework.boot:spring-boot-starter-flyway-test` (`scope: test`)
- **Migração inicial:**
  - `src/main/resources/db/migration/V1__init.sql` (script SQL válido e não destrutivo, ex.: `SELECT 1;`, registrando versão `1` na tabela `flyway_schema_history`).

### Erros & Casos de Borda
- Arquivo `.env` ausente (Docker/CI/produção) → `optional:file:.env[.properties]` evita erro de inicialização; variáveis do SO e defaults assumem normalmente.
- Conflito de hostname entre execução local (`localhost`) e Docker (`postgres`/`redis`) quando `.env` existe na raiz → `.env` usa `POSTGRES_HOST=localhost` e `REDIS_HOST=localhost`, enquanto o serviço `app` no `compose.yaml` define `SPRING_DATASOURCE_URL` (apontando para `postgres:5432`) e `SPRING_DATA_REDIS_HOST=redis` diretamente (sem deixar o `.env` local sobrescrever os hosts internos do container).
- Banco PostgreSQL local já existente no volume Docker `postgres_data` → `spring.flyway.baseline-on-migrate=true` evita falha caso já existam objetos prévios.
- `SWAGGER_UI_ENABLED=false` / `API_DOCS_ENABLED=false` → desativa exposição da documentação sem afetar o restante da API.
- Versionamento indevido de `.env` → `.env` permanece listado em `.gitignore` e `.dockerignore`.

## 3. Critérios de Aceitação (EARS)

- **REQ-1:** QUANDO o arquivo `.env` existir na raiz do projeto, O SISTEMA DEVE carregar suas variáveis via `spring.config.import=optional:file:.env[.properties]` mantendo `.env` ignorado pelo Git; E QUANDO `.env` não existir, O SISTEMA DEVE iniciar sem erro utilizando variáveis de ambiente do SO e valores padrão.
- **REQ-2:** QUANDO o arquivo `.env` existir na raiz do projeto, O SISTEMA DEVE manter compatibilidade simultânea com execução local (conectando a `localhost`) e execução via `docker compose up -d` (serviço `app` conectando a `postgres:5432` e `redis:6379`).
- **REQ-3:** QUANDO um cliente enviar `GET /v3/api-docs` com a documentação habilitada, O SISTEMA DEVE responder HTTP `200` com JSON OpenAPI 3 válido contendo `info.title` igual a `TraceFlow API` e `info.version` preenchido.
- **REQ-4:** QUANDO um cliente enviar `GET /swagger-ui.html` (ou `GET /swagger-ui/index.html`) com `SWAGGER_UI_ENABLED=true`, O SISTEMA DEVE disponibilizar a interface Swagger UI (HTTP `302` para `/swagger-ui/index.html` e HTTP `200` em `/swagger-ui/index.html`).
- **REQ-5:** QUANDO `SWAGGER_UI_ENABLED=false` e `API_DOCS_ENABLED=false`, O SISTEMA DEVE desabilitar os endpoints do Swagger UI e da especificação OpenAPI (retornando HTTP `404`).
- **REQ-6:** QUANDO a aplicação iniciar conectada ao PostgreSQL, O SISTEMA DEVE executar automaticamente as migrações em `classpath:db/migration` via Flyway, registrar a migração inicial `V1__init.sql` em `flyway_schema_history` com sucesso e utilizar `spring.jpa.hibernate.ddl-auto=validate`.
- **REQ-7:** QUANDO o desenvolvedor executar `./mvnw test`, O SISTEMA DEVE executar toda a suíte de testes automatizados (incluindo testes de `.env`, OpenAPI/Swagger e Flyway) com 0 falhas e sem regressões.

## 4. Estratégia de Testes (Mapeamento TDD)

- **Configuração `.env` (`REQ-1`, `REQ-2`):** Teste automatizado carregando propriedades/contexto com arquivo `.env` temporário e sem `.env`, além de verificação de `git check-ignore .env` e `docker compose config`.
- **Swagger / OpenAPI (`REQ-3`, `REQ-4`, `REQ-5`):** Testes de integração web (`@SpringBootTest` + `MockMvc` / `@AutoConfigureMockMvc`) validando `GET /v3/api-docs` (`200`, `info.title == "TraceFlow API"`, `info.version`), `GET /swagger-ui.html` / `/swagger-ui/index.html`, e cenário com propriedades desabilitadas (`404`).
- **Flyway (`REQ-6`):** Teste de integração verificando o bean `Flyway`, histórico `flyway.info().applied()` contendo versão `1` com estado `SUCCESS`, e presença de `flyway_schema_history` no PostgreSQL.
- **Regressão (`REQ-7`):** Execução completa de `./mvnw test`.
