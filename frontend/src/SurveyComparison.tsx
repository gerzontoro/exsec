import { useEffect, useState } from 'react'
import { apiFetch } from './api'
import { roleName } from './exercise'
import { isPending, SHEET_SECTIONS } from './sheet'
import type { SheetAnswers } from './sheet'
import { QUESTIONS, ROLE_ORDER, WHO_DECIDES_QUESTION } from './survey'
import type { Survey } from './survey'

type SurveyComparisonProps = { exerciseId: number; sheetAnswers: SheetAnswers; onSessionExpired: () => void }

const NOT_DEFINED = 'NO DEFINIDO'

/** Compara lo respondido antes y después, y lo que dijo el grupo con lo que dice la ficha (EX-27). */
export function SurveyComparison({ exerciseId, sheetAnswers, onSessionExpired }: SurveyComparisonProps) {
  const [survey, setSurvey] = useState<Survey | null>(null)
  const [error, setError] = useState(false)
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    apiFetch(`/api/exercises/${exerciseId}/survey`, { credentials: 'same-origin', signal: controller.signal })
      .then(async (response) => {
        if (response.status === 401) return onSessionExpired()
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        setSurvey((await response.json()) as Survey)
        setError(false)
      })
      .catch(() => {
        if (!controller.signal.aborted) setError(true)
      })
    return () => controller.abort()
  }, [exerciseId, onSessionExpired, attempt])

  if (error) {
    return (
      <div>
        <p role="alert">No se pudieron cargar las respuestas.</p>
        <button type="button" onClick={() => setAttempt(attempt + 1)}>
          Reintentar
        </button>
      </div>
    )
  }
  if (!survey) return <p>Cargando respuestas…</p>
  const { before, after } = survey
  if (!before || !after) return <p>Faltan respuestas para comparar.</p>

  const contacts = SHEET_SECTIONS.find((section) => section.fields.some((field) => field.key === 'contact_owner'))
  const written = (key: string) => (isPending(sheetAnswers[key]) ? NOT_DEFINED : sheetAnswers[key].trim())

  return (
    <section aria-labelledby="comparison-title">
      <h2 id="comparison-title">Antes y después</h2>
      <table className="survey">
        <caption>Puntaje de 1 a 5, antes → después. Un puntaje mayor solo refleja confianza declarada.</caption>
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
                  {before[role][question.code]} → {after[role][question.code]}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
      <h3>{WHO_DECIDES_QUESTION}</h3>
      <p>Respuesta del grupo: {survey.whoDecides ?? NOT_DEFINED}</p>
      <p>Lo que dice la ficha:</p>
      <ul>
        <li>Quién dirige la respuesta: {written('who_leads')}</li>
        {contacts?.fields.map((field) => (
          <li key={field.key}>
            Contacto, {field.label}: {written(field.key)}
          </li>
        ))}
      </ul>
    </section>
  )
}
