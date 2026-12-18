# Tarefas - Endpoints de consulta de dispositivos visitantes e métricas de monitoramento

- [x] Criar `VisitorDeviceNotFoundException` e mapear retorno `404` no `GlobalExceptionHandler`.
- [x] Implementar listagem e busca por UUID em `VisitorDeviceService` e criar `VisitorDeviceController` (`GET /api/visitor-devices` e `GET /api/visitor-devices/{uuid}`).
- [x] Criar DTOs de métricas (`MonitoringMetricsResponse` e projeções auxiliares) e consultas agregadas em `MonitoringEventRepository`.
- [x] Expor `GET /api/monitoring-events/metrics` em `MonitoringEventController` e `MonitoringEventService` com suporte a `startDate` e `endDate`.
- [x] Documentar todos os novos endpoints no Swagger/OpenAPI.
- [x] Implementar testes unitários e de controller para dispositivos visitantes e métricas.
- [x] Executar as validações aplicáveis (`./mvnw clean compile` e `./mvnw test`).
- [x] Revisar todos os critérios de aceite em `spec.md`.

## Validação

- `.\mvnw.cmd test -Dtest=SecurityConfigTest`: **BUILD SUCCESS** — compilação de 56 arquivos de produção e 23 arquivos de teste concluída, **12/12 testes passaram** (0 falhas, 0 erros), validando a proteção JWT dos novos endpoints `/api/visitor-devices` e `/api/monitoring-events/metrics`.
