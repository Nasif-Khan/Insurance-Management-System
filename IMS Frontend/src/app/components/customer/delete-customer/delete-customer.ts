import { Component, OnInit } from '@angular/core';
import { CustomerService } from '../../../services/customer.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-delete-customer',
  imports: [FormsModule, CommonModule],
  templateUrl: './delete-customer.html',
  styleUrl: './delete-customer.css'
})
export class DeleteCustomer implements OnInit {

  deleteId: number | null = null;
  message: string = '';
  isError: boolean = false;
  customerDetails: any = null;

  ngOnInit(): void {
    this.deleteId = Number(this.route.snapshot.paramMap.get('id'));
    if(this.deleteId){
      this.loadCustomerById();
    }
  }

  constructor(private customerService: CustomerService, private route: ActivatedRoute) {}

   deleteCustomerById(): void {
  if (!this.deleteId) {
    this.showMessage('❌ Please enter a valid customer ID', true);
    return;
  }

  if (!this.customerDetails) {
    this.showMessage('Please load customer details first.', true);
    return;
  }

  if (!confirm(`Are you sure you want to delete customer: ${this.customerDetails.name}?`)) {
    return;
  }

  this.customerService.deleteCustomer(this.deleteId).subscribe({
    next: (msg: string) => {
      this.showMessage('✅ Customer deleted successfully!', false);
      this.customerDetails = null; // clear details
      this.deleteId = null;        // reset input
    },
    error: (err) => {
      this.showMessage(err.error || 'Delete failed. Please try again.', true);
    }
  });
}



  loadCustomerById(): void {
  if (!this.deleteId) {
    this.showMessage('Please enter a valid Customer ID', true);
    return;
  }

  this.customerService.getCustomerById(this.deleteId).subscribe({
    next: (c) => {
      if (c) {
        this.customerDetails = c;
        this.showMessage('Customer details loaded. You can delete now.', false);
      } else {
        this.showMessage('Customer not found!', true);
        this.customerDetails = null;
      }
    },
    error: (err) => {
      if (err.status === 404) {
        this.showMessage('Customer not found!', true);
      } else {
        this.showMessage('Error loading customer details', true);
      }
      this.customerDetails = null;
    }
  });
  }

   private showMessage(msg: string, isError: boolean) {
    this.message = msg;
    this.isError = isError;
  }


}
