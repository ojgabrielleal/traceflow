# Tarefas - SDK JavaScript de monitoramento

- [x] Definir o nome do arquivo principal e a API pública do SDK em `sdk/` (ex.: `sdk/traceflow-sdk.js`).
- [x] Implementar a geração e persistência resiliente de `deviceToken` (`localStorage`) e `sessionId` (`sessionStorage`) com fallback em memória.
- [x] Implementar a coleta de metadados do dispositivo e do contexto da página compatíveis com `VisitorDeviceRequest` e `MonitoringEventRequest`.
- [x] Implementar a inicialização do SDK, o envio automático de `page_view` e o método público para rastreamento de eventos customizados via `POST /api/monitoring-events` (`fetch` e `sendBeacon` quando aplicável), com tratamento resiliente de falhas.
- [x] Atualizar `docs/project-structure.md` para documentar a pasta `sdk/`.
- [x] Validar o comportamento do SDK (sintaxe JS, montagem do payload e envio/tratamento de erro em cenário simulado ou manual) e executar as validações aplicáveis do projeto.
- [x] Revisar todos os critérios de aceite da spec.

## Validação

- `node --check sdk/traceflow-sdk.js`: sucesso (exit code 0).
- Verificação funcional via `node -e` simulando `location`, `document`, `screen` e `fetch` (sem `localStorage`/`sessionStorage`): validou `init`, envio automático de `page_view`, `identify`, `track` customizado, contrato de `MonitoringEventRequest` / `VisitorDeviceRequest`, fallback em memória e tratamento silencioso de erro de rede (`SDK verification passed`).
- `.\mvnw.cmd clean compile`: sucesso (exit code 0).
- Observação: não houve alterações no backend Java nem em banco de dados; testes end-to-end em navegador real contra o backend em execução dependem da configuração de CORS quando usados em origens diferentes (fora do escopo desta spec).
