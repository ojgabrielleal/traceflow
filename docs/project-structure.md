# Estrutura do projeto

## Visão geral

```text
traceflow/
├── .agents/                    # skills do agente (new-spec, run-spec, new-migration)
├── docs/                       # padrões de código, estrutura e schema DBML
├── frontend/                   # interface web em React, TypeScript, Vite, TanStack, shadcn/ui e Chart.js
├── sdk/                        # SDK JavaScript de monitoramento e envio de eventos
├── specs/                      # template e specs numeradas
└── src/
    ├── main/
    │   ├── java/com/traceflow/traceflow/
    │   │   ├── config/         # configurações (OpenAPI, Security, JWT)
    │   │   ├── controller/     # controllers REST finos
    │   │   ├── dto/            # records/DTOs de entrada, saída e erro
    │   │   ├── entity/         # entidades JPA e enums
    │   │   ├── exception/      # exceções de domínio e GlobalExceptionHandler
    │   │   ├── mapper/         # conversão entre entidades e DTOs
    │   │   ├── repository/     # repositórios Spring Data JPA
    │   │   ├── seed/           # seeders idempotentes de banco por ambiente
    │   │   └── service/        # regras de negócio, interfaces (service/interfaces/), Redis (service/redis/) e validações (service/validations/)
    │   └── resources/
    │       ├── application.properties
    │       └── db/migration/   # migrations Flyway (V{N}__descricao.sql)
    └── test/java/com/traceflow/traceflow/
        └── factory/            # factories estáticas para dados de teste por domínio
```

## Camadas

- `controller/`: endpoints HTTP, validação de entrada e contratos da API (sem regra de negócio).
- `service/` e `service/validations/`: regras de negócio e validações de domínio.
- `repository/` e `entity/`: entidades JPA e persistência.
- `dto/` e `mapper/`: contratos explícitos de API (nunca expor entidades JPA diretamente).
- `exception/`: exceções de domínio e tratamento global de erros.
- `config/`: configurações de infraestrutura e documentação.

## Testes

- Testes unitários de domínio/serviço em `src/test/java/com/traceflow/traceflow/` com JUnit 5 + Mockito.
- Testes de camada web e persistência com `@WebMvcTest` e `@DataJpaTest`.

## Regras

- Respeite a separação de responsabilidades entre camadas.
- Evite pacotes vazios ou abstrações sem necessidade real.
- Mantenha `specs/_template/` sincronizado com `.agents/skills/new-spec/SKILL.md`.
