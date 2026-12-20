import { expect, test } from '@playwright/test'
import type { Page } from '@playwright/test'

// EX-30: cookies del navegador y cambio de contraseña con la aplicación real.
// La prueba deja la contraseña como estaba. Si se interrumpe a mitad de camino, la cuenta queda con
// la contraseña temporal: basta cambiar EXSEC_FACILITATOR_PASSWORD y reiniciar la API. Solo datos ficticios.

const username = process.env.EXSEC_FACILITATOR_USERNAME ?? ''
const password = process.env.EXSEC_FACILITATOR_PASSWORD ?? ''
const TEMPORARY = 'clave-temporal-e2e-5678-xyz'

const button = (page: Page, name: string) => page.getByRole('button', { name, exact: true })

async function login(page: Page, pass: string) {
  await page.goto('/')
  await page.getByLabel('Usuario').fill(username)
  await page.getByLabel('Contraseña', { exact: true }).fill(pass)
  await button(page, 'Ingresar').click()
}

async function openPasswordScreen(page: Page) {
  await button(page, 'Cambiar contraseña').click()
  await expect(page.getByRole('heading', { name: 'Cambiar contraseña', exact: true })).toBeVisible()
}

async function changePassword(page: Page, current: string, next: string) {
  await page.getByLabel('Contraseña actual', { exact: true }).fill(current)
  await page.getByLabel('Contraseña nueva', { exact: true }).fill(next)
  await page.getByLabel('Repetir la contraseña nueva', { exact: true }).fill(next)
  await button(page, 'Guardar contraseña').click()
}

test('cookies protegidas y cambio de contraseña', async ({ page, context }) => {
  expect(username, 'falta EXSEC_FACILITATOR_USERNAME').not.toBe('')
  expect(password, 'falta EXSEC_FACILITATOR_PASSWORD').not.toBe('')

  await test.step('ingresar y revisar las cookies', async () => {
    await login(page, password)
    await expect(button(page, 'Cerrar sesión')).toBeVisible()
    const cookies = await context.cookies()
    const session = cookies.find((c) => c.name === '__Host-JSESSIONID')
    expect(session, 'falta la cookie de sesión __Host-JSESSIONID').toBeDefined()
    expect(session).toMatchObject({ secure: true, httpOnly: true, sameSite: 'Strict', path: '/' })
    expect(cookies.some((c) => c.name === '__Host-XSRF-TOKEN')).toBe(true)
  })

  await test.step('una contraseña actual errónea se rechaza', async () => {
    await openPasswordScreen(page)
    await changePassword(page, 'no-es-la-actual-123', TEMPORARY)
    await expect(page.getByRole('alert')).toHaveText('La contraseña actual no es correcta.')
  })

  await test.step('una contraseña corta se rechaza', async () => {
    await changePassword(page, password, 'corta')
    await expect(page.getByRole('alert')).toBeVisible()
  })

  await test.step('cambiar la contraseña, salir y entrar con la nueva', async () => {
    await changePassword(page, password, TEMPORARY)
    await expect(page.getByRole('status').filter({ hasText: 'Contraseña cambiada.' })).toBeVisible()
    await button(page, 'Cerrar sesión').click()
    await expect(button(page, 'Ingresar')).toBeVisible()

    await login(page, password)
    await expect(page.getByRole('alert')).toHaveText('Usuario o contraseña incorrectos.')
    await login(page, TEMPORARY)
    await expect(button(page, 'Cerrar sesión')).toBeVisible()
  })

  await test.step('restituir la contraseña original', async () => {
    await openPasswordScreen(page)
    await changePassword(page, TEMPORARY, password)
    await expect(page.getByRole('status').filter({ hasText: 'Contraseña cambiada.' })).toBeVisible()
    await button(page, 'Cerrar sesión').click()
    await login(page, password)
    await expect(button(page, 'Cerrar sesión')).toBeVisible()
  })
})

// Devin, PR #107: la sesión del servidor se renueva con las solicitudes de cualquier pestaña,
// así que una pestaña quieta no debe cerrarse (y perder lo escrito) si otra sigue usando la aplicación.
test('una pestaña quieta no cierra la sesión si otra sigue activa', async ({ browser }) => {
  expect(username, 'falta EXSEC_FACILITATOR_USERNAME').not.toBe('')
  const context = await browser.newContext()
  await context.clock.install()
  try {
    const quiet = await context.newPage()
    await login(quiet, password)
    await expect(button(quiet, 'Cerrar sesión')).toBeVisible()

    await context.clock.runFor('59:00')
    const active = await context.newPage()
    await active.goto('/')
    await expect(button(active, 'Cerrar sesión')).toBeVisible()

    // La pestaña quieta cumple 64 minutos sin solicitudes propias; la activa pidió algo a los 59.
    await context.clock.runFor('05:00')
    await expect(button(quiet, 'Cerrar sesión')).toBeVisible()
  } finally {
    await context.close()
  }
})
