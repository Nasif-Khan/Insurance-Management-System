import { Component, OnInit } from '@angular/core';
import { ClaimService } from '../../services/claim.service';
import { ClaimNavbar } from './claim-navbar/claim-navbar';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-claim',
  imports: [RouterOutlet, ClaimNavbar],
  templateUrl: './claim.html',
  styleUrl: './claim.css'
})
export class Claim implements OnInit {
  constructor(private claimService: ClaimService) {}

  ngOnInit() {

    // Call the health check endpoint to check if service is up
    this.claimService.getHealthCheck().subscribe(response => {
      console.log('Health Check:', response);
    });

    // this.claimService.getAllClaims().subscribe(claims => {
    //   console.log('All Claims:', claims);
    // });

    // this.claimService.getClaimById(1).subscribe(claim => {
    //   console.log('Claim:', claim);
    // });

    // this.claimService.getStatusById(1).subscribe(status => {
    //   console.log('Status:', status);
    // });

    // this.claimService.getClaimsByCustomerId(1).subscribe(claims => {
    //   console.log('Customer Claims:', claims);
    // });
  }
}
