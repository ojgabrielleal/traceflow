# Spec - Liberação de acesso público ao envio de eventos de monitoramento

## Objetivo

Permitir que o endpoint `POST /api/monitoring-events` seja acessado sem autenticação JWT no Spring Security, possibilitando o envio de eventos pelo SDK JavaScript a partir de navegadores de visitantes anônimos, mantendo a listagem (`GET /api/monitoring-events`) protegida.

## Contexto

Atualmente, em `SecurityConfig`, todas as rotas fora de `/swagger-ui/**`, `/v3/api-docs/**`, `/actuator/health` e `/api/auth/*` exigem autenticação via JWT (`anyRequest().authenticated()`). Como o SDK JavaScript (`sdk/traceflow-sdk.js`) envia eventos de visitantes anônimos para `POST /api/monitoring-events`, as requisições são bloqueadas com erro de autenticação.

## Requisitos

### Segurança de rotas (`SecurityConfig`)

- Liberar explicitamente `POST /api/monitoring-events` com `permitAll()` na cadeia de filtros do Spring Security (`SecurityFilterChain`).
- Manter `GET /api/monitoring-events` exigindo autenticação JWT (não liberar o método `GET` nem `/api/monitoring-events/**` de forma irrestrita).
- Preservar o comportamento atual das demais rotas públicas (`/swagger-ui/**`, `/swagger-ui.html`, `/v3/api-docs/**`, `/actuator/health`, `/api/auth/login`, `/api/auth/renew`, `/api/auth/logout`) e das demais rotas autenticadas.

### Testes de segurança

- Atualizar ou adicionar testes de segurança cobrindo que `POST /api/monitoring-events` é acessível sem token JWT.
- Garantir em teste que `GET /api/monitoring-events` continua bloqueado quando chamado sem autenticação válida.

## Regras

- Utilizar `HttpMethod.POST` na regra de `requestMatchers` em `SecurityConfig` para restringir a liberação exclusivamente ao registro de eventos.
- Não alterar a lógica de negócio de `MonitoringEventController`, `MonitoringEventService` nem o contrato dos DTOs.
- Seguir os padrões do projeto em `docs/code-standards.md` e `AGENTS.md`.

## Fora do escopo

- Configuração de CORS no Spring Security (será tratada em spec separada).
- Autenticação via API Key, validação de origem (`Origin`) ou rate limiting para o endpoint de ingestão.
- Alterações no SDK JavaScript (`sdk/traceflow-sdk.js`) ou no banco de dados.

## Critérios de aceite

- [x] `POST /api/monitoring-events` aceita requisições sem cabeçalho `Authorization` / token JWT.
- [x] `GET /api/monitoring-events` continua exigindo autenticação JWT válida e rejeita requisições anônimas.
- [x] As demais rotas públicas e protegidas mantêm o comportamento anterior sem regressões.
- [x] Os testes automatizados (`./mvnw test`) passam integralmente cobrindo o novo comportamento de segurança.
