import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CategoryService } from '../../../core/services/category.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Category } from '../../../core/models/category.model';

interface DialogData {
  category: Category | null;
}

@Component({
  selector: 'app-category-form',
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
  templateUrl: './category-form.component.html',
  styleUrls: ['./category-form.component.scss'],
})
export class CategoryFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private categoryService = inject(CategoryService);
  private notification = inject(NotificationService);
  private dialogRef = inject(MatDialogRef<CategoryFormComponent>);
  private data: DialogData = inject(MAT_DIALOG_DATA);

  loading = signal(false);
  isEditMode = signal(false);

  categoryForm: FormGroup = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    description: ['', Validators.required],
  });

  ngOnInit(): void {
    if (this.data.category) {
      this.isEditMode.set(true);
      this.categoryForm.patchValue(this.data.category);
    }
  }

  onSubmit(): void {
    if (this.categoryForm.invalid) {
      this.categoryForm.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    const formValue = this.categoryForm.value;

    if (this.isEditMode() && this.data.category) {
      this.categoryService.updateCategory(this.data.category.id, formValue).subscribe({
        next: () => {
          this.notification.success('Category updated successfully');
          this.dialogRef.close(true);
        },
        error: () => this.loading.set(false),
      });
    } else {
      this.categoryService.createCategory(formValue).subscribe({
        next: () => {
          this.notification.success('Category created successfully');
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
