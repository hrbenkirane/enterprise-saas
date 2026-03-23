import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { SupplierService } from '../../../core/services/supplier.service';
import { NotificationService } from '../../../core/services/notification.service';
import { AuthService } from '../../../core/services/auth.service';
import { Supplier } from '../../../core/models/supplier.model';
import { SupplierFormComponent } from '../supplier-form/supplier-form.component';

@Component({
  selector: 'app-supplier-list',
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatCardModule,
    MatDialogModule,
    MatTooltipModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './supplier-list.component.html',
  styleUrls: ['./supplier-list.component.scss'],
})
export class SupplierListComponent implements OnInit {
  private supplierService = inject(SupplierService);
  private notification = inject(NotificationService);
  private dialog = inject(MatDialog);
  private authService = inject(AuthService);

  displayedColumns = ['name', 'contactEmail', 'contactPhone', 'address', 'actions'];
  suppliers = signal<Supplier[]>([]);
  loading = signal(true);
  isAdmin = this.authService.isAdmin;
  isViewer = this.authService.isViewer;

  ngOnInit(): void {
    this.loadSuppliers();
  }

  loadSuppliers(): void {
    this.loading.set(true);
    this.supplierService.getSuppliers().subscribe({
      next: (data) => {
        this.suppliers.set(data);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  openCreateDialog(): void {
    const dialogRef = this.dialog.open(SupplierFormComponent, {
      width: '600px',
      data: { supplier: null },
    });
    dialogRef.afterClosed().subscribe((result) => {
      if (result) this.loadSuppliers();
    });
  }

  openEditDialog(supplier: Supplier): void {
    const dialogRef = this.dialog.open(SupplierFormComponent, {
      width: '600px',
      data: { supplier },
    });
    dialogRef.afterClosed().subscribe((result) => {
      if (result) this.loadSuppliers();
    });
  }

  deleteSupplier(supplier: Supplier): void {
    if (confirm(`Are you sure you want to delete "${supplier.name}"?`)) {
      this.supplierService.deleteSupplier(supplier.id).subscribe({
        next: () => {
          this.notification.success('Supplier deleted successfully');
          this.loadSuppliers();
        },
      });
    }
  }
}
