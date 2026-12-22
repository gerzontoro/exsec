import { useCallback, useEffect, useState } from 'react'
import { currentSession, idleMs, postJson, SESSION_IDLE_MS } from './api'
import type { SessionInfo } from './api'
import { ExerciseFlow } from './ExerciseFlow'
import { LoginScreen } from './LoginScreen'
import { PasswordScreen } from './PasswordScreen'

type Session =
  | { status: 'loading' }
  | { status: 'anonymous'; notice?: string }
  | { status: 'active'; info: SessionInfo }

const EXPIRED_NOTICE = 'Tu sesión venció por inactividad. Ingresa de nuevo.'
/** Cada cuánto se revisa si la sesión venció; es un cálculo local, no una solicitud al servidor. */
const IDLE_CHECK_MS = 30_000

export default function App() {
  const [session, setSession] = useState<Session>({ status: 'loading' })
  const [view, setView] = useState<'exercise' | 'password'>('exercise')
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

  /** Vuelve al ingreso; al salir de la pantalla del ejercicio se descartan los datos que tenía en memoria. */
  const showLogin = useCallback((notice?: string) => {
    setView('exercise')
    setSession({ status: 'anonymous', notice })
  }, [])

  const handleSessionExpired = useCallback(() => showLogin(EXPIRED_NOTICE), [showLogin])

  // ASVS V14.3.1: si el servidor ya cerró la sesión por inactividad, la pantalla no debe seguir
  // mostrando los datos del ejercicio hasta la próxima solicitud.
  useEffect(() => {
    if (session.status !== 'active') return
    const timer = window.setInterval(() => {
      if (idleMs() >= SESSION_IDLE_MS) handleSessionExpired()
    }, IDLE_CHECK_MS)
    return () => window.clearInterval(timer)
  }, [session.status, handleSessionExpired])

  async function handleLogout() {
    try {
      await postJson('/api/auth/logout')
    } finally {
      showLogin()
    }
  }

  if (failed) return <p role="alert">No se pudo conectar con el servidor. Revisa que la API esté encendida.</p>
  if (session.status === 'loading') return <p>Cargando…</p>
  if (session.status === 'anonymous') {
    return <LoginScreen notice={session.notice} onLoggedIn={(info) => setSession({ status: 'active', info })} />
  }

  return (
    <>
      <header className="top no-print">
        <span className="brand">ExSec</span>
        <span className="user">Sesión de {session.info.username}</span>
        <button type="button" onClick={() => setView('password')}>
          Cambiar contraseña
        </button>
        <button type="button" onClick={handleLogout}>
          Cerrar sesión
        </button>
      </header>
      {/* Oculto, no desmontado: así no se pierde lo que se estaba escribiendo. */}
      <div hidden={view === 'password'}>
        <ExerciseFlow onSessionExpired={handleSessionExpired} />
      </div>
      {view === 'password' && (
        <PasswordScreen onBack={() => setView('exercise')} onSessionExpired={handleSessionExpired} />
      )}
    </>
  )
}
