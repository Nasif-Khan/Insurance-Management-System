import { Component,OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { GetAllCustomers } from "./get-all-customers/get-all-customers.component";
import { AddCustomer } from "./add-customer/add-customer";
import { DeleteCustomer } from "./delete-customer/delete-customer";
import { UpdateCustomer } from "./update-customer/update-customer";
import { BuyPolicy } from "./buy-policy/buy-policy";
import { FileClaim } from "./file-claim/file-claim";
import { GetNotification } from "./get-notification/get-notification";
import { RouterModule } from '@angular/router';
import { CustomerNavbar } from './customer-navbar/customer-navbar';

@Component({
  selector: 'app-customer',
  imports: [CustomerNavbar ,RouterModule, CommonModule, FormsModule, GetAllCustomers, AddCustomer, DeleteCustomer, UpdateCustomer, BuyPolicy, FileClaim, GetNotification],
  templateUrl: './customer.html',
  styleUrl: './customer.css'
})
export class CustomerComponent {

}
