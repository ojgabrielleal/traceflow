# Visão Geral da Arquitetura

O **traceflow** é dividido em três frentes principais — **backend**, **frontend** e **SDK** — apoiadas por **PostgreSQL** (persistência relacional) e **Redis** (cache e controle de taxa/tokens).

## Diagrama de componentes

```mermaid
flowchart LR
    SDK["SDK JavaScript (sdk/traceflow-sdk.js)"]
    WEB["Frontend React (frontend/)"]
    API["Backend Spring Boot (src/)"]
    PG[("PostgreSQL 17")]
    REDIS[("Redis 7")]

    SDK -->|"X-API-Key + eventos"| API
    WEB -->|"JWT (Bearer)"| API
    API --> PG
    API --> REDIS
```

## Fluxo principal de eventos

1. Uma aplicação cliente carrega o `sdk/traceflow-sdk.js` configurado com `endpoint` e `apiKey`.
2. O SDK gera ou recupera `traceflow_device_token` e `traceflow_session_id` no navegador.
3. O SDK envia eventos (como visualização e saída de página ou ações monitoradas) para `/api/monitoring-events` e consulta ações monitoradas em `/api/monitored-actions/sdk`.
4. O backend valida a chave de API (`X-API-Key`) e aplica rate limit apoiado pelo Redis.
5. Os eventos, dispositivos e ações são persistidos no PostgreSQL via Spring Data JPA e exibidos no painel React.

## Camadas do backend

O backend segue separação explícita de responsabilidades dentro de `src/main/java/com/traceflow/traceflow/`:

| Camada | Pacote | Responsabilidade |
| --- | --- | --- |
| **Configuração** | `config/` | Segurança, JWT, CORS e documentação OpenAPI/Swagger. |
| **Controllers** | `controller/` | Endpoints REST finos, validação de entrada e contratos HTTP. |
| **DTOs** | `dto/` | Contratos explícitos de entrada, saída e erro (`records`). |
| **Mappers** | `mapper/` | Conversão entre entidades JPA e DTOs. |
| **Services** | `service/` | Regras de negócio, integrações Redis (`service/redis/`) e validações (`service/validations/`). |
| **Repositórios** | `repository/` | Acesso a dados com Spring Data JPA. |
| **Entidades** | `entity/` | Modelo de domínio JPA e enums. |
| **Exceções** | `exception/` | Exceções de domínio e `GlobalExceptionHandler`. |
| **Seeders** | `seed/` | Carga idempotente de dados por ambiente. |

Consulte também:
- [Estrutura do Projeto](../project-structure.md)
- [Padrões de Código](../code-standards.md)
- [Schema do Banco de Dados](../database-schema.dbml)
