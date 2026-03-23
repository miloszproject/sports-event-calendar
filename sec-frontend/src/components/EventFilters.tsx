import { useEffect, useMemo, useRef, useState } from 'react'
import CustomSelect from './CustomSelect'

interface FilterState {
  sport: string
  competition: string
  date: string
}

interface CompetitionOption {
  name: string
  sport: string
  countryCode: string | null
  level: number | null
}

interface CompetitionFamily {
  key: string
  primary: CompetitionOption
  children: CompetitionOption[]
}

interface EventFiltersProps {
  sports: string[]
  competitions: CompetitionOption[]
  filters: FilterState
  onChange: (filters: FilterState) => void
}

function sortCompetitions(left: CompetitionOption, right: CompetitionOption): number {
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
}

function getCountryFlagClass(countryCode: string | null): string {
  switch (countryCode) {
    case 'POL':
      return 'country-flag country-flag-pol'
    case 'ESP':
      return 'country-flag country-flag-esp'
    case 'ENG':
      return 'country-flag country-flag-eng'
    case 'AUT':
      return 'country-flag country-flag-aut'
    case 'ITA':
      return 'country-flag country-flag-ita'
    default:
      return 'country-flag country-flag-generic'
  }
}

export default function EventFilters({ sports, competitions, filters, onChange }: EventFiltersProps) {
  const [competitionOpen, setCompetitionOpen] = useState(false)
  const [hoveredCompetition, setHoveredCompetition] = useState<string | null>(null)
  const [competitionQuery, setCompetitionQuery] = useState('')
  const competitionRef = useRef<HTMLDivElement | null>(null)
  const competitionInputRef = useRef<HTMLInputElement | null>(null)

  useEffect(() => {
    function handlePointerDown(event: MouseEvent) {
      if (!competitionRef.current?.contains(event.target as Node)) {
        setCompetitionOpen(false)
        setHoveredCompetition(null)
        setCompetitionQuery('')
      }
    }

    document.addEventListener('mousedown', handlePointerDown)
    return () => document.removeEventListener('mousedown', handlePointerDown)
  }, [])

  useEffect(() => {
    if (competitionOpen) {
      window.setTimeout(() => competitionInputRef.current?.focus(), 0)
    }
  }, [competitionOpen])

  const competitionFamilies = useMemo(() => {
    const grouped = new Map<string, CompetitionOption[]>()
    const standalone: CompetitionFamily[] = []

    competitions.forEach((competition) => {
      if (competition.countryCode && competition.level !== null) {
        const key = `${competition.sport}::${competition.countryCode}`
        const current = grouped.get(key) ?? []
        current.push(competition)
        grouped.set(key, current)
        return
      }

      standalone.push({
        key: competition.name,
        primary: competition,
        children: [],
      })
    })

    const families = Array.from(grouped.entries()).map(([key, items]) => {
      const sortedItems = [...items].sort(sortCompetitions)

      return {
        key,
        primary: sortedItems[0],
        children: sortedItems.slice(1),
      }
    })

    return [...families, ...standalone].sort((left, right) => {
      const leftLevel = left.primary.level ?? 999
      const rightLevel = right.primary.level ?? 999
      return leftLevel - rightLevel || left.primary.name.localeCompare(right.primary.name)
    })
  }, [competitions])

  const filteredFamilies = useMemo(() => {
    const query = competitionQuery.trim().toLowerCase()
    if (!query) {
      return competitionFamilies
    }

    return competitionFamilies
      .map((family) => {
        const primaryMatches = family.primary.name.toLowerCase().includes(query)
        const matchingChildren = family.children.filter((child) => child.name.toLowerCase().includes(query))

        if (primaryMatches) {
          return family
        }

        if (matchingChildren.length > 0) {
          return {
            ...family,
            children: matchingChildren,
          }
        }

        return null
      })
      .filter((family): family is CompetitionFamily => family !== null)
  }, [competitionFamilies, competitionQuery])

  const selectedCompetitionLabel = filters.competition || 'All competitions'
  const sportOptions = useMemo(() => [
    { label: 'All sports', value: '' },
    ...sports.map((sport) => ({ label: sport, value: sport })),
  ], [sports])

  const hoveredFamily = filteredFamilies.find((family) => family.primary.name === hoveredCompetition)

  function openCompetitionSearch(initialQuery = '') {
    setCompetitionOpen(true)
    setCompetitionQuery(initialQuery)
  }

  return (
    <section className="filter-shell filter-shell-inline">
      <section className="filter-panel">
        <label>
          <span>Sport</span>
          <CustomSelect
            value={filters.sport}
            options={sportOptions}
            onChange={(sport) => onChange({ ...filters, sport })}
            placeholder="All sports"
            ariaLabel="Sport"
          />
        </label>

        <label>
          <span>Competition</span>
          <div className="competition-select" ref={competitionRef}>
            <button
              type="button"
              className={competitionOpen ? 'competition-select-trigger competition-select-trigger-open' : 'competition-select-trigger'}
              onClick={() => {
                if (competitionOpen) {
                  setCompetitionOpen(false)
                  setHoveredCompetition(null)
                  setCompetitionQuery('')
                  return
                }
                openCompetitionSearch()
              }}
              onKeyDown={(event) => {
                if (event.key.length === 1 && !event.ctrlKey && !event.metaKey && !event.altKey) {
                  event.preventDefault()
                  openCompetitionSearch(event.key)
                }
              }}
              aria-haspopup="listbox"
              aria-expanded={competitionOpen}
            >
              <span>{selectedCompetitionLabel}</span>
            </button>

            {competitionOpen ? (
              <div className="competition-select-menu" role="listbox" aria-label="Competition">
                <div className="competition-select-list">
                  <div className="competition-search">
                    <input
                      ref={competitionInputRef}
                      type="text"
                      value={competitionQuery}
                      onChange={(event) => setCompetitionQuery(event.target.value)}
                      placeholder="Search competition or league"
                      aria-label="Search competition"
                    />
                  </div>

                  <button
                    type="button"
                    className={filters.competition === '' ? 'competition-option competition-option-active' : 'competition-option'}
                    onClick={() => {
                      onChange({ ...filters, competition: '' })
                      setCompetitionOpen(false)
                      setHoveredCompetition(null)
                      setCompetitionQuery('')
                    }}
                  >
                    <span>All competitions</span>
                  </button>

                  {filteredFamilies.map((family) => (
                    <div
                      key={family.key}
                      className="competition-option-wrap"
                      onMouseEnter={() => setHoveredCompetition(family.primary.name)}
                      onFocus={() => setHoveredCompetition(family.primary.name)}
                    >
                      <button
                        type="button"
                        className={
                          filters.competition === family.primary.name
                            ? family.children.length > 0
                              ? 'competition-option competition-option-active competition-option-parent'
                              : 'competition-option competition-option-active'
                            : family.children.length > 0
                              ? 'competition-option competition-option-parent'
                              : 'competition-option'
                        }
                        onClick={() => {
                          onChange({ ...filters, competition: family.primary.name })
                          setCompetitionOpen(false)
                          setHoveredCompetition(null)
                          setCompetitionQuery('')
                        }}
                      >
                        <span>{family.primary.name}</span>
                        <small>
                          {family.primary.countryCode ? family.primary.countryCode : 'INT'}
                          {family.primary.level !== null ? ` - Tier ${family.primary.level}` : ''}
                        </small>
                      </button>
                    </div>
                  ))}

                  {filteredFamilies.length === 0 ? (
                    <p className="competition-empty">No competitions match this search.</p>
                  ) : null}
                </div>

                {hoveredFamily && hoveredFamily.children.length > 0 ? (
                  <div className="competition-submenu">
                    <div className="competition-submenu-header">
                      <div className="competition-country-mark">
                        <span className={getCountryFlagClass(hoveredFamily.primary.countryCode)} aria-hidden="true" />
                        <span className="competition-country-badge">{hoveredFamily.primary.countryCode}</span>
                      </div>
                      <div>
                        <p>League ladder</p>
                        <strong>{hoveredFamily.primary.name}</strong>
                      </div>
                    </div>

                    <div className="competition-submenu-list">
                      <span className="competition-submenu-pill competition-submenu-pill-active">
                        <span className="competition-submenu-tier">
                          {hoveredFamily.primary.level !== null ? `Tier ${hoveredFamily.primary.level}` : 'Selected'}
                        </span>
                        <span>{hoveredFamily.primary.name}</span>
                      </span>

                      {hoveredFamily.children.map((relatedCompetition) => (
                        <button
                          key={relatedCompetition.name}
                          type="button"
                          className={filters.competition === relatedCompetition.name ? 'competition-submenu-pill competition-submenu-pill-button competition-submenu-pill-active' : 'competition-submenu-pill competition-submenu-pill-button'}
                          onClick={() => {
                            onChange({ ...filters, competition: relatedCompetition.name })
                            setCompetitionOpen(false)
                            setHoveredCompetition(null)
                            setCompetitionQuery('')
                          }}
                        >
                          <span className="competition-submenu-tier">
                            {relatedCompetition.level !== null ? `Tier ${relatedCompetition.level}` : 'Open'}
                          </span>
                          <span>{relatedCompetition.name}</span>
                        </button>
                      ))}
                    </div>
                  </div>
                ) : null}
              </div>
            ) : null}
          </div>
        </label>

        <label>
          <span>Date</span>
          <input type="date" value={filters.date} onChange={(event) => onChange({ ...filters, date: event.target.value })} />
        </label>

      </section>
    </section>
  )
}
