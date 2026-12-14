import { useCallback, useEffect, useState } from 'react'
import { currentSession, postJson } from './api'
import type { SessionInfo } from './api'
import { ExerciseFlow } from './ExerciseFlow'
import { LoginScreen } from './LoginScreen'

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
      <p className="no-print">
        Sesión de {session.info.username}{' '}
        <button type="button" onClick={handleLogout}>
          Cerrar sesión
        </button>
      </p>
      <ExerciseFlow onSessionExpired={handleSessionExpired} />
    </>
  )
}
