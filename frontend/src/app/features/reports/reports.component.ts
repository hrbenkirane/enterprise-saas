import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartData } from 'chart.js';
import { ReportService } from '../../core/services/report.service';
import { ExportService } from '../../core/services/export.service';
import { NotificationService } from '../../core/services/notification.service';
import { DashboardReport } from '../../core/models/report.model';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    BaseChartDirective,
  ],
  templateUrl: './reports.component.html',
  styleUrls: ['./reports.component.scss'],
})
export class ReportsComponent implements OnInit {
  private reportService = inject(ReportService);
  private exportService = inject(ExportService);
  private notification = inject(NotificationService);

  loading = signal(true);

  lineChartData = signal<ChartData<'line'>>({ labels: [], datasets: [] });
  lineChartOptions: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    plugins: {
      legend: { display: true },
      title: { display: true, text: 'Product Price Trends' },
    },
    scales: {
      y: { beginAtZero: true, title: { display: true, text: 'Price ($)' } },
      x: { title: { display: true, text: 'Product' } },
    },
  };

  pieChartData = signal<ChartData<'pie'>>({ labels: [], datasets: [] });
  pieChartOptions: ChartConfiguration<'pie'>['options'] = {
    responsive: true,
    plugins: {
      legend: { display: true, position: 'right' },
      title: { display: true, text: 'Category Distribution' },
    },
  };

  barChartData = signal<ChartData<'bar'>>({ labels: [], datasets: [] });
  barChartOptions: ChartConfiguration<'bar'>['options'] = {
    responsive: true,
    indexAxis: 'y',
    plugins: {
      legend: { display: false },
      title: { display: true, text: 'Top Products by Quantity' },
    },
    scales: {
      x: { beginAtZero: true, title: { display: true, text: 'Quantity' } },
    },
  };

  ngOnInit(): void {
    this.loadReportData();
  }

  private loadReportData(): void {
    this.loading.set(true);
    this.reportService.getDashboardReport().subscribe({
      next: (data) => {
        this.buildCharts(data);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  private buildCharts(data: DashboardReport): void {
    // Line chart: recent product prices as trend
    const recentNames = data.recentProducts.map((p) => p.name);
    const recentPrices = data.recentProducts.map((p) => p.price);
    this.lineChartData.set({
      labels: recentNames.length > 0 ? recentNames : ['No data'],
      datasets: [
        {
          data: recentPrices.length > 0 ? recentPrices : [0],
          label: 'Price ($)',
          borderColor: '#3f51b5',
          backgroundColor: 'rgba(63, 81, 181, 0.2)',
          fill: true,
          tension: 0.4,
          pointRadius: 5,
        },
      ],
    });

    // Pie chart: overview distribution
    this.pieChartData.set({
      labels: ['Products', 'Categories', 'Suppliers'],
      datasets: [
        {
          data: [data.totalProducts, data.totalCategories, data.totalSuppliers],
          backgroundColor: ['#3f51b5', '#ff4081', '#4caf50'],
        },
      ],
    });

    // Bar chart: top products by quantity (using low stock or recent products)
    const products = data.recentProducts.length > 0 ? data.recentProducts : [];
    const sortedProducts = [...products].sort((a, b) => b.quantity - a.quantity).slice(0, 10);
    this.barChartData.set({
      labels: sortedProducts.map((p) => p.name),
      datasets: [
        {
          data: sortedProducts.map((p) => p.quantity),
          label: 'Quantity',
          backgroundColor: '#ff9800',
        },
      ],
    });
  }

  exportCsv(): void {
    this.exportService.exportCsv().subscribe({
      next: (blob) => {
        this.exportService.downloadFile(blob, 'report.csv');
        this.notification.success('CSV report exported');
      },
    });
  }

  exportPdf(): void {
    this.exportService.exportPdf().subscribe({
      next: (blob) => {
        this.exportService.downloadFile(blob, 'report.pdf');
        this.notification.success('PDF report exported');
      },
    });
  }
}
