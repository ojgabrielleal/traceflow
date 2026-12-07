# Spec 001 - Cadastro e identificação de dispositivos visitantes (visitor_devices)

## Objetivo

Criar a estrutura de persistência e serviço (`migration`, `entity`, `repository` e `service`) para armazenar e atualizar os dados de identificação de dispositivos/visitantes (`visitor_devices`) capturados pelo futuro script JavaScript de monitoramento.

## Contexto

Para não depender apenas de um identificador salvo no PC do usuário (que pode ser perdido ao limpar cookies/`localStorage`) e para evitar repetir metadados do dispositivo em cada evento, os dados de identificação do visitante devem ser centralizados em uma tabela própria.

## Requisitos

### Banco de dados (Migration Flyway)

- Criar a migration `V3__create_visitor_devices_table.sql` em `src/main/resources/db/migration/`.
- Definir a tabela `visitor_devices` com as seguintes colunas:
  - `id` (`UUID`, `PRIMARY KEY`): identificador interno do dispositivo.
  - `device_token` (`VARCHAR(255)`, `UNIQUE`, `NOT NULL`): identificador gerado e persistido no PC/navegador do usuário.
  - `fingerprint_hash` (`VARCHAR(64)`): hash gerado a partir de características do navegador/hardware.
  - `user_id` (`UUID`, nullable, `REFERENCES users(id)`): vínculo opcional com o usuário autenticado.
  - `user_agent` (`TEXT`): navegador e sistema operacional.
  - `language` (`VARCHAR(20)`): idioma configurado no navegador (ex.: `pt-BR`).
  - `timezone` (`VARCHAR(64)`): fuso horário do cliente (ex.: `America/Sao_Paulo`).
  - `screen_resolution` (`VARCHAR(20)`): resolução da tela (ex.: `1920x1080`).
  - `last_ip` (`VARCHAR(45)`): último IP observado (IPv4/IPv6).
  - `last_location` (`JSONB`): última localização conhecida (país, estado, cidade, coordenadas).
  - `first_seen_at` (`TIMESTAMPTZ`, `NOT NULL`, `DEFAULT NOW()`): primeira vez que o dispositivo foi visto.
  - `last_seen_at` (`TIMESTAMPTZ`, `NOT NULL`, `DEFAULT NOW()`): última atividade registrada.
- Criar índices para `device_token`, `fingerprint_hash` e `user_id`.
- Atualizar `docs/database-schema.dbml` com a tabela `visitor_devices`.

### Camada de domínio e persistência (Entity e Repository)

- Criar a entidade JPA `VisitorDevice` mapeada para `visitor_devices`, seguindo os padrões do projeto (Lombok, JPA, `JSONB` compatível com PostgreSQL).
- Criar `VisitorDeviceRepository` estendendo `JpaRepository<VisitorDevice, UUID>`, incluindo busca por `deviceToken` e por `fingerprintHash`.

### Camada de serviço (Service)

- Criar `VisitorDeviceService` com operação para registrar ou atualizar (`upsert`) um dispositivo visitante a partir do `deviceToken`, preenchendo `firstSeenAt`/`lastSeenAt` e validando campos obrigatórios.
- Criar testes unitários para `VisitorDeviceService` com JUnit 5 e Mockito.

## Regras

- Seguir as convenções descritas em `docs/code-standards.md`.
- Não alterar migrations existentes (`V1__init.sql`, `V2__create_users_table.sql`).
- Não adicionar novas dependências no `pom.xml` sem autorização.

## Fora do escopo

- Tabela e camada de eventos (`monitoring_events`), tratadas na Spec 002.
- Script JavaScript de monitoramento no frontend.
- Endpoints REST, Controllers, DTOs de API ou documentação Swagger.

## Critérios de aceite

- [ ] Migration `V3__create_visitor_devices_table.sql` criada e aplicada sem erros pelo Flyway.
- [x] `docs/database-schema.dbml` atualizado com a tabela `visitor_devices`.
- [x] `VisitorDevice`, `VisitorDeviceRepository` e `VisitorDeviceService` compilando com `./mvnw clean compile`.
- [x] Testes unitários de `VisitorDeviceService` passando com `./mvnw test`.
