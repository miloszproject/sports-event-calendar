import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it, vi, beforeEach } from 'vitest'
import EventListPage from './EventListPage'
import type { EventSummary } from '../types/events'

const fetchEvents = vi.fn()
const fetchCalendarDay = vi.fn()

vi.mock('../api/events', () => ({
  fetchEvents: () => fetchEvents(),
  fetchCalendarDay: (...args: unknown[]) => fetchCalendarDay(...args),
}))

function buildEvent(overrides: Partial<EventSummary>): EventSummary {
  return {
    id: 1,
    competitionName: 'Premier League',
    sport: 'Football',
    competitionCountryCode: 'ENG',
    competitionLevel: 1,
    stageName: 'Matchday 3',
    season: 2025,
    status: 'SCHEDULED',
    startTimeUtc: '2026-03-21T12:30:00',
    dateVenue: '2026-03-21',
    timeVenueUtc: '12:30:00',
    timeVenueLocal: '12:30:00',
    homeTeam: { name: 'Arsenal', officialName: 'Arsenal FC', slug: 'arsenal', shortName: 'ARS', countryCode: 'ENG' },
    awayTeam: { name: 'Chelsea', officialName: 'Chelsea FC', slug: 'chelsea', shortName: 'CHE', countryCode: 'ENG' },
    venue: { name: 'Emirates Stadium', city: 'London', countryCode: 'ENG', timezone: 'Europe/London' },
    homeScore: null,
    awayScore: null,
    ...overrides,
  }
}

async function selectCustomOption(user: ReturnType<typeof userEvent.setup>, ariaLabel: string, optionLabel: string) {
  await user.click(screen.getByRole('button', { name: ariaLabel }))
  await user.click(await screen.findByRole('button', { name: optionLabel }))
}

describe('EventListPage', () => {
  beforeEach(() => {
    fetchEvents.mockReset()
    fetchCalendarDay.mockReset()
  })

  it('renders grouped competition sections for the selected day', async () => {
    fetchEvents.mockResolvedValue([
      buildEvent({ id: 1, competitionName: 'Premier League' }),
      buildEvent({
        id: 2,
        competitionName: 'EuroLeague',
        sport: 'Basketball',
        homeTeam: { name: 'Real Madrid Baloncesto', officialName: 'Real Madrid Baloncesto', slug: 'rmb', shortName: 'RMB', countryCode: 'ESP' },
        awayTeam: { name: 'Fenerbahce', officialName: 'Fenerbahce', slug: 'fen', shortName: 'FEN', countryCode: 'TUR' },
        venue: { name: 'WiZink Center', city: 'Madrid', countryCode: 'ESP', timezone: 'Europe/Madrid' },
      }),
    ])
    fetchCalendarDay.mockResolvedValue({
      date: '2026-03-21',
      totalEvents: 2,
      events: [
        buildEvent({ id: 1, competitionName: 'Premier League' }),
        buildEvent({
          id: 2,
          competitionName: 'EuroLeague',
          sport: 'Basketball',
          homeTeam: { name: 'Real Madrid Baloncesto', officialName: 'Real Madrid Baloncesto', slug: 'rmb', shortName: 'RMB', countryCode: 'ESP' },
          awayTeam: { name: 'Fenerbahce', officialName: 'Fenerbahce', slug: 'fen', shortName: 'FEN', countryCode: 'TUR' },
          venue: { name: 'WiZink Center', city: 'Madrid', countryCode: 'ESP', timezone: 'Europe/Madrid' },
        }),
      ],
    })

    render(
      <MemoryRouter>
        <EventListPage />
      </MemoryRouter>
    )

    expect(await screen.findByRole('heading', { name: 'Premier League' })).toBeInTheDocument()
    expect(await screen.findByRole('heading', { name: 'EuroLeague' })).toBeInTheDocument()
    expect(screen.getByText('Arsenal')).toBeInTheDocument()
    expect(screen.getByText('Real Madrid Baloncesto')).toBeInTheDocument()
  })

  it('refetches the selected day when sport filter changes', async () => {
    fetchEvents.mockResolvedValue([
      buildEvent({ id: 1, competitionName: 'Premier League', sport: 'Football' }),
      buildEvent({ id: 2, competitionName: 'EuroLeague', sport: 'Basketball' }),
    ])
    fetchCalendarDay.mockResolvedValue({
      date: '2026-03-21',
      totalEvents: 1,
      events: [buildEvent({ id: 1, competitionName: 'Premier League', sport: 'Football' })],
    })

    const user = userEvent.setup()

    render(
      <MemoryRouter>
        <EventListPage />
      </MemoryRouter>
    )

    await screen.findByRole('heading', { name: 'Premier League' })
    await selectCustomOption(user, 'Sport', 'Football')

    await waitFor(() => {
      expect(fetchCalendarDay).toHaveBeenLastCalledWith('2026-03-21', {
        sport: 'Football',
        competition: undefined,
        season: null,
      })
    })
  })

  it('refetches the selected day when competition filter changes', async () => {
    fetchEvents.mockResolvedValue([
      buildEvent({ id: 1, competitionName: 'Premier League', sport: 'Football' }),
      buildEvent({ id: 2, competitionName: 'Championship', sport: 'Football', competitionLevel: 2 }),
    ])
    fetchCalendarDay.mockResolvedValue({
      date: '2026-03-21',
      totalEvents: 1,
      events: [buildEvent({ id: 2, competitionName: 'Championship', sport: 'Football', competitionLevel: 2 })],
    })

    const user = userEvent.setup()

    render(
      <MemoryRouter>
        <EventListPage />
      </MemoryRouter>
    )

    await screen.findByRole('heading', { name: 'Championship' })
    await user.click(screen.getByRole('button', { name: 'Competition' }))
    await user.type(await screen.findByRole('textbox', { name: 'Search competition' }), 'Championship')
    await user.hover(screen.getByRole('button', { name: /Premier League/i }))
    await user.click(await screen.findByRole('button', { name: /Championship/i }))

    await waitFor(() => {
      expect(fetchCalendarDay).toHaveBeenLastCalledWith('2026-03-21', {
        sport: undefined,
        competition: 'Championship',
        season: null,
      })
    })
  })

  it('renders empty state when selected day has no events', async () => {
    fetchEvents.mockResolvedValue([buildEvent({ id: 1, competitionName: 'Premier League' })])
    fetchCalendarDay.mockResolvedValue({
      date: '2026-03-21',
      totalEvents: 0,
      events: [],
    })

    render(
      <MemoryRouter>
        <EventListPage />
      </MemoryRouter>
    )

    expect(await screen.findByText('Pick another day or change filters to see more fixtures.')).toBeInTheDocument()
  })
})
