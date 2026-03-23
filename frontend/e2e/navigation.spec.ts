import { test, expect } from '@playwright/test';

test.describe('Sidebar Navigation', () => {
  test.beforeEach(async ({ page }) => {
    await page.addInitScript(() => {
      localStorage.setItem('auth_token', 'mock-jwt-token');
      localStorage.setItem(
        'auth_user',
        JSON.stringify({ username: 'admin', role: 'ADMIN', token: 'mock-jwt-token' })
      );
    });

    // Mock all API calls
    await page.route('**/api/reports/dashboard', (route) =>
      route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          totalProducts: 10,
          totalCategories: 5,
          totalSuppliers: 3,
          totalValue: 5000,
          lowStockProducts: [],
          recentProducts: [],
        }),
      })
    );

    await page.route('**/api/products?*', (route) =>
      route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({ content: [], totalElements: 0, totalPages: 0, currentPage: 0 }),
      })
    );

    await page.route('**/api/categories', (route) =>
      route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify([]),
      })
    );

    await page.route('**/api/suppliers', (route) =>
      route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify([]),
      })
    );

    await page.goto('/dashboard');
  });

  test('should display sidebar with navigation links', async ({ page }) => {
    await expect(page.locator('app-sidebar')).toBeVisible();
    await expect(page.locator('text=Dashboard')).toBeVisible();
    await expect(page.locator('text=Products')).toBeVisible();
    await expect(page.locator('text=Categories')).toBeVisible();
    await expect(page.locator('text=Suppliers')).toBeVisible();
    await expect(page.locator('text=Reports')).toBeVisible();
  });

  test('should navigate to products page', async ({ page }) => {
    await page.locator('a:has-text("Products")').click();
    await expect(page).toHaveURL(/\/products/);
  });

  test('should navigate to categories page', async ({ page }) => {
    await page.locator('a:has-text("Categories")').click();
    await expect(page).toHaveURL(/\/categories/);
  });

  test('should navigate to suppliers page', async ({ page }) => {
    await page.locator('a:has-text("Suppliers")').click();
    await expect(page).toHaveURL(/\/suppliers/);
  });

  test('should navigate to reports page', async ({ page }) => {
    await page.locator('a:has-text("Reports")').click();
    await expect(page).toHaveURL(/\/reports/);
  });

  test('should display header with username', async ({ page }) => {
    await expect(page.locator('.username')).toContainText('admin');
  });

  test('should display user role badge', async ({ page }) => {
    await expect(page.locator('.role-badge')).toContainText('ADMIN');
  });

  test('should open user menu', async ({ page }) => {
    await page.locator('button[aria-label="User menu"]').click();
    await expect(page.locator('text=Logout')).toBeVisible();
  });

  test('should redirect to login when not authenticated', async ({ page }) => {
    await page.evaluate(() => {
      localStorage.clear();
    });
    await page.goto('/dashboard');
    await expect(page).toHaveURL(/\/login/);
  });
});
