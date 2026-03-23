import { apiClient } from './client'
import type { CalendarDay, CalendarMonth, CreateEventPayload, EventDetail, EventSummary } from '../types/events'

export async function fetchEvents(): Promise<EventSummary[]> {
  const response = await apiClient.get<EventSummary[]>('/api/events')
  return response.data
}

export async function fetchEvent(id: string): Promise<EventDetail> {
  const response = await apiClient.get<EventDetail>(`/api/events/${id}`)
  return response.data
}

export async function createEvent(payload: CreateEventPayload): Promise<EventDetail> {
  const response = await apiClient.post<EventDetail>('/api/events', payload)
  return response.data
}

interface CalendarQuery {
  sport?: string
  competition?: string
  season?: number | null
}

function buildCalendarParams(query: CalendarQuery) {
  return {
    ...(query.sport ? { sport: query.sport } : {}),
    ...(query.competition ? { competition: query.competition } : {}),
    ...(query.season ? { season: query.season } : {}),
  }
}

export async function fetchCalendarMonth(year: number, month: number, query: CalendarQuery): Promise<CalendarMonth> {
  const response = await apiClient.get<CalendarMonth>('/api/calendar/month', {
    params: {
      year,
      month,
      ...buildCalendarParams(query),
    },
  })
  return response.data
}

export async function fetchCalendarDay(date: string, query: CalendarQuery): Promise<CalendarDay> {
  const response = await apiClient.get<CalendarDay>('/api/calendar/day', {
    params: {
      date,
      ...buildCalendarParams(query),
    },
  })
  return response.data
}
