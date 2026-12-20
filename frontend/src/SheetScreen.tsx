import { useState } from 'react'
import type { FormEvent, KeyboardEvent } from 'react'
import { putJson } from './api'
import { useFocusOnShow } from './useFocusOnShow'
import { Guide } from './Guide'
import { SHEET_GUIDE } from './guideTexts'
import { isPending, MAX_VALUE_LENGTH, pendingLabel, SHEET_SECTIONS } from './sheet'
import type { SheetAnswers } from './sheet'

type SheetScreenProps = {
  exerciseId: number
  initialAnswers: SheetAnswers
  onSaved: (answers: SheetAnswers, pending: string[]) => void
  onSessionExpired: () => void
}

export function SheetScreen({ exerciseId, initialAnswers, onSaved, onSessionExpired }: SheetScreenProps) {
  const heading = useFocusOnShow()
  const [answers, setAnswers] = useState<SheetAnswers>(initialAnswers)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const pendingCount = SHEET_SECTIONS.flatMap((section) => section.fields).filter((field) =>
    isPending(answers[field.key]),
  ).length

  async function handleSubmit(submitted: FormEvent<HTMLFormElement>) {
    submitted.preventDefault()
    setBusy(true)
    setError(null)
    try {
      const response = await putJson(`/api/exercises/${exerciseId}/sheet`, { answers })
      if (response.ok) {
        const { pending } = (await response.json()) as { pending: string[] }
        onSaved(answers, pending)
      } else if (response.status === 401) {
        onSessionExpired()
      } else {
        setError('No se pudo guardar la ficha. Intenta de nuevo.')
      }
    } catch {
      setError('No se pudo conectar con el servidor. Lo escrito sigue en pantalla.')
    } finally {
      setBusy(false)
    }
  }

  // Enter en un campo no debe guardar y saltar de pantalla a mitad de la ficha.
  function ignoreEnter(pressed: KeyboardEvent<HTMLInputElement>) {
    if (pressed.key === 'Enter') pressed.preventDefault()
  }

  return (
    <main>
      <h1 ref={heading} tabIndex={-1}>
        Ficha de emergencia
      </h1>
      <Guide {...SHEET_GUIDE} />
      <form onSubmit={handleSubmit}>
        {SHEET_SECTIONS.map((section) => (
          <fieldset key={section.title}>
            <legend>{section.title}</legend>
            {section.fields.map((field) => (
              <div key={field.key} className="field">
                <label htmlFor={field.key}>{field.label}</label>
                <input
                  id={field.key}
                  type="text"
                  autoComplete="off"
                  maxLength={MAX_VALUE_LENGTH}
                  value={answers[field.key] ?? ''}
                  onChange={(changed) => setAnswers({ ...answers, [field.key]: changed.target.value })}
                  onKeyDown={ignoreEnter}
                  aria-describedby={isPending(answers[field.key]) ? `${field.key}-pending` : undefined}
                />
                {isPending(answers[field.key]) && (
                  <span id={`${field.key}-pending`} className="pending">
                    Pendiente
                  </span>
                )}
              </div>
            ))}
          </fieldset>
        ))}
        <p>
          CSIRT Nacional (reporte de incidentes): csirt.gob.cl/reportar, teléfono 1510 o +56 2 2486 3850.
        </p>
        <p>{pendingLabel(pendingCount)}.</p>
        {error && <p role="alert">{error}</p>}
        <button type="submit" disabled={busy}>
          {busy ? 'Guardando…' : 'Guardar y continuar'}
        </button>
      </form>
    </main>
  )
}
