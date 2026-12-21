import { apiRequest } from '@/lib/api'

export interface MonitoredActionItem {
  uuid: string
  apiKeyId: string
  name: string
  triggerType: string
  selector: string
  urlPattern: string | null
  active: boolean
  createdAt: string
  updatedAt: string
}

export interface MonitoredActionPageResponse {
  content: MonitoredActionItem[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export interface CreateMonitoredActionPayload {
  apiKeyId: string
  name: string
  triggerType: string
  selector: string
  urlPattern?: string | null
  active?: boolean
}

export interface UpdateMonitoredActionPayload {
  name: string
  triggerType: string
  selector: string
  urlPattern?: string | null
  active?: boolean
}

export function listMonitoredActions(apiKeyId?: string): Promise<MonitoredActionPageResponse> {
  const query = apiKeyId ? `?apiKeyId=${encodeURIComponent(apiKeyId)}&size=100` : '?size=100'
  return apiRequest<MonitoredActionPageResponse>(`/api/monitored-actions${query}`)
}

export function createMonitoredAction(payload: CreateMonitoredActionPayload): Promise<MonitoredActionItem> {
  return apiRequest<MonitoredActionItem>('/api/monitored-actions', {
    method: 'POST',
    body: payload,
  })
}

export function updateMonitoredAction(
  uuid: string,
  payload: UpdateMonitoredActionPayload,
): Promise<MonitoredActionItem> {
  return apiRequest<MonitoredActionItem>(`/api/monitored-actions/${uuid}`, {
    method: 'PUT',
    body: payload,
  })
}

export function updateMonitoredActionStatus(uuid: string, active: boolean): Promise<MonitoredActionItem> {
  return apiRequest<MonitoredActionItem>(`/api/monitored-actions/${uuid}/status?active=${active}`, {
    method: 'PATCH',
  })
}

export function deleteMonitoredAction(uuid: string): Promise<void> {
  return apiRequest<void>(`/api/monitored-actions/${uuid}`, {
    method: 'DELETE',
  })
}
