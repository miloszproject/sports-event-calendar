import type { EventDetail, EventSummary } from '../types/events'

type CalendarEvent = EventSummary | EventDetail

function formatGoogleDate(value: string): string {
  return value.replace(/[-:]/g, '').replace(/\.\d{3}/, '')
}

export function buildGoogleCalendarUrl(event: CalendarEvent): string {
  const start = new Date(event.startTimeUtc)
  const end = new Date(start.getTime() + 2 * 60 * 60 * 1000)

  const title = [
    event.homeTeam?.name ?? 'TBD',
    'vs',
    event.awayTeam?.name ?? 'TBD',
  ].join(' ')

  const details = [
    `Sport: ${event.sport}`,
    `Competition: ${event.competitionName}`,
    `Season: ${event.season}`,
    event.stageName ? `Stage: ${event.stageName}` : null,
    event.status ? `Status: ${event.status}` : null,
  ].filter(Boolean).join('\n')

  const location = event.venue
    ? `${event.venue.name}, ${event.venue.city}, ${event.venue.countryCode}`
    : ''

  const params = new URLSearchParams({
    action: 'TEMPLATE',
    text: title,
    dates: `${formatGoogleDate(start.toISOString())}/${formatGoogleDate(end.toISOString())}`,
    details,
    location,
    ctz: event.venue?.timezone ?? 'UTC',
  })

  return `https://calendar.google.com/calendar/render?${params.toString()}`
}
