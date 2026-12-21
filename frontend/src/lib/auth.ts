export interface AuthSession {
  accessToken: string
  refreshToken: string
  tokenType: string
  email?: string
}

const SESSION_STORAGE_KEY = 'traceflow.auth.session'

export function getStoredSession(): AuthSession | null {
  try {
    const raw = window.localStorage.getItem(SESSION_STORAGE_KEY)

    if (!raw) {
      return null
    }

    return JSON.parse(raw) as AuthSession
  } catch {
    return null
  }
}

export function setStoredSession(session: AuthSession): void {
  window.localStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(session))
}

export function clearStoredSession(): void {
  window.localStorage.removeItem(SESSION_STORAGE_KEY)
}

export function isAuthenticated(): boolean {
  return Boolean(getStoredSession()?.accessToken)
}
