# Corrections: Entidade JPA `User` com Geração Automática de `UUID`

- **Spec:** `./spec.md`

## Registro de Correções

### COR-1 — Remoção de `equals` e `hashCode` customizados em `User` (`2026-11-27`)
- **Status:** `Concluída`
- **Motivo:** Simplificação da entidade `User` solicitada pelo usuário na revisão, removendo a sobrescrita customizada de `equals`/`hashCode` baseada em `HibernateProxy`.
- **Requisitos / Contratos Afetados:** Contrato da entidade `User` e estratégia de testes em `spec.md` (atualizados).
- **Alteração Realizada:** Remoção dos métodos `equals` e `hashCode` (e dos imports `java.util.Objects` e `org.hibernate.proxy.HibernateProxy`) em `User.java`, e remoção do teste `shouldImplementJpaSafeEqualsAndHashCode` em `UserTest.java`.
- **Validação (TDD):** Remoção de `shouldImplementJpaSafeEqualsAndHashCode` em `UserTest.java` e execução de `./mvnw test` (`25 testes executados, 0 falhas, 0 erros, 0 ignorados`).
