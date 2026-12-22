// Textos de docs/guion.md (versión 2.0) para mostrar en pantalla (EX-26). Si cambian allí, cambian aquí.
// La pantalla es compartida: nada de la columna "Solo facilitador" ni de las consecuencias va en este archivo.

export type GuideText = { read?: string[]; ask?: string[]; notes?: string[] }

export const START_GUIDE: GuideText = {
  notes: ['Antes de la sesión: asignen los tres roles, confirmen que nadie haya leído el escenario y usen solo datos ficticios.'],
}

export const SHEET_GUIDE: GuideText = {
  read: [
    'Vamos a completar una ficha de emergencia. Si no conocen un dato, escriban "NO DEFINIDO"; eso también es un hallazgo. Usaremos solo datos ficticios y no anotaremos contraseñas.',
  ],
  notes: ['Los campos marcados como obligatorios necesitan respuesta, aunque sea "NO DEFINIDO". Los demás pueden quedar vacíos como pendientes.'],
  ask: ['Al terminar: ¿Qué pregunta fue difícil o no se entendió? ¿Qué dato no pudieron definir?'],
}

export const WELCOME_GUIDE: GuideText = {
  read: [
    'Gracias por participar. Haremos un ejercicio ficticio para practicar cómo respondería una empresa pequeña ante un incidente de ciberseguridad. No es una prueba de conocimientos. Participarán como gerencia, operaciones y TI. No necesitan saberlo todo. Yo presentaré las situaciones y registraré las decisiones; no decidiré por ustedes.',
  ],
  ask: ['¿Está claro el propósito y el rol de cada persona?'],
}

export const SURVEY_BEFORE_GUIDE: GuideText = {
  read: ['Respondan sin conversar, de 1 (no tengo confianza) a 5 (confianza total).'],
  notes: ['Marquen el puntaje de cada persona según su rol. Un puntaje solo refleja confianza declarada.'],
}

export const SURVEY_AFTER_GUIDE: GuideText = {
  read: [
    'Primero respondan la pregunta de abajo, sin mirar la ficha. Luego repitan las mismas afirmaciones con la misma escala, de 1 (no tengo confianza) a 5 (confianza total).',
  ],
  notes: ['Anoten la respuesta del grupo tal como la digan.'],
}

export const RULES_GUIDE: GuideText = {
  read: [
    'La empresa se llama Distribuidora El Ejemplo y es ficticia. Hoy es lunes: recibe pedidos por correo, factura desde un sistema propio instalado en un servidor, que es el computador central, y despacha cada día a las 11:00.',
    'En cada evento conversarán, elegirán una sola opción y nombrarán un responsable de ejecutarla. Tienen 2 minutos. Si no hay acuerdo, decide el dueño o gerente, y yo anoto la otra propuesta. Después leeré la consecuencia.',
    '"Desconectar de la red" significa sacar el cable de red y apagar el Wi-Fi del equipo, sin apagarlo. Así deja de comunicarse con los demás.',
  ],
  ask: ['¿Se entiende cómo se decide? ¿Hay alguna palabra que no esté clara?'],
}

/** Preguntas de apoyo por evento: gerencia, operaciones y TI. */
const SUPPORT: [string, string, string][] = [
  ['¿Quién puede detener ese computador?', '¿Qué trabajo se interrumpe?', '¿Qué reduce el riesgo?'],
  ['¿Quién autoriza detener equipos?', '¿Qué tareas se detienen?', '¿Qué conviene conservar para investigar?'],
  ['¿Qué tareas vas a delegar y a quién?', '¿A quién informas los cambios?', '¿Qué apoyo externo se necesita?'],
  ['¿Qué compromiso es prioritario?', '¿Cómo registrarías pedidos?', '¿Qué equipos o cuentas no están revisados?'],
  ['¿Quién autoriza el mensaje?', '¿Cómo avisas al equipo?', '¿Qué harías con la cuenta de correo?'],
  ['¿Cuánto se puede perder?', '¿Qué datos habría que reconstruir?', '¿Cómo probarías la copia sin arriesgarla?'],
  ['¿Quién decide y con qué apoyo?', '¿Cómo informas a los clientes?', '¿Qué riesgos siguen si se paga?'],
]

export function eventGuide(eventNumber: number): GuideText {
  const support = SUPPORT[eventNumber - 1]
  return {
    ask: support && [`Gerencia: ${support[0]}`, `Operaciones: ${support[1]}`, `TI: ${support[2]}`],
    notes: [
      'Lean en voz alta la situación y las opciones. Den 2 minutos; si no hay acuerdo, decide el dueño o gerente.',
      'Si cuesta repartir, pregunten al dueño: "¿A quién se lo encargas?".',
    ],
  }
}

export const CONSEQUENCE_GUIDE: GuideText = { notes: ['Lean en voz alta la consecuencia antes de seguir.'] }

export const REFLECTION_GUIDE: GuideText = {
  ask: [
    '¿Qué decisión fue la más difícil y por qué?',
    '¿Dónde faltó información, autoridad o coordinación?',
    '¿Fue difícil delegar? ¿Qué lo habría facilitado?',
  ],
}

export const PLAN_GUIDE: GuideText = {
  read: [
    'Elegiremos hasta cinco tareas. Cada una lleva una acción concreta, una persona responsable y un plazo. Si no pueden definir un dato, escribiremos NO DEFINIDO.',
  ],
  notes: ['El grupo puede elegir las tareas sugeridas, cambiarlas o proponer otras. Completen una antes de pasar a la siguiente.'],
}

export const CLOSING_GUIDE: GuideText = {
  read: ['Estas son las respuestas del comienzo y del final, junto con lo que dice la ficha.'],
  ask: ['¿Qué fue confuso? ¿Qué palabra o instrucción no se entendió? ¿Qué cambiarían?'],
  notes: ['Anoten en su hoja la hora de término, las dudas y las sugerencias.'],
}
