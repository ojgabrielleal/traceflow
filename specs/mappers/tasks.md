# Tasks: Centralização de Mappers (UserMapper)

- **Spec:** [spec.md](file:///home/joao/developer/traceflow/specs/mappers/spec.md)
- **Status:** `Concluída`

## Checklist Sequencial (TDD)

- [x] **T1 (RED → GREEN): Criar `UserMapper` (`toEntity`, sobrecarga `toEntity`, `toResponse` e validação de nulos)** (`REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`)
  - RED: Criar `src/test/java/com/traceflow/traceflow/mapper/UserMapperTest.java` testando:
    - `toEntity(UserRequest)` criando novo `User` com `UserStatus.ACTIVE` (`REQ-1`).
    - `toEntity(UserRequest, User)` atualizando `email`, `firstName`, `lastName` e `status` preservando `id`, `uuid`, `password` e `createdAt` (`REQ-2`).
    - `toResponse(User)` convertendo para `UserResponse` sem expor `password` (`REQ-3`).
    - Parâmetros nulos lançando `InvalidUserDataException` (`REQ-4`).
  - Rodar `./mvnw test -Dtest=UserMapperTest` e confirmar falha (classe ainda não existe).
  - GREEN: Criar `src/main/java/com/traceflow/traceflow/mapper/UserMapper.java` como `@Component` implementando os 3 métodos e validações.
  - Rodar `./mvnw test -Dtest=UserMapperTest` e confirmar sucesso.

- [x] **T2 (RED → GREEN): Refatorar `UserService` para delegar conversões ao `UserMapper` e remover `UserResponse.fromEntity`** (`REQ-5`, `REQ-6`)
  - RED: Atualizar `src/test/java/com/traceflow/traceflow/service/UserServiceTest.java` para injetar/usar `UserMapper` (ex.: `@Spy` ou `@Mock` verificando delegação em `index`, `store` e `update`).
  - Rodar `./mvnw test -Dtest=UserServiceTest` e confirmar falha (construtor de `UserService` ainda não recebe `UserMapper`).
  - GREEN:
    - Injetar `UserMapper` em `UserService` e substituir montagem de `User` e chamadas a `UserResponse.fromEntity` por `userMapper.toEntity(...)` e `userMapper.toResponse(...)`.
    - Remover `UserResponse.fromEntity(User)` de `UserResponse.java`.
  - Rodar `./mvnw test -Dtest=UserServiceTest` e confirmar sucesso.

- [x] **T3 (REFACTOR & VERIFY): Revisar padrões de código e validar suíte completa** (`REQ-1`..`REQ-6`)
  - Verificar conformidade com `docs/code-standarts.md` nos arquivos alterados/criados.
  - Rodar `./mvnw test` e confirmar todos os testes passando.
  - Atualizar `specs/mappers/spec.md` para `Concluída` e marcar todas as tarefas em `tasks.md`.
