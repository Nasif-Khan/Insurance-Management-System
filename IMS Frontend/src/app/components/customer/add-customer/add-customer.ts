import { Component } from '@angular/core';
import { Customer } from '../../../models/customer';
import { CustomerService } from '../../../services/customer.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-add-customer',
  imports: [CommonModule, FormsModule],
  templateUrl: './add-customer.html',
  styleUrl: './add-customer.css'
})
export class AddCustomer {

  customer: Customer = {
      name: '',
      email: '',
      phone: '',
      address: ''
    };
  
    message: string = '';
    isError: boolean = false;

    constructor(private customerService: CustomerService) {}
  
    addCustomer(): void {
    this.customerService.addCustomer(this.customer).subscribe({
      next: (res) => {
        this.message = `Customer ${res.name} added successfully with ID ${res.customerId}`;
        this.isError = false;
        this.customer = { name: '', email: '', phone: '', address: '' }; // reset form
      },
      error: (err) => {
        this.message = 'Error: ' + (err.error || 'Failed to add customer');

        this.isError = true;
      }
    });
  }

}
