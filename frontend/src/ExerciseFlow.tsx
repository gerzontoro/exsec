import { useEffect, useState } from 'react'
import { apiFetch } from './api'
import { EventsStage } from './EventsStage'
import type { Exercise, ResumedExercise } from './exercise'
import { countPending, pendingLabel } from './sheet'
import type { SheetAnswers } from './sheet'
import { SheetScreen } from './SheetScreen'
import { StartExerciseScreen } from './StartExerciseScreen'

type ExerciseFlowProps = { onSessionExpired: () => void }

type Resume = { beforeAnswered: boolean; afterAnswered: boolean }

type Loaded =
  | { kind: 'loading' }
  | { kind: 'error' }
  | { kind: 'ready'; resumed: ResumedExercise | null }

/** El ejercicio más reciente del facilitador, null si no tiene, o undefined si venció la sesión. */
async function fetchCurrent(signal: AbortSignal): Promise<ResumedExercise | null | undefined> {
  const response = await apiFetch('/api/exercises/current', { credentials: 'same-origin', signal })
  if (response.status === 401) return undefined
  if (response.status === 204) return null
  if (!response.ok) throw new Error(`HTTP ${response.status}`)
  return (await response.json()) as ResumedExercise
}

/** Al abrir, busca si hay un ejercicio que retomar (EX-28); si no, muestra el inicio. */
export function ExerciseFlow({ onSessionExpired }: ExerciseFlowProps) {
  const [loaded, setLoaded] = useState<Loaded>({ kind: 'loading' })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    fetchCurrent(controller.signal)
      .then((resumed) => {
        if (resumed === undefined) return onSessionExpired()
        setLoaded({ kind: 'ready', resumed })
      })
      .catch(() => {
        if (!controller.signal.aborted) setLoaded({ kind: 'error' })
      })
    return () => controller.abort()
  }, [attempt, onSessionExpired])

  if (loaded.kind === 'loading') {
    return (
      <main>
        <p role="status">Buscando un ejercicio en curso…</p>
      </main>
    )
  }
  if (loaded.kind === 'error') {
    return (
      <main>
        <p role="alert">No se pudo comprobar si hay un ejercicio en curso. Revisa la conexión.</p>
        <button
          type="button"
          onClick={() => {
            setLoaded({ kind: 'loading' })
            setAttempt((count) => count + 1)
          }}
        >
          Reintentar
        </button>
      </main>
    )
  }
  return <ActiveExercise resumed={loaded.resumed} onSessionExpired={onSessionExpired} />
}

type ActiveExerciseProps = { resumed: ResumedExercise | null; onSessionExpired: () => void }

/** Orden del ejercicio: roles (EX-21), ficha de emergencia (EX-22) y eventos (EX-23). */
function ActiveExercise({ resumed, onSessionExpired }: ActiveExerciseProps) {
  const [exercise, setExercise] = useState<Exercise | null>(resumed)
  const [answers, setAnswers] = useState<SheetAnswers>(resumed?.answers ?? {})
  const [pendingCount, setPendingCount] = useState<number | null>(
    resumed && resumed.currentStep !== 'SHEET' ? countPending(resumed.answers) : null,
  )
  const [editingSheet, setEditingSheet] = useState(resumed ? resumed.currentStep === 'SHEET' : true)
  const [sheetVersion, setSheetVersion] = useState(0)
  const [resume, setResume] = useState<Resume | undefined>(
    resumed ? { beforeAnswered: resumed.beforeAnswered, afterAnswered: resumed.afterAnswered } : undefined,
  )
  const [confirmingNew, setConfirmingNew] = useState(false)

  function startAnother() {
    setExercise(null)
    setAnswers({})
    setPendingCount(null)
    setEditingSheet(true)
    setResume(undefined)
    setConfirmingNew(false)
  }

  if (!exercise) {
    return (
      <StartExerciseScreen
        onStarted={(started) => {
          setExercise(started)
          setSheetVersion((version) => version + 1)
        }}
        onSessionExpired={onSessionExpired}
      />
    )
  }

  // Al editar la ficha, el evento solo se oculta para no perder lo marcado.
  return (
    <>
      {editingSheet && (
        <SheetScreen
          exerciseId={exercise.id}
          initialAnswers={answers}
          alreadySaved={pendingCount !== null}
          onSaved={(saved, pending) => {
            setAnswers(saved)
            setPendingCount(pending.length)
            setEditingSheet(false)
            setSheetVersion((version) => version + 1)
          }}
          onSessionExpired={onSessionExpired}
        />
      )}
      {pendingCount !== null && (
        <div hidden={editingSheet}>
          <p role="status" className="status-bar no-print">
            Ejercicio {exercise.id}: ficha guardada. {pendingLabel(pendingCount)}.{' '}
            <button type="button" onClick={() => setEditingSheet(true)}>
              Editar la ficha
            </button>
          </p>
          <EventsStage
            exerciseId={exercise.id}
            sheetVersion={sheetVersion}
            sheetAnswers={answers}
            resume={resume}
            onSessionExpired={onSessionExpired}
          />
        </div>
      )}
      <footer className="no-print">
        {confirmingNew ? (
          <p role="alert">
            ¿Empezar un ejercicio nuevo? El ejercicio {exercise.id} queda guardado, pero al recargar se mostrará el nuevo.{' '}
            <button type="button" onClick={startAnother}>
              Sí, empezar uno nuevo
            </button>{' '}
            <button type="button" onClick={() => setConfirmingNew(false)} autoFocus>
              Cancelar
            </button>
          </p>
        ) : (
          <button type="button" onClick={() => setConfirmingNew(true)}>
            Nuevo ejercicio
          </button>
        )}
      </footer>
    </>
  )
}
