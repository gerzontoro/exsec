import { useState } from 'react'
import type { FormEvent } from 'react'
import { postJson } from './api'
import type { SessionInfo } from './api'

type LoginScreenProps = { onLoggedIn: (session: SessionInfo) => void; notice?: string }

export function LoginScreen({ onLoggedIn, notice }: LoginScreenProps) {
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  async function handleSubmit(submitted: FormEvent<HTMLFormElement>) {
    submitted.preventDefault()
    const form = new FormData(submitted.currentTarget)
    setBusy(true)
    setError(null)
    try {
      const response = await postJson('/api/auth/login', {
        username: String(form.get('username') ?? ''),
        password: String(form.get('password') ?? ''),
      })
      if (response.ok) {
        onLoggedIn((await response.json()) as SessionInfo)
      } else if (response.status === 429) {
        setError('Demasiados intentos fallidos. Espera unos minutos y vuelve a intentar.')
      } else if (response.status === 401) {
        setError('Usuario o contraseña incorrectos.')
      } else {
        setError('No se pudo iniciar sesión. Intenta de nuevo.')
      }
    } catch {
      setError('No se pudo conectar con el servidor. Revisa que esté encendido.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="login">
      <p className="brand">ExSec</p>
      <h1>Ingreso del facilitador</h1>
      {notice && <p role="status">{notice}</p>}
      <form onSubmit={handleSubmit}>
        <p>
          <label>
            Usuario
            <br />
            <input name="username" type="text" autoComplete="username" required />
          </label>
        </p>
        <p>
          <label>
            Contraseña
            <br />
            <input name="password" type="password" autoComplete="current-password" required />
          </label>
        </p>
        {error && <p role="alert">{error}</p>}
        <button type="submit" disabled={busy}>
          {busy ? 'Ingresando…' : 'Ingresar'}
        </button>
      </form>
    </main>
  )
}
