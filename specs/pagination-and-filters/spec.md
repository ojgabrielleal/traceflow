# Spec - Paginação e filtros nas listagens de eventos e usuários

## Objetivo

Adicionar suporte a paginação, ordenação e filtros opcionais nos endpoints `GET /api/monitoring-events` e `GET /api/users`, evitando carregamento irrestrito de todos os registros da base em memória.

## Contexto

Atualmente, `GET /api/monitoring-events` e `GET /api/users` chamam `findAll()` diretamente, retornando listas completas sem paginação nem filtros. Conforme o volume de usuários e eventos de monitoramento cresce, esse comportamento compromete a performance e a usabilidade da API.

## Requisitos

### Contrato de resposta paginada

- Criar um DTO genérico de página (ex.: `PageResponse<T>`) contendo `content`, `page`, `size`, `totalElements`, `totalPages`, `first` e `last`, evitando expor diretamente a implementação interna `PageImpl` do Spring.
- Definir valores padrão seguros para `page` (0) e `size` (ex.: 20, com limite máximo configurável/validado, como 100).

### Filtros e paginação em `GET /api/monitoring-events`

- Aceitar parâmetros de query opcionais: `page`, `size`, `sort` (padrão por `createdAt` decrescente), `eventType`, `visitorDeviceId` (UUID), `sessionId`, `startDate` e `endDate` (`OffsetDateTime` / ISO-8601).
- Implementar consultas paginadas com filtros dinâmicos em `MonitoringEventRepository` (via `JpaSpecificationExecutor` ou query dedicada) e `MonitoringEventService`.
- Documentar todos os parâmetros e o schema de resposta paginada no Swagger/OpenAPI.

### Filtros e paginação em `GET /api/users`

- Aceitar parâmetros de query opcionais: `page`, `size`, `sort` (padrão por `createdAt` decrescente), `status` (`ACTIVE` / `INACTIVE`) e `search` (busca parcial case-insensitive em `email`, `firstName` ou `lastName`).
- Implementar consultas paginadas com filtros em `UserRepository` e `UserService`.
- Documentar os parâmetros e o schema de resposta paginada no Swagger/OpenAPI.

### Testes

- Atualizar e adicionar testes unitários em `MonitoringEventServiceTest` e `UserServiceTest` cobrindo paginação e combinações de filtros.
- Atualizar `MonitoringEventControllerTest` e `UserControllerTest` validando o contrato de query params e `PageResponse`.

## Regras

- Nunca expor entidades JPA diretamente; manter conversão via `MonitoringEventMapper` e `UserMapper`.
- Validar parâmetros inválidos (ex.: `size <= 0`, `page < 0`, `startDate > endDate`) retornando `400 Bad Request` com `ErrorResponse`.
- Seguir os padrões de código em `docs/code-standards.md` e `AGENTS.md`.

## Fora do escopo

- Busca full-text com Elasticsearch ou índices GIN específicos no PostgreSQL.
- Exportação de resultados em CSV/Excel.

## Critérios de aceite

- [ ] `GET /api/monitoring-events` retorna resposta paginada (`PageResponse<MonitoringEventResponse>`) com suporte a filtros por `eventType`, `visitorDeviceId`, `sessionId`, `startDate` e `endDate`.
- [ ] `GET /api/users` retorna resposta paginada (`PageResponse<UserResponse>`) com suporte a filtros por `status` e `search`.
- [ ] Parâmetros de paginação/filtro inválidos retornam `400 Bad Request` com `ErrorResponse`.
- [ ] Documentação OpenAPI/Swagger atualizada para ambos os endpoints.
- [ ] Testes automatizados atualizados e passando sem regressões.
