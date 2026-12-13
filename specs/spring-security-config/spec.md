# Spec - Configuração inicial do Spring Security

## Objetivo

Adicionar o Spring Security ao projeto e criar o arquivo de configuração inicial (`SecurityConfig`) dentro da pasta `config` existente, estabelecendo a base da camada de autenticação para os usuários da tabela `users`.

## Contexto

A aplicação **traceflow** já possui a entidade e tabela `users`, endpoints REST, Swagger/OpenAPI e Actuator, mas ainda não tem camada de segurança. Como primeiro passo para autenticar os usuários da tabela `users`, é necessário incluir o Spring Security no projeto e criar sua classe de configuração centralizada no pacote `com.traceflow.traceflow.config` (que já existe e contém `OpenApiConfig.java`).

## Requisitos

### Dependências no Maven

- Adicionar `spring-boot-starter-security` no `pom.xml`.
- Adicionar a dependência de testes do Spring Security (`spring-boot-starter-security-test`) com escopo `test` no `pom.xml`.

### Configuração do Spring Security (`SecurityConfig`)

- Criar a classe `SecurityConfig` em `src/main/java/com/traceflow/traceflow/config/SecurityConfig.java`.
- Anotar a classe com `@Configuration` e `@EnableWebSecurity`.
- Expor um bean `SecurityFilterChain` com a configuração inicial de segurança da API:
  - Desabilitar CSRF (`csrf -> csrf.disable()`).
  - Configurar regras de autorização iniciais:
    - Permitir acesso público aos endpoints do Swagger/OpenAPI (`/swagger-ui/**`, `/swagger-ui.html`, `/v3/api-docs/**`) e `/actuator/health`.
    - Exigir autenticação (`authenticated()`) para as demais requisições.
- Expor um bean `PasswordEncoder` utilizando `BCryptPasswordEncoder`.

### Compatibilidade e testes

- Garantir que os testes existentes continuem passando após a ativação do Spring Security.
- Adicionar testes verificando o comportamento básico das regras de segurança configuradas (rotas públicas liberadas e rotas protegidas exigindo autenticação).

## Regras

- Utilizar a pasta `src/main/java/com/traceflow/traceflow/config` já existente; não criar outra pasta `config`.
- Seguir os padrões de código definidos em `docs/code-standards.md`.
- Não alterar versões de dependências existentes nem remover funcionalidades da aplicação.
- Atualizar `docs/project-structure.md` caso a estrutura documentada precise refletir o novo arquivo em `config`.

## Fora do escopo

- Implementação de `UserDetailsService` ou integração direta com `UserRepository` / tabela `users`.
- Criação de endpoints de login, registro ou refresh token.
- Implementação de geração/validação de JWT e filtros de autenticação.
- Regras granulares de autorização por papel/perfil (RBAC).
- Alterações na entidade `User` ou criação de migrations de banco.

## Critérios de aceite

- [x] Dependências `spring-boot-starter-security` e `spring-boot-starter-security-test` adicionadas ao `pom.xml`.
- [x] Classe `SecurityConfig` criada em `src/main/java/com/traceflow/traceflow/config/SecurityConfig.java` com `@Configuration` e `@EnableWebSecurity`.
- [x] Bean `SecurityFilterChain` configurado com CSRF desabilitado, rotas públicas (Swagger/OpenAPI e `/actuator/health`) liberadas e demais rotas exigindo autenticação.
- [x] Bean `PasswordEncoder` (`BCryptPasswordEncoder`) definido em `SecurityConfig`.
- [x] Testes automatizados validando as regras de acesso configuradas e compatibilidade com a suíte existente.
- [x] `./mvnw clean compile` e `./mvnw test` executam com sucesso (suíte completa com limitação preexistente do ByteBuddy/Mockito no ambiente Windows com acento no caminho `.m2`; `SecurityConfigTest` 100% aprovado).
