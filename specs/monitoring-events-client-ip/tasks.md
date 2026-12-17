# Tarefas - Extração automática de IP e metadados da requisição no backend

- [ ] Implementar utilitário/componente para extração e normalização do IP real a partir de `HttpServletRequest` (`X-Forwarded-For`, `X-Real-IP`, `remoteAddr`).
- [ ] Atualizar `MonitoringEventController`, `MonitoringEventService` e `VisitorDeviceService` para preencher automaticamente `ipAddress`, `lastIp` e fallback de `userAgent`.
- [ ] Adicionar testes unitários para extração de IP e atualizar `MonitoringEventControllerTest` e `MonitoringEventServiceTest`.
- [ ] Executar as validações aplicáveis (`./mvnw clean compile` e `./mvnw test`).
- [ ] Revisar todos os critérios de aceite em `spec.md`.

## Validação

- Pendente de execução.
