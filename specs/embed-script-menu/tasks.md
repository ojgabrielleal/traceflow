# Tarefas - Página de script de incorporação no menu

- [x] Adicionar o item de navegação ("Incorporar") na sidebar em `frontend/src/routes/_dashboard.tsx`.
- [x] Criar a rota `frontend/src/routes/_dashboard.embed.tsx` com o cabeçalho, instruções breves e bloco de código do snippet `<script>`.
- [x] Implementar a funcionalidade de copiar o snippet para a área de transferência com feedback visual de confirmação.
- [x] Garantir uso da URL base configurável do frontend e placeholder seguro para a chave de API (sem expor segredos).
- [x] Validar o build do frontend (`npm run build`).
- [x] Revisar os critérios de aceite.

## Validação

- `docker compose exec -T node npm run build`: **sucesso** (`tsc -b && vite build`, `dist/assets/_dashboard.embed-CYvog77S.js` gerado em 5.81s).
