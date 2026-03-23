export type EventStatus = 'SCHEDULED' | 'LIVE' | 'FINISHED' | 'POSTPONED' | 'CANCELLED'
export type CompetitionType = 'LEAGUE' | 'CUP' | 'TOURNAMENT'
export type CompetitionScope = 'DOMESTIC' | 'INTERNATIONAL'

export interface EventTeam {
  name: string
  officialName: string | null
  slug: string | null
  shortName: string | null
  countryCode: string | null
}

export interface Venue {
  name: string
  city: string
  countryCode: string
  timezone: string
}

export interface EventSummary {
  id: number
  competitionName: string
  sport: string
  competitionCountryCode: string | null
  competitionLevel: number | null
  stageName: string | null
  season: number
  status: EventStatus
  startTimeUtc: string
  dateVenue: string
  timeVenueUtc: string
  timeVenueLocal: string | null
  homeTeam: EventTeam | null
  awayTeam: EventTeam | null
  venue: Venue | null
  homeScore: number | null
  awayScore: number | null
}

export interface EventDetail extends EventSummary {
  originCompetitionId: string | null
  createdAt: string
  updatedAt: string
}

export interface CalendarEventPreview {
  id: number
  competitionName: string
  stageName: string | null
  status: EventStatus
  kickoffTime: string
  homeTeamName: string
  awayTeamName: string
}

export interface CalendarDaySummary {
  date: string
  eventCount: number
  previews: CalendarEventPreview[]
}

export interface CalendarMonth {
  year: number
  month: number
  days: CalendarDaySummary[]
}

export interface CalendarDay {
  date: string
  totalEvents: number
  events: EventSummary[]
}

export interface CreateEventPayload {
  competitionName: string
  sport: string
  competitionType: CompetitionType
  scope: CompetitionScope
  stageName: string
  homeTeamName: string
  homeTeamShortName: string
  homeTeamCountryCode: string
  awayTeamName: string
  awayTeamShortName: string
  awayTeamCountryCode: string
  venueName: string
  venueCity: string
  venueCountryCode: string
  venueTimezone: string
  season: number
  status: EventStatus
  startTimeUtc: string
  dateVenue: string
  timeVenueLocal: string
  homeScore: number | null
  awayScore: number | null
  originCompetitionId: string
}

export interface ApiErrorResponse {
  message: string
  status: number
  timestamp: string
  details: string[]
}
