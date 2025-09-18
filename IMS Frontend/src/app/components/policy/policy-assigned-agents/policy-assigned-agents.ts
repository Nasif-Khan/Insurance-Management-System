import { Component } from '@angular/core';
import { PolicyService } from '../../../services/policy.service';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  selector: 'app-policy-assigned-agents',
  imports: [RouterLink],
  templateUrl: './policy-assigned-agents.html',
  styleUrl: './policy-assigned-agents.css'
})
export class PolicyAssignedAgents {
agents: any;
policyId !: number;
constructor(private policyService : PolicyService, private route : ActivatedRoute){}

ngOnInit() : void{
  this.policyId = Number(this.route.snapshot.paramMap.get('id'));
  this.getAssignedAgents();
}
  getAssignedAgents(){
    this.policyService.getAssignedAgents(this.policyId).subscribe({
      next : (data) => {
        this.agents = data;
      },
      error : (err) => {
        console.log(err);
      }
    });
  }
}
