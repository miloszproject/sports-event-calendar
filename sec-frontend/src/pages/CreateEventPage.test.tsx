import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import CreateEventPage from './CreateEventPage'

const createEvent = vi.fn()
const navigate = vi.fn()

vi.mock('../api/events', () => ({
  createEvent: (...args: unknown[]) => createEvent(...args),
}))

vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual<typeof import('react-router-dom')>('react-router-dom')
  return {
    ...actual,
    useNavigate: () => navigate,
  }
})

async function selectCustomOption(user: ReturnType<typeof userEvent.setup>, ariaLabel: string, optionLabel: string) {
  await user.click(screen.getByRole('button', { name: ariaLabel }))
  await user.click(await screen.findByRole('button', { name: optionLabel }))
}

describe('CreateEventPage', () => {
  beforeEach(() => {
    createEvent.mockReset()
    navigate.mockReset()
  })

  it('shows validation errors before submit', async () => {
    render(
      <MemoryRouter>
        <CreateEventPage />
      </MemoryRouter>
    )

    fireEvent.submit(screen.getByRole('button', { name: 'Create event' }).closest('form')!)

    expect(await screen.findByText('Fix the highlighted fields before saving.')).toBeInTheDocument()
    expect(screen.getByText('Competition name is required.')).toBeInTheDocument()
    expect(screen.getByText('Venue name is required.')).toBeInTheDocument()
  })

  it('submits normalized payload and navigates to the event details page', async () => {
    const user = userEvent.setup()
    createEvent.mockResolvedValue({ id: 77 })

    render(
      <MemoryRouter>
        <CreateEventPage />
      </MemoryRouter>
    )

    await user.type(screen.getAllByLabelText(/Competition name/i)[0], ' Premier League ')
    await selectCustomOption(user, 'Sport', 'Football')
    await user.type(screen.getAllByLabelText(/Home team/i)[0], 'Arsenal')
    await user.type(screen.getAllByLabelText(/Away team/i)[0], 'Chelsea')
    await user.type(screen.getAllByLabelText(/Venue name/i)[0], 'Emirates Stadium')
    await user.type(screen.getAllByLabelText(/Venue city/i)[0], 'London')
    await user.type(screen.getAllByLabelText(/Venue country code/i)[0], 'eng')
    await user.clear(screen.getAllByLabelText(/Venue timezone/i)[0])
    await user.type(screen.getAllByLabelText(/Venue timezone/i)[0], 'Europe/London')
    await user.clear(screen.getAllByLabelText(/Kickoff UTC/i)[0])
    await user.type(screen.getAllByLabelText(/Kickoff UTC/i)[0], '2026-03-21T12:30')
    await user.type(screen.getAllByLabelText(/Venue date/i)[0], '2026-03-21')
    await user.type(screen.getAllByLabelText(/Venue local time/i)[0], '12:30')
    await user.type(screen.getAllByLabelText(/Home country code/i)[0], 'eng')
    await user.type(screen.getAllByLabelText(/Away country code/i)[0], 'eng')

    await user.click(screen.getByRole('button', { name: 'Create event' }))

    await waitFor(() => {
      expect(createEvent).toHaveBeenCalledWith(expect.objectContaining({
        competitionName: 'Premier League',
        sport: 'Football',
        venueCountryCode: 'ENG',
        homeTeamCountryCode: 'ENG',
        awayTeamCountryCode: 'ENG',
      }))
      expect(navigate).toHaveBeenCalledWith('/events/77')
    })
  })

  it('renders backend error when create request fails', async () => {
    const user = userEvent.setup()
    createEvent.mockRejectedValue({
      response: {
        data: {
          message: 'Unable to create event.',
          details: ['Competition already exists.'],
        },
      },
    })

    render(
      <MemoryRouter>
        <CreateEventPage />
      </MemoryRouter>
    )

    await user.type(screen.getAllByLabelText(/Competition name/i)[0], 'Premier League')
    await selectCustomOption(user, 'Sport', 'Football')
    await user.type(screen.getAllByLabelText(/Home team/i)[0], 'Arsenal')
    await user.type(screen.getAllByLabelText(/Away team/i)[0], 'Chelsea')
    await user.type(screen.getAllByLabelText(/Venue name/i)[0], 'Emirates Stadium')
    await user.type(screen.getAllByLabelText(/Venue city/i)[0], 'London')
    await user.type(screen.getAllByLabelText(/Venue country code/i)[0], 'ENG')
    await user.clear(screen.getAllByLabelText(/Venue timezone/i)[0])
    await user.type(screen.getAllByLabelText(/Venue timezone/i)[0], 'Europe/London')
    await user.clear(screen.getAllByLabelText(/Kickoff UTC/i)[0])
    await user.type(screen.getAllByLabelText(/Kickoff UTC/i)[0], '2026-03-21T12:30')
    await user.type(screen.getAllByLabelText(/Venue date/i)[0], '2026-03-21')
    await user.type(screen.getAllByLabelText(/Venue local time/i)[0], '12:30')

    await user.click(screen.getByRole('button', { name: 'Create event' }))

    expect(await screen.findByText('Competition already exists.')).toBeInTheDocument()
  })

  it('normalizes country code input while typing', async () => {
    const user = userEvent.setup()

    render(
      <MemoryRouter>
        <CreateEventPage />
      </MemoryRouter>
    )

    const venueCountryCode = screen.getAllByLabelText(/Venue country code/i)[0]
    await user.type(venueCountryCode, 'e-n g')

    expect(venueCountryCode).toHaveValue('ENG')
  })
})
