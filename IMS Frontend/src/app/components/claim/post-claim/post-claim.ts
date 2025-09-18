import { Component, OnInit } from '@angular/core';
import { ClaimService } from '../../../services/claim.service';
import { FormsModule, NgForm, ReactiveFormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Claim } from '../../../models/claim';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { CustomerService } from '../../../services/customer.service';
import { PolicyService } from '../../../services/policy.service';

@Component({
  selector: 'app-post-claim',
  imports: [ReactiveFormsModule, FormsModule, CommonModule],
  templateUrl: './post-claim.html',
  styleUrl: './post-claim.css'
})
export class PostClaim implements OnInit{
  claim = {
    customerId: 0 ,   // user will type a number
    policyId: 0 ,     // user will type a number
    claimAmount: 0 ,  // user will type a number
    description: ""    // user will type text
  };

  claimDto ={
    claimAmount: 0,
    description: ""
  }

  filedClaim:Claim = {
    claimId: 0,
    customerId: 0,
    policyId: 0,
    claimAmount: 0,
    description: '',
    status: ''
  }

  successMessage: string = '';
  errorMessage: string = '';
  claimId: number | null = null;

  pid: number = 0;
  cid: number = 0;
  pName: string = '';
  cName: string = '';

  constructor(private claimService: ClaimService, private customerService: CustomerService, private policyService: PolicyService, private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      this.pid = params['policyId'];
      this.cid = params['customerId'];
      this.claim.policyId = this.pid;
      this.claim.customerId = this.cid;
      
      console.log('Selected policyId:', this.pid);
      console.log('Selected customerId:', this.cid);
    });
  }

  fileClaim(claimForm: NgForm){
    console.log(this.claim);
    this.claimDto.claimAmount = this.claim.claimAmount;
    this.claimDto.description = this.claim.description;
    this.customerService.claimPolicy(this.claim.customerId, this.claim.policyId, this.claimDto).subscribe({
    // this.claimService.postClaim(this.claim).subscribe({
    next: (response) => {
      console.log('Claim filed successfully:', response);
      this.successMessage = 'Claim filed successfully!';
      this.claimId = response;

      // Can display the entire claim Model
      this.claimService.getClaimById(response).subscribe({
        next: (claim) => {
          this.filedClaim.claimId = claim.claimId;
          this.filedClaim.customerId = claim.customerId;
          this.filedClaim.policyId = claim.policyId;
          this.filedClaim.claimAmount = claim.claimAmount;
          this.filedClaim.description = claim.description;
          this.filedClaim.status = claim.status;

          this.policyService.getPolicyById(this.filedClaim.policyId).subscribe({
            next: (policy) => {
              this.pName = policy.policyName;
            }
          });
          this.customerService.getCustomerById(this.filedClaim.customerId).subscribe({
            next: (customer) => {
              this.cName = customer.name;
            }
          });
          console.log('Retrieved filed claim:', this.filedClaim);
        },
        error: (error) => {
          console.error('Error retrieving filed claim:', error);
        }
      });


      // Optionally reset the form
      this.claim = {
        customerId: 0,
        policyId: 0,
        claimAmount: 0,
        description: ''
      };
      // Optionally show a success message in UI
      this.errorMessage = '';
      claimForm.resetForm();  
    },
    error: (error: HttpErrorResponse) => {
      console.error('Error filing claim:', error);
      this.errorMessage = `Failed to file claim: ${error.error}`;
      this.successMessage = '';
    }
  });

  }

  // getBadgeClass(status: string): string {
  //   return this.claimService.getStatusBadgeClass(status);
  // }
}