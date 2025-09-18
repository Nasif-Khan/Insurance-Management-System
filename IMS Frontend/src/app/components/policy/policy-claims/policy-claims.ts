import { Component } from '@angular/core';
import { PolicyService } from '../../../services/policy.service';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-policy-claims',
  imports: [RouterLink,CommonModule],
  templateUrl: './policy-claims.html',
  styleUrl: './policy-claims.css'
})
export class PolicyClaims {
 claims : any;
  policyId !: number;

  constructor(private policyService : PolicyService, private route : ActivatedRoute, private router : Router){}

  ngOnInit() : void {
    this.policyId = Number(this.route.snapshot.paramMap.get('id'));
    this.getClaims();
  }

  getClaims(){
    this.policyService.getPolicyClaims(this.policyId).subscribe({
      next : (data: any) => {
        this.claims = data;
      },
      error : (err: any) => {
        console.log(err);
      }
    });
  }

  onUpdate(claimId : number){
    this.router.navigate(['/claims/update-claim',claimId]);
  }
}
