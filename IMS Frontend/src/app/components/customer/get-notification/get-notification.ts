import { Component } from '@angular/core';
import { CustomerService } from '../../../services/customer.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-get-notification',
  imports: [FormsModule, CommonModule],
  templateUrl: './get-notification.html',
  styleUrl: './get-notification.css'
})
export class GetNotification {
  notifCustomerId: number | null = null;
  notifId: number | null = null;
  notifications: any[] | null = null;
  responseMessage: string | null = null;   // ✅ new field for messages

  constructor(private customerService: CustomerService) {}

  loadNotifications(): void {
    if (!this.notifCustomerId) {
      this.responseMessage = '⚠️ Enter Customer ID';
      return;
    }

    this.customerService.getNotifications(this.notifCustomerId)
      .subscribe({
        next: (data) => {
          this.notifications = data;
          if (data && data.length > 0) {
            this.responseMessage = `✅ Found ${data.length} notifications`;
          } else {
            this.responseMessage = 'ℹ️ No notifications found';
          }
        },
        error: (err) => {
          console.error('Error loading notifications', err);
          this.notifications = null;
          this.responseMessage = `❌ Error: ${err.error?.message || 'Unable to fetch notifications'}`;
        }
      });
  }
}
