import { clsx, type ClassValue } from 'clsx'
import { twMerge } from 'tailwind-merge'

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs))
}

export function formatDateTime(value: string | null | undefined): string {
  if (!value) {
    return '—'
  }

  return new Intl.DateTimeFormat('pt-BR', {
    dateStyle: 'short',
    timeStyle: 'short',
  }).format(new Date(value))
}

export function formatNumber(value: number): string {
  return new Intl.NumberFormat('pt-BR').format(value)
}

export function getPeriodRange(period: string): { startDate: string; endDate: string } {
  const now = new Date()
  const start = new Date(now)

  if (period === '24h') {
    start.setHours(now.getHours() - 24)
  } else if (period === '30d') {
    start.setDate(now.getDate() - 30)
  } else {
    start.setDate(now.getDate() - 7)
  }

  return {
    startDate: start.toISOString(),
    endDate: now.toISOString(),
  }
}
