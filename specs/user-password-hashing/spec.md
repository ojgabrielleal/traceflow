# Spec - Hash de senha de usuário

## Objetivo

Garantir que a senha informada no cadastro de usuários seja persistida em formato criptografado (hash BCrypt) via `PasswordEncoder`, assegurando compatibilidade com a validação de login em `AuthService` e eliminando o armazenamento de senhas em texto puro.

## Contexto

Atualmente, `UserService.store(UserRequest)` delega a criação da entidade `User` ao `UserMapper.toEntity(request)`, que atribui `request.password()` diretamente em texto puro antes de salvar no banco de dados.

Por outro lado, `AuthService.login(...)` valida credenciais utilizando `PasswordEncoder.matches(...)` (com o bean `BCryptPasswordEncoder` configurado em `SecurityConfig`). Como a senha cadastrada não está hasheada, usuários criados pela API não conseguem autenticar no fluxo de login, além de expor senhas em texto puro na base de dados.

Na operação de atualização (`UserService.update`), o `UserMapper.toEntity(request, existing)` atualiza apenas `email`, `firstName`, `lastName` e `status`, sem alterar a senha.

## Requisitos

### Hash de senha no cadastro (`UserService.store`)

- Injetar `PasswordEncoder` no `UserService` (utilizando o bean já configurado na aplicação).
- No fluxo `UserService.store(UserRequest)`, após as validações de entrada e de unicidade de e-mail, aplicar `passwordEncoder.encode(request.password())` e definir o hash resultante na entidade `User` antes de chamar `userRepository.save(...)`.
- Garantir que a senha em texto puro nunca seja persistida no banco de dados.
- Manter o retorno `UserResponse` sem expor a senha ou seu hash.

### Compatibilidade com autenticação e atualização

- Garantir que o hash gerado no cadastro seja compatível com `PasswordEncoder.matches(...)` usado no login (`AuthService`).
- Preservar o comportamento atual de `UserService.update(UUID, UserRequest)`, que não altera a senha do usuário.

### Testes automatizados

- Atualizar `UserServiceTest` para injetar/mockar `PasswordEncoder` e verificar que:
  - `passwordEncoder.encode(request.password())` é chamado durante `UserService.store(...)`;
  - a entidade `User` enviada ao `userRepository.save(...)` contém o hash retornado pelo `PasswordEncoder`, e não a senha em texto puro;
  - `passwordEncoder.encode(...)` não é chamado quando a validação falha ou quando o e-mail já existe.

## Regras

- Utilizar o bean `PasswordEncoder` já existente em `SecurityConfig`, sem adicionar novas dependências no `pom.xml`.
- Não alterar o contrato HTTP, DTOs (`UserRequest`, `UserResponse`) ou schema do banco de dados.
- Seguir os padrões de código do projeto definidos em `docs/code-standards.md`, incluindo injeção via construtor com Lombok (`@RequiredArgsConstructor`).

## Fora do escopo

- Alteração ou redefinição de senha via `UserService.update(...)` ou endpoint dedicado de troca/recuperação de senha.
- Migração ou re-hash de senhas previamente salvas em texto puro no banco de dados.
- Alterações em `AuthService`, `SecurityConfig` ou regras de complexidade de senha.

## Critérios de aceite

- [x] `UserService` injeta `PasswordEncoder` e aplica `passwordEncoder.encode(...)` antes de persistir novos usuários em `store(...)`.
- [x] A senha salva em `userRepository.save(...)` corresponde ao hash gerado pelo `PasswordEncoder`, nunca ao valor em texto puro recebido no `UserRequest`.
- [x] `UserService.store(...)` não invoca `passwordEncoder.encode(...)` em casos de payload inválido ou e-mail duplicado.
- [x] `UserServiceTest` atualizado cobre o comportamento de hash de senha e todos os testes da suíte (`./mvnw test`) passam.
