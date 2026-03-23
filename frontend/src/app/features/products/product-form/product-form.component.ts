import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ProductService } from '../../../core/services/product.service';
import { CategoryService } from '../../../core/services/category.service';
import { SupplierService } from '../../../core/services/supplier.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Product } from '../../../core/models/product.model';
import { Category } from '../../../core/models/category.model';
import { Supplier } from '../../../core/models/supplier.model';

interface DialogData {
  product: Product | null;
}

@Component({
  selector: 'app-product-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSelectModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './product-form.component.html',
  styleUrls: ['./product-form.component.scss'],
})
export class ProductFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private productService = inject(ProductService);
  private categoryService = inject(CategoryService);
  private supplierService = inject(SupplierService);
  private notification = inject(NotificationService);
  private dialogRef = inject(MatDialogRef<ProductFormComponent>);
  private data: DialogData = inject(MAT_DIALOG_DATA);

  loading = signal(false);
  categories = signal<Category[]>([]);
  suppliers = signal<Supplier[]>([]);
  isEditMode = signal(false);

  productForm: FormGroup = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    description: ['', Validators.required],
    sku: ['', [Validators.required, Validators.pattern(/^[A-Za-z0-9-]+$/)]],
    price: [0, [Validators.required, Validators.min(0.01)]],
    quantity: [0, [Validators.required, Validators.min(0)]],
    categoryId: [null as number | null, Validators.required],
    supplierId: [null as number | null, Validators.required],
  });

  ngOnInit(): void {
    this.loadDropdowns();
    if (this.data.product) {
      this.isEditMode.set(true);
      this.productForm.patchValue(this.data.product);
    }
  }

  private loadDropdowns(): void {
    this.categoryService.getCategories().subscribe({
      next: (cats) => this.categories.set(cats),
    });
    this.supplierService.getSuppliers().subscribe({
      next: (sups) => this.suppliers.set(sups),
    });
  }

  onSubmit(): void {
    if (this.productForm.invalid) {
      this.productForm.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    const formValue = this.productForm.value;

    if (this.isEditMode() && this.data.product) {
      this.productService.updateProduct(this.data.product.id, formValue).subscribe({
        next: () => {
          this.notification.success('Product updated successfully');
          this.dialogRef.close(true);
        },
        error: () => this.loading.set(false),
      });
    } else {
      this.productService.createProduct(formValue).subscribe({
        next: () => {
          this.notification.success('Product created successfully');
          this.dialogRef.close(true);
        },
        error: () => this.loading.set(false),
      });
    }
  }

  onCancel(): void {
    this.dialogRef.close(false);
  }
}
