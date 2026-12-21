import { Link, Outlet, createFileRoute, redirect, useNavigate, useRouterState } from '@tanstack/react-router'
import {
  Activity,
  BarChart3,
  Code2,
  Laptop,
  LogOut,
  Moon,
  MousePointerClick,
  Sun,
  Users,
} from 'lucide-react'
import { apiRequest } from '@/lib/api'
import { clearStoredSession, getStoredSession, isAuthenticated } from '@/lib/auth'
import { useTheme } from '@/components/theme-provider'
import { usePeriod, type PeriodOption } from '@/components/period-context'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'

const NAV_ITEMS = [
  { to: '/', label: 'Visão Geral', icon: BarChart3 },
  { to: '/events', label: 'Eventos', icon: Activity },
  { to: '/visitors', label: 'Visitantes', icon: Laptop },
  { to: '/users', label: 'Usuários', icon: Users },
  { to: '/actions', label: 'Ações', icon: MousePointerClick },
  { to: '/embed', label: 'Incorporar', icon: Code2 },
] as const

const PERIOD_OPTIONS: { value: PeriodOption; label: string }[] = [
  { value: '24h', label: '24h' },
  { value: '7d', label: '7 dias' },
  { value: '30d', label: '30 dias' },
]

export const Route = createFileRoute('/_dashboard')({
  beforeLoad: () => {
    if (!isAuthenticated()) {
      throw redirect({ to: '/login' })
    }
  },
  component: DashboardLayout,
})

function DashboardLayout() {
  const navigate = useNavigate()
  const { theme, toggleTheme } = useTheme()
  const { period, setPeriod } = usePeriod()
  const pathname = useRouterState({ select: (state) => state.location.pathname })
  const session = getStoredSession()

  const activeItem =
    NAV_ITEMS.find((item) => (item.to === '/' ? pathname === '/' : pathname.startsWith(item.to))) ??
    NAV_ITEMS[0]

  async function handleLogout() {
    if (session?.refreshToken) {
      try {
        await apiRequest<void>('/api/auth/logout', {
          method: 'POST',
          body: { refreshToken: session.refreshToken },
        })
      } catch {
        // Proceed with local sign out even if token already expired
      }
    }

    clearStoredSession()
    await navigate({ to: '/login' })
  }

  return (
    <div className="flex min-h-screen bg-background">
      <aside className="hidden w-60 shrink-0 flex-col border-r bg-card md:flex">
        <div className="flex h-14 items-center gap-2.5 border-b px-5">
          <img
            src="/traceflow-logo.svg"
            alt="TraceFlow"
            className="h-7 w-7"
          />
          <span className="text-lg font-bold tracking-tight">TraceFlow</span>
        </div>

        <nav className="flex-1 space-y-1 p-3">
          {NAV_ITEMS.map((item) => {
            const Icon = item.icon
            const isActive = item.to === '/' ? pathname === '/' : pathname.startsWith(item.to)

            return (
              <Link
                key={item.to}
                to={item.to}
                className={cn(
                  'flex items-center gap-2.5 rounded-md px-3 py-2 text-sm font-medium transition-colors',
                  isActive
                    ? 'bg-primary/10 text-primary'
                    : 'text-muted-foreground hover:bg-accent hover:text-foreground',
                )}
              >
                <Icon className="h-4 w-4" />
                {item.label}
              </Link>
            )
          })}

          <button
            type="button"
            onClick={handleLogout}
            className="flex w-full items-center gap-2.5 rounded-md px-3 py-2 text-sm font-medium text-muted-foreground transition-colors hover:bg-accent hover:text-foreground"
          >
            <LogOut className="h-4 w-4" />
            Sair
          </button>
        </nav>
      </aside>

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="flex h-14 items-center justify-between border-b bg-card px-4 md:px-6">
          <div className="flex items-center gap-3">
            <h1 className="text-base font-semibold tracking-tight">{activeItem.label}</h1>
          </div>

          <div className="flex items-center gap-2">
            {pathname === '/' && (
              <div className="flex items-center rounded-md border bg-background p-0.5">
                {PERIOD_OPTIONS.map((option) => (
                  <button
                    key={option.value}
                    type="button"
                    onClick={() => setPeriod(option.value)}
                    className={cn(
                      'rounded-sm px-2.5 py-1 text-xs font-medium transition-colors',
                      period === option.value
                        ? 'bg-primary text-primary-foreground'
                        : 'text-muted-foreground hover:text-foreground',
                    )}
                  >
                    {option.label}
                  </button>
                ))}
              </div>
            )}

            <Button
              variant="outline"
              size="icon"
              onClick={toggleTheme}
              aria-label="Alternar tema"
            >
              {theme === 'dark' ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
            </Button>
          </div>
        </header>

        <main className="flex-1 p-4 md:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
