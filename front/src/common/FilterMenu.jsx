import { useEffect, useRef, useState } from 'react'
import { Check, ChevronDown } from 'lucide-react'

export default function FilterMenu({ name, label, value, options, onSelect, disabled = false }) {
  const [open, setOpen] = useState(false)
  const root = useRef(null)
  const trigger = useRef(null)
  const current = options.find(([key]) => key === value)?.[1] ?? options[0][1]

  useEffect(() => {
    if (!open) return
    function closeOutside(event) {
      if (!root.current?.contains(event.target)) setOpen(false)
    }
    document.addEventListener('pointerdown', closeOutside)
    document.addEventListener('focusin', closeOutside)
    return () => {
      document.removeEventListener('pointerdown', closeOutside)
      document.removeEventListener('focusin', closeOutside)
    }
  }, [open])

  function close() {
    setOpen(false)
    trigger.current.focus()
  }

  return (
    <div className="bk-filter" ref={root}
      onKeyDown={(e) => {
        if (open && e.key === 'Escape') close()
      }}
    >
      <button type="button" disabled={disabled} ref={trigger} className="bk-trigger"
        aria-label={label + ' · ' + current} aria-expanded={open}
        onClick={() => setOpen(!open)}>
        {current}<ChevronDown size={15} aria-hidden="true" />
      </button>
      {open && (
        <div className={'bk-options bk-' + name} role="group" aria-label={label}>
          {options.map(([key, text]) => (
            <button type="button" key={key} aria-pressed={value === key}
              onClick={() => { close(); onSelect(name, key) }}>
              {text}{value === key && <Check size={15} aria-hidden="true" />}
            </button>
          ))}
        </div>
      )}
    </div>
  )
}
