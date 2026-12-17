# Spec - Proteção da ingestão de eventos do SDK (API Key e Rate Limiting)

## Objetivo

Proteger o endpoint público `POST /api/monitoring-events` contra abuso e tráfego não autorizado por meio de autenticação por chave de ingestão (`X-API-Key`) e controle de taxa de requisições (rate limiting) baseado em Redis.

## Contexto

Com `POST /api/monitoring-events` acessível sem JWT para permitir o funcionamento do SDK JavaScript, o endpoint fica exposto a envios arbitrários e spam/flood de eventos. É necessário introduzir uma camada leve de proteção compatível com uso client-side.

## Requisitos

### Autenticação por API Key

- Exigir o cabeçalho `X-API-Key` nas requisições para `POST /api/monitoring-events`, validando contra chave(s) configurada(s) via propriedades / `.env` (com exemplo em `.env.example`).
- Rejeitar requisições sem `X-API-Key` ou com chave inválida retornando `401 Unauthorized` com `ErrorResponse` padronizado.
- Documentar o cabeçalho `X-API-Key` no Swagger/OpenAPI para o endpoint `POST /api/monitoring-events`.

### Rate Limiting com Redis

- Implementar controle de taxa de requisições por IP (e/ou `deviceToken`) no `POST /api/monitoring-events` utilizando Redis com janela fixa ou deslizante configurável (limite de requisições e duração da janela via propriedades / `.env`).
- Retornar `429 Too Many Requests` com `ErrorResponse` padronizado quando o limite for excedido.
- Definir comportamento resiliente (fail-open ou configurável) caso o Redis esteja temporariamente indisponível, registrando log de aviso.

### Atualização do SDK JavaScript

- Permitir configurar `apiKey` na inicialização de `sdk/traceflow-sdk.js` e enviar o cabeçalho `X-API-Key` nas requisições `fetch` (observando a limitação de headers customizados em `sendBeacon`).

### Testes

- Adicionar testes cobrindo `X-API-Key` ausente, inválida e válida.
- Adicionar testes unitários/web para o rate limiter (dentro do limite, acima do limite retornando `429` e fallback em erro do Redis).

## Regras

- Manter a proteção isolada em filtro ou interceptor específico para a rota de ingestão, sem impactar as rotas autenticadas por JWT.
- Nunca versionar chaves reais; usar `.env` e `.env.example`.
- Seguir os padrões de código em `docs/code-standards.md` e `AGENTS.md`.

## Fora do escopo

- Cadastro multi-tenant de projetos/chaves de API em banco de dados (CRUD de API Keys).
- WAF, CAPTCHA ou detecção avançada de bots.

## Critérios de aceite

- [x] `POST /api/monitoring-events` exige `X-API-Key` válida e retorna `401` quando ausente ou inválida.
- [x] Requisições acima do limite configurado retornam `429 Too Many Requests` com `ErrorResponse`.
- [x] Limites e chaves são configuráveis via propriedades/`.env`, com exemplos em `.env.example`.
- [x] `sdk/traceflow-sdk.js` aceita `apiKey` na configuração e envia `X-API-Key`.
- [x] Testes automatizados cobrem autenticação por API Key e rate limiting e passam sem regressões.
