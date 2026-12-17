# Tarefas - Proteção da ingestão de eventos do SDK (API Key e Rate Limiting)

- [ ] Definir propriedades de `X-API-Key` e rate limiting em `application.properties` e documentar em `.env.example`.
- [ ] Implementar validação de `X-API-Key` para `POST /api/monitoring-events` retornando `401` com `ErrorResponse`.
- [ ] Implementar rate limiting baseado em Redis para `POST /api/monitoring-events` retornando `429` com `ErrorResponse` ao exceder o limite.
- [ ] Atualizar documentação OpenAPI de `MonitoringEventController` e suporte a `apiKey` em `sdk/traceflow-sdk.js`.
- [ ] Adicionar testes automatizados para API Key e rate limiting.
- [ ] Executar as validações aplicáveis (`./mvnw clean compile` e `./mvnw test`).
- [ ] Revisar todos os critérios de aceite em `spec.md`.

## Validação

- Pendente de execução.
