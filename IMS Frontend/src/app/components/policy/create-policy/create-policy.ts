import { Component } from '@angular/core';
import { Policy } from '../../../models/policy';
import { PolicyService } from '../../../services/policy.service';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-create-policy',
  standalone: true,
  imports: [FormsModule, CommonModule, RouterLink],
  templateUrl: './create-policy.html',
  styleUrls: ['./create-policy.css']
})
export class CreatePolicy {

  policy: Policy = {
    policyName: '',
    coverageDetails: '',
    premiumAmount: 0,
    validityPeriod: 0
  };

  successMessage: string | null = null;
  errorMessage: string | null = null;
  newPolicy!: Policy;

  constructor(private policyService: PolicyService) { }

  // Handle form submission
  onSubmit(form: NgForm) {
    if (form.invalid) {
      this.errorMessage = "Please fill all required fields correctly.";
      this.successMessage = null;
      return;
    }

    this.policyService.createPolicy(this.policy).subscribe({
      next: (data) => {
        this.newPolicy = data;
        this.successMessage = "✅ Policy created successfully!";
        this.errorMessage = null;
        form.resetForm();
      },
      error: (err) => {
        this.errorMessage = err.error?.message || "❌ Failed to create Policy, try again.";
        this.successMessage = null;
      }
    });
  }

  // Field validation helper
  isInvalid(form: NgForm, fieldName: string): boolean {
    const field = form.controls[fieldName];
    return !!(field && field.invalid && (field.dirty || field.touched));
  }

   isLoggedIn(): boolean {
    return !!localStorage.getItem('jwt');
  }
}
