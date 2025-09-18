import { Component, OnInit } from '@angular/core';
import { Policy } from '../../../models/policy';
import { PolicyService } from '../../../services/policy.service';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  selector: 'app-update-policy',
  standalone: true,
  imports: [FormsModule, CommonModule, RouterLink],
  templateUrl: './update-policy.html',
  styleUrls: ['./update-policy.css']
})
export class UpdatePolicy implements OnInit {

  policyId!: number;
  policy!: Policy;
  updatedPolicy!: Policy;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  constructor(private policyService: PolicyService, private route: ActivatedRoute) { }

  ngOnInit(): void {
    this.policyId = Number(this.route.snapshot.paramMap.get('id'));
    if (this.policyId) {
      this.loadPolicy();
    }
  }

  loadPolicy() {
    if (!this.policyId) {
      this.errorMessage = 'Please enter a Policy ID';
      return;
    }

    this.policyService.getPolicyById(this.policyId).subscribe({
      next: (data) => {
        this.policy = data;
        this.errorMessage = null;
      },
      error: (err) => {
        console.error('Error fetching policy', err);
        this.errorMessage = 'Policy not found with ID ' + this.policyId;
      }
    });
  }

  onSubmit(form: NgForm) {
    if (form.invalid) {
      this.errorMessage = '⚠️ Please fill all required fields correctly.';
      this.successMessage = null;
      return;
    }

    this.policyService.updatePolicy(this.policyId, this.policy).subscribe({
      next: (data) => {
        console.log('Policy updated successfully', data);
        this.updatedPolicy = data;
        this.successMessage = '✅ Policy updated successfully!';
        this.errorMessage = null;
        form.resetForm();
      },
      error: (err) => {
        console.error('Error updating policy', err);
        this.errorMessage = '❌ Failed to update policy. Please try again.';
        this.successMessage = null;
      }
    });
  }

  // helper function to show inline validation
  isInvalid(form: NgForm, fieldName: string): boolean {
    const field = form.controls[fieldName];
    return !!(field && field.invalid && (field.dirty || field.touched));
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem('jwt');
  }
}
