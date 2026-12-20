// Cliente mínimo de la API. Todas las rutas son del mismo origen (en desarrollo, Vite las reenvía).

const CSRF_COOKIE = '__Host-XSRF-TOKEN'
const CSRF_HEADER = 'X-XSRF-TOKEN'

/** Igual que server.servlet.session.timeout del backend: sin solicitudes en este tiempo, la sesión vence. */
export const SESSION_IDLE_MS = 60 * 60 * 1000

const ACTIVITY_KEY = 'exsec.lastRequestAt'

let lastRequestAt = Date.now()

/**
 * La sesión del servidor se renueva con las solicitudes de cualquier pestaña, así que la hora de la última
 * solicitud se comparte entre pestañas por localStorage. Solo guarda una hora, nunca datos del ejercicio.
 * Si el navegador no deja usarlo, cada pestaña vigila solo sus propias solicitudes.
 */
function sharedLastRequestAt(): number {
  try {
    const stored = Number(localStorage.getItem(ACTIVITY_KEY))
    return Number.isFinite(stored) ? Math.max(lastRequestAt, stored) : lastRequestAt
  } catch {
    return lastRequestAt
  }
}

/** Como fetch, y anota cuándo fue la última solicitud a la API (ASVS V14.3.1: ver App.tsx). */
export function apiFetch(input: RequestInfo | URL, init?: RequestInit): Promise<Response> {
  lastRequestAt = Date.now()
  try {
    localStorage.setItem(ACTIVITY_KEY, String(lastRequestAt))
  } catch {
    // Sin almacenamiento: queda la hora de esta pestaña.
  }
  return fetch(input, init)
}

/**
 * Milisegundos sin solicitudes a la API, de esta pestaña o de otra. Se calcula aquí y no se pregunta
 * al servidor, porque preguntarle alargaría la sesión que se quiere vigilar.
 */
export function idleMs(): number {
  return Date.now() - sharedLastRequestAt()
}

function readCookie(name: string): string | null {
  const found = document.cookie.split('; ').find((item) => item.startsWith(`${name}=`))
  return found ? decodeURIComponent(found.slice(name.length + 1)) : null
}

/** Spring escribe la cookie al pedir /api/auth/csrf, y la borra al cerrar sesión. */
async function csrfToken(): Promise<string> {
  const existing = readCookie(CSRF_COOKIE)
  if (existing) return existing

  await apiFetch('/api/auth/csrf', { credentials: 'same-origin' })
  const token = readCookie(CSRF_COOKIE)
  if (!token) throw new Error('No se obtuvo el token de seguridad')
  return token
}

/** Las solicitudes que cambian datos deben llevar el token CSRF en un encabezado. */
export function postJson(path: string, body?: unknown): Promise<Response> {
  return sendJson('POST', path, body)
}

export function putJson(path: string, body: unknown): Promise<Response> {
  return sendJson('PUT', path, body)
}

async function sendJson(method: 'POST' | 'PUT', path: string, body?: unknown): Promise<Response> {
  const token = await csrfToken()
  return apiFetch(path, {
    method,
    credentials: 'same-origin',
    headers: { 'Content-Type': 'application/json', [CSRF_HEADER]: token },
    body: body === undefined ? undefined : JSON.stringify(body),
  })
}

export type SessionInfo = { username: string }

/** Devuelve la sesión actual, o null si no hay (401). */
export async function currentSession(signal?: AbortSignal): Promise<SessionInfo | null> {
  const response = await apiFetch('/api/auth/me', { credentials: 'same-origin', signal })
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`HTTP ${response.status}`)
  return (await response.json()) as SessionInfo
}
