import { Component, OnInit } from '@angular/core';
import { Customer } from '../../../models/customer';
import { CustomerService } from '../../../services/customer.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-update-customer',
  imports: [FormsModule, CommonModule],
  templateUrl: './update-customer.html',
  styleUrl: './update-customer.css'
})
export class UpdateCustomer implements OnInit{

  updateCustomerId: number | null = null;
  updatedCustomer: Omit<Customer, 'customerId'> = { name: '', email: '', phone: '', address: '' };

  message: string = '';
  isError: boolean = false; 

  constructor(private customerService: CustomerService, private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.updateCustomerId = Number(this.route.snapshot.paramMap.get('id'));
    if(this.updateCustomerId){
      this.loadCustomerById();
    }
  }

  loadCustomerById(): void {
    if (!this.updateCustomerId) {
      this.showMessage('Enter Customer ID to load details', true);
      return;
    }

    this.customerService.getCustomerById(this.updateCustomerId).subscribe({
      next: (c) => {
        if (c) {
          this.updatedCustomer = {
            name: c.name,
            email: c.email,
            phone: c.phone,
            address: c.address
          };
          this.showMessage('Customer details loaded. You can now edit.', false);
        } else {
          this.showMessage('Customer not found!', true);
          this.resetForm();
        }
      },
      error: (err) => {
        if (err.status === 404) {
          this.showMessage('Customer not found!', true);
        } else {
          this.showMessage('Error loading customer details', true);
        }
        this.resetForm();
      }
    });
  }

  updateCustomerById(): void {
    if (!this.updateCustomerId) {
      this.showMessage('Enter Customer ID', true);
      return;
    }

    if (!this.updatedCustomer.name || !this.updatedCustomer.email || 
        !this.updatedCustomer.phone || !this.updatedCustomer.address) {
      this.showMessage('All fields are required', true);
      return;
    }

    this.customerService.updateCustomer(this.updateCustomerId, this.updatedCustomer)
      .subscribe({
        next: (c) => {
          this.showMessage('Customer updated successfully!', false);
          console.log('Customer updated', c);
          this.resetForm();  
        },
        error: (err) => {
          if (err.status === 404) {
            this.showMessage('Customer not found!', true);
            this.resetForm();
          } else if (err.status === 400) {
            this.showMessage('Bad request: ' + (err.error.message || ''), true);
          } else if (err.status === 500) {
            this.showMessage('Server error. Try again later.', true);
          } else {
            this.showMessage(err.error?.message || 'Error updating customer', true);
          }
        }
      });
  }

  private resetForm(): void {
    this.updateCustomerId = null;
    this.updatedCustomer = { name: '', email: '', phone: '', address: '' };
  }

  private showMessage(msg: string, isError: boolean) {
    this.message = msg;
    this.isError = isError;
  }
}
