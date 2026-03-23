import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTableModule } from '@angular/material/table';
import { ProductService } from '../../../core/services/product.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ProductDTO } from '../../../core/models/product.model';

@Component({
  selector: 'app-product-import',
  standalone: true,
  imports: [
    CommonModule,
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatTableModule,
  ],
  templateUrl: './product-import.component.html',
  styleUrls: ['./product-import.component.scss'],
})
export class ProductImportComponent {
  private productService = inject(ProductService);
  private notification = inject(NotificationService);
  private dialogRef = inject(MatDialogRef<ProductImportComponent>);

  loading = signal(false);
  parsedProducts = signal<ProductDTO[]>([]);
  fileName = signal('');
  parseError = signal('');

  displayedColumns = ['name', 'sku', 'price', 'quantity'];

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files?.length) return;

    const file = input.files[0];
    this.fileName.set(file.name);
    this.parseError.set('');

    const reader = new FileReader();
    reader.onload = (e) => {
      try {
        const text = e.target?.result as string;
        const products = this.parseCsv(text);
        this.parsedProducts.set(products);
      } catch (err) {
        this.parseError.set('Failed to parse CSV file. Please check the format.');
        this.parsedProducts.set([]);
      }
    };
    reader.readAsText(file);
  }

  private parseCsv(text: string): ProductDTO[] {
    const lines = text.trim().split('\n');
    if (lines.length < 2) {
      throw new Error('CSV must have a header row and at least one data row');
    }

    const headers = lines[0].split(',').map((h) => h.trim().toLowerCase());
    const products: ProductDTO[] = [];

    for (let i = 1; i < lines.length; i++) {
      const values = lines[i].split(',').map((v) => v.trim());
      if (values.length < headers.length) continue;

      const product: ProductDTO = {
        name: values[headers.indexOf('name')] || '',
        description: values[headers.indexOf('description')] || '',
        sku: values[headers.indexOf('sku')] || '',
        price: parseFloat(values[headers.indexOf('price')]) || 0,
        quantity: parseInt(values[headers.indexOf('quantity')], 10) || 0,
        categoryId: parseInt(values[headers.indexOf('categoryid')] || values[headers.indexOf('category_id')], 10) || 1,
        supplierId: parseInt(values[headers.indexOf('supplierid')] || values[headers.indexOf('supplier_id')], 10) || 1,
      };
      products.push(product);
    }

    return products;
  }

  onImport(): void {
    if (this.parsedProducts().length === 0) return;

    this.loading.set(true);
    this.productService.importProducts(this.parsedProducts()).subscribe({
      next: () => {
        this.notification.success(`Successfully imported ${this.parsedProducts().length} products`);
        this.dialogRef.close(true);
      },
      error: () => {
        this.loading.set(false);
      },
    });
  }

  onCancel(): void {
    this.dialogRef.close(false);
  }
}
