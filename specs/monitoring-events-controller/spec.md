# Spec 003 - Controller de registro de eventos de monitoramento

## Objetivo

Criar o controller REST de eventos de monitoramento (`MonitoringEventController`) e alinhar o `MonitoringEventService` para registrar eventos monitorados associados a um dispositivo visitante (`VisitorDevice`), registrando automaticamente o visitante caso ele ainda não exista, mantendo correspondência 1:1 entre os métodos do controller e do service.

## Contexto

As tabelas e serviços de `visitor_devices` (Spec 001) e `monitoring_events` (Spec 002) já existem, mas ainda não há uma camada REST exposta para receber e consultar esses registros. Além disso, o `MonitoringEventService` atualmente exige que o `visitorDeviceId` já exista previamente, sem orquestrar o cadastro automático do visitante quando ele ainda não estiver registrado.

## Requisitos

### Alinhamento Controller ↔ Service (espelhamento 1:1)

- Cada método exposto no `MonitoringEventController` deve corresponder diretamente a um método com o mesmo nome no `MonitoringEventService` (seguindo o padrão de `UserController` e `UserService`):
  - `index()` → `GET /api/monitoring-events`: retorna a lista de eventos de monitoramento registrados (`List<MonitoringEventResponse>`).
  - `store(...)` → `POST /api/monitoring-events`: registra um novo evento de monitoramento e retorna `201 Created` com `MonitoringEventResponse`.
- Nenhum método do `MonitoringEventController` deve conter regra de negócio; toda a lógica de orquestração e validação deve residir no `MonitoringEventService` (e suas classes auxiliares de validação/mapper).

### Registro automático de visitante vinculado ao evento

- Ao executar `store(...)` no `MonitoringEventService`:
  - Se o dispositivo visitante já estiver registrado (identificado por `visitorDeviceId` ou `deviceToken`), o evento deve ser vinculado ao `VisitorDevice` existente (atualizando metadados do dispositivo quando informados via `VisitorDeviceService`).
  - Se o dispositivo visitante ainda não estiver registrado, o serviço deve registrá-lo automaticamente via `VisitorDeviceService` e associar o `uuid` gerado ao novo `MonitoringEvent` antes de persistir.
  - Todo o fluxo de registro de visitante + evento deve ocorrer dentro da mesma transação (`@Transactional`).
- Validar os dados obrigatórios do evento (`eventType`) e garantir que exista identificação válida do visitante (seja por `visitorDeviceId` existente ou pelos dados do visitante com `deviceToken` para cadastro/busca), lançando `InvalidMonitoringEventDataException` ou `InvalidVisitorDeviceDataException` em caso de dados inválidos.

### Contrato HTTP, DTOs e documentação OpenAPI

- Expor `MonitoringEventController` sob `@RequestMapping("/api/monitoring-events")`.
- Adaptar/estender o DTO de entrada (`MonitoringEventRequest`) ou criar DTO específico de payload para suportar os dados do evento e, quando necessário, os dados do visitante (`VisitorDeviceRequest`) para cadastro automático.
- Garantir que `InvalidMonitoringEventDataException` e `InvalidVisitorDeviceDataException` retornem `400 Bad Request` com `ErrorResponse` via handler global de exceções.
- Documentar o `MonitoringEventController` e seus DTOs com anotações OpenAPI/Swagger (`@Tag`, `@Operation`, `@ApiResponse`, `@Schema`), seguindo o padrão de `UserController`.

### Testes

- Atualizar e expandir `MonitoringEventServiceTest` cobrindo:
  - Listagem de eventos (`index`).
  - Registro de evento para visitante já registrado.
  - Registro de evento com cadastro automático de visitante não registrado.
  - Validação de dados inválidos.
- Criar testes para `MonitoringEventController` validando os endpoints `GET /api/monitoring-events` e `POST /api/monitoring-events` (status HTTP, payload de sucesso e erro `400`).

## Regras

- Seguir rigorosamente `docs/code-standards.md`.
- Manter correspondência 1:1 de nomes entre os métodos do `MonitoringEventController` e do `MonitoringEventService`.
- Não alterar migrations existentes (`V1` a `V4`) nem o schema do banco de dados.
- Não adicionar novas dependências no `pom.xml` sem autorização.

## Fora do escopo

- Script JavaScript de monitoramento no frontend.
- Operações de atualização (`PUT`) ou remoção (`DELETE`) de eventos de monitoramento.
- Controller separado exclusivo para `visitor_devices`.
- Autenticação, autorização, rate limiting, cache em Redis ou filas assíncronas.

## Critérios de aceite

- [x] `MonitoringEventController` expõe `GET /api/monitoring-events` (`index`) e `POST /api/monitoring-events` (`store`), espelhando 1:1 os métodos públicos de `MonitoringEventService`.
- [x] Ao registrar um evento via `POST /api/monitoring-events` para um visitante já existente, o evento é salvo vinculado a esse visitante sem duplicá-lo.
- [x] Ao registrar um evento via `POST /api/monitoring-events` para um visitante ainda não registrado, o visitante é criado automaticamente e vinculado ao evento na mesma transação.
- [x] Erros de validação de evento ou visitante retornam HTTP `400` com `ErrorResponse`.
- [x] Endpoints e DTOs estão documentados no Swagger/OpenAPI.
- [x] `./mvnw clean compile` e `./mvnw test` executam com sucesso.
