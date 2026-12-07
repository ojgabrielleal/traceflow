---
name: new-commit
description: >-
  Analisa as alterações pendentes e as tarefas concluídas para organizar e criar
  múltiplos commits lógicos e coesos seguindo Conventional Commits. Use quando o
  usuário pedir para commitar alterações, organizar commits por tarefa ou criar
  commits do projeto.
---

# Novo Commit (`new-commit`)

Fluxo para analisar alterações no repositório, relacioná-las às tarefas concluídas e separar em múltiplos commits pequenos, coesos e rastreáveis.

## Etapa 1 — Levantamento

1. Execute `git status` para listar arquivos modificados, adicionados e removidos.
2. Analise `git diff` (e, quando houver spec em andamento, os arquivos `specs/*/tasks.md` modificados ou recentes) para identificar as unidades de trabalho concluídas.

## Etapa 2 — Agrupamento por tarefa

Separe os arquivos em grupos lógicos de commit, evitando um único commit gigante. Exemplos de agrupamento:

- **Banco e schema**: migration (`V{N}__*.sql`) + `docs/database-schema.dbml`.
- **Domínio e persistência**: `entity/`, `repository/`, `exception/`.
- **DTOs e mapeamento**: `dto/`, `mapper/`.
- **Regras e serviços**: `service/`, `service/validation/`.
- **Controllers e API**: `controller/`, documentação OpenAPI.
- **Testes**: arquivos em `src/test/`.
- **Specs, skills e documentação**: `specs/`, `.agents/skills/`, `docs/`.

Regras de agrupamento:
- Cada commit deve compilar/fazer sentido isoladamente sempre que possível.
- Nunca inclua arquivos de segredos (`.env`) ou temporários.
- Use mensagens no padrão **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`, `chore:`), sempre escritas em **português**.

## Etapa 3 — Confirmação e execução

1. Apresente no chat o plano de commits (ordem, mensagem e arquivos de cada commit) e peça confirmação antes de commitar, a menos que o usuário já tenha pedido explicitamente para commitar direto.
2. Para cada grupo aprovado, execute:
   - `git add <lista-de-arquivos>`
   - `git commit -m "<mensagem>"`
3. Ao final, execute `git status` e `git log --oneline -n <quantidade>` para confirmar o resultado.
4. Não execute `git push` automaticamente, salvo quando o usuário solicitar explicitamente.
