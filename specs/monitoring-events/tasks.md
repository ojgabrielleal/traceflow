# Tarefas - monitoring-events

- [x] Criar `tasks.md` a partir do template.
- [x] Criar a migration `V4__create_monitoring_events_table.sql` e atualizar `docs/database-schema.dbml`.
- [x] Criar `MonitoringEvent`, `MonitoringEventRepository`, DTOs (`MonitoringEventRequest`, `MonitoringEventResponse`), `InvalidMonitoringEventDataException`, `MonitoringEventValidation` e `MonitoringEventMapper`.
- [x] Criar `MonitoringEventService` e testes unitários em `MonitoringEventServiceTest`.
- [x] Executar `./mvnw clean compile` e `./mvnw test -Dtest=MonitoringEventServiceTest,VisitorDeviceServiceTest` e revisar critérios de aceite.

## Validação

- `./mvnw clean compile`: `BUILD SUCCESS` (32 arquivos compilados).
- `./mvnw test -Dtest=MonitoringEventServiceTest,VisitorDeviceServiceTest`: `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
- Observação: a aplicação da migration pelo Flyway contra o PostgreSQL depende de banco ativo no ambiente.
