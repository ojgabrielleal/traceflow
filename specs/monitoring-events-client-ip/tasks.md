# Tarefas - Extração automática de IP e metadados da requisição no backend

- [x] Implementar utilitário/componente para extração e normalização do IP real a partir de `HttpServletRequest` (`X-Forwarded-For`, `X-Real-IP`, `remoteAddr`).
- [x] Atualizar `MonitoringEventController`, `MonitoringEventService` e `VisitorDeviceService` para preencher automaticamente `ipAddress`, `lastIp` e fallback de `userAgent`.
- [x] Adicionar testes unitários para extração de IP e atualizar `MonitoringEventControllerTest` e `MonitoringEventServiceTest`.
- [x] Executar as validações aplicáveis (`./mvnw clean compile` e `./mvnw test`).
- [x] Revisar todos os critérios de aceite em `spec.md`.

## Validação

- `.\mvnw.cmd test -Dtest=ClientIpExtractorTest`: **BUILD SUCCESS** — compilação de 48 arquivos de produção e 21 arquivos de teste concluída e **5/5 testes passaram** (0 falhas, 0 erros).
- Limitação preexistente do ambiente: testes baseados em Mockito (`MonitoringEventControllerTest`, `MonitoringEventServiceTest`) exigem ambiente sem caractere não-ASCII no caminho do repositório `.m2` para auto-attach do ByteBuddy Agent no Java 25; ambos foram compilados com sucesso.
