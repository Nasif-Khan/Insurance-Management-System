import { Component, OnInit } from '@angular/core';
import { NotificationService } from '../../services/notification.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { NgxPaginationModule } from 'ngx-pagination';


@Component({
  selector: 'app-notification',
  imports: [CommonModule, FormsModule, NgxPaginationModule],
  templateUrl: './notification.html',
  styleUrl: './notification.css'
})
export class Notification implements OnInit{
  customerId: number | null = null;
  notifications: any[] = [];
  allNotifs: any[] = [];

  // Pagination
  page: number = 1;   // current page
  pageSize: number = 15;  // number of records per page

  constructor(private notificationService: NotificationService, private route: ActivatedRoute) { }

  ngOnInit(): void {
    // Initialization logic here
    this.customerId = Number(this.route.snapshot.paramMap.get('id'));
    if(this.customerId){
      this.getCustomerNotification(this.customerId);
    }
    this.notificationService.getHealthCheck().subscribe(response => {
      console.log('Health Check Response:', response);
    });
  }

  getCustomerNotification(customerId: number) {
    this.notificationService.getCustomerNotificationById(customerId).subscribe(notifications => {
      this.notifications = notifications;
    });
  }
}
