// Preguntas P1 a P6 de docs/guion.md (versión 2.0). Los códigos deben coincidir con SurveyService.QUESTIONS.
import type { Role } from './exercise'

export const QUESTIONS: { code: string; text: string }[] = [
  { code: 'P1', text: 'Sé quién debería dirigir la respuesta ante un incidente.' },
  { code: 'P2', text: 'Sé a quién contactar ante un incidente.' },
  { code: 'P3', text: 'Podríamos tomar las primeras medidas para frenar un ataque.' },
  { code: 'P4', text: 'Podríamos seguir operando durante un ataque.' },
  { code: 'P5', text: 'Podríamos comprobar si una copia de respaldo sirve.' },
  { code: 'P6', text: 'Sabríamos qué hacer si la copia de respaldo no sirve.' },
]

export const WHO_DECIDES_QUESTION = '¿Quién decide y a quién llamarían primero?'

export const SCORES = [1, 2, 3, 4, 5]

export type Moment = 'before' | 'after'

/** Puntaje por rol y pregunta. */
export type Scores = Record<Role, Record<string, number>>

/** Lo que devuelve GET /survey: null mientras ese momento no se responde. */
export type Survey = { before: Scores | null; after: Scores | null; whoDecides: string | null }

/** Selección de cada casilla mientras se llena: '' es sin responder. */
export type Draft = Record<Role, Record<string, string>>

export const ROLE_ORDER: Role[] = ['OWNER', 'OPERATIONS', 'IT']

export function emptyDraft(): Draft {
  const blank = () => Object.fromEntries(QUESTIONS.map((question) => [question.code, '']))
  return { OWNER: blank(), OPERATIONS: blank(), IT: blank() }
}

/** Casillas sin responder, como "P3 (Operaciones)" para avisar cuáles faltan. */
export function missingCells(draft: Draft): { role: Role; code: string }[] {
  return ROLE_ORDER.flatMap((role) =>
    QUESTIONS.filter((question) => draft[role][question.code] === '').map((question) => ({
      role,
      code: question.code,
    })),
  )
}

export function toScores(draft: Draft): Scores {
  const scores = {} as Scores
  for (const role of ROLE_ORDER) {
    scores[role] = Object.fromEntries(QUESTIONS.map((question) => [question.code, Number(draft[role][question.code])]))
  }
  return scores
}
