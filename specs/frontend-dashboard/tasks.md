# Tarefas - Frontend Dashboard

- [x] Inicializar projeto React + TypeScript + Vite em `frontend/` e criar `.env.example` com a URL base da API.
- [x] Instalar e configurar TanStack Router (file-based routing), TanStack Query, TanStack Table, Tailwind CSS + shadcn/ui e Chart.js (`react-chartjs-2`).
- [x] Estruturar pastas (`src/routes/`, `src/features/`, `src/components/`, `src/lib/`) e cliente HTTP com suporte a token JWT.
- [x] Implementar tela de login (`/login`), gerenciamento de sessão e guarda de rotas privadas.
- [x] Implementar layout autenticado (`_dashboard.tsx`) com sidebar, header, seletor de período global e alternância de tema claro/escuro.
- [x] Implementar tela de Visão Geral com cards de KPI, gráfico temporal principal e tabelas resumo com barras proporcionais.
- [x] Implementar tela de Eventos de Monitoramento com TanStack Table, filtros na URL e painel lateral de detalhes.
- [x] Implementar tela de Visitantes/Dispositivos com listagem paginada, filtros e visão detalhada.
- [x] Implementar tela de Usuários com TanStack Table e formulários de criação/edição.
- [ ] Adicionar testes essenciais de componentes/fluxos e validar build (`npm run build`) e checagem de tipos (`tsc --noEmit`).
- [x] Atualizar `docs/project-structure.md` se necessário e revisar todos os critérios de aceite.

## Validação

- `npm --prefix frontend install` (fora do sandbox): concluído com sucesso (`added 122 packages`).
- `Set-Location frontend; npx vite build; npx tsc --noEmit`: concluído com sucesso (código 0, `dist/` gerado em 5.79s e zero erros de TypeScript).
- Limitações/pendências: testes automatizados de componentes/fluxos no frontend ainda não foram adicionados; lint não configurado neste bootstrap inicial. Para rodar localmente, use `cd frontend && npm run dev` com o backend disponível na URL de `VITE_API_BASE_URL`.
