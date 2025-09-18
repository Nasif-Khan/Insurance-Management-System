import { Component, OnInit } from '@angular/core';
import { AgentService } from '../../../services/agent.service';
import { PolicyService } from '../../../services/policy.service';
import { CommonModule } from '@angular/common';
import { NgxPaginationModule } from 'ngx-pagination';

@Component({
  selector: 'app-get-agent',
  standalone: true,
  imports: [CommonModule, NgxPaginationModule],
  templateUrl: './get-agent.component.html',
  styleUrls: ['./get-agent.component.css']
})
export class GetAgentComponent implements OnInit {

  agents: any[] = [];
  policies: any[] = [];
  p: number = 1; // current page for pagination
  itemsPerPage: number = 3; // number of agents per page

  constructor(private agentService: AgentService, private policyService: PolicyService) {}

  ngOnInit(): void {
    this.getAllPolicies();
  }

  // Fetch all policies
  getAllPolicies() {
    this.policyService.getAllPolicies().subscribe({
      next: (data: any[]) => {
        this.policies = data;
        console.log("All policies retrieved", data);
        this.getAllAgents();
      },
      error: (error) => {
        console.error("Error retrieving policies", error);
      }
    });
  }

  // Fetch all agents and map policy IDs to names
  getAllAgents() {
    this.agentService.getAllAgents().subscribe({
      next: (data: any[]) => {
        // Map assignedPolicies from IDs to full policy objects
        this.agents = data.map(agent => {
          const assignedPolicies = agent.assignedPolicies.map((policyId: number) => {
            return this.policies.find(p => p.policyId === policyId) || { policyId, policyName: 'Unknown' };
          });
          return { ...agent, assignedPolicies };
        });
        console.log("All agents retrieved", this.agents);
      },
      error: (error) => {
        console.error("Error retrieving agents", error);
      }
    });
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem('jwt'); // true if JWT exists
  }
}
