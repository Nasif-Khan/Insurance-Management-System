import { Component, OnInit } from '@angular/core';
import { ClaimService } from '../../../services/claim.service';
import { FormsModule } from '@angular/forms';
import { NgClass, CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';


@Component({
  selector: 'app-single-claim',
  imports: [FormsModule, NgClass, CommonModule],
  templateUrl: './single-claim.html',
  styleUrl: './single-claim.css'
})
export class SingleClaim implements OnInit{
  claimId:number | null = null;
  claim: any;
  errorMsg: string = '';

  constructor(private claimService: ClaimService, private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.claimId = Number(this.route.snapshot.paramMap.get('id'));
    if(this.claimId){
      this.getClaimById(this.claimId);
    }
  }

  getClaimById(id: number) {
      this.claimService.getClaimById(id).subscribe({
      next: (claim) => {
        this.claim = claim;
      },
      error: (err) => {
        console.error(err);
        this.errorMsg = err.error;
      }
    });
  }

  getBadgeClass(status: string): string {
    return this.claimService.getStatusBadgeClass(status);
  }

  // getStatusBadgeClass(status: string): string {
  //   switch(status) {
  //     case 'FILED':
  //       return 'bg-secondary';   // gray
  //     case 'UNDER_REVIEW':
  //       return 'bg-warning';     // yellow
  //     case 'APPROVED':
  //       return 'bg-success';     // green
  //     case 'REJECTED':
  //       return 'bg-danger';      // red
  //     default:
  //       return 'bg-info';        // fallback blue
  //   }
  // }
}
