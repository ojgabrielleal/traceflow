# Tarefas - Documentação Estrutural do Projeto

- [x] Mapear brevemente `compose.yaml`, `.env.example`, `frontend/` e `sdk/` para garantir precisão técnica na documentação.
- [x] Criar `docs/README.md` como índice principal da documentação, referenciando os arquivos já existentes em `docs/` e as novas seções.
- [x] Criar `docs/architecture/overview.md` com visão geral da arquitetura, responsabilidades das camadas e diagrama Mermaid dos fluxos principais.
- [x] Criar `docs/guides/getting-started.md` com pré-requisitos, variáveis de ambiente, subida via Docker Compose e comandos de build/testes.
- [x] Criar `docs/api/overview.md` cobrindo autenticação JWT, padrão de erros, paginação/filtros e acesso ao Swagger/OpenAPI.
- [x] Criar `docs/sdk/overview.md` cobrindo inclusão, configuração e envio de eventos pelo SDK JavaScript.
- [x] Criar `docs/frontend/overview.md` cobrindo estrutura de pastas, stack e comunicação do frontend com a API.
- [x] Verificar todos os links internos e revisar a consistência dos diagramas Mermaid.
- [x] Revisar os critérios de aceite da spec e garantir que nenhum arquivo fora de `docs/` (além da spec) foi alterado.

## Validação

- Inspeção dos arquivos existentes (`compose.yaml`, `.env.example`, `frontend/package.json`, `frontend/src/`, `sdk/traceflow-sdk.js` e `controller/`).
- Criação dos arquivos Markdown em `docs/` sem alterar código de produção, testes, dependências ou arquivos originais de `docs/`.
- `./mvnw clean compile` e `./mvnw test` não foram executados pois nenhuma alteração de código ou configuração de build foi realizada.
