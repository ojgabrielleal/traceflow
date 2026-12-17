# Spec - Extração automática de IP e metadados da requisição no backend

## Objetivo

Extrair automaticamente o endereço IP real do cliente (e o `User-Agent` como fallback) a partir da requisição HTTP no endpoint `POST /api/monitoring-events`, preenchendo `ipAddress` no `MonitoringEvent` e `lastIp` (e `userAgent` quando ausente) no `VisitorDevice`.

## Contexto

Atualmente, `ipAddress` e `lastIp` dependem de serem enviados no payload pelo cliente. Como o SDK JavaScript roda no navegador (client-side), ele não tem acesso nativo ao IP público do visitante e dependeria de APIs externas, além de permitir falsificação do IP no payload. O backend já recebe essas informações diretamente na requisição HTTP.

## Requisitos

### Extração de IP real da requisição

- Criar utilitário ou componente dedicado para extrair o IP real a partir de `HttpServletRequest`, priorizando cabeçalhos de proxy reverso (`X-Forwarded-For` — utilizando o primeiro IP válido da lista — e `X-Real-IP`) com fallback para `request.getRemoteAddr()`.
- Normalizar e validar o tamanho do IP extraído respeitando o limite da coluna no banco (`varchar(45)`, compatível com IPv4 e IPv6).

### Integração com `MonitoringEventController` e serviços

- Capturar o IP da requisição e o cabeçalho `User-Agent` na camada de entrada (`MonitoringEventController`) e repassar para `MonitoringEventService`.
- Preencher automaticamente `ipAddress` no `MonitoringEvent` com o IP extraído da requisição (sobrescrevendo ou prevalecendo sobre eventual valor enviado no payload).
- Atualizar `lastIp` do `VisitorDevice` com o IP extraído ao criar ou atualizar o dispositivo visitante.
- Utilizar o cabeçalho HTTP `User-Agent` como fallback quando `visitorDevice.userAgent` não vier preenchido no payload.

### Testes

- Adicionar testes unitários para a extração de IP (`X-Forwarded-For` com múltiplos IPs, `X-Real-IP`, `remoteAddr` e valores em branco/inválidos).
- Atualizar testes de `MonitoringEventControllerTest` e `MonitoringEventServiceTest` validando o preenchimento automático de `ipAddress`, `lastIp` e fallback de `userAgent`.

## Regras

- Não criar nova migration de banco (as colunas `ip_address`, `last_ip` e `user_agent` já existem).
- Manter o controller fino, delegando a lógica de negócio ao service e a extração de IP a um componente/helper focado.
- Não quebrar o contrato atual de `MonitoringEventRequest` e `VisitorDeviceRequest`.
- Seguir os padrões de código em `docs/code-standards.md` e `AGENTS.md`.

## Fora do escopo

- Resolução de geolocalização (`location` / `lastLocation`) a partir do IP (GeoIP).
- Alterações no SDK JavaScript (`sdk/traceflow-sdk.js`).

## Critérios de aceite

- [ ] `POST /api/monitoring-events` extrai automaticamente o IP real da requisição (`X-Forwarded-For`, `X-Real-IP` ou `remoteAddr`).
- [ ] `MonitoringEvent.ipAddress` e `VisitorDevice.lastIp` são preenchidos automaticamente com o IP extraído.
- [ ] O header `User-Agent` é usado como fallback quando `visitorDevice.userAgent` não é enviado no payload.
- [ ] Testes unitários e de controller cobrem todos os cenários e passam sem regressões.
