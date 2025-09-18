import { Component, OnInit } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { PolicyService } from '../../services/policy.service';
import { PolicyNavbar } from "./policy-navbar/policy-navbar";
import { NgxPaginationModule } from 'ngx-pagination';

@Component({
  selector: 'app-policy',
  imports: [RouterOutlet, PolicyNavbar,NgxPaginationModule],
  templateUrl: './policy.html',
  styleUrl: './policy.css'
})
export class Policy implements OnInit {
  constructor(private policyService: PolicyService) {}

  ngOnInit() {

    // Call the health check endpoint to check if service is up
    this.policyService.getHealthCheck().subscribe(response => {
      console.log('Health Check:', response);
    });
  }
}
