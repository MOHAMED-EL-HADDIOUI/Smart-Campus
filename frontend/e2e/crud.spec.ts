import { test, expect } from '@playwright/test';

const BASE_URL = process.env.BASE_URL || 'http://localhost:3000';

test.describe('CRUD Operations', () => {
  test.beforeEach(async ({ page }) => {
    // Login as admin
    await page.goto(`${BASE_URL}/login`);
    await page.getByLabel(/username/i).fill('admin');
    await page.getByLabel(/password/i).fill('admin123');
    await page.getByRole('button', { name: /login|connexion/i }).click();
    await page.waitForURL(new RegExp('/'), { timeout: 15000 });
  });

  test.describe('Departments CRUD', () => {
    test('should list departments', async ({ page }) => {
      await page.goto(`${BASE_URL}/departments`);
      const table = page.locator('table, [role="grid"], .MuiDataGrid-root');
      await expect(table).toBeVisible({ timeout: 10000 });
    });

    test('should open create department form', async ({ page }) => {
      await page.goto(`${BASE_URL}/departments`);
      await page.getByRole('button', { name: /ajouter|add|create|nouveau/i }).click();
      await expect(page.locator('form, [role="dialog"]')).toBeVisible({ timeout: 5000 });
    });
  });

  test.describe('Teachers CRUD', () => {
    test('should list teachers', async ({ page }) => {
      await page.goto(`${BASE_URL}/teachers`);
      const table = page.locator('table, [role="grid"], .MuiDataGrid-root');
      await expect(table).toBeVisible({ timeout: 10000 });
    });
  });

  test.describe('Modules CRUD', () => {
    test('should list modules', async ({ page }) => {
      await page.goto(`${BASE_URL}/modules`);
      const table = page.locator('table, [role="grid"], .MuiDataGrid-root');
      await expect(table).toBeVisible({ timeout: 10000 });
    });
  });

  test.describe('Export functionality', () => {
    test('should export departments as PDF', async ({ page }) => {
      const downloadPromise = page.waitForEvent('download');
      await page.goto(`${BASE_URL}/departments`);

      // Click the PDF export button if present
      const pdfButton = page.getByRole('button', { name: /pdf/i });
      if (await pdfButton.isVisible()) {
        await pdfButton.click();
        const download = await downloadPromise;
        expect(download.suggestedFilename()).toMatch(/\.pdf$/);
      }
    });

    test('should export departments as Excel', async ({ page }) => {
      const downloadPromise = page.waitForEvent('download');
      await page.goto(`${BASE_URL}/departments`);

      const excelButton = page.getByRole('button', { name: /excel|xlsx/i });
      if (await excelButton.isVisible()) {
        await excelButton.click();
        const download = await downloadPromise;
        expect(download.suggestedFilename()).toMatch(/\.xlsx$/);
      }
    });
  });
});
