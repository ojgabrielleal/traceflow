# Spec: Centralização de Mappers (UserMapper)

- **Slug:** `mappers`
- **Data:** `2026-11-28`
- **Status:** `Concluída`

## 1. Objetivo & Escopo

- **Objetivo:** Centralizar a conversão entre entidades JPA e DTOs na camada de mappers (`mapper/`), removendo a montagem de entidades e a construção de DTOs de resposta dos services e dos próprios DTOs.
- **Inclui:**
  - Criação do bean Spring `@Component` `UserMapper` em `src/main/java/com/traceflow/traceflow/mapper/UserMapper.java`.
  - Método `toEntity(UserRequest request)` para criação de uma nova instância de `User` (com status inicial `UserStatus.ACTIVE`).
  - Sobrecarga `toEntity(UserRequest request, User existing)` para atualização dos campos permitidos em uma entidade `User` já existente (`email`, `firstName`, `lastName`, `status`), preservando `id`, `uuid`, `password`, `createdAt` e `updatedAt`.
  - Método `toResponse(User user)` para conversão de `User` para `UserResponse`.
  - Refatoração de `UserService` para injetar `UserMapper` e delegar todas as conversões (`store`, `update`, `index`).
  - Remoção do método estático `UserResponse.fromEntity(User user)`.
  - Atualização dos testes unitários existentes (e criação de testes unitários para `UserMapper`).
- **Fora de Escopo:**
  - Alteração de endpoints REST, validações de negócio ou contratos HTTP de `UserController`.
  - Criação de interfaces genéricas ou mappers para outras entidades inexistentes no projeto.
  - Uso de bibliotecas externas de mapeamento (ex.: MapStruct, ModelMapper).
  - Alterações em banco de dados, migrações ou entidades JPA.

## 2. Contratos

### Endpoints / Interfaces
- **Classe:** `com.traceflow.traceflow.mapper.UserMapper` (`@Component`)
  - `User toEntity(UserRequest request)` — cria e retorna um novo `User` com `email`, `password`, `firstName`, `lastName` vindos de `request` e `status = UserStatus.ACTIVE`.
  - `User toEntity(UserRequest request, User existing)` — atualiza `email`, `firstName`, `lastName` e `status` em `existing` a partir de `request` e retorna `existing`.
  - `UserResponse toResponse(User user)` — constrói e retorna `UserResponse` com `uuid`, `email`, `firstName`, `lastName`, `status`, `createdAt` e `updatedAt`.

### DTOs / Schemas
- **Request:** `UserRequest` (`email: String`, `password: String`, `firstName: String`, `lastName: String`, `status: UserStatus`) — sem alteração de campos.
- **Response:** `UserResponse` (`uuid: UUID`, `email: String`, `firstName: String`, `lastName: String`, `status: UserStatus`, `createdAt: Instant`, `updatedAt: Instant`) — remoção do método estático `fromEntity(User)`.

### Erros & Casos de Borda
- `toEntity(null)` ou `toEntity(null, existing)` ou `toEntity(request, null)` ou `toResponse(null)` → lançar `InvalidUserDataException` (ou `IllegalArgumentException` consistente com o domínio; recomenda-se `InvalidUserDataException` com mensagem descritiva) para evitar `NullPointerException` silencioso.
- Na sobrecarga `toEntity(UserRequest request, User existing)`, `password` não deve ser sobrescrito (mantendo o comportamento atual de `UserService.update`).

## 3. Critérios de Aceitação (EARS)

- **REQ-1:** QUANDO `UserMapper.toEntity(UserRequest)` for chamado com um `UserRequest` válido, O SISTEMA DEVE retornar uma nova instância de `User` preenchida com `email`, `password`, `firstName`, `lastName` do request e `status` definido como `UserStatus.ACTIVE`.
- **REQ-2:** QUANDO `UserMapper.toEntity(UserRequest, User)` for chamado com um `UserRequest` e uma entidade `User` existente, O SISTEMA DEVE atualizar `email`, `firstName`, `lastName` e `status` na entidade existente, preservar `uuid`, `password` e `createdAt`, e retornar a mesma instância atualizada.
- **REQ-3:** QUANDO `UserMapper.toResponse(User)` for chamado com uma entidade `User` válida, O SISTEMA DEVE retornar um `UserResponse` contendo `uuid`, `email`, `firstName`, `lastName`, `status`, `createdAt` e `updatedAt` correspondentes à entidade, sem expor `password`.
- **REQ-4:** QUANDO `toEntity` ou `toResponse` receber parâmetro nulo (`request == null`, `existing == null` ou `user == null`), O SISTEMA DEVE lançar `InvalidUserDataException` com mensagem clara.
- **REQ-5:** QUANDO `UserService` executar `index()`, `store(UserRequest)` ou `update(UUID, UserRequest)`, O SISTEMA DEVE delegar a montagem da entidade e a conversão para `UserResponse` ao `UserMapper`, sem instanciar `User` diretamente no service nem chamar `UserResponse.fromEntity(...)`.
- **REQ-6:** QUANDO o código for compilado e os testes executados, O SISTEMA DEVE não possuir mais o método `UserResponse.fromEntity(User)` e manter todos os contratos HTTP e comportamentos existentes de `UserController` e `UserService`.

## 4. Estratégia de Testes (Mapeamento TDD)

- **Unitários (`UserMapperTest` — JUnit 5):** Testar `toEntity(request)`, `toEntity(request, existing)`, `toResponse(user)` e casos de borda nulos (`REQ-1`, `REQ-2`, `REQ-3`, `REQ-4`).
- **Unitários (`UserServiceTest` — JUnit 5 + Mockito):** Injetar/mockar `UserMapper` e verificar que `index()`, `store()` e `update()` delegam as conversões ao mapper mantendo as regras de negócio (`REQ-5`).
- **Slices (`UserControllerTest` — `@WebMvcTest`):** Garantir que os contratos HTTP existentes continuam passando após a refatoração (`REQ-6`).
