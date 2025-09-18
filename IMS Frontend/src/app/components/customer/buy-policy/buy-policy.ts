import { Component, OnInit } from '@angular/core';
import { PolicyService } from '../../../services/policy.service';
import { CustomerService } from '../../../services/customer.service';
import { Policy } from '../../../models/policy';
import { Customer } from '../../../models/customer';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-buy-policy',
  imports: [FormsModule, CommonModule, RouterLink],
  templateUrl: './buy-policy.html',
  styleUrl: './buy-policy.css'
})
export class BuyPolicy implements OnInit {

  policyId: number | undefined;
  customerId: number | undefined;

  policies: Policy[] = [];
  customers: Customer[] = [];

  purchasedPolicy?: Policy;
  errorMessage: string | null = null;

  constructor(
    private policyService: PolicyService,
    private customerService: CustomerService
  ) {}

  ngOnInit(): void {
    this.loadPolicies();
    this.loadCustomers();
  }

  loadPolicies() {
    this.policyService.getAllPolicies().subscribe({
      next: (data) => this.policies = data,
      error: () => this.errorMessage = 'Failed to load policies.'
    });
  }

  loadCustomers() {
    this.customerService.getAllCustomers().subscribe({
      next: (data) => this.customers = data,
      error: () => this.errorMessage = 'Failed to load customers.'
    });
  }

  buyPolicy() {
    if (!this.policyId || !this.customerId) {
      this.errorMessage = "Please select both Policy and Customer.";
      return;
    }

    this.policyService.buyPolicy(this.policyId, this.customerId).subscribe({
      next: (data) => {
        this.purchasedPolicy = data;
        this.errorMessage = null;
      },
      error: () => {
        this.errorMessage = "Failed to purchase the policy. Try Again!!";
        this.purchasedPolicy = undefined;
      }
    });
  }
}
