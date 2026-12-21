# Spec - Ações monitoradas pelo painel

## Objetivo

Permitir que usuários configurem e gerenciem, diretamente pelo painel web do TraceFlow, ações e elementos a serem monitorados (como cliques em um botão específico), para que o SDK passe a capturá-los automaticamente sem exigir alterações manuais no script instalado no site monitorado.

## Contexto

Atualmente, o projeto possui o painel frontend (`frontend/`), a API backend em Spring Boot (`src/`) com suporte a API keys (`ApiKeyController`) e ingestão de eventos (`MonitoringEventController`), e o SDK JavaScript (`sdk/traceflow-sdk.js`). Quando é necessário monitorar um novo elemento (por exemplo, um botão específico), a configuração precisa ser feita diretamente no código/script do site hospedeiro. Centralizar essa definição no painel permite autonomia operacional e reduz a necessidade de novos deploys nos sites monitorados.

## Requisitos

### Backend — modelo e persistência

- Criar migration Flyway e entidade JPA para armazenar ações monitoradas vinculadas a uma API key.
- Cada ação monitorada deve possuir ao menos: identificador, API key associada, nome legível da ação, tipo de gatilho (ex.: `click`), seletor do elemento (ex.: seletor CSS como `#btn-comprar` ou `[data-tf="cta"]`), filtro opcional de página/caminho (`urlPattern`), flag `active` e timestamps de criação e atualização.
- Atualizar `docs/database-schema.dbml` com a nova tabela e relacionamento.

### Backend — API do painel

- Disponibilizar endpoints REST autenticados para listar (com filtro por API key e paginação), criar, atualizar, ativar/desativar e excluir ações monitoradas.
- Validar campos obrigatórios, formato básico do seletor e existência/propriedade da API key associada.
- Documentar os novos endpoints no OpenAPI/Swagger seguindo os padrões do projeto.

### Backend — API de configuração para o SDK

- Disponibilizar endpoint de leitura das ações monitoradas **ativas** para a API key informada, para consumo pelo `sdk/traceflow-sdk.js`.
- Retornar apenas os dados necessários para execução no navegador (identificador, nome da ação, tipo de gatilho, seletor e filtro opcional de página), sem expor informações internas.
- Tratar adequadamente requisições com API key ausente ou inválida.

### SDK (`sdk/traceflow-sdk.js`)

- Buscar automaticamente as ações monitoradas ativas configuradas no painel durante a inicialização do SDK.
- Aplicar listeners (preferencialmente via delegação de eventos) para detectar o disparo das ações configuradas, incluindo elementos adicionados dinamicamente ao DOM.
- Respeitar o filtro opcional de página/caminho (`urlPattern`) quando definido.
- Ao disparar uma ação configurada, enviar o evento para o endpoint de ingestão existente, identificando a ação monitorada correspondente.
- Falhas ou indisponibilidade ao carregar as ações remotas não devem gerar erros não tratados nem interromper o funcionamento do site hospedeiro ou o envio dos demais eventos do SDK.

### Frontend (`frontend/`)

- Adicionar nova funcionalidade/rota no painel (ex.: "Ações monitoradas") seguindo a organização de `frontend/src/features/`.
- Exibir listagem das ações configuradas com nome, tipo de gatilho, seletor, página (quando informada), status (ativa/inativa) e ações de editar, ativar/desativar e excluir.
- Disponibilizar formulário para criar e editar ações monitoradas associadas a uma API key, com validação básica de campos.
- Tratar estados de carregamento, lista vazia e erro de forma consistente com o restante do painel.

## Regras

- Não expor entidades JPA diretamente na API; utilizar DTOs e mappers conforme `docs/code-standards.md`.
- Não quebrar a compatibilidade com a integração atual do `sdk/traceflow-sdk.js` e da ingestão de eventos.
- Garantir que apenas ações com `active = true` sejam retornadas e monitoradas pelo SDK.
- Não permitir que a exclusão ou erro de carregamento de uma ação monitorada afete o site do cliente.

## Fora do escopo

- Seletor visual/overlay interativo rodando dentro do site do cliente (point-and-click no DOM externo).
- Disparo de ações arbitrárias ou execução remota de código JavaScript customizado no navegador do visitante.
- Alterações no modelo de autenticação JWT ou permissões avançadas por perfil (RBAC).
- Automação de testes E2E no navegador.

## Critérios de aceite

- [x] Migration Flyway criada, aplicada corretamente e refletida em `docs/database-schema.dbml`.
- [x] É possível criar, listar, editar, ativar/desativar e excluir ações monitoradas via API autenticada.
- [x] O endpoint de configuração do SDK retorna apenas as ações ativas da API key informada.
- [x] O `sdk/traceflow-sdk.js` carrega as ações ativas na inicialização e dispara um evento de monitoramento quando o elemento configurado é acionado (ex.: clique em botão).
- [x] Alterar ou desativar uma ação no painel reflete no comportamento do SDK após nova carga da página, sem alteração no código do site hospedeiro.
- [x] O painel web exibe a interface de gerenciamento de ações monitoradas com estados de carregamento, vazio e erro.
- [x] Falha ao buscar ações remotas no SDK não impede o carregamento do site nem os demais eventos do SDK.
- [x] Testes automatizados do backend e validação de build passam sem erros.
