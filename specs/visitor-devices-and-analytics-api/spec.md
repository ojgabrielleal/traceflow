# Spec - Endpoints de consulta de dispositivos visitantes e métricas de monitoramento

## Objetivo

Expor endpoints REST autenticados para consulta de dispositivos visitantes (`VisitorDevice`) e métricas agregadas de monitoramento (resumo de eventos, sessões, dispositivos e páginas mais acessadas), fornecendo a base de leitura para dashboards e análises.

## Contexto

O backend já persiste `visitor_devices` e `monitoring_events`, mas atualmente só possui listagem simples de eventos (`GET /api/monitoring-events`). Não há endpoints para consultar os dispositivos visitantes cadastrados nem para obter métricas agregadas sem baixar todos os eventos brutos.

## Requisitos

### Consulta de dispositivos visitantes (`VisitorDeviceController`)

- Criar `GET /api/visitor-devices` (autenticado via JWT) com suporte a paginação e filtros opcionais (`userId`, `deviceToken`).
- Criar `GET /api/visitor-devices/{uuid}` (autenticado via JWT) retornando os detalhes de um dispositivo visitante (`VisitorDeviceResponse`) ou `404 Not Found` caso não exista.
- Documentar os endpoints no Swagger/OpenAPI com tag própria.

### Métricas agregadas de monitoramento

- Criar endpoint `GET /api/monitoring-events/metrics` (autenticado via JWT) aceitando período opcional (`startDate` e `endDate`).
- Retornar DTO explícito (ex.: `MonitoringMetricsResponse`) contendo:
  - Total de eventos no período;
  - Total de dispositivos únicos (`visitorDeviceId`);
  - Total de sessões únicas (`sessionId`);
  - Contagem agrupada por `eventType`;
  - Top páginas mais acessadas (`pageUrl` e contagem).
- Implementar consultas agregadas diretamente no repositório (`MonitoringEventRepository`) para evitar agregação em memória.

### Testes

- Adicionar testes de controller e service para `VisitorDeviceController`, `VisitorDeviceService` e o endpoint de métricas.
- Garantir que todas as novas rotas exigem autenticação JWT.

## Regras

- Todas as novas rotas devem permanecer protegidas por JWT (não incluir em `permitAll()`).
- Utilizar DTOs explícitos para todas as respostas, sem expor entidades JPA.
- Tratar `VisitorDeviceNotFoundException` no `GlobalExceptionHandler` retornando `404 Not Found` com `ErrorResponse`.
- Seguir os padrões de código em `docs/code-standards.md` e `AGENTS.md`.

## Fora do escopo

- Interface visual/frontend de dashboard.
- Gráficos em tempo real via WebSocket ou Server-Sent Events (SSE).
- Exportação de relatórios em PDF/CSV.

## Critérios de aceite

- [x] `GET /api/visitor-devices` e `GET /api/visitor-devices/{uuid}` funcionam com autenticação JWT e retornam `404` quando o UUID não existe.
- [x] `GET /api/monitoring-events/metrics` retorna métricas agregadas corretas com suporte a filtro por período (`startDate`/`endDate`).
- [x] Endpoints estão documentados no Swagger/OpenAPI.
- [x] Testes automatizados cobrem consultas de dispositivos, métricas e proteção JWT, passando sem regressões.
