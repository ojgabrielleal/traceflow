# AGENTS.md

Instruções para agentes de código no **traceflow**. Mantenha este arquivo conciso com menos de 150 linhas. Trate `specs/` e o código-fonte como a única fonte da verdade.

## Stack & Comandos

### Stack (ver `pom.xml`)
- **Linguagem & Build:** Java 21, Spring Boot 4.2.0, Maven (`./mvnw`)
- **Módulos & Libs:** Spring WebMVC, Spring Data JPA, Spring Data Redis, Lombok, Actuator
- **Dados & Infra:** PostgreSQL, Redis, `compose.yaml` (via `spring-boot-docker-compose` ou `docker compose up -d`)

### Comandos
- **Compilar:** `./mvnw clean compile`
- **Testes:**
  - Todos: `./mvnw test`
  - Específico: `./mvnw test -Dtest=NomeDaClasse` ou `./mvnw test -Dtest=NomeDaClasse#nomeDoMetodo`
- **Aplicação:** `./mvnw spring-boot:run`

## Fluxo Obrigatório: SDD + TDD

**Nenhum código de produção deve ser escrito sem:**
- Uma spec aprovada em `specs/`.
- Um teste automatizado falhando.

1. **Especificação (`specs/<feature-slug>/spec.md`):**
   - Verifique `specs/` antes de começar. Se não houver spec, redija `spec.md` e **aguarde aprovação do usuário**.
   - Inclua:
     - **Objetivo & Escopo:** com limites explícitos de **Fora de Escopo**.
     - **Contratos:** endpoints, DTOs, erros, bordas.
     - **Critérios de Aceitação (EARS):**
       - `REQ-1: QUANDO <gatilho/condição>, O SISTEMA DEVE <comportamento esperado>.`

2. **Tarefas (`specs/<feature-slug>/tasks.md`):**
   - Quebre a spec aprovada em tarefas sequenciais, orientadas a testes, mapeadas aos IDs `REQ-*`.
   - Execute uma por vez e atualize o checklist.

3. **Ciclo TDD (Red → Green → Refactor):**
   - **RED:**
     - Crie testes falhando em `src/test/java/com/traceflow/traceflow/` ligados aos `REQ-*`:
       - Domínio/serviço: JUnit 5 + Mockito
       - Web/persistência: `@WebMvcTest` / `@DataJpaTest`
     - Rode `./mvnw test -Dtest=...` e confirme a falha pelo motivo esperado.
   - **GREEN:**
     - Escreva apenas o mínimo em `src/main/java/com/traceflow/traceflow/` para o teste passar.
     - Confirme com `./mvnw test -Dtest=...`.
   - **REFACTOR:**
     - Elimine duplicações e melhore nomes.
     - Valide toda a suíte com `./mvnw test`.

4. **Correções (`specs/<feature-slug>/corrections.md`):**
   - Toda correção, ajuste ou retrabalho identificado após a implementação de uma spec deve ser registrado em `corrections.md` dentro da pasta da spec correspondente (com data, motivo, requisito afetado e validação).
   - Se a correção alterar APIs públicas, contratos de domínio ou requisitos, atualize o `spec.md` correspondente antes e siga o ciclo TDD.

## Limites de Atuação

### Sempre
- **Arquitetura em camadas:** controllers finos (HTTP/validação), regras em services e persistência em repositories.
- **Contratos de API:** use DTOs/records explícitos nas respostas em vez de entidades JPA.
- **Validação final:** rode `./mvnw test` após a última edição, confirme `tasks.md` concluído e peça ao usuário para validar as mudanças.
- **Fontes da verdade:** consulte `docs/` para arquitetura e `pom.xml` / `application.properties` para configurações (evite duplicar detalhes aqui).
- **Padrões de código:** siga obrigatoriamente as regras definidas em `docs/code-standarts.md`.

### Pergunte antes
- Adicionar novas dependências no `pom.xml`, alterar `compose.yaml` ou criar/alterar migrações de banco.
- Implementar qualquer escopo fora do `spec.md` aprovado.

### Nunca
- Alterar APIs públicas, contratos de domínio ou schemas sem atualizar o `spec.md` correspondente antes.
- Remover, pular (`@Disabled`) ou enfraquecer asserções de testes para forçar um build verde.
- Editar arquivos gerados em `target/` ou commitar segredos/credenciais.
