import { Injectable, signal } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';

export interface NotificationMessage {
  message: string;
  type: 'success' | 'error' | 'info' | 'warning';
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private lastNotification = signal<NotificationMessage | null>(null);
  readonly notification = this.lastNotification.asReadonly();

  constructor(private snackBar: MatSnackBar) {}

  success(message: string): void {
    this.show(message, 'success');
  }

  error(message: string): void {
    this.show(message, 'error');
  }

  info(message: string): void {
    this.show(message, 'info');
  }

  warning(message: string): void {
    this.show(message, 'warning');
  }

  private show(message: string, type: NotificationMessage['type']): void {
    this.lastNotification.set({ message, type });
    this.snackBar.open(message, 'Close', {
      duration: type === 'error' ? 6000 : 3000,
      horizontalPosition: 'end',
      verticalPosition: 'top',
      panelClass: [`snackbar-${type}`],
    });
  }
}
