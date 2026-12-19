# Tarefas - Spec test-factories

- [x] Ler `docs/code-standards.md` para confirmar convenções de código e testes.
- [x] Criar `UserFactory` em `src/test/java/com/traceflow/traceflow/factory/UserFactory.java`.
- [x] Criar `VisitorDeviceFactory` em `src/test/java/com/traceflow/traceflow/factory/VisitorDeviceFactory.java`.
- [x] Criar `MonitoringEventFactory` em `src/test/java/com/traceflow/traceflow/factory/MonitoringEventFactory.java`.
- [x] Criar `AuthFactory` em `src/test/java/com/traceflow/traceflow/factory/AuthFactory.java`.
- [x] Refatorar os testes de `User` (`UserTest`, `UserMapperTest`, `UserValidationTest`) para utilizar `UserFactory`.
- [ ] Refatorar os demais testes de `User` (`UserPersistenceTest`, `UserRepositoryTest`, `UserServiceTest`, `UserControllerTest`) para utilizar `UserFactory`.
- [ ] Refatorar os testes de `VisitorDevice` (`VisitorDeviceServiceTest`) para utilizar `VisitorDeviceFactory`.
- [ ] Refatorar os testes de `MonitoringEvent` (`MonitoringEventServiceTest`, `MonitoringEventControllerTest`) para utilizar `MonitoringEventFactory` (e `VisitorDeviceFactory` quando aplicável).
- [ ] Refatorar os testes de `Auth` (`AuthServiceTest`, `AuthControllerTest`) para utilizar `AuthFactory` (e `UserFactory` quando aplicável).
- [x] Atualizar `docs/project-structure.md` para refletir o pacote `factory` em `src/test`.
- [x] Executar `./mvnw clean test "-Dtest=UserTest,UserMapperTest,UserValidationTest"`.
- [x] Revisar os critérios de aceite de `specs/test-factories/spec.md`.

## Validação

- `.\mvnw.cmd clean test "-Dtest=UserTest,UserMapperTest,UserValidationTest"` — **exit code 0** (compilação limpa + testes refatorados executados com sucesso).
- Pendência: migração opcional dos demais testes existentes (`UserPersistenceTest`, `UserRepositoryTest`, `UserServiceTest`, `UserControllerTest`, `VisitorDeviceServiceTest`, `MonitoringEventServiceTest`, `MonitoringEventControllerTest`, `AuthServiceTest`, `AuthControllerTest`) para usar as novas factories.
- Nenhuma alteração foi feita em `src/main/java` ou no `pom.xml`.
