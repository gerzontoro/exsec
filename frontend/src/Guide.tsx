import type { GuideText } from './guideTexts'

/** Lo que el facilitador lee y pregunta en este paso (EX-26). No se imprime. */
export function Guide({ read, ask, notes }: GuideText) {
  return (
    <aside className="guide no-print" aria-label="Guion del facilitador">
      {read && (
        <>
          <h2>Lean en voz alta</h2>
          {read.map((text) => (
            <p key={text}>{text}</p>
          ))}
        </>
      )}
      {ask && (
        <>
          <h2>Pregunten</h2>
          <ul>
            {ask.map((text) => (
              <li key={text}>{text}</li>
            ))}
          </ul>
        </>
      )}
      {notes?.map((text) => (
        <p key={text} className="note">
          {text}
        </p>
      ))}
    </aside>
  )
}
