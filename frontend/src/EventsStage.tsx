import { useCallback, useEffect, useState } from 'react'
import { postJson } from './api'
import { DecisionHistory } from './DecisionHistory'
import { timeOfDay } from './event'
import type { DecisionInput, ExerciseState } from './event'
import { EventScreen } from './EventScreen'
import { Guide } from './Guide'
import { CONSEQUENCE_GUIDE, REFLECTION_GUIDE, RULES_GUIDE, WELCOME_GUIDE } from './guideTexts'
import { PlanStage } from './PlanStage'
import { StepScreen } from './StepScreen'

type EventsStageProps = { exerciseId: number; sheetVersion: number; onSessionExpired: () => void }

type Outcome = { consequence: string; decidedAt: string }

const LOAD_ERROR = 'No se pudo cargar el ejercicio. Revisa la conexión.'

/** Estado del ejercicio, o null si la sesión venció. */
async function fetchState(exerciseId: number, signal?: AbortSignal): Promise<ExerciseState | null> {
  const response = await fetch(`/api/exercises/${exerciseId}/state`, { credentials: 'same-origin', signal })
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`HTTP ${response.status}`)
  return (await response.json()) as ExerciseState
}

/**
 * Recorre los eventos: decidir, leer la consecuencia y pasar al siguiente (EX-23). Antes y después van los pasos
 * del guion que solo se conversan (EX-26). No se guardan: se deducen del estado del ejercicio.
 */
export function EventsStage({ exerciseId, sheetVersion, onSessionExpired }: EventsStageProps) {
  const [state, setState] = useState<ExerciseState | null>(null)
  const [outcome, setOutcome] = useState<Outcome | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const [intro, setIntro] = useState<'welcome' | 'rules' | 'done'>('welcome')
  const [reflected, setReflected] = useState(false)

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

  if (!state) {
    if (!error) return <p>Cargando evento…</p>
    return (
      <main>
        {alert}
        <button type="button" onClick={next}>
          Reintentar
        </button>
      </main>
    )
  }

  if (outcome && state.event) {
    const last = state.event.number === state.totalEvents
    return (
      <main>
        <h1>Consecuencia</h1>
        <p role="status">{outcome.consequence}</p>
        <Guide {...CONSEQUENCE_GUIDE} />
        <p>Decisión registrada a las {timeOfDay(outcome.decidedAt)}.</p>
        {alert}
        <button type="button" onClick={next} autoFocus>
          {last ? 'Continuar a la reflexión' : 'Siguiente evento'}
        </button>
      </main>
    )
  }

  if (state.event?.number === 1 && intro !== 'done') {
    return intro === 'welcome' ? (
      <StepScreen
        key="welcome"
        title="Bienvenida"
        guide={WELCOME_GUIDE}
        action="Continuar a las reglas"
        onContinue={() => setIntro('rules')}
      />
    ) : (
      <StepScreen
        key="rules"
        title="Reglas"
        guide={RULES_GUIDE}
        action="Comenzar los eventos"
        onContinue={() => setIntro('done')}
      />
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

  // Con el plan ya guardado, la reflexión quedó atrás.
  if (state.currentStep !== 'DONE' && !reflected) {
    return (
      <StepScreen
        title="Reflexión"
        guide={REFLECTION_GUIDE}
        action="Continuar al plan"
        onContinue={() => setReflected(true)}
      >
        {alert}
        <DecisionHistory decisions={state.decisions} />
      </StepScreen>
    )
  }

  return (
    <>
      {alert}
      <PlanStage
        exerciseId={exerciseId}
        decisions={state.decisions}
        sheetVersion={sheetVersion}
        onSessionExpired={onSessionExpired}
      />
    </>
  )
}
