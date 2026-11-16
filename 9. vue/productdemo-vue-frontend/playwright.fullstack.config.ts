import { homedir } from 'node:os'
import { join } from 'node:path'
import { fileURLToPath } from 'node:url'
import { defineConfig, devices } from '@playwright/test'

function inheritedEnv(): Record<string, string> {
  return Object.fromEntries(
    Object.entries(process.env).filter((entry): entry is [string, string] => entry[1] !== undefined),
  )
}

const backendUrl = process.env.FULLSTACK_BACKEND_URL ?? 'http://127.0.0.1:8080'
const frontendUrl = process.env.FULLSTACK_FRONTEND_URL ?? 'http://127.0.0.1:5174'
const useExistingBackend = process.env.FULLSTACK_USE_EXISTING_BACKEND === '1'
const databasePassword = process.env.FULLSTACK_DB_PASSWORD ?? process.env.DB_PASSWORD

if (!useExistingBackend && !databasePassword) {
  throw new Error(
    '缺少 FULLSTACK_DB_PASSWORD（或 DB_PASSWORD）。真实全栈 E2E 需要数据库密码。',
  )
}

const env = inheritedEnv()
const backendScript = fileURLToPath(new URL('./scripts/start-fullstack-backend.ps1', import.meta.url))
const backendCommand = `powershell.exe -NoProfile -ExecutionPolicy Bypass -File "${backendScript}"`

const webServer = [
  ...(useExistingBackend
    ? []
    : [
        {
          command: backendCommand,
          url: `${backendUrl}/actuator/health`,
          reuseExistingServer: true,
          timeout: 180_000,
          env: {
            ...env,
            SERVER_PORT: '8080',
            DB_HOST: process.env.FULLSTACK_DB_HOST ?? 'mysql',
            DB_PORT: process.env.FULLSTACK_DB_PORT ?? '3306',
            DB_NAME: process.env.FULLSTACK_DB_NAME ?? 'oomall_demo',
            DB_USERNAME: process.env.FULLSTACK_DB_USERNAME ?? 'demouser',
            DB_PASSWORD: databasePassword ?? '',
            MAVEN_REPO_LOCAL:
              process.env.FULLSTACK_MAVEN_REPO ?? join(homedir(), '.m2', 'repository'),
          } as Record<string, string>,
        },
      ]),
  {
    command: 'npm run dev -- --host 127.0.0.1 --port 5174',
    url: frontendUrl,
    reuseExistingServer: true,
    timeout: 120_000,
    env: {
      ...env,
      VITE_API_BASE_URL: '/api',
      VITE_API_PROXY_TARGET: backendUrl,
    } as Record<string, string>,
  },
]

export default defineConfig({
  testDir: './e2e-fullstack',
  testMatch: '**/*.fullstack.spec.ts',
  fullyParallel: false,
  workers: 1,
  retries: 0,
  timeout: 45_000,
  expect: {
    timeout: 10_000,
  },
  reporter: [
    ['list'],
    ['html', { outputFolder: 'playwright-report-fullstack', open: 'never' }],
  ],
  outputDir: 'test-results-fullstack',
  use: {
    baseURL: frontendUrl,
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
    video: 'off',
  },
  webServer,
  projects: [
    {
      name: 'chrome-fullstack',
      use: {
        ...devices['Desktop Chrome'],
        channel: 'chrome',
      },
    },
  ],
})
