import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { apiRequest, buildQueryString, type PageResponse } from '@/lib/api'

export type UserStatus = 'ACTIVE' | 'INACTIVE'

export interface UserResponse {
  uuid: string
  email: string
  firstName: string
  lastName: string
  status: UserStatus
  createdAt: string
  updatedAt: string
}

export interface UserPayload {
  email: string
  firstName: string
  lastName: string
  password?: string
  status?: UserStatus
}

export interface UsersQueryParams {
  page: number
  size: number
  search?: string
  status?: string
}

export function useUsers(params: UsersQueryParams) {
  return useQuery({
    queryKey: ['users', params],
    queryFn: () => {
      const query = buildQueryString({
        page: params.page - 1,
        size: params.size,
        sort: 'createdAt,desc',
        search: params.search,
        status: params.status === 'all' ? undefined : params.status,
      })

      return apiRequest<PageResponse<UserResponse>>(`/api/users${query}`)
    },
  })
}

export function useCreateUser() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (payload: UserPayload) =>
      apiRequest<UserResponse>('/api/users', {
        method: 'POST',
        body: payload,
      }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['users'] })
    },
  })
}

export function useUpdateUser() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: ({ uuid, payload }: { uuid: string; payload: UserPayload }) =>
      apiRequest<UserResponse>(`/api/users/${uuid}`, {
        method: 'PUT',
        body: payload,
      }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['users'] })
    },
  })
}

export function useDeactivateUser() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (uuid: string) =>
      apiRequest<void>(`/api/users/${uuid}`, {
        method: 'DELETE',
      }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['users'] })
    },
  })
}
