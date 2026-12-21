# Spec - Página de script de incorporação no menu

## Objetivo

Adicionar um item no menu lateral do dashboard que leve a uma página dedicada ("Incorporar" / "Instalação") exibindo o snippet `<script>` do SDK de monitoramento do **traceflow** pronto para copiar e colar em páginas externas.

## Contexto

O projeto já possui o backend de ingestão de eventos de monitoramento e o dashboard frontend (`frontend/src/routes/_dashboard.tsx`) com navegação para Analytics, Eventos, Visitantes e Usuários. No entanto, não há um local na interface onde o usuário possa visualizar e copiar rapidamente o código de incorporação (tag `<script>`) que deve ser inserido no `<head>` ou `<body>` do site monitorado.

## Requisitos

### Menu lateral e rota

- Adicionar um novo item no menu de navegação em `frontend/src/routes/_dashboard.tsx` (ex.: `Incorporar` ou `Script de Instalação`), com ícone coerente com o restante da sidebar.
- Criar a nova rota autenticada no dashboard (ex.: `frontend/src/routes/_dashboard.embed.tsx`) acessível pelo item do menu.
- Manter o layout, tema (claro/escuro) e responsividade consistentes com as demais páginas do dashboard.

### Exibição e cópia do snippet

- Exibir o bloco de código HTML com a tag `<script>` do SDK de monitoramento apontando para a URL configurada da aplicação/API.
- Incluir botão **Copiar código** com feedback visual de confirmação (ex.: alterado para "Copiado!" por alguns segundos).
- Exibir instruções curtas e objetivas de instalação (ex.: colar o trecho antes de `</head>` ou no final do `<body>` da página que será monitorada).
- Permitir que o usuário copie o snippet mesmo sem precisar editar código manualmente.

### Configuração

- Utilizar a URL base da API/SDK a partir da configuração já usada no frontend (ex.: `VITE_API_URL` ou origem padrão), evitando valores hardcoded rígidos.
- Quando houver chave de API (`X-API-Key`) ou parâmetros opcionais do snippet, exibir um placeholder claro (ex.: `SUA_API_KEY`) sem expor segredos reais do servidor no bundle do frontend.

## Regras

- Não expor chaves privadas ou segredos do `.env` do backend no código do frontend.
- Não alterar endpoints do backend nem o schema do banco de dados.
- Não adicionar novas dependências sem autorização.
- Seguir os padrões visuais e de componentes já existentes em `frontend/src/components/ui/`.

## Fora do escopo

- Gerenciamento/geração dinâmica de API keys no backend.
- Validação automática em tempo real se o script foi instalado em um domínio externo.
- Alterações no SDK de monitoramento ou na lógica de ingestão de eventos.

## Critérios de aceite

- [x] Existe um novo item no menu lateral do dashboard que navega para a página de script de incorporação.
- [x] A página exibe o snippet `<script>` formatado em bloco de código legível no tema claro e escuro.
- [x] O botão "Copiar" copia o snippet completo para a área de transferência e exibe feedback visual ao usuário.
- [x] A página apresenta instruções breves de onde colar o script na página monitorada.
- [x] Nenhum segredo real do backend é exposto no frontend.
- [x] O build do frontend (`npm run build` em `frontend/`) executa sem erros.
