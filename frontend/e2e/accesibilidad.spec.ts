/// <reference lib="dom" />
import AxeBuilder from '@axe-core/playwright'
import { expect, test } from '@playwright/test'
import type { Locator, Page } from '@playwright/test'

// EX-31: accesibilidad con la aplicación real. Dos recorridos del mismo ejercicio:
// 1) con ratón, revisando cada pantalla con axe-core (reglas WCAG 2.0 a 2.2, nivel A y AA) a 1280 y 320 px;
// 2) solo con teclado (Tab, Espacio, Enter, flechas), comprobando que el foco se ve.
// axe no cubre todo WCAG: lo que no puede medir se revisa a mano (docs/accesibilidad.md). Solo datos ficticios.

const username = process.env.EXSEC_FACILITATOR_USERNAME ?? ''
const password = process.env.EXSEC_FACILITATOR_PASSWORD ?? ''
const OPTIONS = ['B', 'B', 'B', 'B', 'B', 'B', 'B']
const WIDTHS = [1280, 320]

type Actions = {
  /** Botón. */
  press(target: Locator): Promise<void>
  /** Casilla de verificación. */
  tick(target: Locator): Promise<void>
  /** Opción de un grupo de radios. */
  pick(target: Locator): Promise<void>
  /** Texto en un campo vacío. */
  type(target: Locator, text: string): Promise<void>
  /** Opción de una lista desplegable, por su texto. */
  choose(target: Locator, label: string): Promise<void>
}

const mouse: Actions = {
  press: (target) => target.click(),
  tick: (target) => target.check(),
  pick: (target) => target.check(),
  type: (target, text) => target.fill(text),
  choose: async (target, label) => {
    await target.selectOption({ label })
  },
}

function keyboard(page: Page, problems: string[]): Actions {
  async function isFocused(target: Locator) {
    return target.evaluate((element) => element === document.activeElement)
  }

  /** Llega con Tab; si llega, el foco debe verse (WCAG 2.4.7). */
  async function reach(target: Locator) {
    for (let step = 0; step < 150 && !(await isFocused(target)); step++) await page.keyboard.press('Tab')
    if (!(await isFocused(target))) throw new Error(`No se llegó con Tab a ${target}`)
    await assertFocusVisible(target)
  }

  async function assertFocusVisible(target: Locator) {
    const seen = await target.evaluate((element) => {
      const style = getComputedStyle(element)
      const outline = style.outlineStyle !== 'none' && parseFloat(style.outlineWidth) > 0
      return element.matches(':focus-visible') && (outline || style.boxShadow !== 'none')
    })
    if (!seen) problems.push(`El foco no se ve en ${target}`)
  }

  return {
    press: async (target) => {
      await reach(target)
      await page.keyboard.press('Enter')
    },
    tick: async (target) => {
      await reach(target)
      if (!(await target.isChecked())) await page.keyboard.press('Space')
      await expect(target).toBeChecked()
    },
    pick: async (target) => {
      const group = await target.evaluate((element) => (element as HTMLInputElement).name)
      const inGroup = page.locator(`input[type=radio][name="${group}"]`)
      for (let step = 0; step < 150; step++) {
        const entered = await inGroup.evaluateAll((radios) => radios.includes(document.activeElement as HTMLInputElement))
        if (entered) break
        await page.keyboard.press('Tab')
      }
      for (let step = 0; step < 10 && !(await isFocused(target)); step++) await page.keyboard.press('ArrowDown')
      await assertFocusVisible(target)
      if (!(await target.isChecked())) await page.keyboard.press('Space')
      await expect(target).toBeChecked()
    },
    type: async (target, text) => {
      await reach(target)
      await page.keyboard.type(text)
    },
    choose: async (target, label) => {
      await reach(target)
      await page.keyboard.type(label)
      await expect.poll(() => target.evaluate((element) => (element as HTMLSelectElement).selectedOptions[0]?.text)).toBe(label)
    },
  }
}

