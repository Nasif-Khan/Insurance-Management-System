import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Claim } from '../models/claim';
import { environment } from '../../environment/environment';
import { ClaimDTO } from '../models/claimDTO';
 
@Injectable({
  providedIn: 'root'
})
export class ClaimService {
  private baseUrl = `${environment.claims}`;
 
  constructor(private http: HttpClient) {}

  getHealthCheck(){
    // return type is not JSON but string
    return this.http.get(`${this.baseUrl}/health-check`, { responseType: 'text' });
  }

  getAllClaims(){
    return this.http.get<Claim[]>(`${this.baseUrl}/get-all`);
  }

  getClaimById(id: number){
    return this.http.get<Claim>(`${this.baseUrl}/get-claim/${id}`);
  }

  getStatusById(id: number){
    return this.http.get(`${this.baseUrl}/get-status/${id}`, { responseType: 'text' });
  }

  getClaimsByCustomerId(customerId: number): Observable<Claim[]> {
    return this.http.get<Claim[]>(`${this.baseUrl}/customer/${customerId}`);
  }

  postClaim(claim: ClaimDTO): Observable<any> {
    const claimObj = {
      claimAmount: claim.claimAmount,
      description: claim.description
    };
    // this endpoint is directly from claim service, for testing persistence
    // need to change to api gateway route later
    return this.http.post<any>(`${this.baseUrl}/${claim.customerId}/${claim.policyId}`, claimObj);
  }

  updateClaimStatus(claimId: number, status: string): Observable<any> {
    // this endpoint is directly from claim service, for testing persistence
    // need to change to api gateway route later
    return this.http.patch(`${this.baseUrl}/update-claim-status/${claimId}?status=${status}`, {});
    // return this.http.patch(`${this.baseUrl}/update-claim-status/${agentId}/${claimId}?status=${status}`, {});
  }

  getStatusBadgeClass(status: string): string {
    switch(status) {
      case 'FILED':
        return 'bg-secondary';   // gray
      case 'UNDER_REVIEW':
        return 'bg-warning';     // yellow
      case 'APPROVED':
        return 'bg-success';     // green
      case 'REJECTED':
        return 'bg-danger';      // red
      default:
        return 'bg-info';        // fallback blue
    }
  }
}