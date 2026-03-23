import { AxiosError } from 'axios'
import { useEffect, useMemo, useState } from 'react'
import { Link, NavLink } from 'react-router-dom'
import { fetchCalendarDay, fetchEvents } from '../api/events'
import EventFilters from '../components/EventFilters'
import type { ApiErrorResponse, EventSummary } from '../types/events'

const initialFilters = {
  sport: '',
  competition: '',
  date: '',
}

function parseDateKey(dateKey: string): Date {
  return new Date(`${dateKey}T00:00:00`)
}

function toDateKey(date: Date): string {
  return date.toISOString().slice(0, 10)
}

function formatSelectedDate(dateKey: string): string {
  return new Intl.DateTimeFormat('en-GB', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  }).format(parseDateKey(dateKey))
}

function formatKickoff(event: EventSummary): string {
  return event.timeVenueLocal ?? event.timeVenueUtc.slice(0, 5)
}

function differenceInDays(a: Date, b: Date): number {
  const millisecondsPerDay = 24 * 60 * 60 * 1000
  return Math.round((a.getTime() - b.getTime()) / millisecondsPerDay)
}

function getNearestEventDateKey(events: EventSummary[], referenceDateKey: string): string {
  if (events.length === 0) {
    return referenceDateKey
  }

  const reference = parseDateKey(referenceDateKey)
  return [...events]
    .sort((left, right) => {
      const leftDistance = Math.abs(differenceInDays(parseDateKey(left.dateVenue), reference))
      const rightDistance = Math.abs(differenceInDays(parseDateKey(right.dateVenue), reference))
      return leftDistance - rightDistance
    })[0].dateVenue
}

function toSportThemeClass(sport: string): string {
  switch (sport) {
    case 'Football':
      return 'sport-theme-football'
    case 'Basketball':
      return 'sport-theme-basketball'
    case 'Tennis':
      return 'sport-theme-tennis'
    case 'Ice Hockey':
      return 'sport-theme-ice-hockey'
    case 'Volleyball':
      return 'sport-theme-volleyball'
    case 'Handball':
      return 'sport-theme-handball'
    case 'Rugby Union':
      return 'sport-theme-rugby'
    default:
      return 'sport-theme-default'
  }
}

interface CompetitionHierarchyItem {
  name: string
  level: number | null
  sport: string
  countryCode: string | null
}

