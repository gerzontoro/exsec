import { defineConfig, devices } from '@playwright/test'

// EX-29: el recorrido usa la aplicación real (API y base de datos), no una simulación.
export default defineConfig({
  testDir: 'e2e',
  timeout: 120_000,
  // Un solo trabajador: el recorrido de acceso cambia la contraseña y la restituye.
  workers: 1,
  reporter: process.env.CI ? [['github'], ['list']] : 'list',
  use: {
    ...devices['Desktop Chrome'],
    baseURL: process.env.E2E_BASE_URL ?? 'http://localhost:8080',
    trace: 'retain-on-failure',
  },
})
