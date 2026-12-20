import { useState } from 'react'
import type { FormEvent } from 'react'
import { putJson } from './api'
import { roleName } from './exercise'
import { Guide } from './Guide'
import type { GuideText } from './guideTexts'
import { MAX_VALUE_LENGTH } from './sheet'
import { useFocusOnShow } from './useFocusOnShow'
import { emptyDraft, missingCells, QUESTIONS, ROLE_ORDER, SCORES, toScores, WHO_DECIDES_QUESTION } from './survey'
import type { Draft, Moment } from './survey'
import type { Role } from './exercise'

type SurveyScreenProps = {
  exerciseId: number
  moment: Moment
  title: string
  guide: GuideText
  action: string
  onSaved: () => void
  onSessionExpired: () => void
}

/** Preguntas P1 a P6 de los tres roles (EX-27). Las finales piden antes quién decide y a quién llamarían. */
export function SurveyScreen({ exerciseId, moment, title, guide, action, onSaved, onSessionExpired }: SurveyScreenProps) {
  const [draft, setDraft] = useState<Draft>(emptyDraft)
  const [whoDecides, setWhoDecides] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const heading = useFocusOnShow()

  function choose(role: Role, code: string, value: string) {
    setDraft({ ...draft, [role]: { ...draft[role], [code]: value } })
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const missing = missingCells(draft)
    if (missing.length > 0) {
      const first = missing[0]
      setError(`Faltan ${missing.length} respuestas. La primera es ${first.code} de ${roleName(first.role)}.`)
      document.getElementById(cellId(first.role, first.code))?.focus()
      return
    }
    setBusy(true)
    setError(null)
    try {
      const body = moment === 'after' ? { scores: toScores(draft), whoDecides } : { scores: toScores(draft) }
      const response = await putJson(`/api/exercises/${exerciseId}/survey/${moment}`, body)
      if (response.ok) onSaved()
      else if (response.status === 401) onSessionExpired()
      else if (response.status === 409) setError('Estas preguntas ya no se pueden responder en este momento del ejercicio.')
      else setError('No se pudieron guardar las respuestas. Intenta de nuevo.')
    } catch {
      setError('No se pudo conectar con el servidor. Intenta de nuevo.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main>
      <h1 ref={heading} tabIndex={-1}>
        {title}
      </h1>
      <Guide {...guide} />
      <form onSubmit={handleSubmit}>
        {moment === 'after' && (
          <p>
            <label>
              {WHO_DECIDES_QUESTION} Anoten la respuesta del grupo.
              <br />
              <input
                type="text"
                value={whoDecides}
                maxLength={MAX_VALUE_LENGTH}
                onChange={(event) => setWhoDecides(event.target.value)}
              />
            </label>
          </p>
        )}
        <div className="table-scroll" role="region" aria-label="Respuestas por rol" tabIndex={0}>
          <table className="survey">
            <caption>1 es no tengo confianza y 5 es confianza total.</caption>
            <thead>
              <tr>
                <th scope="col">Afirmación</th>
                {ROLE_ORDER.map((role) => (
                  <th scope="col" key={role}>
                    {roleName(role)}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {QUESTIONS.map((question) => (
                <tr key={question.code}>
                  <th scope="row">
                    {question.code}. {question.text}
                  </th>
                  {ROLE_ORDER.map((role) => (
                    <td key={role}>
                      <select
                        id={cellId(role, question.code)}
                        aria-label={`${question.code}, ${roleName(role)}`}
                        value={draft[role][question.code]}
                        onChange={(event) => choose(role, question.code, event.target.value)}
                      >
                        <option value="">Elegir</option>
                        {SCORES.map((score) => (
                          <option key={score} value={score}>
                            {score}
                          </option>
                        ))}
                      </select>
                    </td>
                  ))}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {error && <p role="alert">{error}</p>}
        <button type="submit" disabled={busy}>
          {busy ? 'Guardando…' : action}
        </button>
      </form>
    </main>
  )
}

function cellId(role: Role, code: string): string {
  return `survey-${role}-${code}`
}
