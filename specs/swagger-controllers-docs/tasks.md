# Tasks: Documentação OpenAPI/Swagger dos Controllers

- **Spec:** `specs/swagger-controllers-docs/spec.md`

## Checklist

- [x] **T1 (`REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`):** Criar `UserControllerOpenApiTest` falhando validando metadados, tag, operações, respostas de erro e schemas em `GET /v3/api-docs` (RED).
- [x] **T2 (`REQ-4`):** Documentar `UserRequest`, `UserResponse` e `ErrorResponse` com `@Schema` (descrição e exemplo).
- [x] **T3 (`REQ-1`, `REQ-2`, `REQ-3`):** Documentar `UserController` com `@Tag`, `@Operation`, `@Parameter` e `@ApiResponses` / `@ApiResponse` (GREEN).
- [x] **T4 (`REQ-5`):** Revisar formatação (`docs/code-standarts.md`), rodar `./mvnw test` completo e concluir `tasks.md` / `spec.md`.
