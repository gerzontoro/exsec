import { useEffect, useRef, useState } from 'react'
import type { FormEvent } from 'react'
import { apiFetch, putJson } from './api'
import { useFocusOnShow } from './useFocusOnShow'
import { DecisionHistory } from './DecisionHistory'
import type { Decided } from './event'
import { roleName, ROLES } from './exercise'
import type { Role } from './exercise'
import { Guide } from './Guide'
import { CLOSING_GUIDE, PLAN_GUIDE } from './guideTexts'
import { draftsFrom, MAX_ACTION_LENGTH, MAX_DUE_LENGTH, MAX_TASKS } from './plan'
import type { Draft, Plan, Suggestion } from './plan'
import { pendingBySection, pendingLabel } from './sheet'
import type { SheetAnswers } from './sheet'
import { StepScreen } from './StepScreen'
import { SurveyComparison } from './SurveyComparison'

type PlanStageProps = {
  exerciseId: number
  decisions: Decided[]
  /** Cambia cada vez que se guarda la ficha, para volver a leer los pendientes. */
  sheetVersion: number
  sheetAnswers: SheetAnswers
  onSessionExpired: () => void
}

/** Elegir hasta cinco tareas (EX-24) y ver o imprimir el plan de una página (EX-25). */
export function PlanStage({ exerciseId, decisions, sheetVersion, sheetAnswers, onSessionExpired }: PlanStageProps) {
  const [loaded, setLoaded] = useState<{ key: string; plan: Plan } | null>(null)
  const [saveCount, setSaveCount] = useState(0)
  const [drafts, setDrafts] = useState<Draft[]>([])
  const [saved, setSaved] = useState(false)
  const [closing, setClosing] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const [nextKey, setNextKey] = useState(1)
  const [attempt, setAttempt] = useState(0)
  // El formulario se rellena una sola vez: al volver a leer el plan no se pisa lo que se está editando.
  const filled = useRef(false)
  const requestKey = `${sheetVersion}-${saveCount}-${attempt}`

  useEffect(() => {
    const controller = new AbortController()
    apiFetch(`/api/exercises/${exerciseId}/plan`, { credentials: 'same-origin', signal: controller.signal })
      .then(async (response) => {
        if (response.status === 401) return onSessionExpired()
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        const plan = (await response.json()) as Plan
        setLoaded({ key: requestKey, plan })
        setError(null)
        if (filled.current) return
        filled.current = true
        if (plan.tasks.length > 0) {
          setDrafts(draftsFrom(plan))
          setSaved(true)
        }
      })
      .catch(() => {
        if (!controller.signal.aborted) setError('No se pudo cargar el plan. Revisa la conexión.')
      })
    return () => controller.abort()
  }, [exerciseId, onSessionExpired, requestKey])

  const suggestions = loaded?.plan.suggestions
  // Lo que se muestra como plan es lo último que respondió el servidor, nunca una copia anterior.
  const current = loaded?.key === requestKey ? loaded.plan : null
  // El plan se lee después de mostrar la pantalla: el foco va al título cuando aparece y al pasar a «guardado».
  const heading = useFocusOnShow(`${saved}-${loaded !== null}-${current !== null}`)

  function retry() {
    setError(null)
    setAttempt(attempt + 1)
  }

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
    // Solo ocurre con un plan guardado antes de estos límites: al escribir, los campos ya no los superan.
    if (drafts.some((draft) => draft.action.length > MAX_ACTION_LENGTH || draft.due.length > MAX_DUE_LENGTH)) {
      setError(`Acorten las tareas: la acción admite ${MAX_ACTION_LENGTH} caracteres y el plazo ${MAX_DUE_LENGTH}.`)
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
      if (response.ok) {
        setSaveCount(saveCount + 1)
        setSaved(true)
      } else if (response.status === 401) onSessionExpired()
      else setError('No se pudo guardar el plan. Intenta de nuevo.')
    } catch {
      setError('No se pudo conectar con el servidor. Lo escrito sigue en pantalla.')
    } finally {
      setBusy(false)
    }
  }

  const history = <DecisionHistory decisions={decisions} />

  const loadError = error && (
    <div className="no-print">
      <p role="alert">{error}</p>
      <button type="button" onClick={retry}>
        Reintentar
      </button>
    </div>
  )

  const confirmation = (
    <p role="status" className="no-print">
      Plan guardado. El ejercicio terminó.
    </p>
  )

  if (saved && closing) {
    return (
      <StepScreen title="Cierre" guide={CLOSING_GUIDE} action="Volver al plan" onContinue={() => setClosing(false)}>
        <SurveyComparison exerciseId={exerciseId} sheetAnswers={sheetAnswers} onSessionExpired={onSessionExpired} />
      </StepScreen>
    )
  }

  if (saved) {
    // Aunque falle la lectura, se mantiene el aviso de que el plan ya está guardado.
    if (!current) {
      return (
        <main>
          {confirmation}
          {loadError || <p>Cargando plan…</p>}
        </main>
      )
    }
    return (
      <main className="plan-sheet">
        <h1 ref={heading} tabIndex={-1}>
          Plan de emergencia
        </h1>
        {confirmation}
        <h2>Tareas</h2>
        <ol>
          {current.tasks.map((task, index) => (
            <li key={index}>
              <strong>{task.action}</strong>
              <br />
              Responsable: {task.responsible ? roleName(task.responsible) : 'NO DEFINIDO'}. Plazo:{' '}
              {task.due ?? 'NO DEFINIDO'}.
              {task.anciBasic && (
                <>
                  <br />
                  Básico ANCI: {task.anciBasic}.
                </>
              )}
            </li>
          ))}
        </ol>
        <h2>Ficha de emergencia: {pendingLabel(current.pending.length)}</h2>
        <div className="columns">
          {pendingBySection(current.pending).map((section) => (
            <section key={section.title}>
              <h3>{section.title}</h3>
              <ul>
                {section.items.map((item) => (
                  <li key={item.key}>{item.text}</li>
                ))}
              </ul>
            </section>
          ))}
        </div>
        <p>
          <small>Plan de un ejercicio de práctica. No es asesoría ni acredita cumplimiento.</small>
        </p>
        <div className="no-print">
          <p>
            <button type="button" className="primary" onClick={() => window.print()}>
              Imprimir o guardar como PDF
            </button>{' '}
            <button type="button" onClick={() => setSaved(false)}>
              Corregir el plan
            </button>{' '}
            <button type="button" onClick={() => setClosing(true)}>
              Continuar al cierre
            </button>
          </p>
          {history}
        </div>
      </main>
    )
  }

  // Sin el plan cargado no se muestra el formulario: guardar podría reemplazar tareas que no se ven.
  if (!suggestions) {
    if (!error) return <p>Cargando plan…</p>
    return <main>{loadError}</main>
  }

  return (
    <main className="plan-edit">
      <h1 ref={heading} tabIndex={-1}>
        Plan de acción
      </h1>
      <Guide {...PLAN_GUIDE} />
      <form onSubmit={handleSubmit}>
        {/* Mientras se guarda no se puede editar: lo que se muestra como guardado es lo que se envió. */}
        <fieldset className="plain plan-columns" disabled={busy}>
          <fieldset className="plan-choose">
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

          <div className="plan-tasks">
            <h2>
              Tareas elegidas: {drafts.length} de {MAX_TASKS}
            </h2>
            {drafts.length === 0 && <p>Marquen una tarea sugerida o agreguen una propia para editarla aquí.</p>}
            {drafts.map((draft, index) => (
              <div key={draft.key} className="task">
                <div className="field">
                  <label htmlFor={`action-${draft.key}`}>Acción {index + 1}</label>
                  <textarea
                    id={`action-${draft.key}`}
                    maxLength={MAX_ACTION_LENGTH}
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
                    maxLength={MAX_DUE_LENGTH}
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
          </div>
        </fieldset>
      </form>
      {history}
    </main>
  )
}
