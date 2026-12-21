import * as React from 'react'
import { createFileRoute } from '@tanstack/react-router'
import { flexRender, getCoreRowModel, useReactTable, type ColumnDef } from '@tanstack/react-table'
import { ChevronLeft, ChevronRight, Search } from 'lucide-react'
import { z } from 'zod'
import type { MonitoringEventResponse } from '@/features/analytics/api'
import { useMonitoringEvents } from '@/features/events/api'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Sheet } from '@/components/ui/sheet'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { EmptyState, ErrorState, LoadingState } from '@/components/state-message'
import { formatDateTime } from '@/lib/utils'

const eventsSearchSchema = z.object({
  page: z.number().int().min(1).catch(1),
  size: z.number().int().min(5).max(100).catch(15),
  eventType: z.string().catch(''),
  sessionId: z.string().catch(''),
})

export const Route = createFileRoute('/_dashboard/events')({
  validateSearch: eventsSearchSchema,
  component: EventsPage,
})

function EventsPage() {
  const search = Route.useSearch()
  const navigate = Route.useNavigate()
  const [selectedEvent, setSelectedEvent] = React.useState<MonitoringEventResponse | null>(null)
  const [eventTypeInput, setEventTypeInput] = React.useState(search.eventType)
  const [sessionIdInput, setSessionIdInput] = React.useState(search.sessionId)

  const eventsQuery = useMonitoringEvents({
    page: search.page,
    size: search.size,
    eventType: search.eventType || undefined,
    sessionId: search.sessionId || undefined,
  })

  const columns = React.useMemo<ColumnDef<MonitoringEventResponse>[]>(
    () => [
      {
        accessorKey: 'eventType',
        header: 'Tipo',
        cell: ({ row }) => (
          <Badge variant="default" className="font-mono">
            {row.original.eventType}
          </Badge>
        ),
      },
      {
        accessorKey: 'pageUrl',
        header: 'Página',
        cell: ({ row }) => (
          <span className="block max-w-xs truncate font-medium">{row.original.pageUrl}</span>
        ),
      },
      {
        accessorKey: 'sessionId',
        header: 'Sessão',
        cell: ({ row }) => (
          <span className="font-mono text-xs text-muted-foreground">{row.original.sessionId}</span>
        ),
      },
      {
        accessorKey: 'ipAddress',
        header: 'IP',
        cell: ({ row }) => (
          <span className="text-xs text-muted-foreground">{row.original.ipAddress ?? '—'}</span>
        ),
      },
      {
        accessorKey: 'occurredAt',
        header: 'Ocorrido em',
        cell: ({ row }) => (
          <span className="whitespace-nowrap text-xs text-muted-foreground">
            {formatDateTime(row.original.occurredAt)}
          </span>
        ),
      },
    ],
    [],
  )

  const table = useReactTable({
    data: eventsQuery.data?.content ?? [],
    columns,
    pageCount: eventsQuery.data?.totalPages ?? -1,
    manualPagination: true,
    getCoreRowModel: getCoreRowModel(),
  })

  function applyFilters(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()

    void navigate({
      search: (prev) => ({
        ...prev,
        page: 1,
        eventType: eventTypeInput.trim(),
        sessionId: sessionIdInput.trim(),
      }),
    })
  }

  return (
    <div className="space-y-4">
      <Card>
        <CardContent className="p-4">
          <form onSubmit={applyFilters} className="flex flex-wrap items-center gap-3">
            <Input
              placeholder="Tipo de evento (ex.: page_view)"
              value={eventTypeInput}
              onChange={(event) => setEventTypeInput(event.target.value)}
              className="w-full sm:w-56"
            />
            <Input
              placeholder="Session ID"
              value={sessionIdInput}
              onChange={(event) => setSessionIdInput(event.target.value)}
              className="w-full sm:w-56"
            />
            <Button type="submit" size="sm">
              <Search className="h-4 w-4" />
              Filtrar
            </Button>
            {(search.eventType || search.sessionId) ? (
              <Button
                type="button"
                variant="ghost"
                size="sm"
                onClick={() => {
                  setEventTypeInput('')
                  setSessionIdInput('')
                  void navigate({ search: { page: 1, size: search.size, eventType: '', sessionId: '' } })
                }}
              >
                Limpar
              </Button>
            ) : null}
          </form>
        </CardContent>
      </Card>

      <Card>
        <CardContent className="p-0">
          {eventsQuery.isLoading ? (
            <LoadingState message="Carregando eventos..." />
          ) : eventsQuery.isError ? (
            <ErrorState message={eventsQuery.error.message} onRetry={() => void eventsQuery.refetch()} />
          ) : (eventsQuery.data?.content.length ?? 0) === 0 ? (
            <EmptyState title="Nenhum evento encontrado" />
          ) : (
            <>
              <Table>
                <TableHeader>
                  {table.getHeaderGroups().map((headerGroup) => (
                    <TableRow key={headerGroup.id}>
                      {headerGroup.headers.map((header) => (
                        <TableHead key={header.id}>
                          {flexRender(header.column.columnDef.header, header.getContext())}
                        </TableHead>
                      ))}
                    </TableRow>
                  ))}
                </TableHeader>
                <TableBody>
                  {table.getRowModel().rows.map((row) => (
                    <TableRow
                      key={row.id}
                      className="cursor-pointer"
                      onClick={() => setSelectedEvent(row.original)}
                    >
                      {row.getVisibleCells().map((cell) => (
                        <TableCell key={cell.id}>
                          {flexRender(cell.column.columnDef.cell, cell.getContext())}
                        </TableCell>
                      ))}
                    </TableRow>
                  ))}
                </TableBody>
              </Table>

              <div className="flex items-center justify-between border-t px-4 py-3 text-xs text-muted-foreground">
                <span>
                  Página {search.page} de {Math.max(1, eventsQuery.data?.totalPages ?? 1)} •{' '}
                  {eventsQuery.data?.totalElements ?? 0} registros
                </span>
                <div className="flex items-center gap-2">
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={eventsQuery.data?.first ?? true}
                    onClick={() => void navigate({ search: (prev) => ({ ...prev, page: Math.max(1, prev.page - 1) }) })}
                  >
                    <ChevronLeft className="h-4 w-4" />
                    Anterior
                  </Button>
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={eventsQuery.data?.last ?? true}
                    onClick={() => void navigate({ search: (prev) => ({ ...prev, page: prev.page + 1 }) })}
                  >
                    Próxima
                    <ChevronRight className="h-4 w-4" />
                  </Button>
                </div>
              </div>
            </>
          )}
        </CardContent>
      </Card>

      <Sheet
        open={selectedEvent !== null}
        onClose={() => setSelectedEvent(null)}
        title={selectedEvent?.eventType ?? 'Detalhes do evento'}
        description={selectedEvent?.uuid}
      >
        {selectedEvent ? (
          <div className="space-y-4 text-sm">
            <div className="grid grid-cols-2 gap-3 rounded-lg border bg-muted/30 p-3">
              <div>
                <p className="text-xs text-muted-foreground">Ocorrido em</p>
                <p className="font-medium">{formatDateTime(selectedEvent.occurredAt)}</p>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">IP</p>
                <p className="font-mono text-xs font-medium">{selectedEvent.ipAddress ?? '—'}</p>
              </div>
              <div className="col-span-2">
                <p className="text-xs text-muted-foreground">Página</p>
                <p className="break-all font-medium">{selectedEvent.pageUrl}</p>
              </div>
              <div className="col-span-2">
                <p className="text-xs text-muted-foreground">Referrer</p>
                <p className="break-all text-muted-foreground">{selectedEvent.referrer ?? '—'}</p>
              </div>
              <div className="col-span-2">
                <p className="text-xs text-muted-foreground">Dispositivo</p>
                <p className="font-mono text-xs">{selectedEvent.visitorDeviceId}</p>
              </div>
              <div className="col-span-2">
                <p className="text-xs text-muted-foreground">Sessão</p>
                <p className="font-mono text-xs">{selectedEvent.sessionId}</p>
              </div>
            </div>

            {selectedEvent.location ? (
              <div className="space-y-1.5">
                <p className="text-xs font-medium uppercase tracking-wide text-muted-foreground">Localização</p>
                <pre className="overflow-x-auto rounded-lg border bg-muted/40 p-3 text-xs">
                  {JSON.stringify(selectedEvent.location, null, 2)}
                </pre>
              </div>
            ) : null}

            {selectedEvent.requestData ? (
              <div className="space-y-1.5">
                <p className="text-xs font-medium uppercase tracking-wide text-muted-foreground">Payload da requisição</p>
                <pre className="overflow-x-auto rounded-lg border bg-muted/40 p-3 text-xs">
                  {JSON.stringify(selectedEvent.requestData, null, 2)}
                </pre>
              </div>
            ) : null}
          </div>
        ) : null}
      </Sheet>
    </div>
  )
}
