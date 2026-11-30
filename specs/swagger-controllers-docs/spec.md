# Spec: Documentação OpenAPI/Swagger dos Controllers

- **Slug:** `swagger-controllers-docs`
- **Data:** `2026-11-30`
- **Status:** `Concluída`

## 1. Objetivo & Escopo

- **Objetivo:** Documentar os endpoints REST expostos nos controllers da aplicação (atualmente `UserController`), seus DTOs de entrada, saída e erro (`UserRequest`, `UserResponse`, `ErrorResponse`) e manter a configuração global de metadados em `OpenApiConfig`, garantindo que o contrato OpenAPI 3 (`/v3/api-docs`) e o Swagger UI reflitam com precisão operações, parâmetros, códigos HTTP e exemplos.
- **Inclui:**
  - Anotações OpenAPI no `UserController` (`@Tag`, `@Operation`, `@Parameter`, `@ApiResponses` / `@ApiResponse` com referência explícita ao schema de sucesso e `ErrorResponse`).
  - Anotações `@Schema` (descrição, exemplo e obrigatoriedade quando aplicável) nos DTOs `UserRequest`, `UserResponse` e `ErrorResponse`.
  - Revisão/manutenção da configuração global em `OpenApiConfig` (título, versão e descrição da API) já existente.
  - Testes automatizados verificando a presença e consistência da especificação OpenAPI gerada (`/v3/api-docs`) para todos os endpoints documentados.
- **Fora de Escopo:**
  - Alterações de regras de negócio, assinaturas de endpoints ou contratos HTTP existentes.
  - Criação de novos endpoints ou controllers.
  - Configuração de autenticação/autorização (esquemas de segurança OpenAPI) no Swagger UI.
  - Adição ou alteração de dependências no `pom.xml`.

## 2. Contratos

### Endpoints / Interfaces
- `GET /api/users` — Lista usuários cadastrados (`200 OK` com `List<UserResponse>`).
- `POST /api/users` — Cadastra um novo usuário (`201 Created` com `UserResponse`; erros `400 Bad Request`, `409 Conflict` com `ErrorResponse`).
- `PUT /api/users/{uuid}` — Atualiza os dados cadastrais de um usuário pelo UUID (`200 OK` com `UserResponse`; erros `400 Bad Request`, `404 Not Found`, `409 Conflict` com `ErrorResponse`).
- `DELETE /api/users/{uuid}` — Desativa logicamente um usuário pelo UUID (`204 No Content`; erros `400 Bad Request`, `404 Not Found` com `ErrorResponse`).
- `GET /v3/api-docs` — Documento OpenAPI 3 gerado pelo `springdoc-openapi-starter-webmvc-ui`.

### DTOs / Schemas
- **Request:** `UserRequest` (`email: String`, `password: String`, `firstName: String`, `lastName: String`, `status: UserStatus`) anotado com `@Schema` na classe e nos campos com descrições e exemplos.
- **Response:** `UserResponse` (`uuid: UUID`, `email: String`, `firstName: String`, `lastName: String`, `status: UserStatus`, `createdAt: Instant`, `updatedAt: Instant`) anotado com `@Schema` na classe e nos campos.
- **Erro:** `ErrorResponse` (`status: int`, `error: String`, `message: String`) anotado com `@Schema` na classe e nos campos.
- **Persistência / Cache (se aplicável):** Não aplicável (apenas metadados de documentação OpenAPI).

### Erros & Casos de Borda
- Payload ausente/malformado ou dados inválidos (`InvalidUserDataException`, `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`) → documentado como `400 Bad Request` retornando `ErrorResponse`.
- Usuário não encontrado pelo UUID (`UserNotFoundException`) → documentado como `404 Not Found` retornando `ErrorResponse`.
- E-mail já cadastrado (`DuplicateEmailException`) → documentado como `409 Conflict` retornando `ErrorResponse`.
- Endpoint `DELETE /api/users/{uuid}` em sucesso → documentado como `204 No Content` sem corpo.

## 3. Critérios de Aceitação (EARS)

- **REQ-1:** QUANDO o documento OpenAPI for consultado em `GET /v3/api-docs`, O SISTEMA DEVE expor os metadados globais configurados em `OpenApiConfig` (`title`, `version` e `description`) e a tag de usuários associada ao `UserController`.
- **REQ-2:** QUANDO o documento OpenAPI for consultado em `GET /v3/api-docs`, O SISTEMA DEVE documentar todas as operações de `UserController` (`GET /api/users`, `POST /api/users`, `PUT /api/users/{uuid}`, `DELETE /api/users/{uuid}`) com resumo (`summary`), descrição (`description`), parâmetro de caminho `uuid` (quando aplicável) e respostas de sucesso correspondentes (`200`, `201`, `204`).
- **REQ-3:** QUANDO o documento OpenAPI for consultado em `GET /v3/api-docs`, O SISTEMA DEVE documentar as respostas de erro esperadas para cada operação (`400` em `POST`/`PUT`/`DELETE`, `404` em `PUT`/`DELETE` e `409` em `POST`/`PUT`) referenciando o schema `ErrorResponse`.
- **REQ-4:** QUANDO o documento OpenAPI for consultado em `GET /v3/api-docs`, O SISTEMA DEVE incluir os schemas `UserRequest`, `UserResponse` e `ErrorResponse` com descrições e exemplos definidos via `@Schema` em seus campos.
- **REQ-5:** QUANDO as anotações OpenAPI forem aplicadas ao `UserController` e aos DTOs, O SISTEMA DEVE manter inalterado o comportamento funcional e os contratos HTTP existentes (todos os testes existentes continuam passando).

## 4. Estratégia de Testes (Mapeamento TDD)

- **Unitários (JUnit 5):** Validação das anotações OpenAPI declaradas em `UserController`, `UserRequest`, `UserResponse`, `ErrorResponse` e do bean `OpenApiConfig` para `REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`.
- **Slices / Integração (`@WebMvcTest` / MockMvc):** Verificação de `GET /v3/api-docs` (ou validação do contrato gerado) e execução da suíte existente de `UserController` para garantir `REQ-1` a `REQ-5`.
