# Tarefas - Liberação de acesso público ao envio de eventos de monitoramento

- [x] Atualizar `SecurityConfig` para liberar `HttpMethod.POST` em `/api/monitoring-events` com `permitAll()`, mantendo `GET /api/monitoring-events` autenticado.
- [x] Atualizar/adicionar testes de segurança validando acesso anônimo permitido em `POST /api/monitoring-events` e acesso negado sem token em `GET /api/monitoring-events`.
- [x] Executar as validações aplicáveis (`./mvnw clean compile` e `./mvnw test`).
- [x] Revisar todos os critérios de aceite em `spec.md`.

## Validação

- `.\mvnw.cmd clean test`: compilação de 47 arquivos de produção e 20 arquivos de teste concluída com sucesso.
- `SecurityConfigTest`: **8/8 testes passaram** (0 falhas, 0 erros), validando `POST /api/monitoring-events` público, `GET /api/monitoring-events` bloqueado sem token e demais rotas preservadas.
- Limitação preexistente do ambiente: 64 testes baseados em Mockito em outras classes falharam com `IllegalState: Could not initialize plugin: interface org.mockito.plugins.MockMaker` devido ao runtime Java 25 (`25.0.5.1`) neste ambiente (sem relação com as alterações desta spec).
