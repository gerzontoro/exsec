import { useState } from 'react'
import type { OptionCode, ScenarioEvent } from './event'

type EventScreenProps = { event: ScenarioEvent }

export function EventScreen({ event }: EventScreenProps) {
  const [selected, setSelected] = useState<OptionCode | null>(null)

  return (
    <main>
      <p>
        Evento {event.number} · {event.time}
      </p>
      <h1>{event.title}</h1>
      <p>{event.situation}</p>
      <fieldset>
        <legend>{event.question}</legend>
        {event.options.map((option) => (
          <label key={option.code} className="option">
            <input
              type="radio"
              name="option"
              checked={selected === option.code}
              onChange={() => setSelected(option.code)}
            />
            {option.code}. {option.text}
          </label>
        ))}
      </fieldset>
      <p>{selected ? `Opción elegida: ${selected}` : 'Sin opción elegida'}</p>
    </main>
  )
}