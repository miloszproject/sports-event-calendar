import { useEffect, useMemo, useRef, useState } from 'react'

interface SelectOption {
  label: string
  value: string
}

interface CustomSelectProps {
  value: string
  options: SelectOption[]
  onChange: (value: string) => void
  placeholder?: string
  searchable?: boolean
  searchPlaceholder?: string
  ariaLabel: string
}

export default function CustomSelect({
  value,
  options,
  onChange,
  placeholder = 'Select option',
  searchable = false,
  searchPlaceholder = 'Search',
  ariaLabel,
}: CustomSelectProps) {
  const [open, setOpen] = useState(false)
  const [query, setQuery] = useState('')
  const rootRef = useRef<HTMLDivElement | null>(null)
  const inputRef = useRef<HTMLInputElement | null>(null)

  useEffect(() => {
    function handlePointerDown(event: MouseEvent) {
      if (!rootRef.current?.contains(event.target as Node)) {
        setOpen(false)
        setQuery('')
      }
    }

    document.addEventListener('mousedown', handlePointerDown)
    return () => document.removeEventListener('mousedown', handlePointerDown)
  }, [])

  useEffect(() => {
    if (open && searchable) {
      window.setTimeout(() => inputRef.current?.focus(), 0)
    }
  }, [open, searchable])

  const selectedOption = options.find((option) => option.value === value)

  const filteredOptions = useMemo(() => {
    if (!searchable || !query.trim()) {
      return options
    }

    const normalizedQuery = query.trim().toLowerCase()
    return options.filter((option) => option.label.toLowerCase().includes(normalizedQuery))
  }, [options, query, searchable])

  return (
    <div className="custom-select" ref={rootRef}>
      <button
        type="button"
        className={open ? 'custom-select-trigger custom-select-trigger-open' : 'custom-select-trigger'}
        aria-haspopup="listbox"
        aria-expanded={open}
        aria-label={ariaLabel}
        onClick={() => {
          if (open) {
            setOpen(false)
            setQuery('')
            return
          }

          setOpen(true)
        }}
      >
        <span>{selectedOption?.label ?? placeholder}</span>
      </button>

      {open ? (
        <div className="custom-select-menu" role="listbox" aria-label={ariaLabel}>
          <div className="custom-select-list">
            {searchable ? (
              <div className="custom-select-search">
                <input
                  ref={inputRef}
                  type="text"
                  value={query}
                  onChange={(event) => setQuery(event.target.value)}
                  placeholder={searchPlaceholder}
                  aria-label={searchPlaceholder}
                />
              </div>
            ) : null}

            {filteredOptions.map((option) => (
              <button
                key={option.value}
                type="button"
                className={option.value === value ? 'custom-select-option custom-select-option-active' : 'custom-select-option'}
                onClick={() => {
                  onChange(option.value)
                  setOpen(false)
                  setQuery('')
                }}
              >
                <span>{option.label}</span>
              </button>
            ))}

            {filteredOptions.length === 0 ? (
              <p className="custom-select-empty">No options match this search.</p>
            ) : null}
          </div>
        </div>
      ) : null}
    </div>
  )
}
