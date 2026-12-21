# Frontend (Dashboard)

O painel web do **traceflow** fica em `frontend/` e oferece interface para visualização de eventos, analytics, visitantes, ações monitoradas, chaves de embed e usuários.

## Stack principal

- **React 19** + **TypeScript 5.7**
- **Vite 6** (dev server e build)
- **TanStack Router** (roteamento baseado em arquivos)
- **TanStack Query** (estado assíncrono e cache de requisições)
- **TanStack Table** (tabelas de dados)
- **Tailwind CSS 4** + `class-variance-authority` + `clsx` + `tailwind-merge`
- **Chart.js** / `react-chartjs-2` (gráficos)
- **Zod** (validação)
- **Lucide React** (ícones)

## Estrutura de `frontend/src/`

```text
frontend/src/
├── components/           # Componentes compartilhados (period-context, state-message, theme-provider, ui/)
├── features/             # Módulos por domínio
│   ├── actions/          # Ações monitoradas
│   ├── analytics/        # Métricas e gráficos
│   ├── api-keys/         # Chaves de API e embed
│   ├── events/           # Eventos de monitoramento
│   ├── users/            # Usuários
│   └── visitors/         # Dispositivos visitantes
├── lib/                  # Utilitários e clientes (api.ts, auth.ts, utils.ts)
├── routes/               # Rotas do TanStack Router
├── index.css
├── main.tsx
└── routeTree.gen.ts      # Gerado automaticamente pelo router plugin
```

## Rotas principais

| Arquivo | Descrição |
| --- | --- |
| `__root.tsx` | Layout raiz da aplicação. |
| `login.tsx` | Tela de autenticação. |
| `_dashboard.tsx` | Layout protegido do painel. |
| `_dashboard.index.tsx` | Visão geral do dashboard. |
| `_dashboard.events.tsx` | Listagem de eventos. |
| `_dashboard.visitors.tsx` | Dispositivos visitantes. |
| `_dashboard.actions.tsx` | Ações monitoradas. |
| `_dashboard.embed.tsx` | Script de embed e chaves de API. |
| `_dashboard.users.tsx` | Gestão de usuários. |

## Scripts disponíveis (`frontend/package.json`)

```bash
npm run dev        # Inicia o servidor Vite (porta padrão 5173)
npm run typecheck  # Verifica tipos com tsc --noEmit
npm run build      # Executa tsc -b && vite build
npm run preview    # Serve o build localmente
```
