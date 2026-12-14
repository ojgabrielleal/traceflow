# Spec - Serviço de JWT

## Objetivo

Implementar a camada de geração e validação de tokens JWT (access token e refresh token) no backend do **traceflow**, disponibilizando uma classe dedicada com os métodos `generateAccessToken`, `generateRefreshToken`, `validateAccessToken` e `validateRefreshToken`.

## Contexto

O projeto já possui `spring-boot-starter-security` e `SecurityConfig` configurados, mas ainda não conta com dependência nem serviço para emissão e validação de tokens JWT. Para viabilizar o futuro fluxo de autenticação e renovação de sessão da API, é necessário criar primeiro o componente responsável por gerar e validar `access token` e `refresh token` de forma segura, configurável via variáveis de ambiente e coberta por testes unitários.

## Requisitos

### Dependência e configuração de JWT

- Adicionar ao `pom.xml` a dependência da biblioteca JWT escolhida para assinatura e validação de tokens (ex.: `io.jsonwebtoken:jjwt-*` ou `com.auth0:java-jwt`).
- Externalizar as configurações de JWT em `src/main/resources/application.properties`, lendo valores de variáveis de ambiente com suporte ao `.env`:
  - chave secreta para assinatura de access token (ou chave secreta configurável por tipo de token);
  - chave secreta para assinatura de refresh token (ou distinção explícita por claim de tipo + chave);
  - tempo de expiração do access token (padrão: 5 minutos / `300000` ms);
  - tempo de expiração do refresh token (padrão: 1 semana / `604800000` ms);
  - emissor (`issuer`), quando aplicável.
- Adicionar exemplos das novas variáveis de ambiente em `.env.example`, mantendo segredos reais apenas em `.env`.

### Serviço de JWT (`JwtService`)

- Criar uma classe de serviço gerenciada pelo Spring (ex.: `JwtService` em `com.traceflow.traceflow.service` ou `com.traceflow.traceflow.security`) contendo os quatro métodos obrigatórios:
  - `generateAccessToken(...)`: gera um JWT assinado do tipo access token para o usuário/sujeito informado, com data de emissão (`iat`), data de expiração (`exp`) configurada para access token e identificação do tipo de token.
  - `generateRefreshToken(...)`: gera um JWT assinado do tipo refresh token para o usuário/sujeito informado, com data de emissão (`iat`), data de expiração (`exp`) configurada para refresh token e identificação do tipo de token.
  - `validateAccessToken(String token)`: valida assinatura, integridade, expiração e garante que o token é efetivamente um access token (rejeitando refresh tokens, tokens expirados, malformados ou com assinatura inválida).
  - `validateRefreshToken(String token)`: valida assinatura, integridade, expiração e garante que o token é efetivamente um refresh token (rejeitando access tokens, tokens expirados, malformados ou com assinatura inválida).

### Tratamento de tokens inválidos e separação de tipos

- Um access token não deve ser aceito por `validateRefreshToken`, e um refresh token não deve ser aceito por `validateAccessToken`.
- Tokens nulos, vazios, malformados, expirados ou assinados com chave incorreta devem ser rejeitados de forma previsível e consistente.

### Testes unitários

- Criar testes unitários cobrindo:
  - geração e validação bem-sucedida de access token;
  - geração e validação bem-sucedida de refresh token;
  - rejeição de token expirado (access e refresh);
  - rejeição de token adulterado, malformado ou com assinatura inválida;
  - rejeição cruzada (refresh token passado para `validateAccessToken` e access token passado para `validateRefreshToken`).

## Regras

- Não armazenar segredos reais no código-fonte nem em `application.properties` ou `.env.example`; manter segredos em `.env`.
- Seguir os padrões de código descritos em `docs/code-standards.md`.
- Caso seja criado um novo pacote (como `security`), atualizar `docs/project-structure.md`.
- Não alterar o comportamento atual dos endpoints existentes nem adicionar autenticação obrigatória às rotas nesta spec.

## Fora do escopo

- Criação de endpoints de login, logout ou refresh de token (`AuthController` / `AuthService`).
- Filtro de autenticação JWT no `SecurityFilterChain` (`OncePerRequestFilter`) e integração com `SecurityContextHolder`.
- Persistência, rotação ou revogação (blacklist/whitelist) de refresh tokens em banco de dados ou Redis.
- Alterações de banco de dados ou migrations Flyway.

## Critérios de aceite

- [x] A dependência de JWT está declarada no `pom.xml` e o projeto compila com `./mvnw clean compile`.
- [x] As propriedades de configuração de JWT estão declaradas em `application.properties` e exemplificadas em `.env.example` sem expor segredos reais.
- [x] A classe de serviço JWT está implementada com os métodos `generateAccessToken`, `generateRefreshToken`, `validateAccessToken` e `validateRefreshToken`.
- [x] `validateAccessToken` valida corretamente access tokens válidos e rejeita tokens expirados, inválidos, malformados e refresh tokens.
- [x] `validateRefreshToken` valida corretamente refresh tokens válidos e rejeita tokens expirados, inválidos, malformados e access tokens.
- [x] Os testes unitários do serviço JWT passam integralmente com `./mvnw test`.
