import { useCallback, useEffect, useState } from 'react'
import { currentSession, postJson } from './api'
import type { SessionInfo } from './api'
import { EventScreen } from './EventScreen'
import type { ScenarioEvent } from './event'
import type { Exercise } from './exercise'
import { LoginScreen } from './LoginScreen'
import { StartExerciseScreen } from './StartExerciseScreen'

type Session = { status: 'loading' } | { status: 'anonymous' } | { status: 'active'; info: SessionInfo }

export default function App() {
  const [session, setSession] = useState<Session>({ status: 'loading' })
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    const controller = new AbortController()
    currentSession(controller.signal)
      .then((info) => setSession(info ? { status: 'active', info } : { status: 'anonymous' }))
      .catch(() => {
        if (!controller.signal.aborted) setFailed(true)
      })
    return () => controller.abort()
  }, [])

  const handleSessionExpired = useCallback(() => setSession({ status: 'anonymous' }), [])

  async function handleLogout() {
    try {
      await postJson('/api/auth/logout')
    } finally {
      setSession({ status: 'anonymous' })
    }
  }

  if (failed) return <p role="alert">No se pudo conectar con el servidor. Revisa que la API esté encendida.</p>
  if (session.status === 'loading') return <p>Cargando…</p>
  if (session.status === 'anonymous') {
    return <LoginScreen onLoggedIn={(info) => setSession({ status: 'active', info })} />
  }

  return (
    <>
      <p>
        Sesión de {session.info.username}{' '}
        <button type="button" onClick={handleLogout}>
          Cerrar sesión
        </button>
      </p>
      <ExerciseFlow onSessionExpired={handleSessionExpired} />
    </>
  )
}

type ExerciseFlowProps = { onSessionExpired: () => void }

/** Primero se asignan los roles (EX-21); la ficha (EX-22) irá antes del primer evento. */
function ExerciseFlow({ onSessionExpired }: ExerciseFlowProps) {
  const [exercise, setExercise] = useState<Exercise | null>(null)

  if (!exercise) return <StartExerciseScreen onStarted={setExercise} onSessionExpired={onSessionExpired} />
  return (
    <>
      <p role="status">Ejercicio {exercise.id} iniciado con los tres roles.</p>
      <EventLoader onSessionExpired={onSessionExpired} />
    </>
  )
}

type EventLoaderProps = { onSessionExpired: () => void }

function EventLoader({ onSessionExpired }: EventLoaderProps) {
  const [event, setEvent] = useState<ScenarioEvent | null>(null)
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    const controller = new AbortController()

    fetch('/api/events/1', { credentials: 'same-origin', signal: controller.signal })
      .then((response) => {
        if (response.status === 401) {
          onSessionExpired() // la sesión venció: se vuelve al ingreso
          return null
        }
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        return response.json() as Promise<ScenarioEvent>
      })
      .then((loaded) => {
        if (loaded) setEvent(loaded)
      })
      .catch(() => {
        if (!controller.signal.aborted) setFailed(true)
      })

    return () => controller.abort()
  }, [onSessionExpired])

  if (failed) return <p role="alert">No se pudo cargar el evento. Revisa que la API esté encendida.</p>
  if (!event) return <p>Cargando evento…</p>
  return <EventScreen event={event} />
}
