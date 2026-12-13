# Tarefas - Configuração inicial do Spring Security

- [x] Adicionar `spring-boot-starter-security` e `spring-boot-starter-security-test` ao `pom.xml`.
- [x] Criar `SecurityConfig` em `src/main/java/com/traceflow/traceflow/config/SecurityConfig.java` com `@Configuration`, `@EnableWebSecurity`, `SecurityFilterChain` e `PasswordEncoder` (`BCryptPasswordEncoder`).
- [x] Criar testes unitários/WebMvc para validar a configuração de segurança e garantir compatibilidade com os testes existentes.
- [x] Executar `./mvnw clean compile` e `./mvnw test`.
- [x] Revisar critérios de aceite em `spec.md` e registrar resultados em `## Validação`.

## Validação

- `.\mvnw.cmd clean compile`: **sucesso** (`BUILD SUCCESS`, 34 arquivos compilados).
- `.\mvnw.cmd test -Dtest=SecurityConfigTest`: **sucesso** (`Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`).
- `.\mvnw.cmd test`: **falha preexistente de ambiente** nos testes que usam Mockito (`Errors: 64` por `IllegalStateException: Could not initialize plugin: interface org.mockito.plugins.MockMaker`), causada pelo caminho do repositório Maven conter caractere acentuado (`C:\Users\Joo\.m2\repository\net\bytebuddy\byte-buddy-agent\1.18.17\byte-buddy-agent-1.18.17.jar`) no self-attach do ByteBuddy em Java 25.
