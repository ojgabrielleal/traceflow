# Spec - Geração de API Key na tela de Incorporar

## Objetivo

Permitir que o usuário autenticado gere, visualize (no momento da criação), liste e revogue API Keys diretamente na tela de **Incorporar** (`/embed`), e que o snippet `<script>` seja atualizado automaticamente com a chave recém-gerada para uso na ingestão de eventos de monitoramento.

## Contexto

Atualmente, a página [Incorporar](file:///c:/Developer/traceflow/frontend/src/routes/_dashboard.embed.tsx) exibe um snippet `<script>` com o placeholder `SUA_API_KEY`, e a validação de ingestão no backend (`MonitoringIngestionFilter`) depende apenas da lista estática configurada em `MONITORING_API_KEYS`. Para facilitar a integração, o usuário precisa gerar e gerenciar API Keys pela própria interface.

## Requisitos

### Banco de dados e backend

- Criar tabela `api_keys` via migration Flyway (seguindo a skill `new-migration` e atualizando `docs/database-schema.dbml`) contendo ao menos:
  - `id` (BIGINT PK), `uuid` (UUID único), `name` (VARCHAR), `key_prefix` (VARCHAR, para exibição mascarada), `key_hash` (VARCHAR único, hash SHA-256 da chave completa), `user_id` (UUID opcional referenciando `users.uuid`), `active` (BOOLEAN default `true`), `created_at` e `revoked_at` (TIMESTAMPTZ).
- Criar endpoints autenticados (JWT):
  - `POST /api/api-keys` — gera uma nova chave aleatória criptograficamente segura (ex.: prefixo `tf_...`), salva apenas o hash no banco e retorna a chave completa **uma única vez** na resposta.
  - `GET /api/api-keys` — lista as chaves do usuário (apenas metadados: `uuid`, `name`, `keyPrefix`, `active`, `createdAt`, `revokedAt`, nunca o hash ou a chave completa).
  - `DELETE /api/api-keys/{uuid}` — revoga/desativa a chave.
- Atualizar `MonitoringIngestionFilter` para aceitar tanto as chaves estáticas de `MONITORING_API_KEYS` (compatibilidade) quanto chaves ativas armazenadas em `api_keys` (comparação via hash).

### Frontend (`/embed`)

- Adicionar seção **API Keys** na página `frontend/src/routes/_dashboard.embed.tsx`:
  - Formulário simples para informar um nome (ex.: "Site Principal") e botão **Gerar API Key**.
  - Exibir a chave recém-gerada com aviso de que ela só será mostrada naquele momento e botão de copiar.
  - Preencher automaticamente o snippet `<script>` da tela com a chave recém-gerada enquanto ela estiver em memória na sessão da página.
  - Listar chaves existentes (nome, prefixo mascarado, status e data de criação) com botão para **Revogar**.

### Testes

- Criar testes unitários para o serviço de API Keys (geração com hash, listagem sem expor segredo, revogação e validação).
- Criar testes unitários para o `MonitoringIngestionFilter` cobrindo chave válida no banco e chave revogada.

## Regras

- Nunca armazenar API Keys em texto puro no banco de dados nem registrá-las em logs.
- Seguir os padrões de código em `docs/code-standards.md`.
- Ao criar a migration, seguir `.agents/skills/new-migration/SKILL.md` e atualizar `docs/database-schema.dbml`.
- Não remover suporte às chaves estáticas de `MONITORING_API_KEYS`.
- Não adicionar novas dependências sem autorização.

## Fora do escopo

- Escopos granulares de permissão por API Key ou expiração automática configurável.
- Rotação automática de chaves.
- Alterações no SDK de monitoramento além do uso da chave no snippet.

## Critérios de aceite

- [x] Existe uma migration Flyway criando a tabela `api_keys` e `docs/database-schema.dbml` está atualizado.
- [x] `POST /api/api-keys` gera uma chave segura, persiste apenas o hash e retorna a chave completa apenas na criação.
- [x] `GET /api/api-keys` lista as chaves sem expor hash nem segredo completo.
- [x] `DELETE /api/api-keys/{uuid}` revoga a chave e impede seu uso na ingestão.
- [x] `MonitoringIngestionFilter` aceita chaves ativas geradas pelo banco e mantém compatibilidade com `MONITORING_API_KEYS`.
- [x] Na tela `/embed`, o usuário consegue gerar, copiar, listar e revogar API Keys, e o snippet `<script>` é preenchido automaticamente com a chave recém-gerada.
- [x] O backend compila (`./mvnw clean compile`) e o frontend compila (`npm run build`) sem erros.
