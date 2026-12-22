import { useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { useFocusOnShow } from './useFocusOnShow'
import type { DecisionInput, OptionCode, ScenarioEvent } from './event'
import { ROLES } from './exercise'
import type { Role } from './exercise'
import { Guide } from './Guide'
import { eventGuide } from './guideTexts'
import { MAX_VALUE_LENGTH } from './sheet'

type EventScreenProps = {
  event: ScenarioEvent
  totalEvents: number
  busy: boolean
  onDecide: (decision: DecisionInput) => void
  /** Va al final de la pantalla, por ejemplo las decisiones anteriores. */
  children?: ReactNode
}

export function EventScreen({ event, totalEvents, busy, onDecide, children }: EventScreenProps) {
  const heading = useFocusOnShow(event.number)
  const [option, setOption] = useState<OptionCode | null>(null)
  const [responsible, setResponsible] = useState<Role | null>(null)
  const [reason, setReason] = useState('')
  const [disagreement, setDisagreement] = useState('')
  const [incomplete, setIncomplete] = useState(false)

  function handleSubmit(submitted: FormEvent<HTMLFormElement>) {
    submitted.preventDefault()
    if (!option || !responsible) {
      setIncomplete(true)
      return
    }
    onDecide({ eventNumber: event.number, optionCode: option, responsible, reason, disagreement })
  }

  return (
    <main className="split">
      <div className="split-head">
        <p>
          Evento {event.number} de {totalEvents} · {event.time}
        </p>
        <h1 ref={heading} tabIndex={-1}>
          {event.title}
        </h1>
        <p>{event.situation}</p>
      </div>
      <Guide {...eventGuide(event.number)} />
      <div className="split-body">
        <form onSubmit={handleSubmit}>
          <fieldset>
            <legend>{event.question}</legend>
            {event.options.map((item) => (
              <label key={item.code} className="option">
                <input type="radio" name="option" checked={option === item.code} onChange={() => setOption(item.code)} />
                {item.code}. {item.text}
              </label>
            ))}
          </fieldset>
          <fieldset>
            <legend>¿Quién se encarga de hacerlo?</legend>
            {ROLES.map((role) => (
              <label key={role.value} className="option">
                <input
                  type="radio"
                  name="responsible"
                  checked={responsible === role.value}
                  onChange={() => setResponsible(role.value)}
                />
                {role.name}
              </label>
            ))}
          </fieldset>
          <div className="field">
            <label htmlFor="reason">Motivo de la elección (opcional)</label>
            <textarea id="reason" maxLength={MAX_VALUE_LENGTH} value={reason} onChange={(e) => setReason(e.target.value)} />
          </div>
          <div className="field">
            <label htmlFor="disagreement">Desacuerdo u otra propuesta (opcional)</label>
            <textarea
              id="disagreement"
              maxLength={MAX_VALUE_LENGTH}
              value={disagreement}
              onChange={(e) => setDisagreement(e.target.value)}
            />
          </div>
          {incomplete && (!option || !responsible) && <p role="alert">Elijan una opción y un responsable.</p>}
          <p>Una vez registrada, la decisión no se puede cambiar.</p>
          <button type="submit" disabled={busy}>
            {busy ? 'Registrando…' : 'Registrar decisión'}
          </button>
        </form>
        {children}
      </div>
    </main>
  )
}
