import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { putJson } from './api'
import { timeOfDay } from './event'
import type { Decided } from './event'
import { roleName, ROLES } from './exercise'
import type { Role } from './exercise'
import { draftsFrom, MAX_TASKS } from './plan'
import type { Draft, Plan, Suggestion } from './plan'
import { MAX_VALUE_LENGTH } from './sheet'

type PlanStageProps = { exerciseId: number; decisions: Decided[]; onSessionExpired: () => void }

/** Elegir hasta cinco tareas y ver el plan básico (EX-24). */
export function PlanStage({ exerciseId, decisions, onSessionExpired }: PlanStageProps) {
  const [suggestions, setSuggestions] = useState<Suggestion[] | null>(null)
  const [drafts, setDrafts] = useState<Draft[]>([])
  const [saved, setSaved] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const [nextKey, setNextKey] = useState(1)
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    fetch(`/api/exercises/${exerciseId}/plan`, { credentials: 'same-origin', signal: controller.signal })
      .then(async (response) => {
        if (response.status === 401) return onSessionExpired()
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        const plan = (await response.json()) as Plan
        setSuggestions(plan.suggestions)
        if (plan.tasks.length > 0) {
          setDrafts(draftsFrom(plan))
          setSaved(true)
        }
      })
      .catch(() => {
        if (!controller.signal.aborted) setError('No se pudo cargar el plan. Revisa la conexión.')
      })
    return () => controller.abort()
  }, [exerciseId, onSessionExpired, attempt])

  const full = drafts.length >= MAX_TASKS

  function add(suggestion: Suggestion | null) {
    const draft: Draft = suggestion
      ? {
          key: suggestion.id,
          suggestionId: suggestion.id,
          action: suggestion.action,
          responsible: suggestion.responsible,
          due: suggestion.due,
        }
      : { key: `propia-${nextKey}`, suggestionId: null, action: '', responsible: '', due: '' }
    if (!suggestion) setNextKey(nextKey + 1)
    setDrafts([...drafts, draft])
    setError(null)
  }

  function remove(key: string) {
    setDrafts(drafts.filter((draft) => draft.key !== key))
  }

  function change(key: string, changes: Partial<Draft>) {
    setDrafts(drafts.map((draft) => (draft.key === key ? { ...draft, ...changes } : draft)))
  }

  async function handleSubmit(submitted: FormEvent<HTMLFormElement>) {
    submitted.preventDefault()
    if (drafts.length === 0 || drafts.some((draft) => draft.action.trim() === '')) {
      setError('Elijan al menos una tarea y escriban la acción de cada una.')
      return
    }
    setBusy(true)
    setError(null)
    try {
      const tasks = drafts.map(({ suggestionId, action, responsible, due }) => ({
        suggestionId,
        action,
        responsible: responsible || null,
        due: due.trim() || null,
      }))
      const response = await putJson(`/api/exercises/${exerciseId}/plan`, { tasks })
      if (response.ok) setSaved(true)
      else if (response.status === 401) onSessionExpired()
      else setError('No se pudo guardar el plan. Intenta de nuevo.')
    } catch {
      setError('No se pudo conectar con el servidor. Lo escrito sigue en pantalla.')
    } finally {
      setBusy(false)
    }
  }

  const history = (
    <details>
      <summary>Decisiones registradas ({decisions.length})</summary>
      <ol>
        {decisions.map((decision) => (
          <li key={decision.eventNumber}>
            <strong>{decision.title}:</strong> {decision.optionCode}. {decision.optionText}. Responsable:{' '}
            {roleName(decision.responsible)}, {timeOfDay(decision.decidedAt)}.
          </li>
        ))}
      </ol>
    </details>
  )

  if (saved) {
    return (
      <main>
        <h1>Plan de acción</h1>
        <p role="status">Plan guardado. El ejercicio terminó.</p>
        <ol>
          {drafts.map((draft) => (
            <li key={draft.key}>
              <strong>{draft.action}</strong>
              <br />
              Responsable: {draft.responsible ? roleName(draft.responsible) : 'NO DEFINIDO'}. Plazo:{' '}
              {draft.due.trim() || 'NO DEFINIDO'}.
            </li>
          ))}
        </ol>
        <p>
          <button type="button" onClick={() => setSaved(false)}>
            Corregir el plan
          </button>
        </p>
        {history}
      </main>
    )
  }

  // Sin el plan cargado no se muestra el formulario: guardar podría reemplazar tareas que no se ven.
  if (!suggestions) {
    if (!error) return <p>Cargando plan…</p>
    return (
      <main>
        <p role="alert">{error}</p>
        <button
          type="button"
          onClick={() => {
            setError(null)
            setAttempt(attempt + 1)
          }}
        >
          Reintentar
        </button>
      </main>
    )
  }

  return (
    <main>
      <h1>Plan de acción</h1>
      <p>
        Elijan hasta {MAX_TASKS} tareas. Cada una lleva una acción, una persona responsable y un plazo. Si no pueden
        definir un dato, déjenlo como NO DEFINIDO.
      </p>
      <form onSubmit={handleSubmit}>
        {/* Mientras se guarda no se puede editar: lo que se muestra como guardado es lo que se envió. */}
        <fieldset className="plain" disabled={busy}>
          <fieldset>
            <legend>Tareas sugeridas</legend>
            {suggestions.map((suggestion) => {
              const chosen = drafts.some((draft) => draft.key === suggestion.id)
              return (
                <label key={suggestion.id} className="option">
                  <input
                    type="checkbox"
                    checked={chosen}
                    disabled={!chosen && full}
                    onChange={() => (chosen ? remove(suggestion.id) : add(suggestion))}
                  />
                  {suggestion.action}
                </label>
              )
            })}
            <button type="button" onClick={() => add(null)} disabled={full}>
              Agregar una tarea propia
            </button>
          </fieldset>

          <h2>
            Tareas elegidas: {drafts.length} de {MAX_TASKS}
          </h2>
          {drafts.map((draft, index) => (
            <div key={draft.key} className="task">
              <div className="field">
                <label htmlFor={`action-${draft.key}`}>Acción {index + 1}</label>
                <textarea
                  id={`action-${draft.key}`}
                  maxLength={MAX_VALUE_LENGTH}
                  value={draft.action}
                  onChange={(e) => change(draft.key, { action: e.target.value })}
                />
              </div>
              <div className="field">
                <label htmlFor={`responsible-${draft.key}`}>Responsable de la tarea {index + 1}</label>
                <select
                  id={`responsible-${draft.key}`}
                  value={draft.responsible}
                  onChange={(e) => change(draft.key, { responsible: e.target.value as Role | '' })}
                >
                  <option value="">NO DEFINIDO</option>
                  {ROLES.map((role) => (
                    <option key={role.value} value={role.value}>
                      {role.name}
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label htmlFor={`due-${draft.key}`}>Plazo de la tarea {index + 1}</label>
                <input
                  id={`due-${draft.key}`}
                  type="text"
                  maxLength={MAX_VALUE_LENGTH}
                  value={draft.due}
                  onChange={(e) => change(draft.key, { due: e.target.value })}
                />
              </div>
              <button type="button" onClick={() => remove(draft.key)}>
                Quitar la tarea {index + 1}
              </button>
            </div>
          ))}
          {error && <p role="alert">{error}</p>}
          <button type="submit" disabled={busy}>
            {busy ? 'Guardando…' : 'Guardar el plan y terminar'}
          </button>
        </fieldset>
      </form>
      {history}
    </main>
  )
}
