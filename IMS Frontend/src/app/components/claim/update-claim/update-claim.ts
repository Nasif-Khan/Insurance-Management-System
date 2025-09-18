import { Component, OnInit } from '@angular/core';
import { ClaimService } from '../../../services/claim.service';
import { FormsModule, ReactiveFormsModule, NgForm } from '@angular/forms';
import { Claim } from '../../../models/claim';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { AgentService } from '../../../services/agent.service';
import { CustomerService } from '../../../services/customer.service';
import { PolicyService } from '../../../services/policy.service';
@Component({
  selector: 'app-update-claim',
  imports: [ReactiveFormsModule, FormsModule, CommonModule],
  templateUrl: './update-claim.html',
  styleUrl: './update-claim.css'
})
export class UpdateClaim  implements OnInit{

  updateClaim: any = {
    claimId: null,
    agentId: null,
    status: ''
  };

  // updateAgentClaim: any = {
  //   agentId: null,
  //   claimId: null,
  //   status: ''
  // };

  claimDetails: Claim | null = null; // store fetched claim

  successMessage: string = '';
  errorMessage: string = '';

  isSubmitted: boolean = false;
  isButtonDisabled = false;

  policyName: string = '';
  customerName: string = '';

  constructor(private claimService: ClaimService, 
    private agentService: AgentService, 
    private customerService: CustomerService,
    private policyService: PolicyService,
    private route : ActivatedRoute) {}

  ngOnInit(): void {
   
    // Initialization logic 
    this.route.queryParams.subscribe(params => {
      if (params['agentId']) {
        this.updateClaim.agentId = +params['agentId'];
        console.log(this.updateClaim.agentId);
      }
      if (params['claimId']) {
        this.updateClaim.claimId = +params['claimId'];
        console.log(this.updateClaim.claimId);
      }  
    });

  }

  updateClaimStatus(form: NgForm) {
    this.agentService.updateClaimStatus(this.updateClaim.agentId, this.updateClaim.claimId, this.updateClaim.status).subscribe({
    // this.claimService.updateClaimStatus(this.updateClaim.claimId, this.updateClaim.status).subscribe({
      next: (response) => {
        this.successMessage = `Claim Status updated to ${this.updateClaim.status} successfully!`;
        this.errorMessage = '';
        console.log(response);
        console.log(this.successMessage);
        this.getClaim(this.updateClaim.claimId); // refresh claim details card with new status
        console.log(form)
        this.claimDetails=null;
        form.resetForm(); // reset the form after successful update
        this.updateClaim.status = '';
        this.isSubmitted = false;
        this.isButtonDisabled = true;

      },
      error: (err) => {
        console.error(err);
        this.errorMessage = `Failed to update claim status ${err.error}`;
        this.successMessage = '';
      }
    });
  }

  getClaim(claimId: number) {
    this.claimService.getClaimById(claimId).subscribe({
      next: (response) => {
        this.policyService.getPolicyById(response.policyId).subscribe({
          next: (policy) => {
            this.policyName = policy.policyName;
          }
        });
        this.customerService.getCustomerById(response.customerId).subscribe({
          next: (customer) => {
            this.customerName = customer.name;
          }
        });
        this.updateClaim.status = response.status;
        this.claimDetails = response;
        this.isSubmitted = true;
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = err.error;
        this.claimDetails = null;
      }
    });
  }

  getBadgeClass(status: string): string {
    return this.claimService.getStatusBadgeClass(status);
  }

    isLoggedIn(): boolean {
    return !!localStorage.getItem('jwt');
  }
}
