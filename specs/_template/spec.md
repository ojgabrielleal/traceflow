# Spec: <Título da Feature>

- **Slug:** `NNN-<feature-slug>`
- **Data:** `YYYY-MM-DD`
- **Status:** `Rascunho` | `Aprovada` | `Concluída`

## 1. Objetivo & Escopo

- **Objetivo:** Descreva em 1–3 frases o problema resolvido e o comportamento esperado.
- **Inclui:**
  - <Item dentro do escopo>
- **Fora de Escopo:**
  - <O que NÃO deve ser implementado agora>

## 2. Contratos

### Endpoints / Interfaces
- `<MÉTODO> /api/...` — descrição breve.

### DTOs / Schemas
- **Request:** `<NomeRequest>` (`campo: tipo`, validações).
- **Response:** `<NomeResponse>` (`campo: tipo`).
- **Persistência / Cache (se aplicável):** Entidades, índices, chaves Redis/TTL.

### Erros & Casos de Borda
- `<Condição de erro>` → `<HTTP status / exceção / mensagem>`.

## 3. Critérios de Aceitação (EARS)

- **REQ-1:** QUANDO `<gatilho/condição>`, O SISTEMA DEVE `<comportamento esperado>`.
- **REQ-2:** QUANDO `<gatilho/condição de erro/borda>`, O SISTEMA DEVE `<comportamento esperado>`.

## 4. Estratégia de Testes (Mapeamento TDD)

- **Unitários (JUnit 5 + Mockito):** Regras de domínio/serviço para `REQ-1`, `REQ-2`.
- **Slices / Integração (`@WebMvcTest`, `@DataJpaTest`):** Contratos HTTP/validação e queries para `REQ-1`, `REQ-2`.
