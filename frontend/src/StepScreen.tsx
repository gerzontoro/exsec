import { useEffect, useRef } from 'react'
import type { ReactNode } from 'react'
import { Guide } from './Guide'
import type { GuideText } from './guideTexts'

type StepScreenProps = {
  title: string
  guide: GuideText
  action: string
  onContinue: () => void
  children?: ReactNode
}

/** Pantalla de un paso del guion que solo se lee y se conversa. */
export function StepScreen({ title, guide, action, onContinue, children }: StepScreenProps) {
  const heading = useRef<HTMLHeadingElement>(null)
  // El foco va al título: con teclado o lector de pantalla se empieza a leer desde arriba.
  useEffect(() => heading.current?.focus(), [])

  return (
    <main>
      <h1 ref={heading} tabIndex={-1}>
        {title}
      </h1>
      <Guide {...guide} />
      {children}
      <button type="button" onClick={onContinue}>
        {action}
      </button>
    </main>
  )
}
