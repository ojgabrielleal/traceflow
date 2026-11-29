# Padrões de Código (Code Standards)

Regras de estilo e formatação adotadas no **traceflow**. Todos os agentes e contribuidores devem segui-las ao criar ou editar código.

## 1. Espaçamento entre blocos

- Deixe **sempre uma linha em branco** entre blocos de controle (`if`, `for`, `while`, `switch`, `try/catch`) e entre declarações de variáveis locais e o bloco seguinte.
- Não empilhe blocos consecutivos sem espaçamento ("tudo junto").

## 2. Chaves e Records vazios

- Em declarações de `record` (ou blocos sem corpo), mantenha as chaves vazias na mesma linha do fechamento de parênteses (`) {}`), em vez de quebrar `{` e `}` em linhas separadas.

## 3. Testes (Mockito & MockMvc)

- Quebre `.thenReturn(...)` / `.thenThrow(...)` na linha seguinte ao `when(...)`, com uma linha em branco separando o bloco de stubbing das declarações de variáveis anteriores.
- Em chamadas `mockMvc.perform(...)` com múltiplas linhas (ex.: `.contentType(...)`, `.content(...)`), feche o parêntese `)` em uma linha própria no mesmo nível de `mockMvc.perform(...)` e encadeie `.andExpect(...)` abaixo.
