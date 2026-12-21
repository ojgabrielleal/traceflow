import { useQuery } from '@tanstack/react-query'
import { apiRequest, buildQueryString, type PageResponse } from '@/lib/api'
import type { MonitoringEventResponse } from '@/features/analytics/api'

export interface EventsQueryParams {
  page: number
  size: number
  eventType?: string
  sessionId?: string
  visitorDeviceId?: string
}

export function useMonitoringEvents(params: EventsQueryParams) {
  return useQuery({
    queryKey: ['monitoring-events', params],
    queryFn: () => {
      const query = buildQueryString({
        page: params.page - 1,
        size: params.size,
        sort: 'occurredAt,desc',
        eventType: params.eventType,
        sessionId: params.sessionId,
        visitorDeviceId: params.visitorDeviceId,
      })

      return apiRequest<PageResponse<MonitoringEventResponse>>(`/api/monitoring-events${query}`)
    },
  })
}
