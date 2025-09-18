import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AgentService } from '../../../services/agent.service';
import { PolicyService } from '../../../services/policy.service';

@Component({
  selector: 'app-assign-agent-policy',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './assign-agent-policy.component.html',
  styleUrls: ['./assign-agent-policy.component.css']
})
export class AssignAgentPolicyComponent implements OnInit {

  assignAgentPolicyForm: FormGroup;
  message: string = '';
  loggedInAgent: any;
  policies: any[] = [];

  constructor(
    private fb: FormBuilder,
    private agentService: AgentService,
    private policyService: PolicyService
  ) {
    this.assignAgentPolicyForm = this.fb.group({
      policyId: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadLoggedInAgent();
    this.getPolicies();
  }

  // Load logged-in agent from JWT
  loadLoggedInAgent() {
    const token = localStorage.getItem('jwt');
    if (!token) return;

    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const contactInfo = payload.sub; // assuming JWT 'sub' contains contactInfo

      this.agentService.getAgentByContactInfo(contactInfo).subscribe({
        next: (agent) => this.loggedInAgent = agent,
        error: (err) => this.message = 'Failed to load agent info'
      });

    } catch (error) {
      console.error('Error decoding JWT', error);
      this.message = 'Invalid login token';
    }
  }

  // Get all policies
  getPolicies() {
    this.policyService.getAllPolicies().subscribe({
      next: (data) => this.policies = data,
      error: (err) => console.error("Error fetching policies", err)
    });
  }

  // Assign selected policy to logged-in agent
  assignAgentPolicy() {
    if (!this.loggedInAgent) {
      this.message = "Agent not found";
      return;
    }

    const policyId = this.assignAgentPolicyForm.value.policyId;
    this.agentService.assignAgentPolicy(this.loggedInAgent.agentId, policyId).subscribe({
      next: () => {
        this.message = "Policy assigned successfully!";
        this.assignAgentPolicyForm.reset();
      },
      error: (err) => {
        this.message = err.error?.error || "Something went wrong";
        console.error("Error while assigning", err);
      }
    });
  }

  clearError() {
    this.message = '';
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem('jwt');
  }
}
