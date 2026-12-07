# Tarefas - visitor-devices

- [x] Criar a migration `V3__create_visitor_devices_table.sql` e atualizar `docs/database-schema.dbml` (via `new-migration`).
- [x] Criar a entidade JPA `VisitorDevice` mapeada para `visitor_devices`.
- [x] Criar `VisitorDeviceRepository` estendendo `JpaRepository<VisitorDevice, UUID>` com buscas por `deviceToken` e `fingerprintHash`.
- [x] Criar `VisitorDeviceService` com operação de registro/atualização (`upsert`) por `deviceToken` e validação de campos obrigatórios.
- [x] Criar testes unitários para `VisitorDeviceService` com JUnit 5 e Mockito.
- [x] Executar `./mvnw clean compile` e `./mvnw test` e revisar os critérios de aceite.

## Validação

- `./mvnw clean compile`: `BUILD SUCCESS` (19 arquivos compilados).
- `./mvnw test -Dtest=VisitorDeviceServiceTest`: `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
- `./mvnw test` (suíte completa): `Tests run: 74, Failures: 0, Errors: 24, Skipped: 0` — os 24 erros ocorreram nos testes `@DataJpaTest` preexistentes (`UserRepositoryTest`) por indisponibilidade do contexto de banco de dados no ambiente.
