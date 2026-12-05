import { useEffect, useState } from 'react'
import { EventScreen } from './EventScreen'
import type { ScenarioEvent } from './event'

export default function App() {
  const [event, setEvent] = useState<ScenarioEvent | null>(null)
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    const controller = new AbortController()

    fetch('/api/events/1', { signal: controller.signal })
      .then((response) => {
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        return response.json() as Promise<ScenarioEvent>
      })
      .then(setEvent)
      .catch(() => {
        if (!controller.signal.aborted) setFailed(true)
      })

    return () => controller.abort()
  }, [])

  if (failed) return <p role="alert">No se pudo cargar el evento. Revisa que la API esté encendida.</p>
  if (!event) return <p>Cargando evento…</p>
  return <EventScreen event={event} />
}