import { useEffect, useState, type FormEvent } from 'react'
import { createFileRoute } from '@tanstack/react-router'
import { Loader2, MousePointerClick, Pencil, Power, Trash2 } from 'lucide-react'
import { listApiKeys, type ApiKeyItem } from '@/features/api-keys/api'
import {
  createMonitoredAction,
  deleteMonitoredAction,
  listMonitoredActions,
  updateMonitoredAction,
  updateMonitoredActionStatus,
  type MonitoredActionItem,
} from '@/features/actions/api'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'

export const Route = createFileRoute('/_dashboard/actions')({
  component: MonitoredActionsPage,
})

function MonitoredActionsPage() {
  const [apiKeys, setApiKeys] = useState<ApiKeyItem[]>([])
  const [actions, setActions] = useState<MonitoredActionItem[]>([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [busyUuid, setBusyUuid] = useState<string | null>(null)
  const [editingUuid, setEditingUuid] = useState<string | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)

  const [apiKeyId, setApiKeyId] = useState('')
  const [name, setName] = useState('')
  const [triggerType, setTriggerType] = useState('click')
  const [selector, setSelector] = useState('')
  const [urlPattern, setUrlPattern] = useState('')

  useEffect(() => {
    void loadData()
  }, [])

  async function loadData() {
    setLoading(true)
    setErrorMessage(null)

    try {
      const [keys, actionsPage] = await Promise.all([listApiKeys(), listMonitoredActions()])
      setApiKeys(keys)
      setActions(actionsPage.content)

      if (!apiKeyId && keys.length > 0) {
        const firstActive = keys.find((key) => key.active) ?? keys[0]
        setApiKeyId(firstActive.uuid)
      }
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Erro ao carregar ações monitoradas.')
    } finally {
      setLoading(false)
    }
  }

  function resetForm() {
    setEditingUuid(null)
    setName('')
    setTriggerType('click')
    setSelector('')
    setUrlPattern('')
  }

  function handleStartEdit(action: MonitoredActionItem) {
    setEditingUuid(action.uuid)
    setApiKeyId(action.apiKeyId)
    setName(action.name)
    setTriggerType(action.triggerType)
    setSelector(action.selector)
    setUrlPattern(action.urlPattern ?? '')
    setErrorMessage(null)
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    const trimmedName = name.trim()
    const trimmedSelector = selector.trim()

    if (!trimmedName || !trimmedSelector) {
      return
    }

    if (!editingUuid && !apiKeyId) {
      setErrorMessage('Selecione uma API Key para vincular a ação.')
      return
    }

    setSaving(true)
    setErrorMessage(null)

    try {
      if (editingUuid) {
        await updateMonitoredAction(editingUuid, {
          name: trimmedName,
          triggerType,
          selector: trimmedSelector,
          urlPattern: urlPattern.trim() || null,
        })
      } else {
        await createMonitoredAction({
          apiKeyId,
          name: trimmedName,
          triggerType,
          selector: trimmedSelector,
          urlPattern: urlPattern.trim() || null,
          active: true,
        })
      }

      resetForm()
      await loadData()
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Erro ao salvar ação monitorada.')
    } finally {
      setSaving(false)
    }
  }

  async function handleToggleStatus(action: MonitoredActionItem) {
    setBusyUuid(action.uuid)
    setErrorMessage(null)

    try {
      await updateMonitoredActionStatus(action.uuid, !action.active)
      await loadData()
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Erro ao alterar status da ação.')
    } finally {
      setBusyUuid(null)
    }
  }

  async function handleDelete(uuid: string) {
    setBusyUuid(uuid)
    setErrorMessage(null)

    try {
      await deleteMonitoredAction(uuid)

      if (editingUuid === uuid) {
        resetForm()
      }

      await loadData()
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Erro ao excluir ação monitorada.')
    } finally {
      setBusyUuid(null)
    }
  }

  function resolveApiKeyName(id: string): string {
    return apiKeys.find((key) => key.uuid === id)?.name ?? 'API Key removida'
  }

  return (
    <div className="space-y-6">
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2 text-base">
            <MousePointerClick className="h-4 w-4 text-primary" />
            {editingUuid ? 'Editar ação monitorada' : 'Nova ação monitorada'}
          </CardTitle>
          <CardDescription>
            Configure elementos que o SDK deve monitorar automaticamente sem alterar o script do site.
          </CardDescription>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit} className="grid gap-4 md:grid-cols-2">
            <div className="space-y-2">
              <Label htmlFor="action-api-key">API Key</Label>
              <select
                id="action-api-key"
                value={apiKeyId}
                onChange={(event) => setApiKeyId(event.target.value)}
                disabled={Boolean(editingUuid) || apiKeys.length === 0}
                className="flex h-9 w-full rounded-md border border-input bg-background px-3 py-1 text-sm shadow-sm focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-ring disabled:opacity-50"
              >
                {apiKeys.length === 0 && <option value="">Nenhuma API Key cadastrada</option>}
                {apiKeys.map((key) => (
                  <option key={key.uuid} value={key.uuid}>
                    {key.name} ({key.keyPrefix}...)
                  </option>
                ))}
              </select>
            </div>

            <div className="space-y-2">
              <Label htmlFor="action-name">Nome da ação</Label>
              <Input
                id="action-name"
                placeholder="Ex.: Clique no botão comprar"
                value={name}
                onChange={(event) => setName(event.target.value)}
                required
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="action-selector">Seletor CSS do elemento</Label>
              <Input
                id="action-selector"
                placeholder='Ex.: #btn-comprar ou [data-tf="cta"]'
                value={selector}
                onChange={(event) => setSelector(event.target.value)}
                required
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="action-trigger">Gatilho</Label>
              <select
                id="action-trigger"
                value={triggerType}
                onChange={(event) => setTriggerType(event.target.value)}
                className="flex h-9 w-full rounded-md border border-input bg-background px-3 py-1 text-sm shadow-sm focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-ring"
              >
                <option value="click">Clique (click)</option>
              </select>
            </div>

            <div className="space-y-2 md:col-span-2">
              <Label htmlFor="action-url-pattern">Filtro de página/caminho (opcional)</Label>
              <Input
                id="action-url-pattern"
                placeholder="Ex.: /checkout"
                value={urlPattern}
                onChange={(event) => setUrlPattern(event.target.value)}
              />
            </div>

            {errorMessage && (
              <p className="text-sm text-destructive md:col-span-2">{errorMessage}</p>
            )}

            <div className="flex items-center gap-2 md:col-span-2">
              <Button type="submit" disabled={saving || (!editingUuid && !apiKeyId)}>
                {saving && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                {editingUuid ? 'Salvar alterações' : 'Adicionar ação'}
              </Button>
              {editingUuid && (
                <Button type="button" variant="outline" onClick={resetForm}>
                  Cancelar edição
                </Button>
              )}
            </div>
          </form>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle className="text-base">Ações configuradas</CardTitle>
          <CardDescription>
            Apenas ações ativas são retornadas para o SDK e capturadas nos sites monitorados.
          </CardDescription>
        </CardHeader>
        <CardContent>
          {loading ? (
            <div className="flex items-center justify-center py-8 text-sm text-muted-foreground">
              <Loader2 className="mr-2 h-4 w-4 animate-spin" />
              Carregando ações monitoradas...
            </div>
          ) : actions.length === 0 ? (
            <div className="py-8 text-center text-sm text-muted-foreground">
              Nenhuma ação monitorada cadastrada ainda.
            </div>
          ) : (
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Nome</TableHead>
                  <TableHead>Seletor</TableHead>
                  <TableHead>Página</TableHead>
                  <TableHead>API Key</TableHead>
                  <TableHead>Status</TableHead>
                  <TableHead className="text-right">Ações</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {actions.map((action) => {
                  const isBusy = busyUuid === action.uuid

                  return (
                    <TableRow key={action.uuid}>
                      <TableCell className="font-medium">
                        <div>{action.name}</div>
                        <div className="text-xs text-muted-foreground">{action.triggerType}</div>
                      </TableCell>
                      <TableCell className="font-mono text-xs">{action.selector}</TableCell>
                      <TableCell className="text-xs text-muted-foreground">
                        {action.urlPattern ?? 'Todas as páginas'}
                      </TableCell>
                      <TableCell className="text-xs">{resolveApiKeyName(action.apiKeyId)}</TableCell>
                      <TableCell>
                        <Badge variant={action.active ? 'default' : 'secondary'}>
                          {action.active ? 'Ativa' : 'Inativa'}
                        </Badge>
                      </TableCell>
                      <TableCell className="text-right">
                        <div className="flex items-center justify-end gap-1">
                          <Button
                            type="button"
                            variant="ghost"
                            size="icon"
                            disabled={isBusy}
                            onClick={() => handleStartEdit(action)}
                            title="Editar"
                          >
                            <Pencil className="h-4 w-4" />
                          </Button>
                          <Button
                            type="button"
                            variant="ghost"
                            size="icon"
                            disabled={isBusy}
                            onClick={() => void handleToggleStatus(action)}
                            title={action.active ? 'Desativar' : 'Ativar'}
                          >
                            <Power className="h-4 w-4" />
                          </Button>
                          <Button
                            type="button"
                            variant="ghost"
                            size="icon"
                            disabled={isBusy}
                            onClick={() => void handleDelete(action.uuid)}
                            title="Excluir"
                          >
                            <Trash2 className="h-4 w-4 text-destructive" />
                          </Button>
                        </div>
                      </TableCell>
                    </TableRow>
                  )
                })}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>
    </div>
  )
}
