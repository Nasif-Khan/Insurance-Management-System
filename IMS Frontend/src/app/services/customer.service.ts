import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Customer } from '../models/customer';
import { environment } from '../../environment/environment';

@Injectable({
  providedIn: 'root'
})
export class CustomerService {
  private baseUrl = `${environment.customer}`;

  constructor(private http: HttpClient) {}

  getAllCustomers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(this.baseUrl);
  }

  addCustomer(customer: Customer): Observable<Customer> {
    return this.http.post<Customer>(this.baseUrl, customer);
  }

  deleteCustomer(customerId: number): Observable<string> {
  return this.http.delete(`${this.baseUrl}/${customerId}`, {
    responseType: 'text'
  }) as Observable<string>;
}

  updateCustomer(customerId: number, customer: Omit<Customer, 'customerId'>): Observable<Customer> {
    return this.http.put<Customer>(`${this.baseUrl}/${customerId}`, customer);
  }

  getCustomerById(customerId: number): Observable<Customer> {
    return this.http.get<Customer>(`${this.baseUrl}/${customerId}`);
  }

  buyPolicy(customerId: number, policyId: number): Observable<Customer> {
    return this.http.post<Customer>(`${this.baseUrl}/${customerId}/policies/${policyId}`, {});
  }

  getCustomerPolicies(customerId: number): Observable<number[]> {
    return this.http.get<number[]>(`${this.baseUrl}/${customerId}/policies-ids`);
  }

  claimPolicy(customerId: number, policyId: number, claim: any): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/${customerId}/claims/${policyId}`, claim);
  }

  getNotifications(customerId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/get-all-notifications/${customerId}`);
  }

}
