---
name: new-spec
description: >-
  Cria uma nova spec do projeto (spec.md e tasks.md, sem etapa de plan.md) a
  partir do que o usuário descrever usando specs/_template/ e exibe um resumo
  no chat. Use quando o usuário pedir para criar uma nova spec ou formalizar
  uma demanda em spec.
---

# Nova Spec (`new-spec`)

Fluxo para criação de `spec.md` e `tasks.md` e apresentação de resumo no chat. Este fluxo substitui qualquer etapa de planejamento separado: não existe `plan.md`.

## Convenções e escopo de leitura

- **Local**: `specs/nome-da-spec/`, onde `nome-da-spec` é um slug em `kebab-case` sem acentos.
- **Modelo obrigatório**: use exclusivamente `specs/_template/` como base e preserve exatamente sua estrutura, seções, ordem e formatação.
- **Leitura econômica**: leia apenas os templates necessários, os arquivos da spec atual e o código estritamente necessário para contextualizar o pedido. Não examine outras specs, salvo quando a tarefa exigir comparação ou contexto histórico.
- **Arquivos da spec**: mantenha `spec.md` e `tasks.md`; crie `review.md` apenas quando houver revisão a registrar.
- **Sem plano**: nunca crie `plan.md`.
- **Escopo**: não edite código do projeto nem inicie a execução da spec automaticamente.

## Etapa 1 — Criar `spec.md`

1. Liste os nomes das pastas em `specs/` para evitar conflito de nomes.
2. Leia `specs/_template/spec.md`.
3. A partir da descrição fornecida pelo usuário, crie `specs/nome-da-spec/spec.md`, preenchendo todas as seções do template:
   - `# Spec - Nome da spec`
   - `## Objetivo`
   - `## Contexto`
   - `## Requisitos` (organizados por `### Área ou comportamento`)
   - `## Regras`
   - `## Fora do escopo`
   - `## Critérios de aceite` (checklist `- [ ]` observável e testável)
4. Caso existam lacunas ou ambiguidades relevantes no pedido do usuário, destaque-as no resumo apresentado na Etapa 3.

## Etapa 2 — Gerar `tasks.md`

1. Leia `specs/_template/tasks.md`.
2. Crie `specs/nome-da-spec/tasks.md` preservando a estrutura do template:
   - `# Tarefas - Nome da spec`
   - Lista de tarefas pequenas, ordenadas e verificáveis (`- [ ]`), cobrindo implementação, testes necessários, validações aplicáveis e revisão dos critérios de aceite.
   - Seção `## Validação` para registrar comandos executados, resultados e eventuais limitações.
3. Não crie `plan.md`.
4. Crie `specs/nome-da-spec/review.md` (usando `specs/_template/review.md`) apenas se houver uma revisão formal a registrar.

## Etapa 3 — Resumo no chat

1. Apresente no chat um **resumo objetivo da spec** criada (com links clicáveis para `specs/nome-da-spec/spec.md` e `specs/nome-da-spec/tasks.md`), cobrindo:
   - Objetivo principal;
   - Principais requisitos e regras;
   - O que fica fora do escopo;
   - Critérios de aceite resumidos (e eventuais dúvidas ou pontos de atenção).
2. Conclua sem perguntar via formulário (`ask_question`) se pode executar e sem acionar `run-spec` automaticamente.
