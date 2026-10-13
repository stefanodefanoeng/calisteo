import { defineConfig } from '@playwright/test';

export default defineConfig({
  testDir: './e2e',
  fullyParallel: false,
  workers: 1,
  retries: 0,
  timeout: 120_000,
  use: {
    baseURL: process.env['CALISTEO_E2E_URL'] ?? 'http://127.0.0.1:4200',
    headless: true,
    viewport: { width: 1280, height: 900 },
    trace: 'off',
  },
  reporter: 'list',
});
