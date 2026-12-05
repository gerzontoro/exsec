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