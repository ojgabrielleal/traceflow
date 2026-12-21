import { clearStoredSession, getStoredSession, setStoredSession } from './auth'

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080').replace(/\/$/, '')

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}

export class ApiError extends Error {
  status: number

  constructor(message: string, status: number) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

type RequestOptions = Omit<RequestInit, 'body'> & {
  body?: unknown
  skipAuth?: boolean
}

async function tryRefreshToken(): Promise<string | null> {
  const session = getStoredSession()

  if (!session?.refreshToken) {
    return null
  }

  const response = await fetch(`${API_BASE_URL}/api/auth/renew`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ refreshToken: session.refreshToken }),
  })

  if (!response.ok) {
    clearStoredSession()
    return null
  }

  const renewed = await response.json()

  setStoredSession({
    ...session,
    accessToken: renewed.accessToken,
    refreshToken: renewed.refreshToken,
    tokenType: renewed.tokenType,
  })

  return renewed.accessToken as string
}

export async function apiRequest<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const session = getStoredSession()
  const headers = new Headers(options.headers)

  if (options.body !== undefined && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }

  if (!options.skipAuth && session?.accessToken) {
    headers.set('Authorization', `${session.tokenType || 'Bearer'} ${session.accessToken}`)
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers,
    body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
  })

  if ((response.status === 401 || response.status === 403) && !options.skipAuth && session?.refreshToken) {
    const newAccessToken = await tryRefreshToken()

    if (newAccessToken) {
      headers.set('Authorization', `Bearer ${newAccessToken}`)

      const retryResponse = await fetch(`${API_BASE_URL}${path}`, {
        ...options,
        headers,
        body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
      })

      if (retryResponse.ok) {
        if (retryResponse.status === 204) {
          return undefined as T
        }

        return (await retryResponse.json()) as T
      }
    }
  }

  if (!response.ok) {
    let message = `Erro na requisição (${response.status})`

    try {
      const errorPayload = await response.json()

      if (typeof errorPayload?.message === 'string' && errorPayload.message.length > 0) {
        message = errorPayload.message
      }
    } catch {
      // ignore non-json error body
    }

    throw new ApiError(message, response.status)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return (await response.json()) as T
}

export function buildQueryString(params: Record<string, string | number | undefined | null>): string {
  const searchParams = new URLSearchParams()

  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined && value !== null && String(value).trim() !== '') {
      searchParams.set(key, String(value))
    }
  }

  const query = searchParams.toString()

  return query ? `?${query}` : ''
}
