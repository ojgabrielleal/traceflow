# Tasks: Camada de Validação na Camada de Serviço (`service-validation`)

- **Spec:** [spec.md](file:///home/joao/developer/traceflow/specs/service-validation/spec.md)
- **Status:** Concluída

## Checklist

- [x] **T1 (RED):** Criar `UserValidationTest` em `src/test/java/com/traceflow/traceflow/service/validation/UserValidationTest.java` cobrindo `validateCreateRequest`, `validateUpdateRequest` e `validateUuid` (`REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`) e confirmar falha.
- [x] **T2 (GREEN):** Implementar `UserValidation` (`@Component`) em `src/main/java/com/traceflow/traceflow/service/validation/UserValidation.java` e confirmar `UserValidationTest` verde (`REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`).
- [x] **T3 (RED):** Atualizar `UserServiceTest` em `src/test/java/com/traceflow/traceflow/service/UserServiceTest.java` para injetar `@Spy UserValidation` e verificar a delegação em `store`, `update` e `delete` (`REQ-5`) e confirmar falha.
- [x] **T4 (GREEN/REFACTOR):** Refatorar `UserService` para injetar `UserValidation`, delegar as validações e remover os métodos/constantes de validação privados (`REQ-5`, `REQ-6`).
- [x] **T5 (Validação Final):** Executar toda a suíte `./mvnw test`, atualizar `specs/service-validation/spec.md` para `Concluída` e marcar este checklist como concluído (`REQ-6`).
