# Spec - Seeders do banco de dados

## Objetivo

Criar uma estrutura de seeders idempotentes para popular o banco de dados do **traceflow**: em qualquer ambiente executar o seeder do usuário padrão (`admin@admin.com` / `admin`) para login na aplicação e, somente em ambiente de desenvolvimento, executar também os seeders de dados de exemplo para `visitor_devices` e `monitoring_events`.

## Contexto

Atualmente o banco de dados possui apenas as migrations de schema (`V1` a `V4`) para as tabelas `users`, `visitor_devices` e `monitoring_events`, sem nenhum dado inicial. Ao subir os containers localmente, a tabela `users` está vazia, impedindo o login imediato na UI (`http://localhost:5173/login`) e deixando os dashboards de analytics/monitoramento sem dados de exemplo.

## Requisitos

### Configuração e ativação dos seeders

- Identificar o ambiente de execução via perfil/variável de ambiente (ex.: `SPRING_PROFILES_ACTIVE` contendo `dev` ou `local`, e/ou propriedade específica de seeders documentada em `.env.example`).
- **Em todos os ambientes:** executar o seeder do usuário padrão (`users`), de forma idempotente.
- **Somente em ambiente de desenvolvimento:** executar também os seeders de dados de exemplo (`visitor_devices` e `monitoring_events`).
- Documentar a(s) variável(is) de ambiente em `.env.example`.
- Garantir execução ordenada respeitando dependências entre tabelas (`users` -> `visitor_devices` -> `monitoring_events`).

### Seeder de usuários (`users`)

- Criar o usuário padrão de desenvolvimento:
  - Email: `admin@admin.com`
  - Senha: `admin` (armazenada com hash usando o `PasswordEncoder` já configurado no projeto, nunca em texto puro)
  - Nome: `Admin`
  - Sobrenome: `TraceFlow`
  - Status: `ACTIVE`
- Garantir idempotência: se já existir usuário com o email (case-insensitive, `LOWER(email)`), não duplicar nem falhar na inicialização.

### Seeder de dispositivos e eventos de monitoramento

- Criar registros de exemplo em `visitor_devices` (vinculados ou não ao usuário admin) com `device_token` único e idempotente.
- Criar registros de exemplo em `monitoring_events` associados aos `visitor_devices` criados, cobrindo tipos de evento e timestamps variados para popular as listagens e gráficos da UI.
- Garantir idempotência: reexecutar os seeders não deve duplicar dispositivos nem eventos.

### Testes

- Criar testes unitários cobrindo:
  - Criação do usuário admin com senha criptografada quando não existir;
  - Comportamento idempotente quando o usuário/dispositivos/eventos já existirem;
  - Execução condicionada à flag de configuração habilitada.

## Regras

- Não utilizar migrations do Flyway para inserir credenciais de desenvolvimento (`admin@admin.com` / `admin`), evitando que dados de teste sejam aplicados automaticamente em produção.
- Não alterar o schema do banco de dados nem `docs/database-schema.dbml`.
- Não gravar senhas em texto puro no banco nem em logs da aplicação.
- Seguir os padrões de código em `docs/code-standards.md`.
- Não adicionar novas dependências sem autorização.

## Fora do escopo

- Alterações no frontend (`frontend/`).
- Criação de endpoints HTTP para acionar seeders.
- Seeders para ambiente de produção ou dados reais.
- Alteração no fluxo de autenticação JWT ou política de senhas do cadastro normal.

## Critérios de aceite

- [x] Existe uma configuração/variável de ambiente (`SEEDERS_ENABLED` ou equivalente) documentada em `.env.example` que controla a execução dos seeders.
- [x] Ao subir a aplicação em ambiente de desenvolvimento com o banco vazio, são criados o usuário `admin@admin.com` / `admin` e os registros de exemplo em `visitor_devices` e `monitoring_events`.
- [x] Ao subir a aplicação fora do ambiente de desenvolvimento com o banco vazio, é criado apenas o usuário padrão `admin@admin.com` / `admin`, sem inserir dispositivos nem eventos de exemplo.
- [ ] `./mvnw clean compile` e `./mvnw test` executam sem falhas.
