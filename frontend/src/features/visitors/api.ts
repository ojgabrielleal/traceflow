import { useQuery } from '@tanstack/react-query'
import { apiRequest, buildQueryString, type PageResponse } from '@/lib/api'

export interface VisitorDeviceResponse {
  uuid: string
  deviceToken: string
  fingerprintHash: string | null
  userId: string | null
  userAgent: string | null
  language: string | null
  timezone: string | null
  screenResolution: string | null
  lastIp: string | null
  lastLocation: Record<string, unknown> | null
  firstSeenAt: string
  lastSeenAt: string
}

export interface VisitorsQueryParams {
  page: number
  size: number
  deviceToken?: string
  userId?: string
}

export function useVisitorDevices(params: VisitorsQueryParams) {
  return useQuery({
    queryKey: ['visitor-devices', params],
    queryFn: () => {
      const query = buildQueryString({
        page: params.page - 1,
        size: params.size,
        sort: 'lastSeenAt,desc',
        deviceToken: params.deviceToken,
        userId: params.userId,
      })

      return apiRequest<PageResponse<VisitorDeviceResponse>>(`/api/visitor-devices${query}`)
    },
  })
}
