# Tarefas - Seeders do banco de dados

- [x] Definir e configurar a distinção de ambiente para execução dos seeders (usuário padrão sempre; dados de exemplo apenas em desenvolvimento) e documentar em `.env.example`.
- [x] Implementar a estrutura base de seeders ordenados respeitando o ambiente de execução.
- [x] Implementar o seeder idempotente de `users` criando `admin@admin.com` com senha `admin` usando o `PasswordEncoder` do projeto.
- [x] Implementar o seeder idempotente de `visitor_devices` com dispositivos de exemplo (somente ambiente de desenvolvimento).
- [x] Implementar o seeder idempotente de `monitoring_events` com eventos de exemplo vinculados aos dispositivos criados (somente ambiente de desenvolvimento).
- [ ] Atualizar `docs/project-structure.md` caso novos pacotes/arquivos sejam adicionados na estrutura do projeto.
- [x] Implementar testes unitários para os seeders (criação inicial, idempotência, hash de senha e comportamento em desenvolvimento vs. não-desenvolvimento).
- [ ] Executar `./mvnw clean compile` e `./mvnw test`.
- [ ] Validar manualmente o login com `admin@admin.com` / `admin` e a idempotência ao reiniciar a aplicação com os seeders habilitados.
- [x] Revisar os critérios de aceite.

## Validação

- `.\mvnw.cmd test "-Dtest=UserSeederTest,DatabaseSeederRunnerTest"`: compilação principal (67 arquivos) e de testes (29 arquivos) **concluída sem erros**.
- **Limitação do ambiente local (preexistente):** os testes unitários com Mockito falham ao inicializar o `InlineByteBuddyMockMaker` devido ao caractere acentuado (`ã`) no caminho `C:\Users\João\.m2\repository\net\bytebuddy\byte-buddy-agent\1.18.17\byte-buddy-agent-1.18.17.jar` no Windows.
