# Tarefas - Configuração de CORS no Spring Security

- [x] Definir propriedades de configuração de CORS em `application.properties` e documentar exemplos em `.env.example`.
- [x] Configurar `CorsConfigurationSource` e habilitar `.cors(...)` em `SecurityConfig`.
- [x] Adicionar testes automatizados cobrindo preflight `OPTIONS`, `POST /api/monitoring-events` com origem permitida e rejeição de origem não permitida.
- [x] Executar as validações aplicáveis (`./mvnw clean compile` e `./mvnw test`).
- [x] Revisar todos os critérios de aceite em `spec.md`.

## Validação

- `.\mvnw.cmd test -Dtest=SecurityConfigTest`: **BUILD SUCCESS** — compilação de 47 arquivos de produção e 20 de teste concluída e **11/11 testes passaram** (0 falhas, 0 erros), cobrindo preflight `OPTIONS`, `POST /api/monitoring-events` com origem permitida e rejeição (`403`) para origem não permitida.
