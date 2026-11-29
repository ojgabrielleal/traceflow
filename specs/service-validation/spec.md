# Spec: Camada de Validação na Camada de Serviço (`UserValidation`)

- **Slug:** `service-validation`
- **Data:** `2026-11-28`
- **Status:** `Concluída`

## 1. Objetivo & Escopo

- **Objetivo:** Extrair os métodos de validação de entrada e payload atualmente presentes em `UserService` para uma subcamada dedicada em `service/validation` (`UserValidation`), reduzindo a responsabilidade do serviço apenas à orquestração das regras de negócio e persistência.
- **Inclui:**
  - Criação do componente Spring `@Component` `UserValidation` em `src/main/java/com/traceflow/traceflow/service/validation/UserValidation.java`.
  - Migração das validações de entrada de `UserService`:
    - `validateCreateRequest(UserRequest request)`
    - `validateUpdateRequest(UUID uuid, UserRequest request)`
    - `validateUuid(UUID uuid)` (para uso em `delete(UUID)` e reutilização em `update(UUID, UserRequest)`)
    - Regras auxiliares privadas de formato, obrigatoriedade e limite de tamanho (`validateCommonProfileFields`, `validateRequiredText`, constantes de limite e padrão de e-mail).
  - Refatoração de `UserService` para injetar `UserValidation` e delegar as validações em `store(UserRequest)`, `update(UUID, UserRequest)` e `delete(UUID)`.
  - Criação de testes unitários para `UserValidation` (`UserValidationTest`) e atualização de `UserServiceTest` para mockar/verificar a delegação ao `UserValidation`.
- **Fora de Escopo:**
  - Consultas ao `UserRepository` (como verificação de e-mail duplicado / `DuplicateEmailException` e busca por UUID / `UserNotFoundException`), que permanecem no `UserService`.
  - Criação de interfaces ou classes base genéricas de validação para outros serviços inexistentes no projeto.
  - Alteração de endpoints REST, DTOs, mappers, entidades JPA, migrações ou mensagens de erro existentes.

## 2. Contratos

### Endpoints / Interfaces
- **Classe:** `com.traceflow.traceflow.service.validation.UserValidation` (`@Component`)
  - `void validateCreateRequest(UserRequest request)` — valida que `request` não é nulo, valida `email` (obrigatório, tamanho máximo `255` e formato válido), `firstName` e `lastName` (obrigatórios e tamanho máximo `100`) e `password` (obrigatório e tamanho máximo `255`).
  - `void validateUpdateRequest(UUID uuid, UserRequest request)` — valida `uuid` via `validateUuid(uuid)`, valida que `request` não é nulo, valida `email`, `firstName` e `lastName`, e garante que `status` não é nulo.
  - `void validateUuid(UUID uuid)` — valida que `uuid` não é nulo.

### DTOs / Schemas
- **Request:** `UserRequest` (`email: String`, `password: String`, `firstName: String`, `lastName: String`, `status: UserStatus`) — sem alteração de campos ou anotações.
- **Response:** `UserResponse` — sem alteração.

### Erros & Casos de Borda
- `validateCreateRequest(null)` → `InvalidUserDataException("Payload de criação é obrigatório")`.
- `validateUpdateRequest(uuid, null)` → `InvalidUserDataException("Payload de atualização é obrigatório")`.
- `validateUuid(null)` ou `validateUpdateRequest(null, request)` → `InvalidUserDataException("UUID do usuário é obrigatório")`.
- Campo textual obrigatório nulo ou em branco (`email`, `firstName`, `lastName`, `password`) → `InvalidUserDataException("Campo '<fieldName>' é obrigatório")`.
- Campo textual acima do limite (`email` > 255, `password` > 255, `firstName` > 100, `lastName` > 100) → `InvalidUserDataException("Campo '<fieldName>' excede o limite de <maxLength> caracteres")`.
- `email` fora do padrão `^[^@\s]+@[^@\s]+\.[^@\s]+$` → `InvalidUserDataException("Campo 'email' possui formato inválido")`.
- `status == null` em `validateUpdateRequest` → `InvalidUserDataException("Campo 'status' é obrigatório")`.

## 3. Critérios de Aceitação (EARS)

- **REQ-1:** QUANDO `UserValidation.validateCreateRequest(UserRequest)` for chamado com dados inválidos (payload nulo, `email`, `firstName`, `lastName` ou `password` nulos/em branco/acima do limite, ou `email` com formato inválido), O SISTEMA DEVE lançar `InvalidUserDataException` com a mensagem correspondente.
- **REQ-2:** QUANDO `UserValidation.validateCreateRequest(UserRequest)` for chamado com todos os campos válidos, O SISTEMA DEVE concluir sem lançar exceções.
- **REQ-3:** QUANDO `UserValidation.validateUpdateRequest(UUID, UserRequest)` for chamado com `uuid` nulo, payload nulo, campos de perfil inválidos ou `status` nulo, O SISTEMA DEVE lançar `InvalidUserDataException` com a mensagem correspondente.
- **REQ-4:** QUANDO `UserValidation.validateUuid(UUID)` for chamado com `uuid` nulo, O SISTEMA DEVE lançar `InvalidUserDataException("UUID do usuário é obrigatório")`; QUANDO `uuid` for não nulo, O SISTEMA DEVE concluir sem lançar exceções.
- **REQ-5:** QUANDO `UserService` executar `store(UserRequest)`, `update(UUID, UserRequest)` ou `delete(UUID)`, O SISTEMA DEVE delegar a validação de entrada ao `UserValidation` antes de consultar o `UserRepository`, sem manter métodos de validação de payload/campos nem constantes de validação no `UserService`.
- **REQ-6:** QUANDO o código for compilado e a suíte de testes executada, O SISTEMA DEVE manter integralmente os contratos HTTP de `UserController` e as regras de unicidade (`DuplicateEmailException`) e existência (`UserNotFoundException`) em `UserService`.

## 4. Estratégia de Testes (Mapeamento TDD)

- **Unitários (`UserValidationTest` — JUnit 5):** Testar todos os cenários válidos e inválidos de `validateCreateRequest`, `validateUpdateRequest` e `validateUuid` (`REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`).
- **Unitários (`UserServiceTest` — JUnit 5 + Mockito):** Injetar/mockar `UserValidation` e verificar que `store()`, `update()` e `delete()` delegam as validações ao `UserValidation`, mantendo as regras de repositório (`DuplicateEmailException`, `UserNotFoundException`) (`REQ-5`, `REQ-6`).
- **Slices (`UserControllerTest` — `@WebMvcTest`):** Garantir que os contratos HTTP existentes continuam passando após a refatoração (`REQ-6`).
