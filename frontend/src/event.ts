import type { Role } from './exercise'

export type OptionCode = 'A' | 'B' | 'C'

export type EventOption = { code: OptionCode; text: string }

export type ScenarioEvent = {
  number: number
  time: string
  title: string
  situation: string
  question: string
  options: EventOption[]
}

export type Decided = {
  eventNumber: number
  title: string
  optionCode: OptionCode
  optionText: string
  consequence: string
  responsible: Role
  decidedAt: string
}

export type ExerciseState = {
  currentStep: string
  totalEvents: number
  event: ScenarioEvent | null
  decisions: Decided[]
}

export type DecisionInput = {
  eventNumber: number
  optionCode: OptionCode
  responsible: Role
  reason: string
  disagreement: string
}

export function timeOfDay(instant: string): string {
  return new Date(instant).toLocaleTimeString('es-CL', { hour: '2-digit', minute: '2-digit' })
}
