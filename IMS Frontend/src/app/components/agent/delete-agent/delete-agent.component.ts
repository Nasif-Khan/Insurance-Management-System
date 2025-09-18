import { Component, OnInit } from '@angular/core';
import { AgentService } from '../../../services/agent.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Agent } from '../../../models/agent';

@Component({
  selector: 'app-delete-agent',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './delete-agent.component.html',
  styleUrls: ['./delete-agent.component.css']
})
export class DeleteAgentComponent implements OnInit {
  loggedInAgent: any;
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
        next: (agent) => this.loggedInAgent = agent,
        error: (err) => this.message = 'Failed to load agent info'
      });
    }
  }

  getLoggedInAgentContact(): string | null {
    // Assuming JWT payload contains contactInfo
    const token = localStorage.getItem('jwt');
    if (!token) return null;

    const payload = JSON.parse(atob(token.split('.')[1]));
    return payload.sub; // or whatever field stores contactInfo
  }

  deleteLoggedInAgent() {
    if (!this.loggedInAgent) return;

    if (confirm('Are you sure you want to delete your account?')) {
      this.agentService.deleteAgent(this.loggedInAgent.agentId).subscribe({
        next: (res) => {
          localStorage.removeItem('jwt');
          this.loggedInAgent = null;
          this.message = 'Your account has been deleted';
        },
        error: (err) => this.message = 'Failed to delete account'
      });
    }
  }
}
