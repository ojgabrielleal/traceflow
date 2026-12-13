# Tarefas - Spec 003

- [x] Atualizar `MonitoringEventRequest` e `MonitoringEventResponse` (incluindo anotações OpenAPI e suporte a dados de `VisitorDevice` para cadastro automático).
- [x] Atualizar `MonitoringEventValidation` e `MonitoringEventMapper` para suportar validação e conversão com resolução de visitante (existente ou novo).
- [x] Alinhar `MonitoringEventService` com os métodos `index()` e `store(...)`, orquestrando busca/cadastro automático de `VisitorDevice` via `VisitorDeviceService` na mesma transação.
- [x] Criar `MonitoringEventController` (`/api/monitoring-events`) espelhando 1:1 `index()` (`GET`) e `store(...)` (`POST`) com documentação OpenAPI/Swagger.
- [x] Garantir mapeamento de `InvalidMonitoringEventDataException` e `InvalidVisitorDeviceDataException` para HTTP `400` (`ErrorResponse`) no handler global de exceções.
- [x] Atualizar `MonitoringEventServiceTest` e criar `MonitoringEventControllerTest` cobrindo sucesso, visitante existente, visitante novo e erros de validação.
- [x] Executar `./mvnw clean compile` e `./mvnw test`, registrar resultados na seção `## Validação` e revisar critérios de aceite em `spec.md`.

## Validação

- `.\mvnw.cmd clean test "-Dtest=MonitoringEventServiceTest,MonitoringEventControllerTest,VisitorDeviceServiceTest"` (com `-DargLine=-javaagent:C:\Developer\traceflow\target\byte-buddy-agent-1.18.17.jar` para contornar caractere acentuado no caminho do usuário no Windows): `Tests run: 13, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
  - `MonitoringEventControllerTest`: 4/4 passando.
  - `MonitoringEventServiceTest`: 6/6 passando.
  - `VisitorDeviceServiceTest`: 3/3 passando.

