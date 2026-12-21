# SDK JavaScript

O SDK do **traceflow** fica em `sdk/traceflow-sdk.js` e é responsável por coletar eventos de navegação e ações monitoradas diretamente no navegador e enviá-los para a API.

## Como funciona

- Identifica o dispositivo e a sessão no navegador usando as chaves de armazenamento:
  - `traceflow_device_token`
  - `traceflow_session_id`
- Mantém fallback em memória caso o storage do navegador esteja indisponível.
- Utiliza por padrão os caminhos da API:
  - **Eventos**: `/api/monitoring-events`
  - **Ações monitoradas (SDK)**: `/api/monitored-actions/sdk`

## Opções de configuração

Ao inicializar o SDK, o estado interno suporta as seguintes opções principais:

| Opção | Padrão | Descrição |
| --- | --- | --- |
| `endpoint` | `null` | URL base da API ou endpoint de ingestão de eventos. |
| `apiKey` | `null` | Chave de API enviada para autenticar a ingestão (`X-API-Key`). |
| `userId` | `null` | Identificador opcional do usuário associado aos eventos. |
| `autoTrackPageView` | `true` | Rastreamento automático de visualização de página. |
| `autoTrackPageLeave` | `true` | Rastreamento automático de saída de página. |
| `debug` | `false` | Habilita logs de depuração no console com prefixo `[TraceFlow SDK]`. |

## Boas práticas

- Utilize uma chave de API gerada no painel (menu de embed) ou configurada via `MONITORING_API_KEYS` em desenvolvimento.
- Evite habilitar `debug: true` em produção para não poluir o console do navegador.
- Garanta que a origem do site cliente esteja incluída em `CORS_ALLOWED_ORIGINS` no backend.
