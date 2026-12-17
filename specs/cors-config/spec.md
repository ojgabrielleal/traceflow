# Spec - Configuração de CORS no Spring Security

## Objetivo

Configurar CORS no Spring Security de forma explícita e parametrizável por variáveis de ambiente, permitindo que o SDK JavaScript embarcado em aplicações web de outros domínios envie eventos para `POST /api/monitoring-events` (incluindo preflight `OPTIONS`) sem bloqueio do navegador.

## Contexto

O endpoint `POST /api/monitoring-events` já foi liberado para acesso público no Spring Security, mas o backend ainda não possui configuração de CORS. Quando o SDK (`sdk/traceflow-sdk.js`) for carregado em um domínio diferente da API, o navegador bloqueará as requisições cross-origin.

## Requisitos

### Configuração de CORS (`SecurityConfig` / propriedades)

- Habilitar `.cors(...)` na cadeia de filtros do Spring Security (`SecurityFilterChain`).
- Configurar um `CorsConfigurationSource` parametrizável via `application.properties` / `.env` (ex.: origens permitidas, métodos HTTP e cabeçalhos).
- Permitir requisições preflight (`OPTIONS`) sem exigir autenticação JWT.
- Garantir suporte aos cabeçalhos necessários para a API e o SDK (`Content-Type`, `Authorization`, entre outros configuráveis).
- Atualizar `.env.example` com os valores de exemplo das variáveis de CORS.

### Testes de CORS

- Adicionar testes em `SecurityConfigTest` (ou classe de teste dedicada) validando que requisições preflight `OPTIONS` e `POST /api/monitoring-events` com cabeçalho `Origin` permitido retornam os headers CORS esperados (`Access-Control-Allow-Origin`, `Access-Control-Allow-Methods`).
- Validar que origens não permitidas (quando a lista não for wildcard) são rejeitadas.

## Regras

- Não expor segredos no código; manter configurações sensíveis ou específicas de ambiente em `.env` e exemplos em `.env.example`.
- Não alterar a lógica de negócio dos controllers ou services.
- Seguir os padrões de código em `docs/code-standards.md` e `AGENTS.md`.

## Fora do escopo

- Validação de origem por projeto/tenant em banco de dados ou API Key (tratada em spec própria).
- Alterações no SDK JavaScript (`sdk/traceflow-sdk.js`).

## Critérios de aceite

- [x] CORS está habilitado no `SecurityConfig` com `CorsConfigurationSource` configurável via propriedades/variáveis de ambiente.
- [x] Requisições preflight `OPTIONS` para `/api/monitoring-events` respondem corretamente sem exigir autenticação JWT.
- [x] `.env.example` documenta as variáveis de configuração de CORS.
- [x] Testes automatizados cobrem origens permitidas e rejeitadas e passam sem regressões.
