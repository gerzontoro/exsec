import { useState } from 'react'
import type { FormEvent } from 'react'
import { postJson } from './api'
import type { Exercise, Role } from './exercise'

const ROLES: { value: Role; name: string; contribution: string }[] = [
  { value: 'OWNER', name: 'Dueño o gerente', contribution: 'prioridades, costos y clientes' },
  { value: 'OPERATIONS', name: 'Operaciones', contribution: 'pedidos, despachos y comunicación interna' },
  { value: 'IT', name: 'Encargado de TI', contribution: 'equipos, red, respaldos y recuperación' },
]

type StartExerciseScreenProps = {
  onStarted: (exercise: Exercise) => void
  onSessionExpired: () => void
}

export function StartExerciseScreen({ onStarted, onSessionExpired }: StartExerciseScreenProps) {
  const [assigned, setAssigned] = useState<Role[]>([])
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  function toggle(role: Role, checked: boolean) {
    setAssigned((current) => (checked ? [...current, role] : current.filter((item) => item !== role)))
    setError(null)
  }

  async function handleSubmit(submitted: FormEvent<HTMLFormElement>) {
    submitted.preventDefault()
    setBusy(true)
    setError(null)
    try {
      // La regla se valida en el servidor; aquí solo se muestra lo que rechaza.
      const response = await postJson('/api/exercises', { roles: assigned })
      if (response.status === 201) {
        onStarted((await response.json()) as Exercise)
      } else if (response.status === 401) {
        onSessionExpired()
      } else if (response.status === 400) {
        const { missingRoles } = (await response.json()) as { missingRoles: Role[] }
        setError(missingRolesMessage(missingRoles))
      } else {
        setError('No se pudo comenzar el ejercicio. Intenta de nuevo.')
      }
    } catch {
      setError('No se pudo conectar con el servidor. Revisa que esté encendido.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main>
      <h1>Nuevo ejercicio</h1>
      <form onSubmit={handleSubmit}>
        <fieldset>
          <legend>Marca cada rol cuando tenga una persona asignada</legend>
          {ROLES.map((role) => (
            <label key={role.value} className="option">
              <input
                type="checkbox"
                checked={assigned.includes(role.value)}
                onChange={(changed) => toggle(role.value, changed.target.checked)}
              />
              <span>
                <strong>{role.name}:</strong> {role.contribution}
              </span>
            </label>
          ))}
        </fieldset>
        {error && <p role="alert">{error}</p>}
        <p>
          <button type="submit" disabled={busy}>
            {busy ? 'Comenzando…' : 'Comenzar ejercicio'}
          </button>
        </p>
      </form>
    </main>
  )
}

function missingRolesMessage(missing: Role[]): string {
  const names = ROLES.filter((role) => missing.includes(role.value)).map((role) => role.name)
  return names.length === 1 ? `Falta el rol: ${names[0]}.` : `Faltan los roles: ${names.join(', ')}.`
}
