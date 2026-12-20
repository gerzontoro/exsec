import { useState } from 'react'
import type { FormEvent } from 'react'
import { putJson } from './api'

type PasswordScreenProps = { onBack: () => void; onSessionExpired: () => void }

/** Lo que responde el servidor cuando rechaza la contraseña nueva (PasswordPolicy.Problem). */
const REJECTIONS: Partial<Record<string, string>> = {
  LENGTH: 'La contraseña nueva debe tener al menos 12 caracteres y no más de 72 bytes (cerca de 70 letras).',
  COMMON: 'Esa contraseña es de las más comunes. Elige otra, por ejemplo una frase larga que solo tú conozcas.',
  SAME: 'La contraseña nueva debe ser distinta de la actual.',
}

/** EX-30: cambio de contraseña. El servidor decide; aquí solo se avisa si las dos nuevas no coinciden. */
export function PasswordScreen({ onBack, onSessionExpired }: PasswordScreenProps) {
  const [error, setError] = useState<string | null>(null)
  const [done, setDone] = useState(false)
  const [busy, setBusy] = useState(false)

  async function handleSubmit(submitted: FormEvent<HTMLFormElement>) {
    submitted.preventDefault()
    const formElement = submitted.currentTarget
    const form = new FormData(formElement)
    const newPassword = String(form.get('newPassword') ?? '')
    setDone(false)
    setError(null)
    if (newPassword !== String(form.get('repeatPassword') ?? '')) {
      setError('Las dos contraseñas nuevas no coinciden.')
      return
    }

    setBusy(true)
    try {
      const response = await putJson('/api/auth/password', {
        currentPassword: String(form.get('currentPassword') ?? ''),
        newPassword,
      })
      if (response.status === 204) {
        formElement.reset()
        setDone(true)
      } else if (response.status === 401) {
        onSessionExpired()
      } else if (response.status === 403) {
        setError('La contraseña actual no es correcta.')
      } else if (response.status === 429) {
        setError('Demasiados intentos fallidos. Espera unos minutos y vuelve a intentar.')
      } else if (response.status === 400) {
        const { reason } = (await response.json()) as { reason?: string }
        setError(REJECTIONS[reason ?? ''] ?? 'La contraseña nueva no sirve. Prueba con otra.')
      } else {
        setError('No se pudo cambiar la contraseña. Intenta de nuevo.')
      }
    } catch {
      setError('No se pudo conectar con el servidor. Revisa que esté encendido.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main>
      <h1>Cambiar contraseña</h1>
      <p>
        Usa al menos 12 caracteres. Una frase larga es mejor que símbolos raros, y puedes pegarla desde tu
        administrador de contraseñas. Tu ejercicio no se pierde.
      </p>
      <form onSubmit={handleSubmit}>
        <p>
          <label>
            Contraseña actual
            <br />
            <input name="currentPassword" type="password" autoComplete="current-password" required />
          </label>
        </p>
        <p>
          <label>
            Contraseña nueva
            <br />
            <input name="newPassword" type="password" autoComplete="new-password" minLength={12} required />
          </label>
        </p>
        <p>
          <label>
            Repetir la contraseña nueva
            <br />
            <input name="repeatPassword" type="password" autoComplete="new-password" required />
          </label>
        </p>
        {error && <p role="alert">{error}</p>}
        {done && <p role="status">Contraseña cambiada.</p>}
        <button type="submit" disabled={busy}>
          {busy ? 'Guardando…' : 'Guardar contraseña'}
        </button>{' '}
        <button type="button" onClick={onBack}>
          Volver al ejercicio
        </button>
      </form>
    </main>
  )
}
