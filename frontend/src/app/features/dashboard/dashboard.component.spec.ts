import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import { provideCharts, withDefaultRegisterables } from 'ng2-charts';
import { DashboardComponent } from './dashboard.component';
import { DashboardReport } from '../../core/models/report.model';

describe('DashboardComponent', () => {
  let component: DashboardComponent;
  let fixture: ComponentFixture<DashboardComponent>;
  let httpMock: HttpTestingController;

  const mockReport: DashboardReport = {
    totalProducts: 100,
    totalCategories: 10,
    totalSuppliers: 5,
    totalValue: 50000,
    lowStockProducts: [
      { id: 1, name: 'Low Stock Item', sku: 'LS-001', quantity: 2 },
    ],
    recentProducts: [
      { id: 10, name: 'Recent Item', sku: 'RC-010', price: 59.99, quantity: 25, createdAt: '2026-03-20T12:00:00' },
    ],
  };

  beforeEach(async () => {
    localStorage.setItem('auth_token', 'test-token');
    localStorage.setItem('auth_user', JSON.stringify({ username: 'admin', role: 'ADMIN', token: 'test-token' }));

    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        provideAnimationsAsync(),
        provideCharts(withDefaultRegisterables()),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should create', () => {
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/reports/dashboard'));
    req.flush(mockReport);
    expect(component).toBeTruthy();
  });

  it('should load dashboard data on init', () => {
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/reports/dashboard'));
    req.flush(mockReport);

    expect(component.totalProducts()).toBe(100);
    expect(component.totalCategories()).toBe(10);
    expect(component.totalSuppliers()).toBe(5);
    expect(component.totalValue()).toBe(50000);
    expect(component.loading()).toBeFalse();
  });

  it('should populate low stock products', () => {
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/reports/dashboard'));
    req.flush(mockReport);

    expect(component.lowStockProducts().length).toBe(1);
    expect(component.lowStockProducts()[0].name).toBe('Low Stock Item');
  });

  it('should populate recent products', () => {
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/reports/dashboard'));
    req.flush(mockReport);

    expect(component.recentProducts().length).toBe(1);
    expect(component.recentProducts()[0].name).toBe('Recent Item');
  });

  it('should build chart data after loading', () => {
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/reports/dashboard'));
    req.flush(mockReport);

    expect(component.barChartData().datasets.length).toBe(1);
    expect(component.pieChartData().datasets.length).toBe(1);
    expect(component.lineChartData().datasets.length).toBe(1);
  });

  it('should set loading true initially', () => {
    expect(component.loading()).toBeTrue();
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/reports/dashboard'));
    req.flush(mockReport);
  });

  it('should handle error response', () => {
    fixture.detectChanges();
    const req = httpMock.expectOne((r) => r.url.includes('/api/reports/dashboard'));
    req.error(new ProgressEvent('error'));

    expect(component.loading()).toBeFalse();
    expect(component.report()).toBeNull();
  });
});
