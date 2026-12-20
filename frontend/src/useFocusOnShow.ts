import { useEffect, useRef } from 'react'

/**
 * Lleva el foco al título cuando se muestra una pantalla nueva (WCAG 2.4.3). Sin esto, al desaparecer el
 * botón que se acaba de usar, el foco se pierde y quien usa teclado o lector de pantalla empieza desde el principio.
 * `key` repite el movimiento cuando la misma pantalla cambia de contenido (por ejemplo, de evento).
 */
export function useFocusOnShow(key?: unknown) {
  const heading = useRef<HTMLHeadingElement>(null)
  useEffect(() => heading.current?.focus(), [key])
  return heading
}
