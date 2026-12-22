import { expect, test } from '@playwright/test'
import type { Page } from '@playwright/test'

// EX-29: un ejercicio completo como lo haría el facilitador, con recargas a mitad de camino.
// Solo datos ficticios.

const username = process.env.EXSEC_FACILITATOR_USERNAME ?? ''
const password = process.env.EXSEC_FACILITATOR_PASSWORD ?? ''

/** C en los eventos 1 y 5 activa las marcas y con ellas las situaciones alternativas. */
const OPTIONS = ['C', 'B', 'B', 'B', 'C', 'B', 'B']

test('un ejercicio completo, con recargas', async ({ page }) => {
  expect(username, 'falta EXSEC_FACILITATOR_USERNAME').not.toBe('')
  expect(password, 'falta EXSEC_FACILITATOR_PASSWORD').not.toBe('')
  const button = (name: string) => page.getByRole('button', { name, exact: true })
  const heading = (name: string) => page.getByRole('heading', { name, exact: true })

  await test.step('ingresar', async () => {
    await page.goto('/')
    await page.getByLabel('Usuario').fill(username)
    await page.getByLabel('Contraseña').fill(password)
    await button('Ingresar').click()
  })

  await test.step('repartir los roles', async () => {
    // Si ya había un ejercicio, la aplicación lo retoma: se pide uno nuevo.
    const another = button('Nuevo ejercicio')
    await expect(heading('Nuevo ejercicio').or(another)).toBeVisible()
    if (await another.isVisible()) {
      await another.click()
      await button('Sí, empezar uno nuevo').click()
    }
    for (const role of [/Dueño o gerente:/, /Operaciones:/, /Encargado de TI:/]) {
      await page.getByRole('checkbox', { name: role }).check()
    }
    await button('Comenzar ejercicio').click()
  })

  await test.step('guardar la ficha con datos pendientes', async () => {
    await page.getByLabel('¿Quién declara la emergencia y dirige la respuesta?').fill('Gerente de prueba')
    // Con obligatorios vacíos no se avanza (EX-39).
    await expect(page.getByText('Pendiente', { exact: true })).toHaveCount(0)
    await button('Guardar y continuar').click()
    await expect(page.getByRole('dialog', { name: 'Faltan datos obligatorios' })).toBeVisible()
    await button('Completar la ficha').click()

    const it = page.getByRole('group', { name: 'Soporte de TI' })
    await it.getByLabel('Nombre').fill('Soporte Ejemplo')
    await it.getByLabel('Teléfono').fill('000 000 001')
    await page.getByLabel('¿Dónde están las copias?').fill('Disco de prueba')
    await button('Guardar y continuar').click()
    await expect(page.getByRole('dialog', { name: 'La ficha está incompleta' })).toBeVisible()
    await button('Continuar así').click()
    await expect(page.getByText('Quedan 20 datos pendientes')).toBeVisible()
  })

  await test.step('preguntas iniciales y reglas', async () => {
    await button('Continuar a las preguntas iniciales').click()
    await expect(heading('Preguntas iniciales')).toBeVisible()
    await answerSurvey(page, '2')
    await button('Guardar y continuar a las reglas').click()
    await button('Comenzar los eventos').click()
  })

  for (const [index, option] of OPTIONS.entries()) {
    const number = index + 1
    await test.step(`evento ${number}`, async () => {
      await expect(page.getByText(`Evento ${number} de 7`)).toBeVisible()
      if (number === 4) {
        await page.reload()
        await expect(page.getByText('Evento 4 de 7')).toBeVisible()
      }
      if (number === 1) {
        // EX-40: en pantalla ancha el guion va a la izquierda; en angosta, arriba de las opciones.
        const guide = page.getByRole('complementary', { name: 'Guion del facilitador' })
        const firstOption = page.getByRole('radio', { name: /^A\. / })
        const wide = page.viewportSize()!
        expect((await guide.boundingBox())!.x + (await guide.boundingBox())!.width).toBeLessThan(
          (await firstOption.boundingBox())!.x,
        )
        await page.setViewportSize({ width: 600, height: 800 })
        expect((await guide.boundingBox())!.y + (await guide.boundingBox())!.height).toBeLessThan(
          (await firstOption.boundingBox())!.y,
        )
        await page.setViewportSize(wide)
      }
      await page.getByRole('radio', { name: new RegExp(`^${option}\\. `) }).check()
      await page.getByRole('radio', { name: 'Encargado de TI', exact: true }).check()
      await button('Registrar decisión').click()
      await expect(heading('Consecuencia')).toBeVisible()

      if (number === 1) {
        // Recargar antes de leer la consecuencia: se debe poder recuperar.
        const consequence = await page.getByRole('main').getByRole('status').innerText()
        await page.reload()
        await expect(page.getByText('Evento 2 de 7')).toBeVisible()
        await page.getByText('Decisiones registradas (1)').click()
        await expect(page.getByText(consequence)).toBeVisible()
      } else {
        await button(number === OPTIONS.length ? 'Continuar a la reflexión' : 'Siguiente evento').click()
      }
    })
  }

  await test.step('reflexión y preguntas finales', async () => {
    await expect(heading('Reflexión')).toBeVisible()
    await button('Continuar a las preguntas finales').click()
    await expect(heading('Preguntas finales')).toBeVisible()
    await page.getByLabel(/¿Quién decide y a quién llamarían primero\?/).fill('Gerente de prueba')
    await answerSurvey(page, '4')
    await button('Guardar y continuar al plan').click()
  })

  await test.step('guardar el plan y verlo después de recargar', async () => {
    await button('Agregar una tarea propia').click()
    await page.getByLabel('Acción 1').fill('Imprimir la lista de contactos')
    // EX-41: en pantalla ancha se elige a la izquierda y se edita a la derecha; en angosta, abajo.
    const choose = page.getByRole('group', { name: 'Tareas sugeridas' })
    const action = page.getByLabel('Acción 1')
    const wide = page.viewportSize()!
    expect((await choose.boundingBox())!.x + (await choose.boundingBox())!.width).toBeLessThan(
      (await action.boundingBox())!.x,
    )
    await page.setViewportSize({ width: 600, height: 800 })
    expect((await choose.boundingBox())!.y + (await choose.boundingBox())!.height).toBeLessThan(
      (await action.boundingBox())!.y,
    )
    await page.setViewportSize(wide)
    await page.getByLabel('Responsable de la tarea 1').selectOption({ label: 'Operaciones' })
    await page.getByLabel('Plazo de la tarea 1').fill('2 semanas')
    await button('Guardar el plan y terminar').click()
    await expect(heading('Plan de emergencia')).toBeVisible()
    await page.reload()
    await expect(heading('Plan de emergencia')).toBeVisible()
    await expect(page.getByText('Imprimir la lista de contactos')).toBeVisible()
    await expect(heading('Ficha de emergencia: Quedan 20 datos pendientes')).toBeVisible()
  })
})

/** Las seis preguntas por los tres roles: 18 casillas. */
async function answerSurvey(page: Page, score: string) {
  const cells = page.getByRole('table').getByRole('combobox')
  await expect(cells).toHaveCount(18)
  for (const cell of await cells.all()) await cell.selectOption(score)
}
