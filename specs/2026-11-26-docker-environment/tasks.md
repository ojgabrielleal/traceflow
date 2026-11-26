# Tasks: Configuração Completa do Ambiente Docker

- **Spec:** `./spec.md`
- **Status:** `Concluída`

## Checklist (SDD + TDD)

- [x] **Task 1 — Baseline RED**
  - Requisitos: `REQ-1`, `REQ-2`
  - Validar estado inicial antes da implementação (`Dockerfile` inexistente, `compose.yaml` sem `app`/`pgadmin`/`node`, `./mvnw` falhando por `wrapper/maven-wrapper.properties` fora de `.mvn/wrapper/`)

- [x] **Task 2 — Corrigir Maven Wrapper + Criar `Dockerfile` e `.dockerignore`**
  - Requisitos: `REQ-1`
  - Mover `wrapper/maven-wrapper.properties` para `.mvn/wrapper/maven-wrapper.properties`
  - Criar `.dockerignore` e `Dockerfile` multi-stage Java 21 com usuário não-root
  - Validar `docker build -t traceflow:local .` e usuário não-root na imagem final

- [x] **Task 3 — Criar `.env.example`, atualizar `.gitignore` e expandir `compose.yaml`**
  - Requisitos: `REQ-2`, `REQ-3`, `REQ-4`, `REQ-5`
  - Configurar os 5 serviços (`app`, `postgres`, `redis`, `pgadmin`, `node`), healthchecks, volumes nomeados e variáveis de ambiente
  - Validar `docker compose config` e `docker compose config --services`

- [x] **Task 4 — Validação de Integração dos Containers**
  - Requisitos: `REQ-3`, `REQ-4`, `REQ-5`
  - Subir `docker compose up -d --build` e validar status `healthy`/`running`
  - Validar `GET http://localhost:8080/actuator/health` (`200` + `UP`), `GET http://localhost:5050/misc/ping`, conectividade `pgadmin` → `postgres:5432` e estabilidade do container `node`

- [x] **Task 5 — Validação da Suíte Java e Encerramento**
  - Requisitos: `REQ-6`
  - Executar `./mvnw test` localmente e confirmar 0 falhas
  - Revisar `git status` / `git diff` e atualizar status da spec e tasks para `Concluída`
