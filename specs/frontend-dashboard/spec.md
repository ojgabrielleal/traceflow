# Spec - Frontend Dashboard

## Objetivo

Definir o planejamento e a arquitetura da interface web do **traceflow** na pasta `/frontend`, utilizando **React** e o ecossistema **TanStack** (Router, Query e Table), inspirada em dashboards modernos de analytics e monitoramento como **Plausible**, **Umami**, **PostHog** e **Sentry**.

## Contexto

O backend do **traceflow** já expõe APIs de autenticação (JWT), gerenciamento de usuários, ingestão de eventos de monitoramento e consulta de dispositivos visitantes/analytics. A pasta `/frontend` já existe, porém está vazia. Precisamos de uma interface limpa, responsiva, orientada a dados e com navegação tipada que permita visualizar métricas, inspecionar eventos e administrar usuários de forma intuitiva.

### Referências de interface pesquisadas

- **Plausible & Umami**: abordagem *summary-first* com linha superior de KPIs (com variação percentual), gráfico temporal principal dominante e tabelas com barras de progresso horizontais sutis para leitura rápida.
- **PostHog**: navegação orientada à intenção (Visão Geral, Eventos, Visitantes/Dispositivos, Usuários) e cards modulares com baixo ruído visual.
- **Sentry**: layout de triagem contextual para inspeção detalhada (ex.: painel lateral/split-pane para detalhes de eventos e dispositivos) e paleta de alto contraste com suporte a modo escuro.

## Requisitos

### Stack e estrutura base (`/frontend`)

- Configurar aplicação **React + TypeScript + Vite** em `frontend/`.
- Utilizar **Tailwind CSS + shadcn/ui** para estilização e componentes de interface.
- Utilizar **Chart.js** (ex.: com `react-chartjs-2`) para gráficos e séries temporais.
- Utilizar **TanStack Router** (file-based routing, rotas tipadas e pathless layout route `_dashboard.tsx` para shell persistente).
- Utilizar **TanStack Query** para gerenciamento de estado de servidor, cache, invalidação e estados de loading/erro.
- Utilizar **TanStack Table** para listagens paginadas, ordenáveis e filtráveis, com estado sincronizado via query params da URL (`validateSearch`).
- Organizar o código por domínio (`src/features/`, `src/routes/`, `src/components/`, `src/lib/`).

### Autenticação e layout principal

- Tela de login integrada à API de autenticação JWT do backend.
- Proteção de rotas privadas com redirecionamento automático para `/login` quando não autenticado.
- Shell persistente (`_dashboard.tsx`) contendo sidebar de navegação, header com breadcrumb/título, seletor de período global e menu do usuário autenticado.
- Suporte a tema claro/escuro com estética minimalista e bordas sutis.

### Visão Geral (Analytics)

- Linha superior de cards de KPI com principais métricas (ex.: total de eventos, visitantes/dispositivos únicos, eventos recentes) e indicador de tendência.
- Gráfico principal de série temporal responsivo ao período selecionado.
- Tabelas compactas estilo Plausible/Umami com barras proporcionais horizontais para principais eventos, páginas/rotas ou dispositivos.

### Eventos de Monitoramento e Visitantes/Dispositivos

- Listagem paginada e filtrável de eventos usando **TanStack Table** + busca/filtros refletidos na URL.
- Painel de detalhes (drawer/split-pane estilo Sentry) ao selecionar um evento para inspecionar payload, IP/origem e metadados.
- Tela de listagem de dispositivos/visitantes com filtros e visão detalhada das métricas associadas.

### Gerenciamento de Usuários

- Listagem paginada de usuários com **TanStack Table**, busca e filtros via URL.
- Formulários para criação, edição e atualização de senha/dados de usuário com validação e feedback visual de sucesso/erro.

## Regras

- Todas as mudanças de frontend devem ficar restritas à pasta `frontend/` (salvo documentação quando explicitamente atualizada).
- Não alterar endpoints, regras de negócio ou dependências do backend neste escopo.
- Manter URLs de configuração da API em variáveis de ambiente (`.env` e `.env.example` no frontend).
- Seguir os padrões de código e estrutura do projeto (`docs/code-standards.md` e `docs/project-structure.md` ao atualizar a estrutura).
- Não criar commits automaticamente.

## Fora do escopo

- Alterações no backend Spring Boot, migrations ou banco de dados.
- Implementação de alertas em tempo real via WebSocket/SSE.
- Customização avançada de dashboards drag-and-drop pelo usuário.
- Internacionalização (i18n) multi-idioma (iniciar apenas em português).

## Critérios de aceite

- [x] Projeto React + TypeScript + Vite configurado e executando em `frontend/` sem erros de build ou lint.
- [x] TanStack Router, TanStack Query e TanStack Table integrados com rotas tipadas e filtros/paginação sincronizados na URL.
- [x] Fluxo de login/logout funcionando contra a API JWT com proteção de rotas privadas.
- [x] Layout principal (`_dashboard`) com sidebar, header, controle global de período e alternância de tema claro/escuro.
- [x] Telas de Visão Geral (KPIs + gráfico temporal), Eventos (tabela + detalhes), Visitantes/Dispositivos e Usuários implementadas e responsivas.
- [x] Estados de carregamento, vazio e erro tratados de forma clara em todas as telas que consomem API.
- [x] `.env.example` criado em `frontend/` documentando a variável da URL base da API.
