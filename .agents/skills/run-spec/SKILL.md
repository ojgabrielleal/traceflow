---
name: run-spec
description: >-
  Executa as tarefas de uma spec aprovada a partir de tasks.md, aplicando os
  padrões do projeto, acionando new-migration quando houver alteração de banco,
  validando critérios de aceite e registrando a validação. Use quando o usuário
  pedir para implementar, executar ou rodar uma spec.
---

# Executar Spec (`run-spec`)

Fluxo para implementação e validação de uma spec que já possui `spec.md` aprovado e `tasks.md` gerado.

## Etapa 1 — Seleção e preparação

1. Antes de iniciar a execução, verifique as pastas em `specs/` (ignorando `specs/_template/`) para identificar quais specs **não estão finalizadas** — isto é, specs que ainda possuem itens pendentes (`- [ ]`) em `tasks.md` ou em `## Critérios de aceite` de `spec.md`, ou que ainda não possuem `tasks.md`.
2. Se o usuário não tiver informado explicitamente qual spec executar, liste as specs não finalizadas encontradas e **pergunte ao usuário qual spec deseja executar**, aguardando a escolha antes de codar. (Se não houver nenhuma spec pendente, informe ao usuário e encerre.)
3. Após a definição da spec, leia somente `specs/XXX-nome-da-spec/spec.md` e `specs/XXX-nome-da-spec/tasks.md`. Não examine outras specs, salvo quando a tarefa exigir comparação ou contexto histórico.
4. Se `tasks.md` ainda não existir, pare antes de codar e conduza a aprovação/geração das tasks seguindo `.agents/skills/new-spec/SKILL.md`.

## Etapa 2 — Padrões e skills sob demanda

- Ao alterar código, leia `docs/code-standards.md`.
- Quando a spec precisar criar uma migration ou alterar o banco de dados, acione obrigatoriamente a skill `new-migration` lendo e executando `.agents/skills/new-migration/SKILL.md` antes de criar qualquer arquivo de migration.
- Se houver mudança estrutural de diretórios ou camadas, leia e atualize `docs/project-structure.md`.

## Etapa 3 — Execução das tasks

1. Execute os itens de `specs/XXX-nome-da-spec/tasks.md` na ordem definida, respeitando `## Regras` e `## Fora do escopo` da `spec.md`.
2. Sempre que uma task envolver migration ou mudança de schema, delegue essa etapa ao fluxo da skill `new-migration` (`.agents/skills/new-migration/SKILL.md`), garantindo a criação da migration, atualização de `docs/database-schema.dbml` e validação dos testes de banco.
3. Marque cada tarefa concluída com `- [x]` em `tasks.md` conforme avançar.

## Etapa 4 — Validação e fechamento

1. Execute as validações aplicáveis definidas em `AGENTS.md`.
2. Registre os comandos executados, seus resultados e eventuais limitações ou falhas preexistentes na seção `## Validação` de `tasks.md`.
3. Revise todos os itens de `## Critérios de aceite` em `spec.md`, marcando `- [x]` nos verificados e informando eventuais pendências.
4. Crie `specs/XXX-nome-da-spec/review.md` (usando `specs/_template/review.md`) apenas se houver uma revisão formal ou achados a registrar.
5. Não crie commits automaticamente; aguarde a revisão do usuário.
