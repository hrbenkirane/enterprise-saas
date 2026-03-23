import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { SupplierService } from '../../../core/services/supplier.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Supplier } from '../../../core/models/supplier.model';

interface DialogData {
  supplier: Supplier | null;
}

@Component({
  selector: 'app-supplier-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './supplier-form.component.html',
  styleUrls: ['./supplier-form.component.scss'],
})
export class SupplierFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private supplierService = inject(SupplierService);
  private notification = inject(NotificationService);
  private dialogRef = inject(MatDialogRef<SupplierFormComponent>);
  private data: DialogData = inject(MAT_DIALOG_DATA);

  loading = signal(false);
  isEditMode = signal(false);

  supplierForm: FormGroup = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    contactEmail: ['', [Validators.required, Validators.email]],
    contactPhone: ['', Validators.required],
    address: ['', Validators.required],
  });

  ngOnInit(): void {
    if (this.data.supplier) {
      this.isEditMode.set(true);
      this.supplierForm.patchValue(this.data.supplier);
    }
  }

  onSubmit(): void {
    if (this.supplierForm.invalid) {
      this.supplierForm.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    const formValue = this.supplierForm.value;

    if (this.isEditMode() && this.data.supplier) {
      this.supplierService.updateSupplier(this.data.supplier.id, formValue).subscribe({
        next: () => {
          this.notification.success('Supplier updated successfully');
          this.dialogRef.close(true);
        },
        error: () => this.loading.set(false),
      });
    } else {
      this.supplierService.createSupplier(formValue).subscribe({
        next: () => {
          this.notification.success('Supplier created successfully');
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
