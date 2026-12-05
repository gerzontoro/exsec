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

export const firstEvent: ScenarioEvent = {
  number: 1,
  time: '08:30',
  title: 'El adjunto',
  situation:
    'Operaciones cuenta que el viernes abrió un archivo adjunto a un correo, llamado "orden de compra urgente". Hoy su computador está lento y algunos archivos tienen nombres extraños.',
  question: '¿Qué hacen primero?',
  options: [
    { code: 'A', text: 'Reiniciar el computador y observar' },
    { code: 'B', text: 'Pedir a TI que lo revise a distancia, con el computador conectado' },
    { code: 'C', text: 'Desconectarlo de la red (sacar el cable y apagar el Wi-Fi, sin apagarlo) y avisar a TI' },
  ],
}