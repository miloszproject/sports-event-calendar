import { AxiosError } from 'axios'
import type { FormEvent } from 'react'
import { useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import CustomSelect from '../components/CustomSelect'
import { createEvent } from '../api/events'
import type { ApiErrorResponse, CompetitionScope, CompetitionType, CreateEventPayload, EventStatus } from '../types/events'

const initialForm: CreateEventPayload = {
  competitionName: '',
  sport: '',
  competitionType: 'LEAGUE',
  scope: 'INTERNATIONAL',
  stageName: '',
  homeTeamName: '',
  homeTeamShortName: '',
  homeTeamCountryCode: '',
  awayTeamName: '',
  awayTeamShortName: '',
  awayTeamCountryCode: '',
  venueName: '',
  venueCity: '',
  venueCountryCode: '',
  venueTimezone: 'Europe/Vienna',
  season: new Date().getUTCFullYear(),
  status: 'SCHEDULED',
  startTimeUtc: '',
  dateVenue: '',
  timeVenueLocal: '',
  homeScore: null,
  awayScore: null,
  originCompetitionId: '',
}

const statusOptions: EventStatus[] = ['SCHEDULED', 'LIVE', 'FINISHED', 'POSTPONED', 'CANCELLED']
const competitionTypeOptions: CompetitionType[] = ['LEAGUE', 'CUP', 'TOURNAMENT']
const competitionScopeOptions: CompetitionScope[] = ['INTERNATIONAL', 'DOMESTIC']
const sportOptions = ['Football', 'Basketball', 'Tennis', 'Ice Hockey', 'Volleyball', 'Handball', 'Rugby Union', 'Baseball', 'Cricket', 'MMA']
const isoCountryCodePattern = /^[A-Z]{3}$/

type FormErrors = Partial<Record<keyof CreateEventPayload, string>>

function trimOptional(value: string): string {
  return value.trim()
}

function normalizeCountryCode(value: string): string {
  return value.replace(/[^a-zA-Z]/g, '').toUpperCase().slice(0, 3)
}

function validateForm(form: CreateEventPayload): FormErrors {
  const errors: FormErrors = {}

  if (!form.competitionName.trim()) errors.competitionName = 'Competition name is required.'
  else if (form.competitionName.trim().length > 160) errors.competitionName = 'Competition name must be at most 160 characters.'

  if (!form.sport.trim()) errors.sport = 'Sport is required.'
  else if (form.sport.trim().length > 80) errors.sport = 'Sport must be at most 80 characters.'

  if (form.stageName.trim().length > 120) errors.stageName = 'Stage name must be at most 120 characters.'

  if (!form.homeTeamName.trim()) errors.homeTeamName = 'Home team is required.'
  else if (form.homeTeamName.trim().length > 160) errors.homeTeamName = 'Home team name must be at most 160 characters.'

  if (form.homeTeamShortName.trim().length > 40) errors.homeTeamShortName = 'Home short name must be at most 40 characters.'
  if (form.homeTeamCountryCode.trim() && !isoCountryCodePattern.test(normalizeCountryCode(form.homeTeamCountryCode))) {
    errors.homeTeamCountryCode = 'Home country code must be a 3-letter code.'
  }

  if (!form.awayTeamName.trim()) errors.awayTeamName = 'Away team is required.'
  else if (form.awayTeamName.trim().length > 160) errors.awayTeamName = 'Away team name must be at most 160 characters.'

  if (form.awayTeamShortName.trim().length > 40) errors.awayTeamShortName = 'Away short name must be at most 40 characters.'
  if (form.awayTeamCountryCode.trim() && !isoCountryCodePattern.test(normalizeCountryCode(form.awayTeamCountryCode))) {
    errors.awayTeamCountryCode = 'Away country code must be a 3-letter code.'
  }

  if (!form.venueName.trim()) errors.venueName = 'Venue name is required.'
  else if (form.venueName.trim().length > 160) errors.venueName = 'Venue name must be at most 160 characters.'

  if (!form.venueCity.trim()) errors.venueCity = 'Venue city is required.'
  else if (form.venueCity.trim().length > 120) errors.venueCity = 'Venue city must be at most 120 characters.'

  if (!form.venueCountryCode.trim()) errors.venueCountryCode = 'Venue country code is required.'
  else if (!isoCountryCodePattern.test(normalizeCountryCode(form.venueCountryCode))) errors.venueCountryCode = 'Venue country code must be a 3-letter code.'

  if (!form.venueTimezone.trim()) errors.venueTimezone = 'Venue timezone is required.'
  else if (form.venueTimezone.trim().length > 60) errors.venueTimezone = 'Venue timezone must be at most 60 characters.'

  if (!Number.isInteger(form.season) || form.season < 2000 || form.season > 2100) {
    errors.season = 'Season must be a year between 2000 and 2100.'
  }

  if (!form.startTimeUtc) errors.startTimeUtc = 'Kickoff UTC is required.'
  if (!form.dateVenue) errors.dateVenue = 'Venue date is required.'
  if (!form.timeVenueLocal) errors.timeVenueLocal = 'Venue local time is required.'

  if (form.homeTeamName.trim() && form.awayTeamName.trim() && form.homeTeamName.trim().toLowerCase() === form.awayTeamName.trim().toLowerCase()) {
    errors.awayTeamName = 'Home and away teams must be different.'
  }

  if (form.originCompetitionId.trim().length > 120) errors.originCompetitionId = 'Origin competition id must be at most 120 characters.'

  return errors
}

function errorFor(errors: FormErrors, field: keyof CreateEventPayload): string | null {
  return errors[field] ?? null
}

export default function CreateEventPage() {
  const [form, setForm] = useState<CreateEventPayload>(initialForm)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [fieldErrors, setFieldErrors] = useState<FormErrors>({})
  const navigate = useNavigate()

  const validationErrors = useMemo(() => validateForm(form), [form])
  const sportSelectOptions = useMemo(() => sportOptions.map((sport) => ({ label: sport, value: sport })), [])
  const competitionTypeSelectOptions = useMemo(() => competitionTypeOptions.map((competitionType) => ({ label: competitionType, value: competitionType })), [])
  const competitionScopeSelectOptions = useMemo(() => competitionScopeOptions.map((scope) => ({ label: scope, value: scope })), [])
  const statusSelectOptions = useMemo(() => statusOptions.map((status) => ({ label: status, value: status })), [])

  function updateField<K extends keyof CreateEventPayload>(field: K, value: CreateEventPayload[K]) {
    setForm((current) => ({ ...current, [field]: value }))
    setFieldErrors((current) => ({ ...current, [field]: undefined }))
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (Object.keys(validationErrors).length > 0) {
      setFieldErrors(validationErrors)
      setError('Fix the highlighted fields before saving.')
      return
    }

    try {
      setSubmitting(true)
      setError(null)
      const payload: CreateEventPayload = {
        competitionName: form.competitionName.trim(),
        sport: form.sport.trim(),
        competitionType: form.competitionType,
        scope: form.scope,
        stageName: trimOptional(form.stageName),
        homeTeamName: form.homeTeamName.trim(),
        homeTeamShortName: trimOptional(form.homeTeamShortName),
        homeTeamCountryCode: normalizeCountryCode(form.homeTeamCountryCode),
        awayTeamName: form.awayTeamName.trim(),
        awayTeamShortName: trimOptional(form.awayTeamShortName),
        awayTeamCountryCode: normalizeCountryCode(form.awayTeamCountryCode),
        venueName: form.venueName.trim(),
        venueCity: form.venueCity.trim(),
        venueCountryCode: normalizeCountryCode(form.venueCountryCode),
        venueTimezone: form.venueTimezone.trim(),
        season: form.season,
        status: form.status,
        startTimeUtc: form.startTimeUtc,
        dateVenue: form.dateVenue,
        timeVenueLocal: form.timeVenueLocal,
        homeScore: form.homeScore === null || Number.isNaN(form.homeScore) ? null : form.homeScore,
        awayScore: form.awayScore === null || Number.isNaN(form.awayScore) ? null : form.awayScore,
        originCompetitionId: trimOptional(form.originCompetitionId),
      }
      const createdEvent = await createEvent(payload)
      navigate(`/events/${createdEvent.id}`)
    } catch (error) {
      const apiError = error as AxiosError<ApiErrorResponse>
      setError(apiError.response?.data?.details?.join(' ') || apiError.response?.data?.message || 'Unable to create event.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <section className="content-grid sport-theme-default">
      <section className="page-masthead">
        <div>
          <p className="eyebrow">Event operations</p>
          <h2>Add a new sports event to the calendar.</h2>
          <p className="form-intro">
            The form follows the backend schema: <code>sport -&gt; competition -&gt; season -&gt; stage -&gt; event</code>.
          </p>
        </div>
      </section>

      <section className="form-card">
        <form className="event-form" onSubmit={handleSubmit} noValidate>
          <div className="details-actions">
            <Link className="detail-link detail-link-secondary" to="/">Back to calendar</Link>
          </div>

          <fieldset className="form-section">
          <legend>Competition Catalog</legend>
          <label>
            <span>Competition name <strong className="field-flag">Required</strong></span>
            <input value={form.competitionName} onChange={(event) => updateField('competitionName', event.target.value)} maxLength={160} required />
            <small>Competition in schema terms. This may be a league, cup, or tournament. Max 160 characters.</small>
            {errorFor(fieldErrors, 'competitionName') ? <em className="field-error">{errorFor(fieldErrors, 'competitionName')}</em> : null}
          </label>
          <label>
            <span>Sport <strong className="field-flag">Required</strong></span>
            <CustomSelect
              value={form.sport}
              options={sportSelectOptions}
              onChange={(sport) => updateField('sport', sport)}
              placeholder="Select sport"
              searchable
              searchPlaceholder="Search sport"
              ariaLabel="Sport"
            />
            <small>Top-level catalog entity, max 80 characters.</small>
            {errorFor(fieldErrors, 'sport') ? <em className="field-error">{errorFor(fieldErrors, 'sport')}</em> : null}
          </label>
          <label>
            <span>Competition type <strong className="field-flag">Required</strong></span>
            <CustomSelect
              value={form.competitionType}
              options={competitionTypeSelectOptions}
              onChange={(competitionType) => updateField('competitionType', competitionType as CompetitionType)}
              ariaLabel="Competition type"
            />
            <small>Select how this competition should be classified in the catalog.</small>
          </label>
          <label>
            <span>Scope <strong className="field-flag">Required</strong></span>
            <CustomSelect
              value={form.scope}
              options={competitionScopeSelectOptions}
              onChange={(scope) => updateField('scope', scope as CompetitionScope)}
              ariaLabel="Scope"
            />
            <small>Matches backend and SQL enum semantics.</small>
          </label>
          <label>
            <span>Season start year <strong className="field-flag">Required</strong></span>
            <input type="number" min={2000} max={2100} value={form.season} onChange={(event) => updateField('season', Number(event.target.value))} required />
            <small>Backend resolves season from the start year, allowed range 2000-2100.</small>
            {errorFor(fieldErrors, 'season') ? <em className="field-error">{errorFor(fieldErrors, 'season')}</em> : null}
          </label>
          <label>
            <span>Stage name <strong className="field-flag optional">Optional</strong></span>
            <input value={form.stageName} onChange={(event) => updateField('stageName', event.target.value)} maxLength={120} />
            <small>Season-scoped stage, max 120 characters.</small>
            {errorFor(fieldErrors, 'stageName') ? <em className="field-error">{errorFor(fieldErrors, 'stageName')}</em> : null}
          </label>
          <label>
            <span>Origin competition id <strong className="field-flag optional">Optional</strong></span>
            <input value={form.originCompetitionId} onChange={(event) => updateField('originCompetitionId', event.target.value)} maxLength={120} />
            <small>External provider id, max 120 characters.</small>
            {errorFor(fieldErrors, 'originCompetitionId') ? <em className="field-error">{errorFor(fieldErrors, 'originCompetitionId')}</em> : null}
          </label>
          </fieldset>

          <fieldset className="form-section">
          <legend>Participants</legend>
          <label>
            <span>Home team <strong className="field-flag">Required</strong></span>
            <input value={form.homeTeamName} onChange={(event) => updateField('homeTeamName', event.target.value)} maxLength={160} required />
            <small>Team name, max 160 characters.</small>
            {errorFor(fieldErrors, 'homeTeamName') ? <em className="field-error">{errorFor(fieldErrors, 'homeTeamName')}</em> : null}
          </label>
          <label>
            <span>Home short name <strong className="field-flag optional">Optional</strong></span>
            <input value={form.homeTeamShortName} onChange={(event) => updateField('homeTeamShortName', event.target.value)} maxLength={40} />
            <small>Abbreviation or short label, max 40 characters.</small>
            {errorFor(fieldErrors, 'homeTeamShortName') ? <em className="field-error">{errorFor(fieldErrors, 'homeTeamShortName')}</em> : null}
          </label>
          <label>
            <span>Home country code <strong className="field-flag optional">Optional</strong></span>
            <input value={form.homeTeamCountryCode} onChange={(event) => updateField('homeTeamCountryCode', normalizeCountryCode(event.target.value))} maxLength={3} />
            <small>3-letter country code, for example `POL`.</small>
            {errorFor(fieldErrors, 'homeTeamCountryCode') ? <em className="field-error">{errorFor(fieldErrors, 'homeTeamCountryCode')}</em> : null}
          </label>
          <label>
            <span>Away team <strong className="field-flag">Required</strong></span>
            <input value={form.awayTeamName} onChange={(event) => updateField('awayTeamName', event.target.value)} maxLength={160} required />
            <small>Team name, max 160 characters.</small>
            {errorFor(fieldErrors, 'awayTeamName') ? <em className="field-error">{errorFor(fieldErrors, 'awayTeamName')}</em> : null}
          </label>
          <label>
            <span>Away short name <strong className="field-flag optional">Optional</strong></span>
            <input value={form.awayTeamShortName} onChange={(event) => updateField('awayTeamShortName', event.target.value)} maxLength={40} />
            <small>Abbreviation or short label, max 40 characters.</small>
            {errorFor(fieldErrors, 'awayTeamShortName') ? <em className="field-error">{errorFor(fieldErrors, 'awayTeamShortName')}</em> : null}
          </label>
          <label>
            <span>Away country code <strong className="field-flag optional">Optional</strong></span>
            <input value={form.awayTeamCountryCode} onChange={(event) => updateField('awayTeamCountryCode', normalizeCountryCode(event.target.value))} maxLength={3} />
            <small>3-letter country code, for example `AUT`.</small>
            {errorFor(fieldErrors, 'awayTeamCountryCode') ? <em className="field-error">{errorFor(fieldErrors, 'awayTeamCountryCode')}</em> : null}
          </label>
          </fieldset>

          <fieldset className="form-section">
          <legend>Venue And Schedule</legend>
          <label>
            <span>Venue name <strong className="field-flag">Required</strong></span>
            <input value={form.venueName} onChange={(event) => updateField('venueName', event.target.value)} maxLength={160} required />
            <small>Venue catalog name, max 160 characters.</small>
            {errorFor(fieldErrors, 'venueName') ? <em className="field-error">{errorFor(fieldErrors, 'venueName')}</em> : null}
          </label>
          <label>
            <span>Venue city <strong className="field-flag">Required</strong></span>
            <input value={form.venueCity} onChange={(event) => updateField('venueCity', event.target.value)} maxLength={120} required />
            <small>City name, max 120 characters.</small>
            {errorFor(fieldErrors, 'venueCity') ? <em className="field-error">{errorFor(fieldErrors, 'venueCity')}</em> : null}
          </label>
          <label>
            <span>Venue country code <strong className="field-flag">Required</strong></span>
            <input value={form.venueCountryCode} onChange={(event) => updateField('venueCountryCode', normalizeCountryCode(event.target.value))} maxLength={3} required />
            <small>3-letter country code, required by schema.</small>
            {errorFor(fieldErrors, 'venueCountryCode') ? <em className="field-error">{errorFor(fieldErrors, 'venueCountryCode')}</em> : null}
          </label>
          <label>
            <span>Venue timezone <strong className="field-flag">Required</strong></span>
            <input value={form.venueTimezone} onChange={(event) => updateField('venueTimezone', event.target.value)} maxLength={60} required />
            <small>IANA timezone, for example `Europe/Warsaw`.</small>
            {errorFor(fieldErrors, 'venueTimezone') ? <em className="field-error">{errorFor(fieldErrors, 'venueTimezone')}</em> : null}
          </label>
          <label>
            <span>Status <strong className="field-flag">Required</strong></span>
            <CustomSelect
              value={form.status}
              options={statusSelectOptions}
              onChange={(status) => updateField('status', status as EventStatus)}
              ariaLabel="Status"
            />
            <small>Allowed values follow backend enum.</small>
          </label>
          <label>
            <span>Kickoff UTC <strong className="field-flag">Required</strong></span>
            <input type="datetime-local" value={form.startTimeUtc} onChange={(event) => updateField('startTimeUtc', event.target.value)} required />
            <small>Stored as `start_time_utc`.</small>
            {errorFor(fieldErrors, 'startTimeUtc') ? <em className="field-error">{errorFor(fieldErrors, 'startTimeUtc')}</em> : null}
          </label>
          <label>
            <span>Venue date <strong className="field-flag">Required</strong></span>
            <input type="date" value={form.dateVenue} onChange={(event) => updateField('dateVenue', event.target.value)} required />
            <small>Date in venue timezone.</small>
            {errorFor(fieldErrors, 'dateVenue') ? <em className="field-error">{errorFor(fieldErrors, 'dateVenue')}</em> : null}
          </label>
          <label>
            <span>Venue local time <strong className="field-flag">Required</strong></span>
            <input type="time" value={form.timeVenueLocal} onChange={(event) => updateField('timeVenueLocal', event.target.value)} required />
            <small>Local venue time, stored separately from UTC.</small>
            {errorFor(fieldErrors, 'timeVenueLocal') ? <em className="field-error">{errorFor(fieldErrors, 'timeVenueLocal')}</em> : null}
          </label>
          <label>
            <span>Home score <strong className="field-flag optional">Optional</strong></span>
            <input type="number" value={form.homeScore ?? ''} onChange={(event) => updateField('homeScore', event.target.value === '' ? null : Number(event.target.value))} />
            <small>Leave empty for fixtures without result.</small>
          </label>
          <label>
            <span>Away score <strong className="field-flag optional">Optional</strong></span>
            <input type="number" value={form.awayScore ?? ''} onChange={(event) => updateField('awayScore', event.target.value === '' ? null : Number(event.target.value))} />
            <small>Leave empty for fixtures without result.</small>
          </label>
          </fieldset>

          {error ? <p className="panel-message panel-error">{error}</p> : null}

          <button type="submit" className="submit-button" disabled={submitting}>
            {submitting ? 'Saving...' : 'Create event'}
          </button>
        </form>
      </section>
    </section>
  )
}
