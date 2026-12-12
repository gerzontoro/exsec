import { useCallback, useEffect, useState } from 'react'
import { postJson } from './api'
import { timeOfDay } from './event'
import type { DecisionInput, ExerciseState } from './event'
import { EventScreen } from './EventScreen'
import { roleName } from './exercise'

type EventsStageProps = { exerciseId: number; onSessionExpired: () => void }

type Outcome = { consequence: string; decidedAt: string }

const LOAD_ERROR = 'No se pudo cargar el ejercicio. Revisa la conexión.'

/** Estado del ejercicio, o null si la sesión venció. */
async function fetchState(exerciseId: number, signal?: AbortSignal): Promise<ExerciseState | null> {
  const response = await fetch(`/api/exercises/${exerciseId}/state`, { credentials: 'same-origin', signal })
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`HTTP ${response.status}`)
  return (await response.json()) as ExerciseState
}

/** Recorre los eventos: decidir, leer la consecuencia y pasar al siguiente (EX-23). */
export function EventsStage({ exerciseId, onSessionExpired }: EventsStageProps) {
  const [state, setState] = useState<ExerciseState | null>(null)
  const [outcome, setOutcome] = useState<Outcome | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const show = useCallback(
    (loaded: ExerciseState | null) => {
      if (!loaded) return onSessionExpired()
      setState(loaded)
      setOutcome(null)
    },
    [onSessionExpired],
  )

  useEffect(() => {
    const controller = new AbortController()
    fetchState(exerciseId, controller.signal)
      .then(show)
      .catch(() => {
        if (!controller.signal.aborted) setError(LOAD_ERROR)
      })
    return () => controller.abort()
  }, [exerciseId, show])

  async function load() {
    try {
      show(await fetchState(exerciseId))
    } catch {
      setError(LOAD_ERROR)
    }
  }

  async function decide(decision: DecisionInput) {
    setBusy(true)
    setError(null)
    try {
      const response = await postJson(`/api/exercises/${exerciseId}/decisions`, decision)
      if (response.status === 201) {
        setOutcome((await response.json()) as Outcome)
      } else if (response.status === 401) {
        onSessionExpired()
      } else if (response.status === 409) {
        // Ya estaba registrada (por ejemplo, se cortó la respuesta): se vuelve a leer el estado.
        await load()
        setError('Ese evento ya estaba registrado. Se muestra el estado actual.')
      } else {
        setError('No se pudo registrar la decisión. Intenta de nuevo.')
      }
    } catch {
      setError('No se pudo conectar con el servidor. Intenta de nuevo.')
    } finally {
      setBusy(false)
    }
  }

  function next() {
    setError(null)
    void load()
  }

  const alert = error && <p role="alert">{error}</p>

  if (!state) return alert || <p>Cargando evento…</p>

  if (outcome && state.event) {
    const last = state.event.number === state.totalEvents
    return (
      <main>
        <h1>Consecuencia</h1>
        <p role="status">{outcome.consequence}</p>
        <p>Decisión registrada a las {timeOfDay(outcome.decidedAt)}.</p>
        {alert}
        <button type="button" onClick={next} autoFocus>
          {last ? 'Ver el resumen' : 'Siguiente evento'}
        </button>
      </main>
    )
  }

  if (state.event) {
    return (
      <>
        {alert}
        {/* La clave reinicia el formulario en cada evento. */}
        <EventScreen
          key={state.event.number}
          event={state.event}
          totalEvents={state.totalEvents}
          busy={busy}
          onDecide={decide}
        />
      </>
    )
  }

  return (
    <main>
      <h1>Terminaron los eventos</h1>
      {alert}
      <p>Decisiones registradas. El plan de una página llega con EX-24.</p>
      <ol>
        {state.decisions.map((decision) => (
          <li key={decision.eventNumber}>
            <strong>{decision.title}:</strong> {decision.optionCode}. {decision.optionText}. Responsable:{' '}
            {roleName(decision.responsible)}, {timeOfDay(decision.decidedAt)}.
          </li>
        ))}
      </ol>
    </main>
  )
}
