import { test, expect } from '@playwright/test';

const mockDashboardData = {
  totalProducts: 150,
  totalCategories: 12,
  totalSuppliers: 8,
  totalValue: 125000.0,
  lowStockProducts: [
    { id: 1, name: 'Widget A', sku: 'WDG-001', quantity: 3 },
    { id: 2, name: 'Gadget B', sku: 'GDG-002', quantity: 5 },
  ],
  recentProducts: [
    { id: 10, name: 'New Item', sku: 'NEW-010', price: 99.99, quantity: 50, createdAt: '2026-03-20T10:00:00' },
    { id: 11, name: 'Latest Widget', sku: 'LTW-011', price: 149.99, quantity: 30, createdAt: '2026-03-21T14:00:00' },
  ],
};

test.describe('Dashboard', () => {
  test.beforeEach(async ({ page }) => {
    await page.addInitScript(() => {
      localStorage.setItem('auth_token', 'mock-jwt-token');
      localStorage.setItem(
        'auth_user',
        JSON.stringify({ username: 'admin', role: 'ADMIN', token: 'mock-jwt-token' })
      );
    });

    await page.route('**/api/reports/dashboard', (route) =>
      route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify(mockDashboardData),
      })
    );

    await page.goto('/dashboard');
  });

  test('should display KPI cards', async ({ page }) => {
    await expect(page.locator('.kpi-card')).toHaveCount(4);
    await expect(page.locator('.kpi-value').first()).toBeVisible();
  });

  test('should display total products count', async ({ page }) => {
    await expect(page.locator('text=150')).toBeVisible();
  });

  test('should display charts', async ({ page }) => {
    await expect(page.locator('canvas')).toHaveCount(3);
  });

  test('should display low stock products table', async ({ page }) => {
    await expect(page.locator('text=Low Stock Products')).toBeVisible();
    await expect(page.locator('text=Widget A')).toBeVisible();
  });

  test('should display recent products table', async ({ page }) => {
    await expect(page.locator('text=Recent Products')).toBeVisible();
    await expect(page.locator('text=New Item')).toBeVisible();
  });
});
