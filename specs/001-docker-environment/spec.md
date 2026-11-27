# Spec: Configuração Completa do Ambiente Docker

- **Slug:** `001-docker-environment`
- **Data:** `2026-11-26`
- **Status:** `Concluída`

## 1. Objetivo & Escopo

- **Objetivo:** Finalizar a containerização do ambiente do **traceflow**, adicionando um `Dockerfile` multi-stage para build e execução da aplicação Spring Boot (Java 21) e expandindo o `compose.yaml` com os serviços `app` (Spring Boot), `pgadmin` (interface web para PostgreSQL) e `node` (container Node 22 LTS preparado para o frontend em `./frontend`), além dos serviços já existentes (`postgres` e `redis`).
- **Inclui:**
  - `Dockerfile` na raiz do projeto com build multi-stage (estágio de build com Maven Wrapper `./mvnw` + JDK 21; estágio de runtime com JRE 21 leve e usuário não-root).
  - `.dockerignore` na raiz para otimizar o contexto de build (excluindo `target/`, `.git/`, `specs/`, etc.).
  - Atualização do `compose.yaml` com:
    - Serviço `app` (build via `Dockerfile`, porta `8080:8080`, `depends_on` com healthcheck de `postgres` e `redis`, variáveis de ambiente `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `SPRING_DATA_REDIS_HOST`, `SPRING_DATA_REDIS_PORT`, e `SPRING_DOCKER_COMPOSE_ENABLED=false` dentro do container).
    - Serviço `postgres` com `healthcheck` (`pg_isready`), volume nomeado para persistência e porta `5432:5432`.
    - Serviço `redis` com `healthcheck` (`redis-cli ping`) e porta `6379:6379`.
    - Serviço `pgadmin` (`dpage/pgadmin4`), porta `5050:80`, credenciais via variáveis de ambiente (`PGADMIN_DEFAULT_EMAIL`, `PGADMIN_DEFAULT_PASSWORD`), volume para persistência e `depends_on: postgres`.
    - Serviço `node` (`node:22-alpine`) montando `./frontend:/app`, `working_dir: /app`, expondo portas `3000:3000` e `5173:5173`, configurado para desenvolvimento (mantido ativo ou pronto para `npm run dev` quando `./frontend` existir).
  - Arquivo `.env.example` documentando as variáveis de ambiente padrão (sem segredos reais commitados).
- **Fora de Escopo:**
  - Criação/implementação do código da aplicação frontend em `./frontend`.
  - Migração de banco de dados (ex.: PostgreSQL para MySQL) ou uso de PhpMyAdmin.
  - Configuração de produção (Kubernetes, CI/CD, TLS/HTTPS, reverse proxy Nginx/Traefik).
  - Alterações de dependências no `pom.xml` ou de regras de negócio Java.

## 2. Contratos

### Endpoints / Interfaces
- `app`: `http://localhost:8080` (health check em `GET /actuator/health`).
- `postgres`: `localhost:5432` (rede interna `postgres:5432`).
- `redis`: `localhost:6379` (rede interna `redis:6379`).
- `pgadmin`: `http://localhost:5050`.
- `node`: `http://localhost:3000` e `http://localhost:5173` (montando `./frontend`).

### DTOs / Schemas (Variáveis de Ambiente e Volumes)
- **Variáveis de Ambiente (`.env.example` com defaults seguros para desenvolvimento local):**
  - `POSTGRES_DB` (padrão local, ex.: `mydatabase`)
  - `POSTGRES_USER` (padrão local, ex.: `myuser`)
  - `POSTGRES_PASSWORD` (padrão local, ex.: `secret`)
  - `PGADMIN_DEFAULT_EMAIL` (padrão local, ex.: `admin@traceflow.com`)
  - `PGADMIN_DEFAULT_PASSWORD` (padrão local, ex.: `admin`)
  - `SPRING_DATASOURCE_URL` (`jdbc:postgresql://postgres:5432/${POSTGRES_DB}`)
  - `SPRING_DATASOURCE_USERNAME` (`${POSTGRES_USER}`)
  - `SPRING_DATASOURCE_PASSWORD` (`${POSTGRES_PASSWORD}`)
  - `SPRING_DATA_REDIS_HOST` (`redis`)
  - `SPRING_DATA_REDIS_PORT` (`6379`)
  - `SPRING_DOCKER_COMPOSE_ENABLED` (`false`)
- **Persistência (Volumes Nomeados):**
  - `postgres_data` (montado em `/var/lib/postgresql/data` ou caminho padrão da imagem `postgres`).
  - `pgadmin_data` (montado em `/var/lib/pgadmin`).

### Erros & Casos de Borda
- `postgres` ou `redis` ainda não prontos ao subir `app` → `depends_on` com `condition: service_healthy` garante ordem de inicialização.
- `spring-boot-docker-compose` tentar subir compose recursivamente dentro do container `app` → mitigado com `SPRING_DOCKER_COMPOSE_ENABLED=false`.
- Diretório `./frontend` ainda vazio ou inexistente → serviço `node` não deve falhar em crash-loop ao subir `docker compose up`.
- Conflito de portas no host (`8080`, `5432`, `6379`, `5050`, `3000`, `5173`) → portas configuráveis via variáveis ou claramente documentadas.

## 3. Critérios de Aceitação (EARS)

- **REQ-1:** QUANDO o desenvolvedor executar `docker build -t traceflow:local .`, O SISTEMA DEVE construir a imagem Java 21 multi-stage sem erros utilizando o Maven Wrapper e gerar uma imagem final executando com usuário não-root.
- **REQ-2:** QUANDO o desenvolvedor executar `docker compose config`, O SISTEMA DEVE validar o `compose.yaml` sem erros de sintaxe, contendo os serviços `app`, `postgres`, `redis`, `pgadmin` e `node`.
- **REQ-3:** QUANDO o desenvolvedor executar `docker compose up -d`, O SISTEMA DEVE aguardar `postgres` e `redis` ficarem saudáveis (`healthy`) antes de iniciar `app`, e o endpoint `GET http://localhost:8080/actuator/health` DEVE responder HTTP `200` com status `UP`.
- **REQ-4:** QUANDO o ambiente estiver em execução via `docker compose up -d`, O SISTEMA DEVE disponibilizar o `pgadmin` em `http://localhost:5050` na mesma rede Docker do `postgres`, permitindo conexão ao host `postgres:5432`.
- **REQ-5:** QUANDO o ambiente estiver em execução via `docker compose up -d` mesmo sem projeto inicializado em `./frontend`, O SISTEMA DEVE manter o container `node` (`node:22-alpine`) ativo com `./frontend` montado em `/app` e portas `3000` e `5173` expostas, sem entrar em crash-loop.
- **REQ-6:** QUANDO o desenvolvedor executar `./mvnw test` localmente, O SISTEMA DEVE continuar passando toda a suíte de testes existente sem regressões.

## 4. Estratégia de Testes (Mapeamento TDD)

- **Validação de Build e Imagem (`REQ-1`):** `docker build -t traceflow:local .` e inspeção de usuário não-root na imagem final.
- **Validação de Schema do Compose (`REQ-2`):** `docker compose config` validando sintaxe e serviços declarados.
- **Validação de Integração de Containers (`REQ-3`, `REQ-4`, `REQ-5`):** `docker compose up -d` + verificação de `docker compose ps` (`healthy`/`running`) + `curl -f http://localhost:8080/actuator/health` + `curl -f http://localhost:5050/misc/ping`.
- **Validação da Suíte Java (`REQ-6`):** `./mvnw test`.
