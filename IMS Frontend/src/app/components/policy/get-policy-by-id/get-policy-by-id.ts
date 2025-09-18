import { Component } from '@angular/core';
import { Policy } from '../../../models/policy';
import { PolicyService } from '../../../services/policy.service';
import { FormsModule } from '@angular/forms';
import { JsonPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  selector: 'app-get-policy-by-id',
  imports: [FormsModule,RouterLink],
  templateUrl: './get-policy-by-id.html',
  styleUrl: './get-policy-by-id.css'
})
export class GetPolicyById {
  policy?: Policy;
  policyId: any;
  errorMessage: string | null = null;

  constructor(private policyService : PolicyService, private route : ActivatedRoute) {}

  ngOnInit() : void{
    this.policyId = Number(this.route.snapshot.paramMap.get('id'));
    if(this.policyId){
      this.getPolicy();
    }
  }
  
  getPolicy() {
    this.errorMessage = null;
    this.policy = undefined;
    this.policyService.getPolicyById(this.policyId).subscribe({
      next: (data) => {
        if (data) {
          this.policy = data;
        } else {
          this.errorMessage = 'Policy not found.';
        }
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = 'Policy not found or server error!';
      }
    });
  }
}
