# Tarefas - Endpoints de consulta de dispositivos visitantes e métricas de monitoramento

- [ ] Criar `VisitorDeviceNotFoundException` e mapear retorno `404` no `GlobalExceptionHandler`.
- [ ] Implementar listagem e busca por UUID em `VisitorDeviceService` e criar `VisitorDeviceController` (`GET /api/visitor-devices` e `GET /api/visitor-devices/{uuid}`).
- [ ] Criar DTOs de métricas (`MonitoringMetricsResponse` e projeções auxiliares) e consultas agregadas em `MonitoringEventRepository`.
- [ ] Expor `GET /api/monitoring-events/metrics` em `MonitoringEventController` e `MonitoringEventService` com suporte a `startDate` e `endDate`.
- [ ] Documentar todos os novos endpoints no Swagger/OpenAPI.
- [ ] Implementar testes unitários e de controller para dispositivos visitantes e métricas.
- [ ] Executar as validações aplicáveis (`./mvnw clean compile` e `./mvnw test`).
- [ ] Revisar todos os critérios de aceite em `spec.md`.

## Validação

- Pendente de execução.
