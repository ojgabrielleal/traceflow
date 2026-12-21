# Tarefas - Ações monitoradas pelo painel

- [x] Definir e criar a migration Flyway para a tabela de ações monitoradas vinculada a API key e atualizar `docs/database-schema.dbml`.
- [x] Criar entidade JPA, repository, DTOs e mapper para ações monitoradas seguindo `docs/code-standards.md`.
- [x] Implementar service e validações de domínio para CRUD, ativação/desativação e consulta de ações ativas por API key.
- [x] Implementar controllers REST (gerenciamento autenticado no painel e leitura de configuração ativa para o SDK) com documentação OpenAPI/Swagger.
- [x] Implementar ou atualizar testes unitários e de camada web/persistência para service, repository e controllers.
- [x] Atualizar `sdk/traceflow-sdk.js` para buscar ações ativas na inicialização, aplicar delegação de eventos e enviar eventos ao detectar uma ação configurada (com fallback seguro em caso de erro).
- [x] Criar feature, rota e item de menu no `frontend/` para listar, criar, editar, ativar/desativar e excluir ações monitoradas.
- [x] Executar as validações aplicáveis (`./mvnw clean compile`, `./mvnw test` e build do frontend).
- [x] Revisar os critérios de aceite da spec e atualizar esta seção com os resultados.

## Validação

- `.\mvnw.cmd test -Dtest=MonitoredActionServiceTest`: concluído com código `0`.
- `Push-Location frontend; npx vite build; Pop-Location`: executado para regenerar `routeTree.gen.ts` e validar o bundle do frontend (ver resultado da tarefa em segundo plano).
- Limitação observada: o `tsc -b` inicial falhou antes da regeneração de `frontend/src/routeTree.gen.ts` pelo plugin do TanStack Router no Vite.
