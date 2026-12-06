---
name: new-migration
description: >-
  Cria ou altera migrations de banco seguindo os padrões do projeto, atualiza
  docs/database-schema.dbml e valida os testes de migration. Use quando o
  usuário pedir uma nova migration/alteração de banco ou quando acionada pela
  skill run-spec durante a execução de uma spec.
---

# Nova Migration (`new-migration`)

Fluxo para criar migrations mantendo `docs/database-schema.dbml` e os testes de convenção sincronizados.

## Etapa 1 — Contexto

1. Leia `docs/database-schema.dbml`.
2. Verifique a pasta de migrations (`src/main/resources/db/migration/`) para identificar a próxima versão/nome.
3. Nunca edite migrations já existentes/aplicadas; crie sempre uma nova versão.

## Etapa 2 — Criar migration

1. Crie a migration seguindo a convenção Flyway do projeto (`V{N}__descricao.sql`).
2. Mantenha cada migration pequena, focada e coerente com as convenções de chaves, tipos e restrições do projeto.

## Etapa 3 — Atualizar schema documentado

1. Atualize `docs/database-schema.dbml` para refletir exatamente a alteração nas definições DBML (`Table`, `Enum`, `Ref`, `default` e restrições/notas).

## Etapa 4 — Testes e validação

1. Execute os testes de migration e de repositório/integração relacionados (`./mvnw test`).
