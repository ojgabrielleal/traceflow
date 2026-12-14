# Spec - SDK JavaScript de monitoramento

## Objetivo

Criar a estrutura inicial do SDK JavaScript do TraceFlow em uma pasta `sdk/` na raiz do projeto, contendo o arquivo JavaScript responsável por coletar informações do visitante/sessão, monitorar eventos no navegador e enviá-los à API do backend (`POST /api/monitoring-events`).

## Contexto

O backend do TraceFlow já expõe o endpoint `POST /api/monitoring-events` para registrar eventos de monitoramento e cadastrar automaticamente o dispositivo visitante via `visitorDevice`. Atualmente, o projeto não possui um script cliente em JavaScript para ser embarcado em aplicações web e realizar a captura e o envio desses eventos de forma padronizada.

## Requisitos

### Estrutura do SDK

- Criar a pasta `sdk/` na raiz do projeto.
- Criar o arquivo JavaScript principal do SDK dentro de `sdk/` (ex.: `sdk/traceflow-sdk.js`).
- Atualizar `docs/project-structure.md` para refletir a inclusão da pasta `sdk/` na estrutura do projeto.

### Inicialização e configuração

- Permitir inicializar o SDK com configuração explícita (no mínimo a URL base da API ou endpoint de envio de eventos).
- Permitir configurar opções básicas como envio automático de `page_view`, `userId` opcional e modo de debug (log de erros/envios no console sem quebrar a aplicação hospedeira).
- Expor uma interface pública clara (ex.: `init`, `track`, `identify` ou API equivalente em objeto global/módulo) para uso por páginas web.

### Identificação de dispositivo e sessão

- Gerar e persistir um `deviceToken` único por dispositivo no navegador (via `localStorage`, com fallback seguro caso o storage não esteja disponível).
- Gerar e manter um `sessionId` por sessão de navegação (via `sessionStorage`, com fallback em memória).
- Coletar metadados do dispositivo compatíveis com `VisitorDeviceRequest`: `deviceToken`, `userAgent`, `language`, `timezone`, `screenResolution` e `userId` (quando informado).

### Monitoramento e envio de dados

- Capturar eventos automáticos básicos de monitoramento (como visualização de página `page_view` e navegação/encerramento de página quando aplicável).
- Disponibilizar método para envio de eventos customizados (`eventType` + `requestData` opcional).
- Montar o payload compatível com `MonitoringEventRequest` (`visitorDevice`, `sessionId`, `eventType`, `pageUrl`, `referrer`, `requestData`, `occurredAt` em ISO-8601).
- Enviar os eventos via `POST /api/monitoring-events` usando `fetch` (com `Content-Type: application/json`) e suporte a `navigator.sendBeacon` quando apropriado para eventos de saída de página.
- Garantir que falhas de rede ou respostas de erro da API sejam tratadas de forma silenciosa/resiliente, sem lançar exceções não tratadas que impactem a aplicação hospedeira.

## Regras

- O SDK deve ser escrito em JavaScript puro (vanilla JS), sem dependências externas obrigatórias nem etapa de build/bundler neste primeiro momento.
- O payload enviado deve respeitar exatamente o contrato de `MonitoringEventRequest` e `VisitorDeviceRequest` do backend.
- Não alterar endpoints, DTOs ou regras do backend nesta spec, salvo se explicitamente necessário em outra demanda.
- Não armazenar dados sensíveis desnecessários no `localStorage` ou `sessionStorage`.
- Seguir as regras do projeto em `AGENTS.md`, incluindo a atualização de `docs/project-structure.md` ao adicionar a nova pasta `sdk/`.

## Fora do escopo

- Empacotamento/publicação no npm, minificação ou pipeline de build (Webpack, Vite, Rollup, TypeScript).
- Configuração de CORS, autenticação de API Key ou alterações no backend Java/Spring Boot.
- Heatmaps, session replay, captura automática de cliques em elementos específicos, formulários ou erros globais avançados (`window.onerror` / `unhandledrejection`), salvo se definidos posteriormente.
- Fingerprinting avançado de hardware/canvas e geolocalização via GPS do navegador.

## Critérios de aceite

- [x] A pasta `sdk/` existe na raiz do projeto contendo o arquivo JavaScript principal do SDK.
- [x] O SDK permite inicialização configurável com a URL da API e expõe método para envio manual de eventos.
- [x] O SDK gera e persiste `deviceToken` e `sessionId` com fallback seguro quando `localStorage`/`sessionStorage` não estiverem disponíveis.
- [x] O SDK coleta os dados do dispositivo e monta payloads compatíveis com `MonitoringEventRequest` e `VisitorDeviceRequest` para `POST /api/monitoring-events`.
- [x] O SDK registra automaticamente `page_view` ao inicializar (quando habilitado) e realiza o envio via HTTP sem quebrar a página hospedeira em caso de falha de rede.
- [x] `docs/project-structure.md` está atualizado contemplando a pasta `sdk/`.
