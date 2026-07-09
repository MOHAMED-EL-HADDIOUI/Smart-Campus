import { test, expect } from '@playwright/test';

const BASE_URL = process.env.BASE_URL || 'http://localhost:3000';

test.describe('Login Flow', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto(`${BASE_URL}/login`);
  });

  test('should display login form', async ({ page }) => {
    await expect(page.getByLabel(/username/i)).toBeVisible();
    await expect(page.getByLabel(/password/i)).toBeVisible();
    await expect(page.getByRole('button', { name: /login|connexion/i })).toBeVisible();
  });

  test('should show error on invalid credentials', async ({ page }) => {
    await page.getByLabel(/username/i).fill('wronguser');
    await page.getByLabel(/password/i).fill('wrongpass');
    await page.getByRole('button', { name: /login|connexion/i }).click();

    await expect(page.getByText(/echec|invalid|error/i)).toBeVisible({ timeout: 10000 });
  });

  test('should login successfully with valid credentials', async ({ page }) => {
    await page.getByLabel(/username/i).fill('admin');
    await page.getByLabel(/password/i).fill('admin123');
    await page.getByRole('button', { name: /login|connexion/i }).click();

    await expect(page).toHaveURL(new RegExp('/'), { timeout: 15000 });
    await expect(page.getByText(/connexion reussie|welcome/i)).toBeVisible({ timeout: 10000 });
  });

  test('should navigate to dashboard after login', async ({ page }) => {
    await page.getByLabel(/username/i).fill('admin');
    await page.getByLabel(/password/i).fill('admin123');
    await page.getByRole('button', { name: /login|connexion/i }).click();

    await expect(page).toHaveURL(/\/(dashboard)?/, { timeout: 15000 });
  });
});

test.describe('Navigation after login', () => {
  test.beforeEach(async ({ page }) => {
    // Login first
    await page.goto(`${BASE_URL}/login`);
    await page.getByLabel(/username/i).fill('admin');
    await page.getByLabel(/password/i).fill('admin123');
    await page.getByRole('button', { name: /login|connexion/i }).click();
    await page.waitForURL(new RegExp('/'), { timeout: 15000 });
  });

  test('should access departments page', async ({ page }) => {
    await page.goto(`${BASE_URL}/departments`);
    await expect(page.getByText(/departement/i)).toBeVisible({ timeout: 10000 });
  });

  test('should access teachers page', async ({ page }) => {
    await page.goto(`${BASE_URL}/teachers`);
    await expect(page.getByText(/enseignant|teacher/i)).toBeVisible({ timeout: 10000 });
  });
});
