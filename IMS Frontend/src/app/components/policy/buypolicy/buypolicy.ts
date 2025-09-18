import { Component, OnInit } from '@angular/core';
import { PolicyService } from '../../../services/policy.service';
import { CustomerService } from '../../../services/customer.service';
import { Policy } from '../../../models/policy';
import { Customer } from '../../../models/customer';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  selector: 'app-buypolicy',
  imports: [FormsModule, CommonModule, RouterLink],
  templateUrl: './buypolicy.html',
  styleUrl: './buypolicy.css'
})
export class Buypolicy implements OnInit {

  policyId: number | undefined;
  customerId: number | undefined;

  policies: Policy[] = [];
  customers: Customer[] = [];

  purchasedPolicy?: Policy;
  errorMessage: string | null = null;

  cust: Customer | null = null;

  constructor(
    private policyService: PolicyService,
    private customerService: CustomerService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.loadPolicies();
    this.loadCustomers();

    this.customerId = Number(this.route.snapshot.paramMap.get('customerId'));
    if (this.customerId) {
      this.customerService.getCustomerById(this.customerId).subscribe({
        next: (data) => this.cust = data,
        error: () => this.errorMessage = 'Failed to load customer details.'
      });
    }

   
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

  buyPolicy(form : NgForm) {
  console.log("Buying policy:", this.policyId, this.customerId);
  this.policyService.buyPolicy(this.policyId, this.customerId).subscribe({
    next: (data) => {
      this.purchasedPolicy = data;
      this.errorMessage = null;

      form.resetForm();
    },
    error: (err) => {
      console.error("Error from API:", err);
      this.errorMessage = err.error?.message || "Something went wrong!!";
      this.purchasedPolicy = undefined;
    }
  });
}

}
