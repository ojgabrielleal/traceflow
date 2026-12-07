# Spec 002 - Registro de eventos de monitoramento JavaScript (monitoring_events)

## Objetivo

Criar a estrutura de persistência e serviço (`migration`, `entity`, `repository` e `service`) para registrar os eventos de monitoramento (`monitoring_events`) enviados pelo futuro script JavaScript, vinculados a um dispositivo visitante (`visitor_devices`).

## Contexto

Com a identificação do dispositivo centralizada na tabela `visitor_devices` (Spec 001), a tabela `monitoring_events` deve armazenar apenas os dados variáveis de cada evento capturado (tipo, página, localização no momento do evento e dados da requisição).

## Requisitos

### Banco de dados (Migration Flyway)

- Criar a migration `V4__create_monitoring_events_table.sql` em `src/main/resources/db/migration/`.
- Definir a tabela `monitoring_events` com as seguintes colunas:
  - `id` (`UUID`, `PRIMARY KEY`): identificador único do evento.
  - `visitor_device_id` (`UUID`, `NOT NULL`, `REFERENCES visitor_devices(id)`): vínculo com o dispositivo visitante.
  - `session_id` (`VARCHAR(255)`): identificador da sessão de navegação.
  - `event_type` (`VARCHAR(100)`, `NOT NULL`): tipo do evento (ex.: `page_view`, `click`, `error`, `custom`).
  - `page_url` (`TEXT`): URL da página em que o evento ocorreu.
  - `referrer` (`TEXT`): URL de origem (`document.referrer`).
  - `ip_address` (`VARCHAR(45)`): endereço IP do cliente no momento do evento.
  - `location` (`JSONB`): localização do usuário no momento do evento.
  - `request_data` (`JSONB`): demais dados da requisição (método, headers relevantes, query params, payload).
  - `occurred_at` (`TIMESTAMPTZ`): data/hora em que o evento ocorreu no cliente.
  - `created_at` (`TIMESTAMPTZ`, `NOT NULL`, `DEFAULT NOW()`): data/hora de persistência no servidor.
- Criar índices para `visitor_device_id`, `event_type` e `created_at`.
- Atualizar `docs/database-schema.dbml` com a tabela `monitoring_events` e seu relacionamento com `visitor_devices`.

### Camada de domínio e persistência (Entity e Repository)

- Criar a entidade JPA `MonitoringEvent` mapeada para `monitoring_events`, seguindo os padrões do projeto (Lombok, JPA, `JSONB` compatível com PostgreSQL).
- Criar `MonitoringEventRepository` estendendo `JpaRepository<MonitoringEvent, UUID>`.

### Camada de serviço (Service)

- Criar `MonitoringEventService` com método para registrar um novo evento de monitoramento vinculado a um `VisitorDevice`, validando campos obrigatórios (`visitorDeviceId`, `eventType`) e preenchendo `createdAt` caso não informado.
- Criar testes unitários para `MonitoringEventService` com JUnit 5 e Mockito.

## Regras

- Seguir as convenções descritas em `docs/code-standards.md`.
- Depende da conclusão da Spec 001 (`visitor_devices`).
- Não alterar migrations existentes (`V1__init.sql`, `V2__create_users_table.sql`, `V3__create_visitor_devices_table.sql`).
- Não adicionar novas dependências no `pom.xml` sem autorização.

## Fora do escopo

- Script JavaScript de monitoramento no frontend.
- Endpoints REST, Controllers, DTOs de API ou documentação Swagger.
- Integração com Redis, filas assíncronas ou enriquecimento automático de geolocalização por IP.

## Critérios de aceite

- [ ] Migration `V4__create_monitoring_events_table.sql` criada e aplicada sem erros pelo Flyway.
- [ ] `docs/database-schema.dbml` atualizado com a tabela `monitoring_events`.
- [ ] `MonitoringEvent`, `MonitoringEventRepository` e `MonitoringEventService` compilando com `./mvnw clean compile`.
- [ ] Testes unitários de `MonitoringEventService` passando com `./mvnw test`.
