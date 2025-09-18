import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-customer-navbar',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './customer-navbar.html',
  styleUrl: './customer-navbar.css'
})
export class CustomerNavbar {

}
