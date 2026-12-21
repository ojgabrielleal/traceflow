# Guia de Início Rápido

Este guia cobre o essencial para subir o ambiente local do **traceflow**, configurar variáveis de ambiente e executar build e testes.

## Pré-requisitos

- **Docker** e **Docker Compose** (recomendado para subir todo o ambiente)
- **Java 21** (para rodar ou compilar o backend fora do Docker)
- **Node.js 22+** e **npm** (para rodar o frontend fora do Docker)

## 1. Variáveis de ambiente

Copie o arquivo de exemplo para criar o seu `.env` local (nunca faça commit de segredos reais):

```bash
cp .env.example .env
```

No Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Principais grupos de variáveis definidos em `.env.example`:

| Grupo | Variáveis | Observação |
| --- | --- | --- |
| **PostgreSQL** | `POSTGRES_HOST`, `POSTGRES_PORT`, `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | Conexão com o banco (`postgres:17-alpine`). |
| **Redis** | `REDIS_HOST`, `REDIS_PORT` | Conexão com o Redis (`redis:7-alpine`). |
| **Aplicação** | `APP_PORT`, `SPRING_DOCKER_COMPOSE_ENABLED` | Porta padrão `8080`. |
| **OpenAPI / Swagger** | `SWAGGER_UI_ENABLED`, `API_DOCS_ENABLED` | Habilita Swagger UI e JSON da spec. |
| **pgAdmin** | `PGADMIN_PORT`, `PGADMIN_DEFAULT_EMAIL`, `PGADMIN_DEFAULT_PASSWORD` | Interface web para o PostgreSQL na porta `5050`. |
| **Frontend** | `VITE_PORT`, `NODE_PORT` | Servidor Vite na porta `5173`. |
| **JWT** | `JWT_ISSUER`, `JWT_ACCESS_SECRET`, `JWT_ACCESS_EXPIRATION_MS`, `JWT_REFRESH_SECRET`, `JWT_REFRESH_EXPIRATION_MS` | Use chaves com no mínimo 32 caracteres. |
| **CORS** | `CORS_ALLOWED_ORIGINS`, `CORS_ALLOWED_METHODS`, `CORS_ALLOWED_HEADERS` | Inclui `Authorization` e `X-API-Key`. |
| **Ingestão / SDK** | `MONITORING_API_KEYS`, `MONITORING_RATE_LIMIT_MAX_REQUESTS`, `MONITORING_RATE_LIMIT_WINDOW_SECONDS` | Proteção e rate limit de ingestão. |
| **Seeders** | `SEEDERS_DEV_DATA_ENABLED` | Usuário padrão sempre executa; dados de exemplo apenas em dev/local ou `true`. |

## 2. Subindo com Docker Compose

```bash
docker compose up --build
```

Serviços disponíveis conforme `compose.yaml`:

| Serviço | URL / Porta padrão |
| --- | --- |
| **Backend (API)** | `http://localhost:8080` |
| **Frontend (Vite)** | `http://localhost:5173` |
| **PostgreSQL** | `localhost:5432` |
| **Redis** | `localhost:6379` |
| **pgAdmin** | `http://localhost:5050` |

## 3. Comandos úteis

### Backend (Maven Wrapper)

```bash
# Compilar o projeto
./mvnw clean compile

# Executar todos os testes
./mvnw test

# Executar uma classe de teste específica
./mvnw test -Dtest=NomeDaClasse
```

### Frontend

Dentro de `frontend/`:

```bash
npm install
npm run dev
npm run typecheck
npm run build
```

## 4. Migrations de banco

As migrations ficam em `src/main/resources/db/migration/` e seguem o padrão `V{N}__descricao.sql` com Flyway. Ao criar ou alterar uma migration, mantenha [database-schema.dbml](../database-schema.dbml) atualizado.
