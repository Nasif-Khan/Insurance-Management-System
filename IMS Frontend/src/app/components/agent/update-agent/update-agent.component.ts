import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AgentService } from '../../../services/agent.service';
import { CommonModule } from '@angular/common';
import { Agent } from '../../../models/agent';

@Component({
  selector: 'app-update-agent',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './update-agent.component.html',
  styleUrls: ['./update-agent.component.css']
})
export class UpdateAgentComponent {
  loggedInAgent: Agent | null = null;
  message: string = '';

  constructor(private agentService: AgentService) {}

  ngOnInit(): void {
    this.loadLoggedInAgent();
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem('jwt');
  }

  loadLoggedInAgent() {
    const contactInfo = this.getLoggedInAgentContact();
    if (contactInfo) {
      this.agentService.getAgentByContactInfo(contactInfo).subscribe({
        next: agent => this.loggedInAgent = agent,
        error: () => this.message = 'Failed to load agent info'
      });
    }
  }

  getLoggedInAgentContact(): string | null {
    const token = localStorage.getItem('jwt');
    if (!token) return null;

    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.sub; // assuming JWT 'sub' contains email (contactInfo)
    } catch {
      return null;
    }
  }

  updateAgent() {
    if (!this.loggedInAgent) return;

    this.agentService.updateAgent(this.loggedInAgent).subscribe({
      next: () => {
        this.message = 'Agent details updated successfully! Please login again.';
        setTimeout(() => this.logout(), 3000);
      },
      error: () => this.message = 'Failed to update agent'
    });
  }

  Reset() {
    this.loadLoggedInAgent(); // reset form
  }

  logout() {
    localStorage.removeItem('jwt');
  }
}
