import { test, expect } from '@playwright/test';

// Smoke E2E: nivell 3 de la piramide (unitari, API, E2E)

test('la pagina principal es carrega', async ({ page }) => {
  await page.goto('/');
  await expect(page).toHaveTitle(/Petclinic/i);
  await expect(page.getByText('Welcome to Petclinic')).toBeVisible();
});

test('Pet types mostra dades del backend', async ({ page }) => {
  await page.goto('/');
  await page.getByRole('link', { name: 'Pet Types' }).click();

  await expect(page.getByRole('heading', { name: 'Pet Types' })).toBeVisible();

  // Els noms son inputs: comprovem el valor, que ve del backend (H2)
  await expect(page.getByRole('textbox').first()).toBeVisible();
  await expect(page.getByRole('cell', { name: 'cat' }).getByRole('textbox')).toHaveValue('cat');
  await expect(page.getByRole('row')).not.toHaveCount(1);
});
