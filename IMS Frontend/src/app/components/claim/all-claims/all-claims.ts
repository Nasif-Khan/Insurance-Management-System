import { Component, OnInit } from '@angular/core';
import { ClaimService } from '../../../services/claim.service';
import { PolicyService } from '../../../services/policy.service';
import { Claim } from '../claim';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { CustomerService } from '../../../services/customer.service';
import { NgxPaginationModule } from 'ngx-pagination';

@Component({
  selector: 'app-all-claims',
  imports: [CommonModule, RouterModule, NgxPaginationModule],
  templateUrl: './all-claims.html',
  styleUrl: './all-claims.css'
})
export class AllClaims implements OnInit{
  claims: any[] = [];
  errorMessage: string | null = null;

  // For pagination
  page: number = 1;   // current page
  pageSize: number = 10;  // number of records per page

  constructor(private claimService: ClaimService, private policyService: PolicyService, private customerService: CustomerService, private router: Router) {}

  ngOnInit(): void {
    this.getAllClaims();
  }

  getAllClaims() {
  this.claimService.getAllClaims().subscribe({
    next: (claims) => {
      this.claims = claims;
    },
    error: (err) => {
      console.error('Error fetching claims:', err);
      this.errorMessage = `Failed to load claims: ${err.error}`;
    },
    complete: () => {
      console.log('Request completed');
    }
  });
}

// Handle Customer button
  viewCustomer(customerId: number) {
    this.customerService.getCustomerById(customerId).subscribe({
      next: () => this.router.navigate(['/customers/get-customer-by-id', customerId]),
      error: () => {
        this.errorMessage = `Customer with ID ${customerId} has been deleted or does not exist.`;
        alert(this.errorMessage);
      }
    });
  }

  // Handle Policy button
  viewPolicy(policyId: number) {
    this.policyService.getPolicyById(policyId).subscribe({
      next: () => this.router.navigate(['/policies/get-policy', policyId]),
      error: () => {
        this.errorMessage = `Policy with ID ${policyId} has been deleted or does not exist.`;
        alert(this.errorMessage);
      }
    });
  }

  gotoClaim(claimId: number) {
    this.router.navigate(['/claims/track-claim', claimId]);
  }

}
