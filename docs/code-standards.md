# Padrões de Código (Code Standards)

Consulte este documento ao alterar código. Preserve o padrão do arquivo e aplique estas regras somente ao trecho modificado, sem refatorações paralelas.

## Princípios gerais

- Mantenha o código simples, legível e sem duplicação.
- Use nomes que expressem domínio e finalidade; evite nomes genéricos (`data`, `item`, `result`).
- Controllers finos (HTTP/validação), regras em services, persistência em repositories e DTOs/records explícitos nas respostas.

## Formatação e convenções da stack

- Deixe **sempre uma linha em branco** entre blocos de controle (`if`, `for`, `while`, `switch`, `try/catch`) e entre declarações de variáveis locais e o bloco seguinte.
- Não empilhe blocos consecutivos sem espaçamento ("tudo junto").
- Em declarações de `record` (ou blocos sem corpo), mantenha as chaves vazias na mesma linha do fechamento de parênteses (`) {}`), em vez de quebrar `{` e `}` em linhas separadas.
- Em blocos multilinhas (DTOs `record`, chamadas encadeadas como `Entity.builder()...build()`, instanciações `new ...(...)` e listas de parâmetros), recue os elementos internos com apenas **1 nível de indentação (1 tab)** em relação à linha inicial e coloque o fechamento (`) {}`, `);`, etc.) em uma linha separada alinhada à declaração inicial.

## Testes (JUnit 5, Mockito & MockMvc)

- Crie testes independentes para cada comportamento/cenário relevante.
- Organize cada teste em Arrange, Act e Assert, separados por linha em branco.
- Quebre `.thenReturn(...)` / `.thenThrow(...)` na linha seguinte ao `when(...)`, com uma linha em branco separando o bloco de stubbing das declarações de variáveis anteriores.
- Em chamadas `mockMvc.perform(...)` com múltiplas linhas (ex.: `.contentType(...)`, `.content(...)`), feche o parêntese `)` em uma linha própria no mesmo nível de `mockMvc.perform(...)` e encadeie `.andExpect(...)` abaixo.
