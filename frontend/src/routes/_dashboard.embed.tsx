import { useEffect, useState, type FormEvent } from 'react'
import { createFileRoute } from '@tanstack/react-router'
import { Check, Code2, Copy, KeyRound, Loader2, Trash2 } from 'lucide-react'
import {
  createApiKey,
  listApiKeys,
  revokeApiKey,
  type ApiKeyItem,
  type CreatedApiKeyResponse,
} from '@/features/api-keys/api'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080').replace(/\/$/, '')

function buildEmbedSnippet(apiKey: string): string {
  return `<script>
  (function () {
    window.TraceFlowConfig = {
      endpoint: '${API_BASE_URL}/api/monitoring-events',
      apiKey: '${apiKey}',
    };

    var script = document.createElement('script');
    script.src = '${API_BASE_URL}/sdk/traceflow-monitoring.js';
    script.async = true;
    document.head.appendChild(script);
  })();
</script>`
}

export const Route = createFileRoute('/_dashboard/embed')({
  component: EmbedScriptPage,
})

function EmbedScriptPage() {
  const [copiedSnippet, setCopiedSnippet] = useState(false)
  const [copiedKey, setCopiedKey] = useState(false)
  const [keyName, setKeyName] = useState('')
  const [apiKeys, setApiKeys] = useState<ApiKeyItem[]>([])
  const [loadingKeys, setLoadingKeys] = useState(true)
  const [creating, setCreating] = useState(false)
  const [revokingUuid, setRevokingUuid] = useState<string | null>(null)
  const [newlyCreated, setNewlyCreated] = useState<CreatedApiKeyResponse | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)

  const embedSnippet = buildEmbedSnippet(newlyCreated?.apiKey ?? 'SUA_API_KEY')

  useEffect(() => {
    void loadKeys()
  }, [])

  async function loadKeys() {
    setLoadingKeys(true)
    setErrorMessage(null)

    try {
      const items = await listApiKeys()
      setApiKeys(items)
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Erro ao carregar API Keys.')
    } finally {
      setLoadingKeys(false)
    }
  }

  async function handleGenerateKey(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    const trimmedName = keyName.trim()

    if (!trimmedName) {
      return
    }

    setCreating(true)
    setErrorMessage(null)

    try {
      const created = await createApiKey(trimmedName)
      setNewlyCreated(created)
      setKeyName('')
      await loadKeys()
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Erro ao gerar API Key.')
    } finally {
      setCreating(false)
    }
  }

  async function handleRevoke(uuid: string) {
    setRevokingUuid(uuid)
    setErrorMessage(null)

    try {
      await revokeApiKey(uuid)

      if (newlyCreated?.uuid === uuid) {
        setNewlyCreated(null)
      }

      await loadKeys()
    } catch (error) {
      setErrorMessage(error instanceof Error ? error.message : 'Erro ao revogar API Key.')
    } finally {
      setRevokingUuid(null)
    }
  }

  async function handleCopySnippet() {
    try {
      await navigator.clipboard.writeText(embedSnippet)
      setCopiedSnippet(true)
      window.setTimeout(() => setCopiedSnippet(false), 2000)
    } catch {
      setCopiedSnippet(false)
    }
  }

  async function handleCopyRawKey() {
    if (!newlyCreated) {
      return
    }

    try {
      await navigator.clipboard.writeText(newlyCreated.apiKey)
      setCopiedKey(true)
      window.setTimeout(() => setCopiedKey(false), 2000)
    } catch {
      setCopiedKey(false)
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-1">
        <div className="flex items-center gap-2">
          <Code2 className="h-5 w-5 text-primary" />
          <h2 className="text-xl font-semibold tracking-tight">Script de Incorporação</h2>
          <Badge variant="secondary">SDK</Badge>
        </div>
        <p className="text-sm text-muted-foreground">
          Gere uma API Key e copie o trecho abaixo na página que você deseja monitorar com o TraceFlow.
        </p>
      </div>

      <Card>
        <CardHeader>
          <div className="flex items-center gap-2">
            <KeyRound className="h-4 w-4 text-primary" />
            <CardTitle className="text-base">API Keys</CardTitle>
          </div>
          <CardDescription>
            A chave completa é exibida uma única vez no momento da geração. Armazene-a em local seguro.
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <form onSubmit={handleGenerateKey} className="flex flex-col gap-3 sm:flex-row sm:items-end">
            <div className="flex-1 space-y-1.5">
              <Label htmlFor="api-key-name">Nome da chave</Label>
              <Input
                id="api-key-name"
                placeholder="Ex.: Site Principal"
                value={keyName}
                onChange={(event) => setKeyName(event.target.value)}
                maxLength={100}
                required
              />
            </div>
            <Button type="submit" disabled={creating || !keyName.trim()}>
              {creating ? (
                <>
                  <Loader2 className="h-4 w-4 animate-spin" />
                  Gerando...
                </>
              ) : (
                <>
                  <KeyRound className="h-4 w-4" />
                  Gerar API Key
                </>
              )}
            </Button>
          </form>

          {errorMessage && (
            <div className="rounded-md border border-destructive/40 bg-destructive/10 px-3 py-2 text-sm text-destructive">
              {errorMessage}
            </div>
          )}

          {newlyCreated && (
            <div className="space-y-2 rounded-md border border-primary/30 bg-primary/5 p-3">
              <div className="flex items-center justify-between gap-2">
                <p className="text-xs font-medium text-foreground">
                  Chave gerada para <strong>{newlyCreated.name}</strong> — copie agora, ela não será exibida novamente:
                </p>
                <Button size="sm" variant={copiedKey ? 'secondary' : 'outline'} onClick={handleCopyRawKey}>
                  {copiedKey ? (
                    <>
                      <Check className="h-3.5 w-3.5" />
                      Copiada!
                    </>
                  ) : (
                    <>
                      <Copy className="h-3.5 w-3.5" />
                      Copiar chave
                    </>
                  )}
                </Button>
              </div>
              <code className="block break-all rounded bg-muted px-3 py-2 text-xs text-foreground">
                {newlyCreated.apiKey}
              </code>
            </div>
          )}

          <div className="rounded-md border">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Nome</TableHead>
                  <TableHead>Prefixo</TableHead>
                  <TableHead>Status</TableHead>
                  <TableHead>Criada em</TableHead>
                  <TableHead className="w-24 text-right">Ações</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {loadingKeys ? (
                  <TableRow>
                    <TableCell colSpan={5} className="text-center text-sm text-muted-foreground">
                      Carregando API Keys...
                    </TableCell>
                  </TableRow>
                ) : apiKeys.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={5} className="text-center text-sm text-muted-foreground">
                      Nenhuma API Key cadastrada ainda.
                    </TableCell>
                  </TableRow>
                ) : (
                  apiKeys.map((item) => (
                    <TableRow key={item.uuid}>
                      <TableCell className="font-medium">{item.name}</TableCell>
                      <TableCell>
                        <code className="text-xs">{item.keyPrefix}...</code>
                      </TableCell>
                      <TableCell>
                        <Badge variant={item.active ? 'default' : 'secondary'}>
                          {item.active ? 'Ativa' : 'Revogada'}
                        </Badge>
                      </TableCell>
                      <TableCell className="text-xs text-muted-foreground">
                        {new Date(item.createdAt).toLocaleString('pt-BR')}
                      </TableCell>
                      <TableCell className="text-right">
                        {item.active && (
                          <Button
                            size="sm"
                            variant="ghost"
                            disabled={revokingUuid === item.uuid}
                            onClick={() => handleRevoke(item.uuid)}
                          >
                            <Trash2 className="h-3.5 w-3.5 text-destructive" />
                            Revogar
                          </Button>
                        )}
                      </TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </div>
        </CardContent>
      </Card>

      <Card>
        <CardHeader className="flex flex-row items-start justify-between gap-4 space-y-0">
          <div className="space-y-1">
            <CardTitle className="text-base">Código HTML</CardTitle>
            <CardDescription>
              Insira antes da tag de fechamento <code>&lt;/head&gt;</code> ou no final do{' '}
              <code>&lt;body&gt;</code> do site monitorado.
            </CardDescription>
          </div>
          <Button onClick={handleCopySnippet} size="sm" variant={copiedSnippet ? 'secondary' : 'default'}>
            {copiedSnippet ? (
              <>
                <Check className="h-4 w-4" />
                Copiado!
              </>
            ) : (
              <>
                <Copy className="h-4 w-4" />
                Copiar código
              </>
            )}
          </Button>
        </CardHeader>
        <CardContent className="space-y-4">
          <pre className="overflow-x-auto rounded-md border bg-muted p-4 text-xs leading-relaxed text-foreground">
            <code>{embedSnippet}</code>
          </pre>

          <div className="rounded-md border bg-background p-4 text-sm text-muted-foreground">
            <p className="font-medium text-foreground">Próximos passos</p>
            <ul className="mt-2 list-disc space-y-1 pl-5">
              <li>
                {newlyCreated
                  ? 'O snippet acima já está preenchido com a API Key recém-gerada.'
                  : 'Gere uma API Key acima para preencher o snippet automaticamente ou substitua SUA_API_KEY.'}
              </li>
              <li>
                Após publicar a página, os eventos recebidos aparecerão automaticamente em{' '}
                <strong>Eventos</strong> e <strong>Visão Geral</strong>.
              </li>
            </ul>
          </div>
        </CardContent>
      </Card>
    </div>
  )
}
