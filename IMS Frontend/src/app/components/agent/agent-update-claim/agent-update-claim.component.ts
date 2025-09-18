import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AgentService } from '../../../services/agent.service';
import { PolicyService } from '../../../services/policy.service';
import { ClaimService } from '../../../services/claim.service';
import { Router } from '@angular/router';
import { Agent } from '../../../models/agent';

@Component({
  selector: 'app-agent-update-claim',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './agent-update-claim.component.html',
  styleUrls: ['./agent-update-claim.component.css']
})
export class AgentUpdateClaimComponent implements OnInit {

  loggedInAgent: any;
  message: string = '';
  selectedAgentPolicies: any[] = [];

  constructor(
    private agentService: AgentService,
    private policyService: PolicyService,
    private claimService: ClaimService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadLoggedInAgent();
  }

  // Check if agent is logged in
  isLoggedIn(): boolean {
    return !!localStorage.getItem('jwt');
  }

  // Load agent info from JWT
  loadLoggedInAgent() {
    const token = localStorage.getItem('jwt');
    if (!token) {
      this.message = 'Please login!';
      return;
    }

    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const contactInfo = payload.sub; // assuming 'sub' stores contactInfo

      this.agentService.getAgentByContactInfo(contactInfo).subscribe({
        next: (agent) => {
          this.loggedInAgent = agent;
          this.loadAgentPolicies(agent);
        },
        error: (err) => {
          console.error(err);
          this.message = 'Failed to load agent info';
        }
      });
    } catch (e) {
      console.error(e);
      this.message = 'Invalid token';
    }
  }

  // Load assigned policies with their claims
  loadAgentPolicies(agent: Agent) {
    this.selectedAgentPolicies = [];

    if (!agent.assignedPolicies || agent.assignedPolicies.length === 0) {
      this.message = 'No assigned policies found';
      return;
    }

    agent.assignedPolicies.forEach((policyId: number) => {
      this.policyService.getPolicyById(policyId).subscribe({
        next: (policy: any) => {
          this.policyService.getPolicyClaims(policyId).subscribe({
            next: (claims: any[]) => {
              policy.claims = claims || [];
              this.selectedAgentPolicies.push(policy);
            },
            error: () => {
              policy.claims = [];
              this.selectedAgentPolicies.push(policy);
            }
          });
        },
        error: (err) => console.error('Error fetching policy:', err)
      });
    });
  }

  // Navigate to update claim page
  updateClaim(claimId: number) {
    if (!this.loggedInAgent) return;

    this.router.navigate(['/claims/update-claim'], {
      queryParams: {
        agentId: this.loggedInAgent.agentId,
        claimId: claimId
      }
    });
  }

  // Reset the policies list and message
  Reset() {
    this.message = '';
    if (this.loggedInAgent) {
      this.loadAgentPolicies(this.loggedInAgent);
    }
  }
}
