import { Component, OnInit } from '@angular/core';
import { FormGroup, FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AgentService } from '../../../services/agent.service';
import { PolicyService } from '../../../services/policy.service';
import { Agent } from '../../../models/agent';

@Component({
  selector: 'app-remove-agent-policy',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './remove-agent-policy.component.html',
  styleUrls: ['./remove-agent-policy.component.css']
})
export class RemoveAgentPolicyComponent implements OnInit {

  loggedInAgent: Agent | null = null;
  message: string | null = null;
  removeAgentPolicyForm: FormGroup;
  assignedPolicies: any[] = []; // policies assigned to logged-in agent

  constructor(
    private fb: FormBuilder,
    private policyService: PolicyService,
    private agentService: AgentService
  ) {
    this.removeAgentPolicyForm = this.fb.group({
      policyId: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadLoggedInAgent();
  }

  // Check login status
  isLoggedIn(): boolean {
    return !!localStorage.getItem('jwt');
  }

  // Load logged-in agent from JWT
  loadLoggedInAgent() {
    const token = localStorage.getItem('jwt');
    if (!token) return;

    const payload = JSON.parse(atob(token.split('.')[1]));
    const contactInfo = payload.sub; // assuming 'sub' stores contactInfo

    this.agentService.getAgentByContactInfo(contactInfo).subscribe({
      next: (agent) => {
        this.loggedInAgent = agent;
        this.loadAssignedPolicies(agent);
      },
      error: (err) => {
        this.message = 'Failed to load agent info';
        console.error(err);
      }
    });
  }

  // Load full policy objects for assigned policies
  loadAssignedPolicies(agent: Agent) {
    if (!agent.assignedPolicies || agent.assignedPolicies.length === 0) {
      this.assignedPolicies = [];
      return;
    }

    this.policyService.getAllPolicies().subscribe({
      next: (policies) => {
        this.assignedPolicies = policies.filter(p =>
          agent.assignedPolicies.includes(p.policyId)
        );
      },
      error: (err) => {
        console.error('Error fetching policies:', err);
        this.assignedPolicies = [];
      }
    });
  }

  // Remove selected policy from logged-in agent
  removeAgentPolicy() {
    if (!this.loggedInAgent) return;

    const policyId = this.removeAgentPolicyForm.value.policyId;

    this.agentService.removeAgentPolicy(this.loggedInAgent.agentId, policyId).subscribe({
      next: () => {
        this.message = 'Policy removed successfully!';
        // Reload assigned policies
        this.loadLoggedInAgent();
        this.removeAgentPolicyForm.reset();
      },
      error: (err) => {
        this.message = err.error?.error || 'Something went wrong';
        console.error('Error removing policy:', err);
        this.removeAgentPolicyForm.reset();
      }
    });
  }

  clearError() {
    this.message = null;
  }
}
