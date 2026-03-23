import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatChipsModule } from '@angular/material/chips';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartData } from 'chart.js';
import { ReportService } from '../../core/services/report.service';
import { DashboardReport } from '../../core/models/report.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatIconModule,
    MatTableModule,
    MatProgressSpinnerModule,
    MatChipsModule,
    BaseChartDirective,
  ],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
})
export class DashboardComponent implements OnInit {
  private reportService = inject(ReportService);

  loading = signal(true);
  report = signal<DashboardReport | null>(null);

  totalProducts = computed(() => this.report()?.totalProducts ?? 0);
  totalCategories = computed(() => this.report()?.totalCategories ?? 0);
  totalSuppliers = computed(() => this.report()?.totalSuppliers ?? 0);
  totalValue = computed(() => this.report()?.totalValue ?? 0);
  lowStockProducts = computed(() => this.report()?.lowStockProducts ?? []);
  recentProducts = computed(() => this.report()?.recentProducts ?? []);

  lowStockColumns = ['name', 'sku', 'quantity'];
  recentColumns = ['name', 'sku', 'price', 'createdAt'];

  barChartData = signal<ChartData<'bar'>>({
    labels: [],
    datasets: [],
  });

  barChartOptions: ChartConfiguration<'bar'>['options'] = {
    responsive: true,
    plugins: {
      legend: { display: true },
      title: { display: true, text: 'Inventory Overview' },
    },
  };

  pieChartData = signal<ChartData<'pie'>>({
    labels: [],
    datasets: [],
  });

  pieChartOptions: ChartConfiguration<'pie'>['options'] = {
    responsive: true,
    plugins: {
      legend: { display: true, position: 'right' },
      title: { display: true, text: 'Stock Distribution' },
    },
  };

  lineChartData = signal<ChartData<'line'>>({
    labels: [],
    datasets: [],
  });

  lineChartOptions: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    plugins: {
      legend: { display: true },
      title: { display: true, text: 'Recent Product Additions' },
    },
    scales: {
      y: { beginAtZero: true },
    },
  };

  ngOnInit(): void {
    this.loadDashboard();
  }

  private loadDashboard(): void {
    this.loading.set(true);
    this.reportService.getDashboardReport().subscribe({
      next: (data) => {
        this.report.set(data);
        this.buildCharts(data);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
      },
    });
  }

  private buildCharts(data: DashboardReport): void {
    this.barChartData.set({
      labels: ['Products', 'Categories', 'Suppliers'],
      datasets: [
        {
          data: [data.totalProducts, data.totalCategories, data.totalSuppliers],
          label: 'Count',
          backgroundColor: ['#3f51b5', '#ff4081', '#4caf50'],
        },
      ],
    });

    const lowStockNames = data.lowStockProducts.map((p) => p.name);
    const lowStockQuantities = data.lowStockProducts.map((p) => p.quantity);
    this.pieChartData.set({
      labels: lowStockNames.length > 0 ? lowStockNames : ['No low stock items'],
      datasets: [
        {
          data: lowStockQuantities.length > 0 ? lowStockQuantities : [1],
          backgroundColor: ['#f44336', '#ff9800', '#ffeb3b', '#4caf50', '#2196f3', '#9c27b0'],
        },
      ],
    });

    const recentDates = data.recentProducts.map((p) =>
      new Date(p.createdAt).toLocaleDateString()
    );
    const recentPrices = data.recentProducts.map((p) => p.price);
    this.lineChartData.set({
      labels: recentDates.length > 0 ? recentDates : ['No data'],
      datasets: [
        {
          data: recentPrices.length > 0 ? recentPrices : [0],
          label: 'Price ($)',
          borderColor: '#3f51b5',
          backgroundColor: 'rgba(63, 81, 181, 0.1)',
          fill: true,
          tension: 0.4,
        },
      ],
    });
  }
}
