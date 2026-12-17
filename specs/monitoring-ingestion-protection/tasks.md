# Tarefas - Proteção da ingestão de eventos do SDK (API Key e Rate Limiting)

- [x] Definir propriedades de `X-API-Key` e rate limiting em `application.properties` e documentar em `.env.example`.
- [x] Implementar validação de `X-API-Key` para `POST /api/monitoring-events` retornando `401` com `ErrorResponse`.
- [x] Implementar rate limiting baseado em Redis para `POST /api/monitoring-events` retornando `429` com `ErrorResponse` ao exceder o limite.
- [x] Atualizar documentação OpenAPI de `MonitoringEventController` e suporte a `apiKey` em `sdk/traceflow-sdk.js`.
- [x] Adicionar testes automatizados para API Key e rate limiting.
- [x] Executar as validações aplicáveis (`./mvnw clean compile` e `./mvnw test`).
- [x] Revisar todos os critérios de aceite em `spec.md`.

## Validação

- `.\mvnw.cmd test "-Dtest=MonitoringIngestionFilterTest,SecurityConfigTest"`: **BUILD SUCCESS** — compilação de 51 arquivos de produção e 22 de teste concluída, **16/16 testes passaram** (5 em `MonitoringIngestionFilterTest` + 11 em `SecurityConfigTest`, 0 falhas, 0 erros).
