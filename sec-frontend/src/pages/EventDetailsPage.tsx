import { AxiosError } from 'axios'
import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { fetchEvent } from '../api/events'
import type { ApiErrorResponse, EventDetail } from '../types/events'
import { buildGoogleCalendarUrl } from '../utils/googleCalendar'

export default function EventDetailsPage() {
  const { eventId = '' } = useParams()
  const [event, setEvent] = useState<EventDetail | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    void loadEvent()
  }, [eventId])

  async function loadEvent() {
    try {
      setLoading(true)
      setError(null)
      setEvent(await fetchEvent(eventId))
    } catch (error) {
      const apiError = error as AxiosError<ApiErrorResponse>
      setError(apiError.response?.data?.message ?? 'Unable to load event details.')
    } finally {
      setLoading(false)
    }
  }

  if (loading) {
    return <p className="panel-message">Loading event details...</p>
  }

  if (error || !event) {
    return <p className="panel-message panel-error">{error ?? 'Event not found.'}</p>
  }

  const googleCalendarUrl = buildGoogleCalendarUrl(event)

  return (
    <section className="content-grid sport-theme-default">
      <section className="page-masthead">
        <div>
          <p className="eyebrow">{event.sport} | Competition: {event.competitionName}</p>
          <h2>{event.homeTeam?.name ?? 'TBD'} vs {event.awayTeam?.name ?? 'TBD'}</h2>
          <p className="form-intro">Single-event view for kickoff, venue, result, and calendar export.</p>
        </div>
      </section>

      <section className="details-card">
        <div className="details-actions">
          <Link className="detail-link detail-link-secondary" to="/">Back to calendar</Link>
          <a
            className="detail-link"
            href={googleCalendarUrl}
            target="_blank"
            rel="noreferrer"
          >
            Add to Google Calendar
          </a>
        </div>
        <div className="details-grid">
          <div>
            <span>Status</span>
            <strong>{event.status}</strong>
          </div>
          <div>
            <span>Stage</span>
            <strong>{event.stageName ?? 'Stage TBD'}</strong>
          </div>
          <div>
            <span>Venue date</span>
            <strong>{event.dateVenue} at {event.timeVenueLocal ?? `${event.timeVenueUtc} UTC`}</strong>
          </div>
          <div>
            <span>Kickoff UTC</span>
            <strong>{event.startTimeUtc}</strong>
          </div>
          <div>
            <span>Venue</span>
            <strong>{event.venue ? `${event.venue.name}, ${event.venue.city} (${event.venue.timezone})` : 'Venue TBD'}</strong>
          </div>
          <div>
            <span>Result</span>
            <strong>{event.homeScore ?? '-'} : {event.awayScore ?? '-'}</strong>
          </div>
          <div>
            <span>Season</span>
            <strong>{event.season}</strong>
          </div>
          <div>
            <span>Origin competition</span>
            <strong>{event.originCompetitionId ?? 'Not provided'}</strong>
          </div>
        </div>
      </section>
    </section>
  )
}
