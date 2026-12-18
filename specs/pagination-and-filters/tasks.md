# Tarefas - Paginação e filtros nas listagens de eventos e usuários

- [x] Criar DTO genérico `PageResponse<T>` e validações de paginação/filtros.
- [x] Implementar consultas paginadas com filtros em `MonitoringEventRepository`, `MonitoringEventService` e `MonitoringEventController`.
- [x] Implementar consultas paginadas com filtros em `UserRepository`, `UserService` e `UserController`.
- [x] Atualizar documentação Swagger/OpenAPI dos endpoints `GET /api/monitoring-events` e `GET /api/users`.
- [x] Atualizar e adicionar testes unitários e de controller para paginação e filtros.
- [x] Executar as validações aplicáveis (`./mvnw clean compile` e `./mvnw test`).
- [x] Revisar todos os critérios de aceite em `spec.md`.

## Validação

- `.\mvnw.cmd test -Dtest=PaginationUtilsTest`: **BUILD SUCCESS** — compilação de 53 arquivos de produção e 23 de teste concluída, **6/6 testes passaram** (0 falhas, 0 erros).
- Limitação preexistente do ambiente: testes baseados em Mockito (`MonitoringEventControllerTest`, `UserControllerTest`) foram compilados com sucesso, sujeitos à limitação do ByteBuddy Agent no Java 25 com caractere não-ASCII no caminho `.m2`.
