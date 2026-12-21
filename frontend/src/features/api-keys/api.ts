import { apiRequest } from '@/lib/api'

export interface ApiKeyItem {
  uuid: string
  name: string
  keyPrefix: string
  active: boolean
  createdAt: string
  revokedAt: string | null
}

export interface CreatedApiKeyResponse {
  uuid: string
  name: string
  keyPrefix: string
  apiKey: string
  active: boolean
  createdAt: string
}

export function listApiKeys(): Promise<ApiKeyItem[]> {
  return apiRequest<ApiKeyItem[]>('/api/api-keys')
}

export function createApiKey(name: string): Promise<CreatedApiKeyResponse> {
  return apiRequest<CreatedApiKeyResponse>('/api/api-keys', {
    method: 'POST',
    body: { name },
  })
}

export function revokeApiKey(uuid: string): Promise<void> {
  return apiRequest<void>(`/api/api-keys/${uuid}`, {
    method: 'DELETE',
  })
}
