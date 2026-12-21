# Tarefas - Geração de API Key na tela de Incorporar

- [x] Criar migration Flyway para a tabela `api_keys` usando a skill `new-migration` e atualizar `docs/database-schema.dbml`.
- [x] Criar entidade `ApiKey`, repositório `ApiKeyRepository` e DTOs de request/response.
- [x] Implementar `ApiKeyService` com geração segura (prefixo + bytes aleatórios), hash SHA-256, listagem e revogação.
- [x] Criar `ApiKeyController` com endpoints `POST /api/api-keys`, `GET /api/api-keys` e `DELETE /api/api-keys/{uuid}` documentados no Swagger.
- [x] Atualizar `MonitoringIngestionFilter` para validar `X-API-Key` tanto em `MONITORING_API_KEYS` quanto em chaves ativas no banco.
- [x] Atualizar `frontend/src/routes/_dashboard.embed.tsx` (e módulo de API em `frontend/src/features/`) para gerar, copiar, listar e revogar API Keys e preencher automaticamente o snippet `<script>`.
- [x] Implementar testes unitários para `ApiKeyService` e `MonitoringIngestionFilter`.
- [x] Executar validações de build do backend (`docker compose up -d --build app`) e do frontend (`npm run build`).
- [x] Revisar os critérios de aceite.

## Validação

- `docker compose exec -T node npm run build`: **sucesso** (`tsc -b && vite build`, `dist/assets/_dashboard.embed-haMvywwW.js` gerado em 5.90s).
- `docker compose up -d --build app`: **sucesso** (74 arquivos principais + 29 arquivos de teste compilados, imagem construída e container reiniciado com migration `V5`).
- **Limitação do ambiente local (preexistente):** testes unitários Mockito no Windows falham por causa do caractere `ã` no caminho `C:\Users\João\.m2\repository\...`.
