import { Component, OnInit } from '@angular/core';
import { CustomerService } from '../../../services/customer.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Customer } from '../../../models/customer';
import { Router } from '@angular/router';

@Component({
  selector: 'app-get-all-customers',
  imports: [CommonModule, FormsModule],
  templateUrl: './get-all-customers.component.html',
  styleUrls: ['./get-all-customers.component.css']
})
export class GetAllCustomers implements OnInit{

  customers: Customer[] | null = null;
  responseMessage: string | null = null;
  isError: boolean = false;   

  constructor(private customerService: CustomerService, private router: Router) {}

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.customerService.getAllCustomers().subscribe({
      next: (data) => {
        this.customers = data;
        this.responseMessage = '✅ Customers fetched successfully!';
        this.isError = false;
        console.log('Customers received:', data);
        console.table(data);
      },
      error: (err) => {
        this.customers = null;
        this.responseMessage = '❌ Failed to fetch customers. Please try again.';
        this.isError = true;
        console.error('Error fetching customers', err);
      }
    });
  }

  goToCustomer(customerId: number | undefined) {
    if (customerId !== undefined) {
      this.router.navigate(['/customers/get-customer-by-id', customerId]);
    }
  }


}
