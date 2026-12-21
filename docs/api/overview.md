# Visão Geral da API

O backend do **traceflow** expõe uma API REST em Java/Spring Boot documentada com **OpenAPI / Swagger**.

## Documentação interativa (Swagger)

Quando `SWAGGER_UI_ENABLED=true` e `API_DOCS_ENABLED=true`, o contrato completo de endpoints, parâmetros e schemas pode ser consultado diretamente pela interface do Swagger UI da aplicação em execução (porta padrão `8080`).

Esta página cobre apenas os conceitos transversais da API, sem duplicar a lista endpoint por endpoint.

## Domínios e controllers

Os controllers ficam em `src/main/java/com/traceflow/traceflow/controller/`:

| Controller | Responsabilidade |
| --- | --- |
| `AuthController` | Autenticação, tokens e fluxos de acesso. |
| `UserController` | Gerenciamento de usuários. |
| `ApiKeyController` | Criação e gestão de chaves de API para ingestão/embed. |
| `MonitoredActionController` | Gestão de ações monitoradas e endpoint consumido pelo SDK. |
| `MonitoringEventController` | Ingestão e consulta de eventos de monitoramento. |
| `VisitorDeviceController` | Consulta de dispositivos visitantes e analytics relacionados. |

## Autenticação e autorização

- **Painel administrativo / rotas protegidas**: utiliza **JWT** (access token e refresh token configurados via `JWT_ACCESS_SECRET` e `JWT_REFRESH_SECRET`).
- **Ingestão de eventos / SDK**: utiliza o header **`X-API-Key`**, validado com proteção de rate limit (`MONITORING_RATE_LIMIT_MAX_REQUESTS` / `MONITORING_RATE_LIMIT_WINDOW_SECONDS`).
- **CORS**: origens, métodos e headers permitidos são configurados por variáveis de ambiente (`CORS_ALLOWED_ORIGINS`, `CORS_ALLOWED_METHODS`, `CORS_ALLOWED_HEADERS`).

## Contratos e tratamento de erros

- Entradas e saídas são modeladas exclusivamente com **DTOs (`dto/`)**; entidades JPA nunca são expostas diretamente nas respostas.
- A conversão entre entidades e DTOs é concentrada em `mapper/`.
- Exceções de domínio são tratadas de forma centralizada pelo `GlobalExceptionHandler` em `exception/`.
