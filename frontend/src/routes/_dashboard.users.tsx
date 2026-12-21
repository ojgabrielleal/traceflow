import * as React from 'react'
import { createFileRoute } from '@tanstack/react-router'
import { flexRender, getCoreRowModel, useReactTable, type ColumnDef } from '@tanstack/react-table'
import { ChevronLeft, ChevronRight, Pencil, Plus, Search, UserX } from 'lucide-react'
import { z } from 'zod'
import {
  useCreateUser,
  useDeactivateUser,
  useUpdateUser,
  useUsers,
  type UserResponse,
} from '@/features/users/api'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Sheet } from '@/components/ui/sheet'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { EmptyState, ErrorState, LoadingState } from '@/components/state-message'
import { formatDateTime } from '@/lib/utils'

const usersSearchSchema = z.object({
  page: z.number().int().min(1).catch(1),
  size: z.number().int().min(5).max(100).catch(15),
  search: z.string().catch(''),
  status: z.enum(['all', 'ACTIVE', 'INACTIVE']).catch('all'),
})

export const Route = createFileRoute('/_dashboard/users')({
  validateSearch: usersSearchSchema,
  component: UsersPage,
})

function UsersPage() {
  const search = Route.useSearch()
  const navigate = Route.useNavigate()
  const [searchInput, setSearchInput] = React.useState(search.search)
  const [sheetOpen, setSheetOpen] = React.useState(false)
  const [editingUser, setEditingUser] = React.useState<UserResponse | null>(null)
  const [formError, setFormError] = React.useState<string | null>(null)
  const [firstName, setFirstName] = React.useState('')
  const [lastName, setLastName] = React.useState('')
  const [email, setEmail] = React.useState('')
  const [password, setPassword] = React.useState('')

  const usersQuery = useUsers({
    page: search.page,
    size: search.size,
    search: search.search || undefined,
    status: search.status,
  })

  const createUser = useCreateUser()
  const updateUser = useUpdateUser()
  const deactivateUser = useDeactivateUser()

  function openCreateSheet() {
    setEditingUser(null)
    setFirstName('')
    setLastName('')
    setEmail('')
    setPassword('')
    setFormError(null)
    setSheetOpen(true)
  }

  function openEditSheet(user: UserResponse) {
    setEditingUser(user)
    setFirstName(user.firstName)
    setLastName(user.lastName)
    setEmail(user.email)
    setPassword('')
    setFormError(null)
    setSheetOpen(true)
  }

  async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setFormError(null)

    try {
      if (editingUser) {
        await updateUser.mutateAsync({
          uuid: editingUser.uuid,
          payload: {
            firstName: firstName.trim(),
            lastName: lastName.trim(),
            email: email.trim(),
            status: editingUser.status,
          },
        })
      } else {
        await createUser.mutateAsync({
          firstName: firstName.trim(),
          lastName: lastName.trim(),
          email: email.trim(),
          password,
        })
      }

      setSheetOpen(false)
    } catch (err) {
      setFormError(err instanceof Error ? err.message : 'Erro ao salvar usuário.')
    }
  }

  const columns = React.useMemo<ColumnDef<UserResponse>[]>(
    () => [
      {
        id: 'name',
        header: 'Nome',
        cell: ({ row }) => (
          <div className="font-medium">
            {row.original.firstName} {row.original.lastName}
          </div>
        ),
      },
      {
        accessorKey: 'email',
        header: 'E-mail',
        cell: ({ row }) => <span className="text-muted-foreground">{row.original.email}</span>,
      },
      {
        accessorKey: 'status',
        header: 'Status',
        cell: ({ row }) => (
          <Badge variant={row.original.status === 'ACTIVE' ? 'success' : 'secondary'}>
            {row.original.status === 'ACTIVE' ? 'Ativo' : 'Inativo'}
          </Badge>
        ),
      },
      {
        accessorKey: 'createdAt',
        header: 'Criado em',
        cell: ({ row }) => (
          <span className="whitespace-nowrap text-xs text-muted-foreground">
            {formatDateTime(row.original.createdAt)}
          </span>
        ),
      },
      {
        id: 'actions',
        header: '',
        cell: ({ row }) => (
          <div className="flex justify-end gap-1">
            <Button
              variant="ghost"
              size="icon"
              onClick={() => openEditSheet(row.original)}
              aria-label="Editar usuário"
            >
              <Pencil className="h-4 w-4" />
            </Button>
            {row.original.status === 'ACTIVE' ? (
              <Button
                variant="ghost"
                size="icon"
                onClick={() => void deactivateUser.mutateAsync(row.original.uuid)}
                aria-label="Desativar usuário"
              >
                <UserX className="h-4 w-4 text-destructive" />
              </Button>
            ) : null}
          </div>
        ),
      },
    ],
    [deactivateUser],
  )

  const table = useReactTable({
    data: usersQuery.data?.content ?? [],
    columns,
    pageCount: usersQuery.data?.totalPages ?? -1,
    manualPagination: true,
    getCoreRowModel: getCoreRowModel(),
  })

  function applyFilters(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault()

    void navigate({
      search: (prev) => ({
        ...prev,
        page: 1,
        search: searchInput.trim(),
      }),
    })
  }

  return (
    <div className="space-y-4">
      <Card>
        <CardContent className="flex flex-wrap items-center justify-between gap-3 p-4">
          <form onSubmit={applyFilters} className="flex flex-wrap items-center gap-3">
            <Input
              placeholder="Buscar por nome ou e-mail"
              value={searchInput}
              onChange={(event) => setSearchInput(event.target.value)}
              className="w-full sm:w-64"
            />
            <select
              value={search.status}
              onChange={(event) =>
                void navigate({
                  search: (prev) => ({
                    ...prev,
                    page: 1,
                    status: event.target.value as 'all' | 'ACTIVE' | 'INACTIVE',
                  }),
                })
              }
              className="h-9 rounded-md border border-input bg-background px-3 text-sm"
            >
              <option value="all">Todos os status</option>
              <option value="ACTIVE">Ativos</option>
              <option value="INACTIVE">Inativos</option>
            </select>
            <Button type="submit" size="sm" variant="outline">
              <Search className="h-4 w-4" />
              Buscar
            </Button>
          </form>

          <Button size="sm" onClick={openCreateSheet}>
            <Plus className="h-4 w-4" />
            Novo usuário
          </Button>
        </CardContent>
      </Card>

      <Card>
        <CardContent className="p-0">
          {usersQuery.isLoading ? (
            <LoadingState message="Carregando usuários..." />
          ) : usersQuery.isError ? (
            <ErrorState message={usersQuery.error.message} onRetry={() => void usersQuery.refetch()} />
          ) : (usersQuery.data?.content.length ?? 0) === 0 ? (
            <EmptyState title="Nenhum usuário encontrado" />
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
                    <TableRow key={row.id}>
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
                  Página {search.page} de {Math.max(1, usersQuery.data?.totalPages ?? 1)} •{' '}
                  {usersQuery.data?.totalElements ?? 0} registros
                </span>
                <div className="flex items-center gap-2">
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={usersQuery.data?.first ?? true}
                    onClick={() => void navigate({ search: (prev) => ({ ...prev, page: Math.max(1, prev.page - 1) }) })}
                  >
                    <ChevronLeft className="h-4 w-4" />
                    Anterior
                  </Button>
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={usersQuery.data?.last ?? true}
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
        open={sheetOpen}
        onClose={() => setSheetOpen(false)}
        title={editingUser ? 'Editar usuário' : 'Novo usuário'}
        description={editingUser ? editingUser.email : 'Preencha os dados para cadastrar um usuário.'}
      >
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="firstName">Nome</Label>
            <Input
              id="firstName"
              value={firstName}
              onChange={(event) => setFirstName(event.target.value)}
              required
            />
          </div>
          <div className="space-y-2">
            <Label htmlFor="lastName">Sobrenome</Label>
            <Input
              id="lastName"
              value={lastName}
              onChange={(event) => setLastName(event.target.value)}
              required
            />
          </div>
          <div className="space-y-2">
            <Label htmlFor="userEmail">E-mail</Label>
            <Input
              id="userEmail"
              type="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              required
            />
          </div>
          {!editingUser ? (
            <div className="space-y-2">
              <Label htmlFor="userPassword">Senha</Label>
              <Input
                id="userPassword"
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                required
              />
            </div>
          ) : null}

          {formError ? (
            <p className="rounded-md bg-destructive/10 px-3 py-2 text-xs text-destructive">
              {formError}
            </p>
          ) : null}

          <div className="flex justify-end gap-2 pt-2">
            <Button type="button" variant="outline" onClick={() => setSheetOpen(false)}>
              Cancelar
            </Button>
            <Button type="submit" disabled={createUser.isPending || updateUser.isPending}>
              {editingUser ? 'Salvar alterações' : 'Cadastrar'}
            </Button>
          </div>
        </form>
      </Sheet>
    </div>
  )
}
