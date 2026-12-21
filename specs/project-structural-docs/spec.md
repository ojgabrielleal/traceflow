# Spec - Documentação Estrutural do Projeto

## Objetivo

Estruturar e escrever a documentação técnica de referência do **traceflow** dentro de `docs/`, em formato claro e navegável (inspirado em documentações como Spring Boot e Immer), cobrindo arquitetura, módulos (backend, frontend e SDK), fluxos principais, configuração de ambiente e contratos da API.

## Contexto

O projeto já possui a pasta `docs/` com arquivos pontuais (`code-standards.md`, `database-schema.dbml`, `project-structure.md` e `traceflow-logo.svg`), mas ainda não conta com uma documentação estrutural completa que apresente uma visão unificada do sistema, explique como as partes se conectam e sirva como guia de consulta rápida para quem desenvolve ou integra com o projeto.

## Requisitos

### Índice e navegação em `docs/`

- Criar `docs/README.md` como porta de entrada da documentação, com visão geral do **traceflow**, logotipo existente (`traceflow-logo.svg`) e links organizados para todas as seções.
- Preservar os arquivos existentes na raiz de `docs/` (`code-standards.md`, `database-schema.dbml`, `project-structure.md`, `traceflow-logo.svg`) para não quebrar referências em `AGENTS.md` e no restante do repositório.

### Arquitetura e visão geral (`docs/architecture/`)

- Documentar a visão geral da arquitetura (backend Spring Boot, PostgreSQL, Redis, frontend React e SDK JavaScript) com diagrama Mermaid de alto nível.
- Documentar o fluxo principal de dados e eventos (do SDK até a ingestão, persistência e visualização no painel).
- Documentar a organização em camadas do backend e as responsabilidades de cada camada, com links para os arquivos existentes.

### Guias práticos (`docs/guides/`)

- Criar guia de início rápido (*Getting Started*) cobrindo pré-requisitos, variáveis de ambiente (`.env` / `.env.example`), execução com Docker Compose e inicialização local de backend e frontend.
- Documentar comandos úteis de compilação, testes e migrations.

### API e integrações (`docs/api/` e `docs/sdk/`)

- Criar visão geral da API em `docs/api/` (autenticação JWT, padrão de respostas e erros, paginação/filtros e link para Swagger/OpenAPI).
- Criar documentação do SDK em `docs/sdk/` explicando instalação/inclusão, configuração inicial e envio de eventos de monitoramento.

### Frontend (`docs/frontend/`)

- Documentar a estrutura do `frontend/` (stack principal, rotas, comunicação com a API e organização de componentes).

## Regras

- Toda a documentação deve ser escrita em português e em Markdown compatível com GitHub (incluindo diagramas Mermaid válidos quando utilizados).
- Manter referências e exemplos fiéis ao código, `compose.yaml`, `.env.example` e `docs/project-structure.md` atuais, sem inventar endpoints, variáveis ou comportamentos inexistentes.
- Não alterar código de produção, dependências, versões ou arquivos fora do escopo de documentação (`docs/` e eventual referência em `docs/project-structure.md` se a estrutura de `docs/` for detalhada lá).
- Não expor segredos reais em exemplos; usar apenas placeholders ou o que já existe em `.env.example`.

## Fora do escopo

- Criação de site estático com gerador externo (Docusaurus, VitePress, MkDocs, etc.).
- Documentação detalhada endpoint por endpoint (já coberta pelo Swagger/OpenAPI).
- Alteração de código Java, TypeScript, JavaScript ou migrations de banco de dados.
- Tradução da documentação para outros idiomas.

## Critérios de aceite

- [x] `docs/README.md` existe, exibe uma introdução clara ao projeto e aponta para todas as seções existentes e criadas sem links quebrados.
- [x] Os arquivos originais de `docs/` permanecem intactos na raiz da pasta.
- [x] `docs/architecture/` contém a visão geral da arquitetura, camadas do backend e fluxo de dados/eventos com pelo menos um diagrama Mermaid.
- [x] `docs/guides/` contém guia de setup local e execução do ambiente coerente com `compose.yaml` e `.env.example`.
- [x] `docs/api/`, `docs/sdk/` e `docs/frontend/` cobrem os conceitos estruturais essenciais de cada frente sem duplicar o Swagger.
- [x] Nenhum arquivo de código de produção, teste ou configuração de build foi alterado.
