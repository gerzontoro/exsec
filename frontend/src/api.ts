// Cliente mínimo de la API. Todas las rutas son del mismo origen (en desarrollo, Vite las reenvía).

const CSRF_COOKIE = '__Host-XSRF-TOKEN'
const CSRF_HEADER = 'X-XSRF-TOKEN'

function readCookie(name: string): string | null {
  const found = document.cookie.split('; ').find((item) => item.startsWith(`${name}=`))
  return found ? decodeURIComponent(found.slice(name.length + 1)) : null
}

/** Spring escribe la cookie al pedir /api/auth/csrf, y la borra al cerrar sesión. */
async function csrfToken(): Promise<string> {
  const existing = readCookie(CSRF_COOKIE)
  if (existing) return existing

  await fetch('/api/auth/csrf', { credentials: 'same-origin' })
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
  return fetch(path, {
    method,
    credentials: 'same-origin',
    headers: { 'Content-Type': 'application/json', [CSRF_HEADER]: token },
    body: body === undefined ? undefined : JSON.stringify(body),
  })
}

export type SessionInfo = { username: string }

/** Devuelve la sesión actual, o null si no hay (401). */
export async function currentSession(signal?: AbortSignal): Promise<SessionInfo | null> {
  const response = await fetch('/api/auth/me', { credentials: 'same-origin', signal })
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`HTTP ${response.status}`)
  return (await response.json()) as SessionInfo
}
