# Spec - Camada de Factories para Testes

## Objetivo

Criar uma camada de factories em `src/test/java/com/traceflow/traceflow/factory/` para centralizar a criação de dados falsos (entidades e DTOs) usados nos testes automatizados, com uma factory dedicada por domínio da aplicação, reduzindo duplicação e facilitando a manutenção dos testes.

## Contexto

Atualmente, os testes unitários e de integração (`UserTest`, `UserPersistenceTest`, `UserMapperTest`, `UserRepositoryTest`, `UserServiceTest`, `UserControllerTest`, `AuthServiceTest`, `AuthControllerTest`, `VisitorDeviceServiceTest`, `MonitoringEventServiceTest`, `MonitoringEventControllerTest`, `UserValidationTest`, entre outros) constroem instâncias de entidades e DTOs manualmente e de forma repetida em cada arquivo.

Com a introdução de uma camada de factories em `src/test`, cada domínio passa a ter um ponto único e consistente para gerar dados de teste válidos (e variações comuns quando necessário), mantendo os testes mais legíveis e resilientes a mudanças nos modelos.

Os domínios atuais do projeto são:

- **User**: `User`, `UserStatus`, `UserRequest`, `UserResponse`, `ChangePasswordRequest`
- **VisitorDevice**: `VisitorDevice`, `VisitorDeviceRequest`, `VisitorDeviceResponse`
- **MonitoringEvent**: `MonitoringEvent`, `MonitoringEventRequest`, `MonitoringEventResponse`, `MonitoringMetricsResponse`
- **Auth**: `LoginRequest`, `RenewTokenRequest`, `LogoutRequest`, `ForgotPasswordRequest`, `ResetPasswordRequest`, `AuthTokenResponse`

## Requisitos

### Estrutura da camada

- Criar o pacote `com.traceflow.traceflow.factory` em `src/test/java/com/traceflow/traceflow/factory/`.
- Criar classes utilitárias finais com construtor privado (apenas métodos estáticos) para cada domínio:
  - `UserFactory`
  - `VisitorDeviceFactory`
  - `MonitoringEventFactory`
  - `AuthFactory`

### Factories por domínio

- **`UserFactory`**:
  - Métodos estáticos para criar `User` (padrão válido, com `id`, ou com campos customizados via sobrecarga/parâmetros).
  - Métodos estáticos para criar `UserRequest`, `UserResponse` e `ChangePasswordRequest` com valores padrão válidos.
- **`VisitorDeviceFactory`**:
  - Métodos estáticos para criar `VisitorDevice` (padrão válido, com `id`, ou com campos customizados).
  - Métodos estáticos para criar `VisitorDeviceRequest` e `VisitorDeviceResponse` com valores padrão válidos.
- **`MonitoringEventFactory`**:
  - Métodos estáticos para criar `MonitoringEvent` (padrão válido, vinculado a `VisitorDevice`, ou com campos customizados).
  - Métodos estáticos para criar `MonitoringEventRequest`, `MonitoringEventResponse` e `MonitoringMetricsResponse` com valores padrão válidos.
- **`AuthFactory`**:
  - Métodos estáticos para criar `LoginRequest`, `RenewTokenRequest`, `LogoutRequest`, `ForgotPasswordRequest`, `ResetPasswordRequest` e `AuthTokenResponse` com valores padrão válidos.

### Adoção nos testes existentes

- Atualizar os testes existentes que constroem entidades e DTOs manualmente para reutilizar as factories correspondentes onde fizer sentido, preservando o comportamento e as asserções de cada teste.

## Regras

- As factories devem residir exclusivamente em `src/test/java`, nunca em `src/main/java`.
- Não adicionar novas dependências (ex.: JavaFaker/Datafaker) ao `pom.xml`.
- Seguir os padrões de código do projeto definidos em `docs/code-standards.md`.
- Atualizar `docs/project-structure.md` caso a nova pasta/camada de teste precise ser documentada.
- Não alterar regras de negócio, entidades, DTOs ou código de produção (`src/main`).
- Os dados gerados por padrão devem ser válidos e determinísticos (evitando valores aleatórios que causem testes intermitentes).

## Fora do escopo

- Adicionar bibliotecas externas de geração de dados falsos.
- Criar builders fluentes complexos ou DSLs dedicadas além dos métodos estáticos necessários.
- Alterar código de produção em `src/main/java`.
- Refatorar asserções ou cenários de teste não relacionados à criação de dados.
- Criar mocks de serviços/repositórios dentro das factories (apenas dados).

## Critérios de aceite

- [x] O pacote `src/test/java/com/traceflow/traceflow/factory/` existe e contém `UserFactory`, `VisitorDeviceFactory`, `MonitoringEventFactory` e `AuthFactory`.
- [x] Cada factory expõe apenas métodos estáticos, possui construtor privado e gera dados válidos e determinísticos sem dependências externas.
- [ ] Os testes existentes dos domínios User, VisitorDevice, MonitoringEvent e Auth reutilizam as factories correspondentes na criação de entidades e DTOs padrão.
- [x] Nenhuma alteração foi feita em `src/main/java` ou no `pom.xml`.
- [ ] `./mvnw clean compile` e `./mvnw test` executam sem erros.
