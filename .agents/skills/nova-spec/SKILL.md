---
name: new-spec
description: >-
  Ative esta skill sempre que o usuário digitar "/nova-spec", "nova-spec",
  "nova spec" ou pedir para criar uma nova spec. Antes de criar qualquer arquivo
  ou implementar qualquer coisa, pergunte primeiro o que precisa ser feito na
  spec e crie apenas specs/<feature-slug>/spec.md seguindo
  specs/_template/spec.md e AGENTS.md.
---

# Nova Spec — Criação de Nova Spec

## Regra Principal (Perguntar Primeiro)

Sempre que o usuário digitar `/nova-spec`, `nova-spec` ou `nova spec`:

1. **Não crie arquivos nem escreva código antes de perguntar.**
2. **Pergunte diretamente o que precisa ser feito na spec** (qual feature, comportamento ou problema será especificado).
3. **Caso o usuário já informe um tema junto** (ex.: `/nova-spec autenticação`), confirme apenas os detalhes que ainda faltarem antes de escrever o arquivo.

---

## Passos para Criar a Spec

1. **Ler o template:** leia `specs/_template/spec.md` para seguir o padrão exato do projeto.
2. **Coletar os pontos necessários (de forma curta e objetiva):**
   - Slug da feature (`<feature-slug>`)
   - Objetivo e escopo (**Inclui** e **Fora de Escopo**)
   - Contratos (endpoints, DTOs/schemas, persistência/cache, erros e casos de borda)
   - Critérios de aceitação em EARS (`REQ-1: QUANDO ..., O SISTEMA DEVE ...`)
3. **Criar o arquivo:** crie `specs/<feature-slug>/spec.md` com **Status: `Rascunho`** e a data atual (`YYYY-MM-DD`).
4. **Aguardar aprovação:** apresente a spec criada ao usuário e aguarde a aprovação explícita dele.

---

## Fora do Escopo desta Skill (Regras Obrigatórias)

- Esta skill cria **apenas** `specs/<feature-slug>/spec.md`.
- **Não** crie `tasks.md`, `corrections.md`, testes ou código de produção (`src/main/...`) durante esta skill, a menos que o usuário peça explicitamente após aprovar a spec.
