import { test, expect } from '@playwright/test';

const mockProducts = {
  content: [
    {
      id: 1,
      name: 'Widget A',
      description: 'A fine widget',
      sku: 'WDG-001',
      price: 29.99,
      quantity: 150,
      categoryId: 1,
      categoryName: 'Electronics',
      supplierId: 1,
      supplierName: 'Acme Corp',
    },
    {
      id: 2,
      name: 'Gadget B',
      description: 'A useful gadget',
      sku: 'GDG-002',
      price: 49.99,
      quantity: 5,
      categoryId: 2,
      categoryName: 'Hardware',
      supplierId: 2,
      supplierName: 'GlobalTech',
    },
  ],
  totalElements: 2,
  totalPages: 1,
  currentPage: 0,
};

test.describe('Products CRUD', () => {
  test.beforeEach(async ({ page }) => {
    // Set auth token in localStorage
    await page.addInitScript(() => {
      localStorage.setItem('auth_token', 'mock-jwt-token');
      localStorage.setItem(
        'auth_user',
        JSON.stringify({ username: 'admin', role: 'ADMIN', token: 'mock-jwt-token' })
      );
    });

    // Mock API responses
    await page.route('**/api/products?*', (route) =>
      route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify(mockProducts),
      })
    );

    await page.route('**/api/categories', (route) =>
      route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify([
          { id: 1, name: 'Electronics', description: 'Electronic items' },
          { id: 2, name: 'Hardware', description: 'Hardware items' },
        ]),
      })
    );

    await page.route('**/api/suppliers', (route) =>
      route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify([
          { id: 1, name: 'Acme Corp', contactEmail: 'acme@example.com', contactPhone: '555-0001', address: '123 Main St' },
          { id: 2, name: 'GlobalTech', contactEmail: 'gt@example.com', contactPhone: '555-0002', address: '456 Oak Ave' },
        ]),
      })
    );

    await page.route('**/api/reports/dashboard', (route) =>
      route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          totalProducts: 2,
          totalCategories: 2,
          totalSuppliers: 2,
          totalValue: 7998.5,
          lowStockProducts: [],
          recentProducts: [],
        }),
      })
    );

    await page.goto('/products');
  });

  test('should display product list with data table', async ({ page }) => {
    await expect(page.locator('mat-card-title')).toContainText('Products');
    await expect(page.locator('table')).toBeVisible();
    await expect(page.locator('td').first()).toBeVisible();
  });

  test('should display add product button for admin', async ({ page }) => {
    await expect(page.locator('button:has-text("Add Product")')).toBeVisible();
  });

  test('should open create product dialog', async ({ page }) => {
    await page.locator('button:has-text("Add Product")').click();
    await expect(page.locator('h2[mat-dialog-title]')).toContainText('Create Product');
  });

  test('should open edit product dialog', async ({ page }) => {
    await page.locator('button[matTooltip="Edit"]').first().click();
    await expect(page.locator('h2[mat-dialog-title]')).toContainText('Edit Product');
  });

  test('should have search functionality', async ({ page }) => {
    const searchInput = page.locator('input[placeholder="Search by name..."]');
    await expect(searchInput).toBeVisible();
  });

  test('should show export menu', async ({ page }) => {
    await page.locator('button:has-text("Export")').click();
    await expect(page.locator('button:has-text("Export as CSV")')).toBeVisible();
    await expect(page.locator('button:has-text("Export as PDF")')).toBeVisible();
  });

  test('should display paginator', async ({ page }) => {
    await expect(page.locator('mat-paginator')).toBeVisible();
  });
});
