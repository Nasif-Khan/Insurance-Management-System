import { Injectable, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Notification } from '../models/notification';
import { environment } from '../../environment/environment';
 
@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private baseUrl = `${environment.notification}`;
 
  constructor(private http: HttpClient) {}

  getHealthCheck(){
    // return type is not JSON but string
    return this.http.get(`${this.baseUrl}/health-check`, { responseType: 'text' });
  }

  getCustomerNotificationById(customerId: number) {
    return this.http.get<Notification[]>(`${this.baseUrl}/customer/${customerId}`);
  }

  getAllNotifications(){
    return this.http.get<Notification[]>(`${this.baseUrl}/get-all`);
  }
}
