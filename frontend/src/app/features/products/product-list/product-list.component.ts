import { Component, inject, OnInit, signal, viewChild, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatTableModule, MatTableDataSource } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatCardModule } from '@angular/material/card';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatMenuModule } from '@angular/material/menu';
import { ProductService } from '../../../core/services/product.service';
import { ExportService } from '../../../core/services/export.service';
import { NotificationService } from '../../../core/services/notification.service';
import { AuthService } from '../../../core/services/auth.service';
import { Product } from '../../../core/models/product.model';
import { ProductFormComponent } from '../product-form/product-form.component';
import { ProductImportComponent } from '../product-import/product-import.component';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatCardModule,
    MatDialogModule,
    MatTooltipModule,
    MatProgressSpinnerModule,
    MatMenuModule,
  ],
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.scss'],
})
export class ProductListComponent implements OnInit, AfterViewInit {
  private productService = inject(ProductService);
  private exportService = inject(ExportService);
  private notification = inject(NotificationService);
  private dialog = inject(MatDialog);
  private authService = inject(AuthService);

  sort = viewChild(MatSort);
  paginator = viewChild(MatPaginator);

  displayedColumns = ['name', 'sku', 'price', 'quantity', 'categoryName', 'supplierName', 'actions'];
  dataSource = new MatTableDataSource<Product>([]);
  loading = signal(true);
  totalElements = signal(0);
  pageSize = signal(20);
  currentPage = signal(0);
  searchQuery = signal('');
  isAdmin = this.authService.isAdmin;
  isViewer = this.authService.isViewer;

  ngOnInit(): void {
    this.loadProducts();
  }

  ngAfterViewInit(): void {
    const s = this.sort();
    if (s) {
      this.dataSource.sort = s;
    }
  }

  loadProducts(): void {
    this.loading.set(true);
    this.productService.getProducts(this.currentPage(), this.pageSize()).subscribe({
      next: (response) => {
        this.dataSource.data = response.content;
        this.totalElements.set(response.totalElements);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
      },
    });
  }

  onPageChange(event: PageEvent): void {
    this.currentPage.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.loadProducts();
  }

  onSearch(): void {
    const query = this.searchQuery();
    if (query.trim()) {
      this.loading.set(true);
      this.productService.searchProducts(query).subscribe({
        next: (products) => {
          this.dataSource.data = products;
          this.totalElements.set(products.length);
          this.loading.set(false);
        },
        error: () => {
          this.loading.set(false);
        },
      });
    } else {
      this.loadProducts();
    }
  }

  clearSearch(): void {
    this.searchQuery.set('');
    this.currentPage.set(0);
    this.loadProducts();
  }

  openCreateDialog(): void {
    const dialogRef = this.dialog.open(ProductFormComponent, {
      width: '600px',
      data: { product: null },
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        this.loadProducts();
      }
    });
  }

  openEditDialog(product: Product): void {
    const dialogRef = this.dialog.open(ProductFormComponent, {
      width: '600px',
      data: { product },
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        this.loadProducts();
      }
    });
  }

  deleteProduct(product: Product): void {
    if (confirm(`Are you sure you want to delete "${product.name}"?`)) {
      this.productService.deleteProduct(product.id).subscribe({
        next: () => {
          this.notification.success('Product deleted successfully');
          this.loadProducts();
        },
      });
    }
  }

  openImportDialog(): void {
    const dialogRef = this.dialog.open(ProductImportComponent, {
      width: '600px',
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        this.loadProducts();
      }
    });
  }

  exportCsv(): void {
    this.exportService.exportCsv().subscribe({
      next: (blob) => {
        this.exportService.downloadFile(blob, 'products.csv');
        this.notification.success('CSV exported successfully');
      },
    });
  }

  exportPdf(): void {
    this.exportService.exportPdf().subscribe({
      next: (blob) => {
        this.exportService.downloadFile(blob, 'products.pdf');
        this.notification.success('PDF exported successfully');
      },
    });
  }
}
