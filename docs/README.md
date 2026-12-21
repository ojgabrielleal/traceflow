<p align="center">
  <img src="./traceflow-logo.svg" alt="traceflow" width="120" />
</p>

# Documentação do traceflow

Bem-vindo à documentação técnica do **traceflow** — uma plataforma de monitoramento de eventos, dispositivos visitantes e ações de usuário, composta por API REST em Java/Spring Boot, banco PostgreSQL, cache Redis, painel web em React e SDK JavaScript.

## Navegação rápida

### Começando
- [Guia de Início Rápido](./guides/getting-started.md) — pré-requisitos, variáveis de ambiente, Docker Compose e comandos de build/testes.

### Arquitetura e estrutura
- [Visão Geral da Arquitetura](./architecture/overview.md) — componentes, fluxo de eventos e camadas do backend.
- [Estrutura do Projeto](./project-structure.md) — mapa de diretórios e responsabilidades.
- [Padrões de Código](./code-standards.md) — convenções e boas práticas do backend.
- [Schema do Banco de Dados](./database-schema.dbml) — modelagem DBML sincronizada com as migrations Flyway.

### Módulos e referência
- [Visão Geral da API](./api/overview.md) — autenticação JWT, API Keys, erros, paginação e Swagger/OpenAPI.
- [SDK JavaScript](./sdk/overview.md) — inclusão, configuração e coleta de eventos no navegador.
- [Frontend (Dashboard)](./frontend/overview.md) — stack, rotas, features e integração com a API.

## Stack principal

| Camada | Tecnologias |
| --- | --- |
| **Backend** | Java 21, Spring Boot 4.2.0 (WebMVC, Data JPA, Data Redis, Actuator), Lombok, Springdoc OpenAPI |
| **Persistência e cache** | PostgreSQL 17, Flyway, Redis 7 |
| **Frontend** | React 19, TypeScript, Vite 6, TanStack (Router, Query, Table), Tailwind CSS 4, Chart.js |
| **SDK** | JavaScript vanilla (`sdk/traceflow-sdk.js`) |
| **Testes** | JUnit 5, Mockito, `@WebMvcTest`, `@DataJpaTest` |
