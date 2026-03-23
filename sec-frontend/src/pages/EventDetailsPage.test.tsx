import { render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import EventDetailsPage from './EventDetailsPage'

const fetchEvent = vi.fn()

vi.mock('../api/events', () => ({
  fetchEvent: (...args: unknown[]) => fetchEvent(...args),
}))

vi.mock('../utils/googleCalendar', () => ({
  buildGoogleCalendarUrl: () => 'https://calendar.google.com/test',
}))

describe('EventDetailsPage', () => {
  beforeEach(() => {
    fetchEvent.mockReset()
  })

  it('renders event details when data is loaded', async () => {
    fetchEvent.mockResolvedValue({
      id: 55,
      competitionName: 'Premier League',
      sport: 'Football',
      competitionCountryCode: 'ENG',
      competitionLevel: 1,
      stageName: 'Matchday 3',
      season: 2026,
      status: 'SCHEDULED',
      startTimeUtc: '2026-09-12T12:30:00',
      dateVenue: '2026-09-12',
      timeVenueUtc: '12:30:00',
      timeVenueLocal: '13:30:00',
      homeTeam: { name: 'Arsenal', officialName: 'Arsenal FC', slug: 'arsenal', shortName: 'ARS', countryCode: 'ENG' },
      awayTeam: { name: 'Chelsea', officialName: 'Chelsea FC', slug: 'chelsea', shortName: 'CHE', countryCode: 'ENG' },
      venue: { name: 'Emirates Stadium', city: 'London', countryCode: 'ENG', timezone: 'Europe/London' },
      homeScore: null,
      awayScore: null,
      originCompetitionId: 'EPL-01',
      createdAt: '2026-03-22T18:00:00',
      updatedAt: '2026-03-22T18:00:00',
    })

    render(
      <MemoryRouter initialEntries={['/events/55']}>
        <Routes>
          <Route path="/events/:eventId" element={<EventDetailsPage />} />
        </Routes>
      </MemoryRouter>
    )

    expect(await screen.findByRole('heading', { name: 'Arsenal vs Chelsea' })).toBeInTheDocument()
    expect(screen.getByText(/Competition: Premier League/)).toBeInTheDocument()
    expect(screen.getByText('Emirates Stadium, London (Europe/London)')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Back to calendar' })).toHaveAttribute('href', '/')
    expect(screen.getByRole('link', { name: 'Add to Google Calendar' })).toHaveAttribute('href', 'https://calendar.google.com/test')
  })

  it('renders backend error when loading fails', async () => {
    fetchEvent.mockRejectedValue({
      response: {
        data: {
          message: 'Event not found.',
        },
      },
    })

    render(
      <MemoryRouter initialEntries={['/events/404']}>
        <Routes>
          <Route path="/events/:eventId" element={<EventDetailsPage />} />
        </Routes>
      </MemoryRouter>
    )

    expect(await screen.findByText('Event not found.')).toBeInTheDocument()
  })
})
