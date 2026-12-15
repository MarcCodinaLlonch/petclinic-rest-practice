import { defineConfig } from '@playwright/test';

// Smoke E2E: arrenca el frontend Angular sol i prova contra el backend (port 9966)
export default defineConfig({
  testDir: './playwright-tests',
  timeout: 30000,
  retries: 0,
  reporter: [['list'], ['html', { outputFolder: 'playwright-report', open: 'never' }]],
  use: {
    baseURL: 'http://localhost:4200',
    headless: true,
  },
  webServer: {
    command: 'npx ng serve',
    url: 'http://localhost:4200',
    reuseExistingServer: true,
    timeout: 120000,
  },
});
