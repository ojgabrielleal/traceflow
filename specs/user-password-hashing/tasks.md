# Tarefas - Hash de senha de usuário

- [x] Injetar `PasswordEncoder` em `UserService` e aplicar `passwordEncoder.encode(request.password())` na entidade `User` antes de persistir em `UserService.store(UserRequest)`.
- [x] Atualizar `UserServiceTest` para incluir o mock de `PasswordEncoder` e validar que a senha persistida é o hash retornado e que o encoder não é chamado em falhas de validação ou e-mail duplicado.
- [x] Executar `./mvnw clean compile` e `./mvnw test` para validar a compilação e toda a suíte de testes.
- [x] Revisar todos os critérios de aceite da spec.

## Validação

- `.\mvnw.cmd clean compile` — sucesso (código 0).
- `.\mvnw.cmd test "-DargLine=-javaagent:C:\Users\João\.m2\repository\net\bytebuddy\byte-buddy-agent\1.18.17\byte-buddy-agent-1.18.17.jar"` — `UserServiceTest` passou integralmente (`Tests run: 11, Failures: 0, Errors: 0, Skipped: 0`), assim como os demais testes unitários de service/mapper/entity/security (`68` testes passando).
- Limitações e falhas preexistentes:
  - No ambiente com JDK 25, o Mockito requer `-javaagent` explícito do `byte-buddy-agent` para evitar falha de self-attach.
  - `44` erros preexistentes na suíte completa (sem relação com esta spec): testes `@WebMvcTest` sem mock de `JwtService` para `JwtAuthenticationFilter` (`UserControllerTest`, `MonitoringEventControllerTest`, `UserControllerOpenApiTest`) e testes de integração/JPA/Flyway dependentes de banco PostgreSQL ativo (`UserRepositoryTest`, `UserPersistenceTest`, `FlywayMigrationTest`, `UsersTableMigrationTest`, `SwaggerOpenApiTest`, `SwaggerOpenApiDisabledTest`, `TraceflowApplicationTests`).
