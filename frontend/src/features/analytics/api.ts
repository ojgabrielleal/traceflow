import { useQuery } from '@tanstack/react-query'
import { apiRequest, buildQueryString, type PageResponse } from '@/lib/api'
import { getPeriodRange } from '@/lib/utils'

export interface TopPageMetric {
  pageUrl: string
  count: number
}

export interface MonitoringMetricsResponse {
  totalEvents: number
  uniqueDevices: number
  uniqueSessions: number
  eventsByType: Record<string, number>
  topPages: TopPageMetric[]
}

export interface MonitoringEventResponse {
  uuid: string
  visitorDeviceId: string
  sessionId: string
  eventType: string
  pageUrl: string
  referrer: string | null
  ipAddress: string | null
  location: Record<string, unknown> | null
  requestData: Record<string, unknown> | null
  occurredAt: string
  createdAt: string
}

export function useMonitoringMetrics(period: string) {
  return useQuery({
    queryKey: ['monitoring-metrics', period],
    queryFn: () => {
      const { startDate, endDate } = getPeriodRange(period)
      const query = buildQueryString({ startDate, endDate })

      return apiRequest<MonitoringMetricsResponse>(`/api/monitoring-events/metrics${query}`)
    },
  })
}

export function useRecentEvents(period: string) {
  return useQuery({
    queryKey: ['monitoring-events-series', period],
    queryFn: () => {
      const { startDate, endDate } = getPeriodRange(period)
      const query = buildQueryString({
        page: 0,
        size: 100,
        sort: 'occurredAt,desc',
        startDate,
        endDate,
      })

      return apiRequest<PageResponse<MonitoringEventResponse>>(`/api/monitoring-events${query}`)
    },
  })
}
