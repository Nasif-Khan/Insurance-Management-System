import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Policy } from '../models/policy';

@Injectable({
  providedIn: 'root'
})
export class PolicyService {
  
   private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('jwt'); // get token from localStorage
    return new HttpHeaders({ 'Authorization': `Bearer ${token}` });
  }

  baseUri = 'http://localhost:8085/policies'
  constructor(private http : HttpClient) { }

   getHealthCheck(){
    // return type is not JSON but string
    return this.http.get(`${this.baseUri}/health-check`, { responseType: 'text' });
  }

  //get all policies
  getAllPolicies() : Observable<Policy[]>{
     return this.http.get<Policy[]>(`${this.baseUri}`);
  }

  //get a policy by id
  getPolicyById(id : number) : Observable<Policy>{
    return this.http.get<Policy>(`${this.baseUri}/${id}`);
  }

buyPolicy(policyId: number | undefined, customerId: number | undefined): Observable<Policy> {
  return this.http.post<Policy>(
    `${this.baseUri}/${policyId}/buy/${customerId}`,
    null
  );
}




   updatePolicy(policyId: number, updatedPolicy: Policy): Observable<Policy> {
    return this.http.put<Policy>(`${this.baseUri}/${policyId}`, updatedPolicy);
  }

  createPolicy(newPolicy : Policy) : Observable<Policy> {
    return this.http.post<Policy>(`${this.baseUri}`,newPolicy);
  }

  deletePolicy(policyId : number){
    return this.http.delete<void>(`${this.baseUri}/${policyId}`);
  }

  getAssignedAgents(policyId : number){
    return this.http.get<any>(`${this.baseUri}/${policyId}/agents`,{ headers: this.getAuthHeaders() });
  }

  getPurchasedCustomers(policyId: number) {
    return this.http.get<any>(`${this.baseUri}/${policyId}/customers`);
  }

  getPolicyClaims(policyId: number) {
    return this.http.get<any>(`${this.baseUri}/${policyId}/claims`);
  }
}
