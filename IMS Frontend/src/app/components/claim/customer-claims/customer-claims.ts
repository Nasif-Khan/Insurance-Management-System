import { Component, OnInit } from '@angular/core';
import { ClaimService } from '../../../services/claim.service';
import { FormsModule } from '@angular/forms';
import { CommonModule, NgClass } from '@angular/common';
import { PolicyService } from '../../../services/policy.service';
import { CustomerService } from '../../../services/customer.service';
import { ActivatedRoute, Router } from '@angular/router';

@Component({
  selector: 'app-customer-claims',
  imports: [ FormsModule, NgClass, CommonModule],
  templateUrl: './customer-claims.html',
  styleUrl: './customer-claims.css'
})
export class CustomerClaims implements OnInit {
  customerId: number | null = null;
  customerClaims: any[] = [];
  errorMsg: string = '';
  isLoaded: boolean = false;
  customerName: string = '';

 
  constructor(private claimService: ClaimService, private customerService: CustomerService, private policyService: PolicyService, private router: Router, private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.customerId = Number(this.route.snapshot.paramMap.get('id'));
    if (this.customerId) {
      this.getCustomerClaims(this.customerId);
    }
  }

  getCustomerClaims(customerId: number) {
    this.claimService.getClaimsByCustomerId(customerId).subscribe(claims => {
      console.log('Customer Claims:', claims);
      this.customerClaims = claims;
      this.customerService.getCustomerById(customerId).subscribe(customer => {
        this.customerName = customer.name;
      })
      for(let claim of this.customerClaims){
        this.policyService.getPolicyById(claim.policyId).subscribe(policy => {
          claim.policyName = policy.policyName;
        })
      }
      if (claims.length !== 0) {
        this.isLoaded = true;
      }
    });
  }

  getBadgeClass(status: string): string {
    return this.claimService.getStatusBadgeClass(status);
  }

  gotoPolicy(policyId: number) {
    this.router.navigate(['/policies/get-policy', policyId]);
  }

}