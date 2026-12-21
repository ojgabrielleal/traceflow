import * as React from 'react'
import { createFileRoute } from '@tanstack/react-router'
import { Activity, Layers, Laptop, Radio } from 'lucide-react'
import { usePeriod } from '@/components/period-context'
import { useMonitoringMetrics, useRecentEvents } from '@/features/analytics/api'
import { EventsChart } from '@/features/analytics/components/events-chart'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { EmptyState, ErrorState, LoadingState } from '@/components/state-message'
import { formatNumber } from '@/lib/utils'

export const Route = createFileRoute('/_dashboard/')({
  component: OverviewPage,
})

function OverviewPage() {
  const { period } = usePeriod()
  const metricsQuery = useMonitoringMetrics(period)
  const eventsQuery = useRecentEvents(period)

  const chartSeries = React.useMemo(() => {
    const events = eventsQuery.data?.content ?? []
    const buckets = new Map<string, number>()

    for (const event of events) {
      const date = new Date(event.occurredAt)
      const label =
        period === '24h'
          ? date.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' })
          : date.toLocaleDateString('pt-BR', { day: '2-digit', month: '2-digit' })

      buckets.set(label, (buckets.get(label) ?? 0) + 1)
    }

    const entries = Array.from(buckets.entries()).reverse()

    return {
      labels: entries.map(([label]) => label),
      values: entries.map(([, count]) => count),
    }
  }, [eventsQuery.data, period])

  if (metricsQuery.isLoading) {
    return <LoadingState message="Carregando métricas..." />
  }

  if (metricsQuery.isError) {
    return (
      <ErrorState
        message={metricsQuery.error.message}
        onRetry={() => void metricsQuery.refetch()}
      />
    )
  }

  const metrics = metricsQuery.data

  if (!metrics) {
    return <EmptyState />
  }

  const eventTypeEntries = Object.entries(metrics.eventsByType).sort((a, b) => b[1] - a[1])
  const maxEventTypeCount = eventTypeEntries[0]?.[1] ?? 1
  const maxPageCount = metrics.topPages[0]?.count ?? 1

  const kpis = [
    {
      label: 'Total de Eventos',
      value: formatNumber(metrics.totalEvents),
      icon: Activity,
      hint: `Período: ${period}`,
    },
    {
      label: 'Dispositivos Únicos',
      value: formatNumber(metrics.uniqueDevices),
      icon: Laptop,
      hint: 'Visitantes identificados',
    },
    {
      label: 'Sessões Únicas',
      value: formatNumber(metrics.uniqueSessions),
      icon: Radio,
      hint: 'Sessões ativas no período',
    },
    {
      label: 'Tipos de Evento',
      value: formatNumber(eventTypeEntries.length),
      icon: Layers,
      hint: 'Categorias capturadas',
    },
  ]

  return (
    <div className="space-y-6">
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {kpis.map((kpi) => {
          const Icon = kpi.icon

          return (
            <Card key={kpi.label}>
              <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                <CardDescription className="text-xs font-medium uppercase tracking-wide">
                  {kpi.label}
                </CardDescription>
                <Icon className="h-4 w-4 text-muted-foreground" />
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold tracking-tight">{kpi.value}</div>
                <p className="mt-1 text-xs text-muted-foreground">{kpi.hint}</p>
              </CardContent>
            </Card>
          )
        })}
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Eventos ao longo do tempo</CardTitle>
          <CardDescription>Distribuição dos eventos capturados no período selecionado</CardDescription>
        </CardHeader>
        <CardContent>
          {eventsQuery.isLoading ? (
            <LoadingState message="Montando gráfico..." />
          ) : chartSeries.labels.length === 0 ? (
            <EmptyState
              title="Sem eventos para exibir"
              description="Nenhum evento foi registrado neste período."
            />
          ) : (
            <EventsChart labels={chartSeries.labels} values={chartSeries.values} />
          )}
        </CardContent>
      </Card>

      <div className="grid gap-4 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle>Páginas mais acessadas</CardTitle>
            <CardDescription>Ranking proporcional por volume de eventos</CardDescription>
          </CardHeader>
          <CardContent>
            {metrics.topPages.length === 0 ? (
              <EmptyState title="Sem páginas registradas" />
            ) : (
              <div className="space-y-2.5">
                {metrics.topPages.map((page) => {
                  const width = Math.max(4, Math.round((page.count / maxPageCount) * 100))

                  return (
                    <div key={page.pageUrl} className="relative overflow-hidden rounded-md px-3 py-2 text-sm">
                      <div
                        className="absolute inset-y-0 left-0 rounded-md bg-primary/10"
                        style={{ width: `${width}%` }}
                      />
                      <div className="relative flex items-center justify-between gap-3">
                        <span className="truncate font-medium">{page.pageUrl}</span>
                        <span className="shrink-0 tabular-nums text-muted-foreground">
                          {formatNumber(page.count)}
                        </span>
                      </div>
                    </div>
                  )
                })}
              </div>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Eventos por tipo</CardTitle>
            <CardDescription>Distribuição entre os tipos de evento capturados</CardDescription>
          </CardHeader>
          <CardContent>
            {eventTypeEntries.length === 0 ? (
              <EmptyState title="Sem eventos registrados" />
            ) : (
              <div className="space-y-2.5">
                {eventTypeEntries.map(([eventType, count]) => {
                  const width = Math.max(4, Math.round((count / maxEventTypeCount) * 100))

                  return (
                    <div key={eventType} className="relative overflow-hidden rounded-md px-3 py-2 text-sm">
                      <div
                        className="absolute inset-y-0 left-0 rounded-md bg-emerald-500/15"
                        style={{ width: `${width}%` }}
                      />
                      <div className="relative flex items-center justify-between gap-3">
                        <span className="truncate font-mono text-xs font-medium">{eventType}</span>
                        <span className="shrink-0 tabular-nums text-muted-foreground">
                          {formatNumber(count)}
                        </span>
                      </div>
                    </div>
                  )
                })}
              </div>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
