import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import { ProductListComponent } from './product-list.component';
import { PageResponse, Product } from '../../../core/models/product.model';

describe('ProductListComponent', () => {
  let component: ProductListComponent;
  let fixture: ComponentFixture<ProductListComponent>;
  let httpMock: HttpTestingController;

  const mockResponse: PageResponse<Product> = {
    content: [
      {
        id: 1, name: 'Widget A', description: 'A widget', sku: 'WDG-001',
        price: 29.99, quantity: 150, categoryId: 1, categoryName: 'Electronics',
        supplierId: 1, supplierName: 'Acme',
      },
      {
        id: 2, name: 'Gadget B', description: 'A gadget', sku: 'GDG-002',
        price: 49.99, quantity: 5, categoryId: 2, categoryName: 'Hardware',
        supplierId: 2, supplierName: 'Global',
      },
    ],
    totalElements: 2,
    totalPages: 1,
    currentPage: 0,
  };

  beforeEach(async () => {
    localStorage.setItem('auth_token', 'test-token');
    localStorage.setItem('auth_user', JSON.stringify({ username: 'admin', role: 'ADMIN', token: 'test-token' }));

    await TestBed.configureTestingModule({
      imports: [ProductListComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        provideAnimationsAsync(),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ProductListComponent);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should create', () => {
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/products'));
    req.flush(mockResponse);
    expect(component).toBeTruthy();
  });

  it('should load products on init', () => {
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/products'));
    req.flush(mockResponse);

    expect(component.dataSource.data.length).toBe(2);
    expect(component.totalElements()).toBe(2);
    expect(component.loading()).toBeFalse();
  });

  it('should have correct displayed columns', () => {
    expect(component.displayedColumns).toContain('name');
    expect(component.displayedColumns).toContain('sku');
    expect(component.displayedColumns).toContain('price');
    expect(component.displayedColumns).toContain('quantity');
    expect(component.displayedColumns).toContain('actions');
  });

  it('should set loading to true initially', () => {
    expect(component.loading()).toBeTrue();
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/products'));
    req.flush(mockResponse);
  });

  it('should handle empty response', () => {
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/products'));
    req.flush({ content: [], totalElements: 0, totalPages: 0, currentPage: 0 });

    expect(component.dataSource.data.length).toBe(0);
    expect(component.totalElements()).toBe(0);
  });

  it('should update page on page change', () => {
    fixture.detectChanges();
    const req1 = httpMock.expectOne((r) => r.url.includes('/api/products'));
    req1.flush(mockResponse);

    component.onPageChange({ pageIndex: 1, pageSize: 10, length: 50 });
    expect(component.currentPage()).toBe(1);
    expect(component.pageSize()).toBe(10);

    const req2 = httpMock.expectOne((r) => r.url.includes('/api/products'));
    req2.flush(mockResponse);
  });

  it('should identify admin user', () => {
    expect(component.isAdmin()).toBeTrue();
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/products'));
    req.flush(mockResponse);
  });
});
