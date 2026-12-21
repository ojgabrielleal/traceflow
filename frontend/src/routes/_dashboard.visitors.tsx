import * as React from 'react'
import { createFileRoute } from '@tanstack/react-router'
import { flexRender, getCoreRowModel, useReactTable, type ColumnDef } from '@tanstack/react-table'
import { ChevronLeft, ChevronRight, Search } from 'lucide-react'
import { z } from 'zod'
import { useVisitorDevices, type VisitorDeviceResponse } from '@/features/visitors/api'
import { Button } from '@/components/ui/button'
import { Card, CardContent } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Sheet } from '@/components/ui/sheet'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { EmptyState, ErrorState, LoadingState } from '@/components/state-message'
import { formatDateTime } from '@/lib/utils'

const visitorsSearchSchema = z.object({
  page: z.number().int().min(1).catch(1),
  size: z.number().int().min(5).max(100).catch(15),
  deviceToken: z.string().catch(''),
})

export const Route = createFileRoute('/_dashboard/visitors')({
  validateSearch: visitorsSearchSchema,
  component: VisitorsPage,
})

function VisitorsPage() {
  const search = Route.useSearch()
  const navigate = Route.useNavigate()
  const [tokenInput, setTokenInput] = React.useState(search.deviceToken)
  const [selectedDevice, setSelectedDevice] = React.useState<VisitorDeviceResponse | null>(null)

  const visitorsQuery = useVisitorDevices({
    page: search.page,
    size: search.size,
    deviceToken: search.deviceToken || undefined,
  })

  const columns = React.useMemo<ColumnDef<VisitorDeviceResponse>[]>(
    () => [
      {
        accessorKey: 'deviceToken',
        header: 'Device Token',
        cell: ({ row }) => (
          <span className="font-mono text-xs font-medium">{row.original.deviceToken}</span>
        ),
      },
      {
        accessorKey: 'screenResolution',
        header: 'Resolução',
        cell: ({ row }) => (
          <span className="text-xs text-muted-foreground">{row.original.screenResolution ?? '—'}</span>
        ),
      },
      {
        accessorKey: 'language',
        header: 'Idioma',
        cell: ({ row }) => (
          <span className="text-xs text-muted-foreground">{row.original.language ?? '—'}</span>
        ),
      },
      {
        accessorKey: 'lastIp',
        header: 'Último IP',
        cell: ({ row }) => (
          <span className="font-mono text-xs text-muted-foreground">{row.original.lastIp ?? '—'}</span>
        ),
      },
      {
        accessorKey: 'lastSeenAt',
        header: 'Último acesso',
        cell: ({ row }) => (
          <span className="whitespace-nowrap text-xs text-muted-foreground">
            {formatDateTime(row.original.lastSeenAt)}
          </span>
        ),
      },
    ],
    [],
  )

  const table = useReactTable({
    data: visitorsQuery.data?.content ?? [],
    columns,
    pageCount: visitorsQuery.data?.totalPages ?? -1,
    manualPagination: true,
    getCoreRowModel: getCoreRowModel(),
  })

  function applyFilters(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()

    void navigate({
      search: (prev) => ({
        ...prev,
        page: 1,
        deviceToken: tokenInput.trim(),
      }),
    })
  }

  return (
    <div className="space-y-4">
      <Card>
        <CardContent className="p-4">
          <form onSubmit={applyFilters} className="flex flex-wrap items-center gap-3">
            <Input
              placeholder="Buscar por device token"
              value={tokenInput}
              onChange={(event) => setTokenInput(event.target.value)}
              className="w-full sm:w-72"
            />
            <Button type="submit" size="sm">
              <Search className="h-4 w-4" />
              Filtrar
            </Button>
            {search.deviceToken ? (
              <Button
                type="button"
                variant="ghost"
                size="sm"
                onClick={() => {
                  setTokenInput('')
                  void navigate({ search: { page: 1, size: search.size, deviceToken: '' } })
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
          {visitorsQuery.isLoading ? (
            <LoadingState message="Carregando dispositivos..." />
          ) : visitorsQuery.isError ? (
            <ErrorState message={visitorsQuery.error.message} onRetry={() => void visitorsQuery.refetch()} />
          ) : (visitorsQuery.data?.content.length ?? 0) === 0 ? (
            <EmptyState title="Nenhum dispositivo encontrado" />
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
                      onClick={() => setSelectedDevice(row.original)}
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
                  Página {search.page} de {Math.max(1, visitorsQuery.data?.totalPages ?? 1)} •{' '}
                  {visitorsQuery.data?.totalElements ?? 0} registros
                </span>
                <div className="flex items-center gap-2">
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={visitorsQuery.data?.first ?? true}
                    onClick={() => void navigate({ search: (prev) => ({ ...prev, page: Math.max(1, prev.page - 1) }) })}
                  >
                    <ChevronLeft className="h-4 w-4" />
                    Anterior
                  </Button>
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={visitorsQuery.data?.last ?? true}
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
        open={selectedDevice !== null}
        onClose={() => setSelectedDevice(null)}
        title="Detalhes do dispositivo"
        description={selectedDevice?.uuid}
      >
        {selectedDevice ? (
          <div className="space-y-4 text-sm">
            <div className="grid grid-cols-2 gap-3 rounded-lg border bg-muted/30 p-3">
              <div>
                <p className="text-xs text-muted-foreground">Primeiro acesso</p>
                <p className="font-medium">{formatDateTime(selectedDevice.firstSeenAt)}</p>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">Último acesso</p>
                <p className="font-medium">{formatDateTime(selectedDevice.lastSeenAt)}</p>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">Idioma</p>
                <p className="font-medium">{selectedDevice.language ?? '—'}</p>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">Timezone</p>
                <p className="font-medium">{selectedDevice.timezone ?? '—'}</p>
              </div>
              <div className="col-span-2">
                <p className="text-xs text-muted-foreground">Device Token</p>
                <p className="break-all font-mono text-xs">{selectedDevice.deviceToken}</p>
              </div>
              <div className="col-span-2">
                <p className="text-xs text-muted-foreground">User Agent</p>
                <p className="break-all text-xs text-muted-foreground">{selectedDevice.userAgent ?? '—'}</p>
              </div>
            </div>

            {selectedDevice.lastLocation ? (
              <div className="space-y-1.5">
                <p className="text-xs font-medium uppercase tracking-wide text-muted-foreground">Última localização</p>
                <pre className="overflow-x-auto rounded-lg border bg-muted/40 p-3 text-xs">
                  {JSON.stringify(selectedDevice.lastLocation, null, 2)}
                </pre>
              </div>
            ) : null}
          </div>
        ) : null}
      </Sheet>
    </div>
  )
}
