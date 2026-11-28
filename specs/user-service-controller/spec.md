# Spec: Camada Service e Controller de Usuários (CRUD)

- **Slug:** `user-service-controller`
- **Data:** `2026-11-27`
- **Status:** `Concluída`

## 1. Objetivo & Escopo

- **Objetivo:** Implementar a camada de serviço (`UserService`) e a camada REST (`UserController`) para operações CRUD de usuários (`index`, `store`, `update`, `delete`), mantendo o controller fino (delegando diretamente ao service).
- **Inclui:**
  - `UserService` com os 4 métodos CRUD: `index()`, `store(...)`, `update(UUID uuid, ...)`, `delete(UUID uuid)`.
  - `UserController` exposto em `/api/users` com os 4 métodos correspondentes (`index`, `store`, `update`, `delete`), onde cada método do controller apenas chama o método correspondente no `UserService`.
  - DTOs/records explícitos de entrada e saída (`CreateUserRequest`, `UpdateUserRequest`, `UserResponse`), nunca expondo a entidade JPA `User` nem o campo `password`.
  - Validação de unicidade de `email` (retornando `409 Conflict` em caso de duplicidade) e tratamento padronizado de erros (`400 Bad Request`, `404 Not Found`, `409 Conflict`).
  - Exclusão lógica no `delete`, alterando `status` do usuário para `UserStatus.INACTIVE`.
  - Query auxiliar no `UserRepository` para verificação de unicidade de e-mail (`existsByEmail` / `findByEmail`), caso necessária.
- **Fora de Escopo:**
  - Endpoint `show` (`GET /api/users/{uuid}`) e paginação no `index`.
  - Documentação OpenAPI/Swagger no `UserController` e nos DTOs.
  - Autenticação, autorização, Spring Security e hashing de senhas.
  - Exclusão física no banco de dados.
  - Alterações de schema/migrações Flyway ou adição de novas dependências no `pom.xml`.

## 2. Contratos

### Endpoints / Interfaces
- `GET /api/users` (`index`) — lista todos os usuários cadastrados (`200 OK` com `List<UserResponse>`).
- `POST /api/users` (`store`) — cria um novo usuário (`201 Created` com `UserResponse`).
- `PUT /api/users/{uuid}` (`update`) — atualiza os dados de um usuário existente identificado por `uuid` (`200 OK` com `UserResponse`).
- `DELETE /api/users/{uuid}` (`delete`) — realiza a exclusão lógica de um usuário identificado por `uuid`, alterando seu `status` para `UserStatus.INACTIVE` (`204 No Content`).

### DTOs / Schemas
- **Request (`CreateUserRequest`):**
  - `email: String` (obrigatório, não vazio, formato de e-mail válido, máximo 255 caracteres)
  - `password: String` (obrigatório, não vazio, máximo 255 caracteres)
  - `firstName: String` (obrigatório, não vazio, máximo 100 caracteres)
  - `lastName: String` (obrigatório, não vazio, máximo 100 caracteres)
- **Request (`UpdateUserRequest`):**
  - `email: String` (obrigatório, não vazio, formato de e-mail válido, máximo 255 caracteres)
  - `firstName: String` (obrigatório, não vazio, máximo 100 caracteres)
  - `lastName: String` (obrigatório, não vazio, máximo 100 caracteres)
  - `status: UserStatus` (obrigatório; não altera `id`, `uuid` nem `createdAt`)
- **Response (`UserResponse`):**
  - `uuid: UUID`
  - `email: String`
  - `firstName: String`
  - `lastName: String`
  - `status: UserStatus`
  - `createdAt: Instant`
  - `updatedAt: Instant`
  - *(Não expõe `id` interno nem `password`.)*
- **Persistência / Cache (se aplicável):** Entidade `User` mapeada na tabela `users`, com lookup principal por `uuid` via `UserRepository.findByUuid(UUID)` e verificação de e-mail único via `UserRepository`.

### Erros & Casos de Borda
- Payload com campos obrigatórios ausentes, vazios, inválidos ou `uuid` malformado → `400 Bad Request`.
- Usuário não encontrado para o `uuid` informado em `update` ou `delete` → `404 Not Found`.
- E-mail já cadastrado por outro usuário em `store` ou `update` → `409 Conflict`.

## 3. Critérios de Aceitação (EARS)

- **REQ-1:** QUANDO uma requisição `GET /api/users` for recebida, O SISTEMA DEVE executar `UserController.index()` delegando para `UserService.index()` e retornar `200 OK` com a lista de usuários mapeada para `UserResponse`, sem expor `password`.
- **REQ-2:** QUANDO uma requisição `POST /api/users` com payload válido e `email` inédito for recebida, O SISTEMA DEVE executar `UserController.store(...)` delegando para `UserService.store(...)`, persistir o usuário com `UserStatus.ACTIVE` padrão e retornar `201 Created` com `UserResponse` sem expor `password`.
- **REQ-3:** QUANDO uma requisição `POST /api/users` informar um `email` já existente, O SISTEMA DEVE rejeitar a criação e retornar `409 Conflict`.
- **REQ-4:** QUANDO uma requisição `POST /api/users` ou `PUT /api/users/{uuid}` contiver payload inválido ou campos obrigatórios ausentes/inválidos, O SISTEMA DEVE rejeitar a requisição e retornar `400 Bad Request`.
- **REQ-5:** QUANDO uma requisição `PUT /api/users/{uuid}` válida for recebida para um `uuid` existente e `email` disponível, O SISTEMA DEVE executar `UserController.update(...)` delegando para `UserService.update(...)`, atualizar os dados permitidos do usuário e retornar `200 OK` com `UserResponse`.
- **REQ-6:** QUANDO uma requisição `PUT /api/users/{uuid}` informar um `uuid` inexistente, O SISTEMA DEVE retornar `404 Not Found`; QUANDO informar um `email` já pertencente a outro usuário, O SISTEMA DEVE retornar `409 Conflict`.
- **REQ-7:** QUANDO uma requisição `DELETE /api/users/{uuid}` for recebida para um `uuid` existente, O SISTEMA DEVE executar `UserController.delete(...)` delegando para `UserService.delete(...)`, alterar o `status` do usuário para `UserStatus.INACTIVE` e retornar `204 No Content`; QUANDO o `uuid` não existir, O SISTEMA DEVE retornar `404 Not Found`.
- **REQ-8:** QUANDO o `UserController` for exposto na aplicação, O SISTEMA DEVE manter cada método do controller chamando exclusivamente seu método correspondente no `UserService`.

## 4. Estratégia de Testes (Mapeamento TDD)

- **Unitários (JUnit 5 + Mockito):** `UserServiceTest` validando regras de listagem, criação, atualização, exclusão lógica (`INACTIVE`), unicidade de e-mail e erro de não encontrado (`REQ-1` a `REQ-7`).
- **Slices / Integração (`@WebMvcTest`):** `UserControllerTest` validando delegação ao `UserService`, códigos HTTP (`200`, `201`, `204`, `400`, `404`, `409`) e contratos JSON dos DTOs (ausência de `password`/`id`) (`REQ-1` a `REQ-8`).
