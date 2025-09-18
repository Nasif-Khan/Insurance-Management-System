import { Component } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { PolicyService } from '../../../services/policy.service';

@Component({
  selector: 'app-purchased-customers',
  imports: [RouterLink],
  templateUrl: './purchased-customers.html',
  styleUrl: './purchased-customers.css'
})
export class PurchasedCustomers {
  customers : any;
  policyId !: number;

  constructor(private policyService : PolicyService, private route : ActivatedRoute){}

  ngOnInit() : void {
    this.policyId = Number(this.route.snapshot.paramMap.get('id'));
    this.getCustomers();
  }

  getCustomers(){
    this.policyService.getPurchasedCustomers(this.policyId).subscribe({
      next : (data: any) => {
        this.customers = data;
      },
      error : (err: any) => {
        console.log(err);
      }
    });
  }
}
