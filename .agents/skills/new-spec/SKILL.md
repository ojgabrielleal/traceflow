---
name: new-spec
description: >-
  Cria uma nova spec do projeto a partir do que o usuário descrever usando
  specs/_template/, exibe um resumo no chat, pergunta via formulário
  (ask_question) se pode executar e, se aprovada, gera tasks.md (sem etapa de
  plan.md) e aciona automaticamente a skill run-spec. Use quando o usuário pedir
  para criar uma nova spec ou formalizar uma demanda em spec.
---

# Nova Spec (`new-spec`)

Fluxo para criação, resumo, aprovação via formulário, geração de tarefas e acionamento da execução de specs. Este fluxo substitui qualquer etapa de planejamento separado: não existe `plan.md`.

## Convenções e escopo de leitura

- **Local**: `specs/XXX-nome-da-spec/`, onde `XXX` é o próximo número sequencial de 3 dígitos obtido listando apenas os nomes das pastas em `specs/`, e `nome-da-spec` é um slug em `kebab-case` sem acentos.
- **Modelo obrigatório**: use exclusivamente `specs/_template/` como base e preserve exatamente sua estrutura, seções, ordem e formatação.
- **Leitura econômica**: leia apenas os templates necessários, os arquivos da spec atual e o código estritamente necessário para contextualizar o pedido. Não examine outras specs, salvo quando a tarefa exigir comparação ou contexto histórico.
- **Arquivos da spec**: mantenha `spec.md` e `tasks.md`; crie `review.md` apenas quando houver revisão a registrar.
- **Sem plano**: nunca crie `plan.md`.

## Etapa 1 — Criar `spec.md`

1. Liste os nomes das pastas em `specs/` para definir o próximo `XXX`.
2. Leia `specs/_template/spec.md`.
3. A partir da descrição fornecida pelo usuário, crie inicialmente **apenas** `specs/XXX-nome-da-spec/spec.md`, preenchendo todas as seções do template:
   - `# Spec XXX - Nome da spec`
   - `## Objetivo`
   - `## Contexto`
   - `## Requisitos` (organizados por `### Área ou comportamento`)
   - `## Regras`
   - `## Fora do escopo`
   - `## Critérios de aceite` (checklist `- [ ]` observável e testável)
4. Não crie `tasks.md` ainda e não edite código do projeto nesta etapa.
5. Caso existam lacunas ou ambiguidades relevantes no pedido do usuário, destaque-as no resumo apresentado na Etapa 2.

## Etapa 2 — Resumo no chat e aprovação via formulário

1. Apresente no chat um **resumo objetivo da spec** criada (com link clicável para `specs/XXX-nome-da-spec/spec.md`), cobrindo:
   - Objetivo principal;
   - Principais requisitos e regras;
   - O que fica fora do escopo;
   - Critérios de aceite resumidos (e eventuais dúvidas ou pontos de atenção).
2. Em seguida, chame a ferramenta `ask_question` (formulário de múltipla escolha) perguntando se pode aprovar e executar a spec, oferecendo opções claras, por exemplo:
   - `(Recommended) Aprovar e executar a spec agora`
   - `Aprovar apenas a spec e gerar tasks.md (sem executar)`
   - `Solicitar ajustes na spec` (ou o usuário pode detalhar ajustes pela opção `Other` do formulário)
3. Se o usuário pedir ajustes, atualize `specs/XXX-nome-da-spec/spec.md`, reapresente o resumo das mudanças no chat e pergunte novamente via `ask_question` antes de prosseguir.
4. Não gere `tasks.md` nem inicie implementação antes da aprovação explícita no formulário.

## Etapa 3 — Gerar `tasks.md` e acionar `run-spec`

1. Após a aprovação no formulário, leia `specs/_template/tasks.md`.
2. Crie `specs/XXX-nome-da-spec/tasks.md` preservando a estrutura do template:
   - `# Tarefas - Spec XXX`
   - Lista de tarefas pequenas, ordenadas e verificáveis (`- [ ]`), cobrindo implementação, testes necessários, validações aplicáveis e revisão dos critérios de aceite.
   - Seção `## Validação` para registrar comandos executados, resultados e eventuais limitações.
3. Não crie `plan.md`.
4. Crie `specs/XXX-nome-da-spec/review.md` (usando `specs/_template/review.md`) apenas se houver uma revisão formal a registrar.
5. Se o usuário aprovou a execução no formulário (`Aprovar e executar a spec agora`), leia e execute **imediatamente** a skill `run-spec` (`.agents/skills/run-spec/SKILL.md`) para implementar e validar a spec. Caso tenha escolhido apenas aprovar e gerar `tasks.md`, conclua apresentando o link de `tasks.md` e aguarde o comando para rodar `run-spec`.
