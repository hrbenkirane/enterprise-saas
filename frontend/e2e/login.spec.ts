import { test, expect } from '@playwright/test';

test.describe('Login Flow', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/login');
  });

  test('should display login form with all fields', async ({ page }) => {
    await expect(page.locator('mat-card-title')).toContainText('Inventory Manager');
    await expect(page.locator('input[formControlName="username"]')).toBeVisible();
    await expect(page.locator('input[formControlName="password"]')).toBeVisible();
    await expect(page.locator('button[type="submit"]')).toBeVisible();
  });

  test('should show validation errors for empty fields', async ({ page }) => {
    await page.locator('button[type="submit"]').click();
    await expect(page.locator('mat-error')).toHaveCount(2);
  });

  test('should show validation error for short username', async ({ page }) => {
    await page.locator('input[formControlName="username"]').fill('ab');
    await page.locator('input[formControlName="password"]').fill('password123');
    await page.locator('button[type="submit"]').click();
    await expect(page.locator('mat-error')).toContainText('at least 3 characters');
  });

  test('should navigate to register page', async ({ page }) => {
    await page.locator('a[routerLink="/register"]').click();
    await expect(page).toHaveURL(/\/register/);
  });

  test('should toggle password visibility', async ({ page }) => {
    const passwordInput = page.locator('input[formControlName="password"]');
    await expect(passwordInput).toHaveAttribute('type', 'password');
    await page.locator('button[matSuffix]').click();
    await expect(passwordInput).toHaveAttribute('type', 'text');
  });

  test('should submit login form with valid credentials', async ({ page }) => {
    await page.route('**/api/auth/login', (route) =>
      route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          token: 'mock-jwt-token',
          username: 'admin',
          role: 'ADMIN',
        }),
      })
    );

    await page.locator('input[formControlName="username"]').fill('admin');
    await page.locator('input[formControlName="password"]').fill('password123');
    await page.locator('button[type="submit"]').click();
    await expect(page).toHaveURL(/\/dashboard/);
  });
});
