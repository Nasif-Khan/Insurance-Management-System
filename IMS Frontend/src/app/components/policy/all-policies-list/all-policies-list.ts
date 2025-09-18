import { Component, OnInit } from '@angular/core';
import { PolicyService } from '../../../services/policy.service';
import { Policy } from '../../../models/policy';
import { Router, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { NgxPaginationModule } from 'ngx-pagination';


@Component({
  selector: 'app-all-polices-list',
  imports: [CommonModule,RouterModule,NgxPaginationModule],
  templateUrl: './all-polices-list.html',
  styleUrl: './all-policies-list.css'
})
export class AllPoliciesList implements OnInit{


  policies : Policy[] = [];
  currentPage: number = 1;
  itemsPerPage: number = 5;

  constructor(private policyService : PolicyService, private router : Router) {}
  
  ngOnInit() : void{
        this.getAllPolicies();
  }

  getAllPolicies() : void{
    this.policyService.getAllPolicies().subscribe({
      next: (data) => this.policies = data,
      error : (err) => console.log(err) 
    });
  }

  editPolicy(policyId: number | undefined) {
    console.log(policyId);
    this.router.navigate(['/policies/update-policy', policyId]);
  }

  deletePolicy(policyId: number|undefined) {
console.log(policyId);
this.router.navigate(['/policies/delete-policy', policyId]);
}

viewPolicy(policyId: number|undefined){
  this.router.navigate(['/policies/get-policy',policyId]);
}


  
}