export default function EventListPage() {
  const [events, setEvents] = useState<EventSummary[]>([])
  const [selectedDayEvents, setSelectedDayEvents] = useState<EventSummary[]>([])
  const [filters, setFilters] = useState(initialFilters)
  const [loading, setLoading] = useState(true)
  const [dayLoading, setDayLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [selectedDate, setSelectedDate] = useState(() => toDateKey(new Date()))

  useEffect(() => {
    void loadEvents()
  }, [])

  async function loadEvents() {
    try {
      setLoading(true)
      setError(null)
      setEvents(await fetchEvents())
    } catch (error) {
      const apiError = error as AxiosError<ApiErrorResponse>
      setError(apiError.response?.data?.message ?? 'Unable to load events.')
    } finally {
      setLoading(false)
    }
  }

  async function loadCalendarDay(dateKey: string, nextFilters = filters) {
    try {
      setDayLoading(true)
      setError(null)
      const response = await fetchCalendarDay(dateKey, {
        sport: nextFilters.sport || undefined,
        competition: nextFilters.competition || undefined,
        season: null,
      })
      setSelectedDayEvents(response.events)
    } catch (error) {
      const apiError = error as AxiosError<ApiErrorResponse>
      setError(apiError.response?.data?.message ?? 'Unable to load selected day.')
    } finally {
      setDayLoading(false)
    }
  }

  useEffect(() => {
    if (events.length === 0) {
      return
    }

    const nearestDateKey = getNearestEventDateKey(events, toDateKey(new Date()))
    setSelectedDate(nearestDateKey)
    setFilters((current) => ({ ...current, date: nearestDateKey }))
  }, [events])

  useEffect(() => {
    if (!selectedDate) {
      return
    }

    void loadCalendarDay(selectedDate)
  }, [selectedDate, filters.sport, filters.competition])

  useEffect(() => {
    if (!filters.date) {
      return
    }

    setSelectedDate(filters.date)
  }, [filters.date])

  const sports = useMemo(() => Array.from(new Set(events.map((event) => event.sport))).sort(), [events])
  const competitions = useMemo(() => {
    const filtered = filters.sport
      ? events.filter((event) => event.sport === filters.sport)
      : events
    const uniqueCompetitions = new Map<string, CompetitionHierarchyItem>()

    filtered.forEach((event) => {
      if (!uniqueCompetitions.has(event.competitionName)) {
        uniqueCompetitions.set(event.competitionName, {
          name: event.competitionName,
          level: event.competitionLevel,
          sport: event.sport,
          countryCode: event.competitionCountryCode,
        })
      }
    })

    return Array.from(uniqueCompetitions.values()).sort((left, right) => {
      const countryOrder = (left.countryCode ?? 'ZZZ').localeCompare(right.countryCode ?? 'ZZZ')
      if (countryOrder !== 0) {
        return countryOrder
      }
      if (left.level === null && right.level === null) {
        return left.name.localeCompare(right.name)
      }
      if (left.level === null) {
        return 1
      }
      if (right.level === null) {
        return -1
      }
      return left.level - right.level || left.name.localeCompare(right.name)
    })
  }, [events, filters.sport])

  const boardSections = useMemo(() => {
    const sections = new Map<string, { title: string; sport: string; countryCode: string | null; level: number | null; events: EventSummary[] }>()

    selectedDayEvents.forEach((event) => {
      const key = `${event.sport}::${event.competitionName}`
      const section = sections.get(key)

      if (section) {
        section.events.push(event)
        return
      }

      sections.set(key, {
        title: event.competitionName,
        sport: event.sport,
        countryCode: event.competitionCountryCode,
        level: event.competitionLevel,
        events: [event],
      })
    })

    return Array.from(sections.values())
  }, [selectedDayEvents])

  const activeSport = useMemo(() => {
    if (filters.sport) {
      return filters.sport
    }
    if (selectedDayEvents.length > 0) {
      return selectedDayEvents[0].sport
    }
    return 'Default'
  }, [filters.sport, selectedDayEvents])

  return (
    <section className={`content-grid ${toSportThemeClass(activeSport)}`}>
      {loading ? <p className="panel-message">Loading events...</p> : null}
      {dayLoading && !loading ? <p className="panel-message">Loading selected day...</p> : null}
      {error ? <p className="panel-message panel-error">{error}</p> : null}

      {!loading && !error ? (
        <section className="schedule-shell">
          <div className="schedule-header">
            <div className="schedule-header-copy">
              <p className="eyebrow">Sports Event Calendar</p>
              <h3>{formatSelectedDate(selectedDate)}</h3>
              <div className="schedule-filters-row">
                <EventFilters sports={sports} competitions={competitions} filters={filters} onChange={setFilters} />
                <div className="schedule-header-actions">
                  <div className="nav-links" aria-label="Calendar actions">
                    <NavLink to="/events/new" className={({ isActive }) => isActive ? 'nav-link nav-link-active schedule-create-link' : 'nav-link schedule-create-link'}>
                      Create event
                    </NavLink>
                  </div>
                </div>
              </div>
            </div>
          </div>

          {selectedDayEvents.length > 0 ? (
            <div className="schedule-board">
              {boardSections.map((section) => (
                <section key={`${section.sport}-${section.title}`} className="schedule-group">
                  <header className="schedule-group-header">
                    <div>
                      <p className="schedule-group-sport">{section.sport}</p>
                      <h4>{section.title}</h4>
                    </div>
                    <span className="schedule-group-count">
                      {section.events.length} fixture{section.events.length > 1 ? 's' : ''}
                    </span>
                  </header>

                  <div className="schedule-table" role="table" aria-label={`${section.title} events for ${formatSelectedDate(selectedDate)}`}>
                    <div className="schedule-row schedule-row-head" role="row">
                      <span role="columnheader">Kickoff</span>
                      <span role="columnheader">Fixture</span>
                      <span role="columnheader">Stage</span>
                      <span role="columnheader">Venue</span>
                      <span role="columnheader">Status</span>
                      <span role="columnheader">Actions</span>
                    </div>

                    {section.events.map((event) => (
                      <article key={event.id} className="schedule-row" role="row">
                        <span className="schedule-cell schedule-kickoff" role="cell">
                          {formatKickoff(event)}
                        </span>
                        <span className="schedule-cell schedule-fixture" role="cell">
                          <strong>{event.homeTeam?.name ?? 'TBD'}</strong>
                          <span>vs</span>
                          <strong>{event.awayTeam?.name ?? 'TBD'}</strong>
                          {event.homeScore !== null && event.awayScore !== null ? (
                            <em>{event.homeScore}:{event.awayScore}</em>
                          ) : null}
                        </span>
                        <span className="schedule-cell" role="cell">{event.stageName ?? 'TBD'}</span>
                        <span className="schedule-cell" role="cell">
                          {event.venue ? `${event.venue.name}, ${event.venue.city}` : 'Venue TBD'}
                        </span>
                        <span className="schedule-cell" role="cell">
                          <span className={`status-pill status-${event.status.toLowerCase()}`}>{event.status}</span>
                        </span>
                        <span className="schedule-cell schedule-actions" role="cell">
                          <Link className="detail-link" to={`/events/${event.id}`}>Details</Link>
                        </span>
                      </article>
                    ))}
                  </div>
                </section>
              ))}
            </div>
          ) : (
            <p className="panel-message">Pick another day or change filters to see more fixtures.</p>
          )}
        </section>
      ) : null}
    </section>
  )
}