/** Recorre el ejercicio completo. `onScreen` se llama cuando una pantalla ya se ve. */
async function runExercise(page: Page, act: Actions, onScreen: (name: string) => Promise<void>) {
  const button = (name: string) => page.getByRole('button', { name, exact: true })
  const heading = (name: string) => page.getByRole('heading', { name, exact: true })

  await page.goto('/')
  await expect(button('Ingresar')).toBeVisible()
  await onScreen('ingreso')
  await act.type(page.getByLabel('Usuario'), username)
  await act.type(page.getByLabel('Contraseña'), password)
  await act.press(button('Ingresar'))

  const another = button('Nuevo ejercicio')
  await expect(heading('Nuevo ejercicio').or(another)).toBeVisible()
  if (await another.isVisible()) {
    await act.press(another)
    await act.press(button('Sí, empezar uno nuevo'))
  }
  await expect(heading('Nuevo ejercicio')).toBeVisible()
  await onScreen('nuevo ejercicio')
  for (const role of [/Dueño o gerente:/, /Operaciones:/, /Encargado de TI:/]) {
    await act.tick(page.getByRole('checkbox', { name: role }))
  }
  await act.press(button('Comenzar ejercicio'))

  await expect(heading('Ficha de emergencia')).toBeVisible()
  await onScreen('ficha de emergencia')
  await act.type(page.getByLabel('¿Quién declara la emergencia y dirige la respuesta?'), 'Gerente de prueba')
  await act.press(button('Guardar y continuar'))
  await expect(page.getByRole('dialog')).toBeVisible()
  await onScreen('aviso de obligatorios')
  await act.press(button('Completar la ficha'))
  const it = page.getByRole('group', { name: 'Soporte de TI' })
  await act.type(it.getByLabel('Nombre'), 'Soporte Ejemplo')
  await act.type(it.getByLabel('Teléfono'), '000 000 001')
  await act.type(page.getByLabel('¿Dónde están las copias?'), 'Disco de prueba')
  await act.press(button('Guardar y continuar'))
  await onScreen('aviso de ficha incompleta')
  await act.press(button('Continuar así'))
  await expect(page.getByText('Quedan 20 datos pendientes')).toBeVisible()
  await onScreen('ficha guardada')

  await act.press(button('Continuar a las preguntas iniciales'))
  await expect(heading('Preguntas iniciales')).toBeVisible()
  await onScreen('preguntas iniciales')
  await answerSurvey(page, act, '2')
  await act.press(button('Guardar y continuar a las reglas'))
  await onScreen('reglas')
  await act.press(button('Comenzar los eventos'))

  for (const [index, option] of OPTIONS.entries()) {
    const number = index + 1
    await expect(page.getByText(`Evento ${number} de 7`)).toBeVisible()
    await onScreen(`evento ${number}`)
    await act.pick(page.getByRole('radio', { name: new RegExp(`^${option}\\. `) }))
    await act.pick(page.getByRole('radio', { name: 'Encargado de TI', exact: true }))
    await act.press(button('Registrar decisión'))
    await expect(heading('Consecuencia')).toBeVisible()
    await onScreen(`consecuencia ${number}`)
    await act.press(button(number === OPTIONS.length ? 'Continuar a la reflexión' : 'Siguiente evento'))
  }

  await expect(heading('Reflexión')).toBeVisible()
  await onScreen('reflexión')
  await act.press(button('Continuar a las preguntas finales'))
  await expect(heading('Preguntas finales')).toBeVisible()
  await onScreen('preguntas finales')
  await act.type(page.getByLabel(/¿Quién decide y a quién llamarían primero\?/), 'Gerente de prueba')
  await answerSurvey(page, act, '4')
  await act.press(button('Guardar y continuar al plan'))

  await expect(heading('Plan de acción')).toBeVisible()
  await onScreen('plan de acción')
  await act.press(button('Agregar una tarea propia'))
  await act.type(page.getByLabel('Acción 1'), 'Imprimir la lista de contactos')
  await act.choose(page.getByLabel('Responsable de la tarea 1'), 'Operaciones')
  await act.type(page.getByLabel('Plazo de la tarea 1'), '2 semanas')
  await onScreen('plan con una tarea propia')
  await act.press(button('Guardar el plan y terminar'))
  await expect(heading('Plan de emergencia')).toBeVisible()
  await onScreen('plan de emergencia')

  await act.press(button('Cambiar contraseña'))
  await expect(heading('Cambiar contraseña')).toBeVisible()
  await onScreen('cambiar contraseña')
  await act.press(button('Volver al ejercicio'))
}

async function answerSurvey(page: Page, act: Actions, score: string) {
  const cells = page.getByRole('table').getByRole('combobox')
  await expect(cells).toHaveCount(18)
  for (const cell of await cells.all()) await act.choose(cell, score)
}

test.beforeEach(() => {
  expect(username, 'falta EXSEC_FACILITATOR_USERNAME').not.toBe('')
  expect(password, 'falta EXSEC_FACILITATOR_PASSWORD').not.toBe('')
})

test('cada pantalla cumple las reglas de axe (WCAG 2.2 AA) a 1280 y 320 px', async ({ page }) => {
  const found = new Map<string, string>()

  async function scan(name: string) {
    if (name === 'ingreso') {
      // axe no detecta una página en español marcada como inglés (3.1.1) ni un título poco descriptivo (2.4.2).
      const lang = await page.evaluate(() => document.documentElement.lang)
      if (lang !== 'es') found.set('lang', `[${name}] El idioma de la página es «${lang}», debería ser «es»`)
      const title = await page.title()
      if (!/exsec/i.test(title)) found.set('title', `[${name}] El título de la página es «${title}»: no dice qué es`)
    }
    for (const width of WIDTHS) {
      await page.setViewportSize({ width, height: 800 })
      const result = await new AxeBuilder({ page })
        .withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa', 'wcag22aa'])
        .analyze()
      for (const violation of result.violations) {
        for (const node of violation.nodes) {
          const key = `${violation.id} ${node.target.join(' ')}`
          if (!found.has(key)) found.set(key, `[${name}, ${width} px] ${violation.id} (${violation.impact}): ${violation.help} — ${node.target.join(' ')}`)
        }
      }
      // Reflujo (WCAG 1.4.10): a 320 px no debe haber desplazamiento horizontal de la página.
      const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth)
      if (overflow > 0) found.set(`reflow ${name} ${width}`, `[${name}, ${width} px] La página se desplaza ${overflow} px a lo ancho`)
    }
    await page.setViewportSize({ width: 1280, height: 800 })
  }

  await runExercise(page, mouse, scan)
  expect([...found.values()]).toEqual([])
})

test('el ejercicio completo se hace solo con teclado y el foco siempre se ve', async ({ page }) => {
  const problems: string[] = []
  await runExercise(page, keyboard(page, problems), async (name) => {
    // Al cambiar de pantalla el foco debe quedar dentro de la nueva (WCAG 2.4.3), no perderse en <body>.
    if (name === 'ingreso') return
    const placed = await expect
      .poll(() => page.evaluate(() => document.activeElement !== null && document.activeElement !== document.body), { timeout: 1500 })
      .toBe(true)
      .then(() => true, () => false)
    if (!placed) problems.push(`El foco se pierde al llegar a «${name}»`)
  })
  expect(problems).toEqual([])
})
