<div align="center">

<img src="docs/traceflow-logo.svg" alt="TraceFlow Logo" width="340" />

<p>
  Plataforma completa de monitoramento de eventos e fluxos com <strong>Spring Boot</strong>, <strong>React</strong>, <strong>PostgreSQL</strong>, <strong>Redis</strong> e <strong>SDK JavaScript</strong>.
</p>

<br />

<p align="center">
  <img src="https://img.shields.io/badge/JAVA-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" height="28" />&nbsp;
  <img src="https://img.shields.io/badge/SPRING%20BOOT-4.2.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" height="28" />&nbsp;
  <img src="https://img.shields.io/badge/REACT-19-61DAFB?style=for-the-badge&logo=react&logoColor=black" height="28" />&nbsp;
  <img src="https://img.shields.io/badge/TYPESCRIPT-5.7-3178C6?style=for-the-badge&logo=typescript&logoColor=white" height="28" />&nbsp;
  <img src="https://img.shields.io/badge/POSTGRESQL-17-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" height="28" />&nbsp;
  <img src="https://img.shields.io/badge/REDIS-7-DC382D?style=for-the-badge&logo=redis&logoColor=white" height="28" />
</p>
<p align="center">
  <img src="https://img.shields.io/badge/DOCKER%20COMPOSE-READY-2496ED?style=for-the-badge&logo=docker&logoColor=white" height="28" />
</p>

</div>

---

## Sobre o Projeto

O **TraceFlow** é uma plataforma de monitoramento de eventos e fluxos composta por uma API REST em Java/Spring Boot, persistência em PostgreSQL, cache e rate limiting em Redis, um dashboard web em React/TypeScript e um SDK JavaScript leve para ingestão de eventos.

## Funcionalidades Principais

- **Autenticação JWT**: login, refresh token, alteração e recuperação de senha com Redis.
- **Gerenciamento de Usuários**: CRUD completo com paginação, filtros e validações.
- **Eventos e Visitantes**: coleta e consulta de eventos de monitoramento e dispositivos visitantes.
- **Proteção de Ingestão**: validação via `X-API-Key` (variável de ambiente ou chaves geradas no banco) e rate limiting com Redis.
- **API Keys e Embed**: geração, listagem e revogação de chaves e snippet `<script>` direto no dashboard.
- **Ações Monitoradas**: gerenciamento das ações monitoradas pelo painel.
- **Seeders Idempotentes**: usuário padrão `admin@admin.com` / `admin` e dados de exemplo opcionais em desenvolvimento.
- **Documentação OpenAPI/Swagger**: habilitável por variável de ambiente.

## Stack Tecnológica

- **Backend**: Java 21, Spring Boot 4.2.0 (WebMVC, Data JPA, Data Redis, Security, Actuator), Lombok, Springdoc OpenAPI, Flyway, JUnit 5 + Mockito
- **Banco e Infra**: PostgreSQL 17, Redis 7, pgAdmin, Docker Compose
- **Frontend**: React 19, TypeScript 5.7, Vite, TanStack Router, TanStack Query, TanStack Table, Tailwind CSS v4, Chart.js (`react-chartjs-2`), Zod
- **SDK**: JavaScript (`sdk/`) para coleta e envio de eventos

## Estrutura do Repositório

```text
traceflow/
├── docs/       # padrões de código, estrutura do projeto e schema DBML
├── frontend/   # dashboard web em React + TypeScript + Vite
├── sdk/        # SDK JavaScript de monitoramento
├── specs/      # especificações e checklists de tarefas
└── src/        # backend Spring Boot e migrations Flyway
```

## Como Executar com Docker Compose

1. Copie o arquivo de variáveis de ambiente:

```bash
cp .env.example .env
```

2. Ajuste os segredos em `.env` (principalmente `JWT_ACCESS_SECRET` e `JWT_REFRESH_SECRET`).

3. Suba os serviços:

```bash
docker compose up -d --build
```

### Serviços e Portas Padrão

| Serviço    | URL / Endereço                         | Observação                         |
|------------|----------------------------------------|------------------------------------|
| Backend    | `http://localhost:8080`                | API REST Spring Boot               |
| Swagger UI | `http://localhost:8080/swagger-ui.html` | Controlado por `SWAGGER_UI_ENABLED` |
| Frontend   | `http://localhost:5173`                | Vite dev server                    |
| pgAdmin    | `http://localhost:5050`                | `admin@traceflow.com` / `admin`    |
| PostgreSQL | `localhost:5432`                       | Banco `mydatabase`                 |
| Redis      | `localhost:6379`                       | Cache, reset de senha e rate limit |

> **Acesso inicial ao dashboard**: `admin@admin.com` / `admin` (criado automaticamente pelo seeder idempotente).

## Execução Local (sem Docker)

### Backend

```bash
./mvnw spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

## Variáveis de Ambiente

Consulte [.env.example](.env.example) para a lista completa:

- **Banco e Redis**: `POSTGRES_HOST`, `POSTGRES_PORT`, `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `REDIS_HOST`, `REDIS_PORT`
- **API e Swagger**: `APP_PORT`, `SWAGGER_UI_ENABLED`, `API_DOCS_ENABLED`
- **JWT e CORS**: `JWT_ISSUER`, `JWT_ACCESS_SECRET`, `JWT_ACCESS_EXPIRATION_MS`, `JWT_REFRESH_SECRET`, `JWT_REFRESH_EXPIRATION_MS`, `CORS_ALLOWED_ORIGINS`
- **Ingestão**: `MONITORING_API_KEYS`, `MONITORING_RATE_LIMIT_MAX_REQUESTS`, `MONITORING_RATE_LIMIT_WINDOW_SECONDS`
- **Seeders**: `SEEDERS_DEV_DATA_ENABLED` (`true` habilita dados de exemplo em desenvolvimento)

## Validação e Build

### Backend

```bash
./mvnw clean compile
./mvnw test
```

### Frontend

```bash
cd frontend
npm run typecheck
npm run build
```

## Documentação Adicional

- [docs/code-standards.md](docs/code-standards.md)
- [docs/project-structure.md](docs/project-structure.md)
- [docs/database-schema.dbml](docs/database-schema.dbml)
