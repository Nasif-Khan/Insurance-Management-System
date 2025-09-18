import { Component } from '@angular/core';
import { PolicyService } from '../../../services/policy.service';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Policy } from '../../../models/policy';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-delete-policy',
  imports: [FormsModule, CommonModule, RouterLink],
  templateUrl: './delete-policy.html',
  styleUrl: './delete-policy.css'
})
export class DeletePolicy {
policyId!: number;
  policy!: Policy | null;
  errorMessage : string | null = null;
  successMessage: string | null = null;

  constructor(private policyService : PolicyService, private route : ActivatedRoute){}
  

  ngOnInit() : void{
    this.policyId = Number(this.route.snapshot.paramMap.get('id'));
    if(this.policyId){
      this.loadPolicy();
    }
  }
  loadPolicy() {
    if (!this.policyId) {
      this.errorMessage = 'Please enter a Policy ID';
      return;
    }

    this.policyService.getPolicyById(this.policyId).subscribe({
      next: (data: any) => {
        this.policy = data;
        this.errorMessage = null;
      },
      error: (err: any) => {
        console.error('Error fetching policy', err);
        this.errorMessage = 'Policy not found with ID ' + this.policyId;
      }
    });

  }

  onSubmit(form : NgForm) {
     if (!this.policyId) {
      this.errorMessage = 'Policy ID is required to update';
      return;
    }

    this.policyService.deletePolicy(this.policyId).subscribe({
      next: (data: any) => {
        console.log('Policy deleted successfully', data);
        this.successMessage = 'Policy deleted successfully!';
        this.policy = null;
        this.errorMessage = null;
      },
      error: (err: any) => {
        console.error('Error deleting the policy', err);
        this.errorMessage = err.error?.message || 'Failed to delete the policy. Please try again later.';
        this.successMessage = null;
      }
    });
    form.resetForm();
  }
  
   isLoggedIn(): boolean {
    return !!localStorage.getItem('jwt');
  }

  
}
