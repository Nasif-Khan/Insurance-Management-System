import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AgentService } from '../../../services/agent.service';
import { CommonModule } from '@angular/common';
import { Agent } from '../../../models/agent';

@Component({
  selector: 'app-agent-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './agent-login.component.html',
  styleUrls: ['./agent-login.component.css']
})
export class AgentLoginComponent{
  agentForm: FormGroup;
  message: string | null = null;
  loggedInAgent: Agent | null = null; 
  lastLoggedOutAgent: Agent | null = null; 

  constructor(private fb: FormBuilder, private agentService: AgentService) {
    this.agentForm = fb.group({
      contactInfo: ['', [Validators.required, Validators.email]],
      password: ['',Validators.required]
    });
  }

  ngOnInit(): void {
    
     const token = localStorage.getItem('jwt');
    if (!token) return;

    const payload = JSON.parse(atob(token.split('.')[1]));
    const contactInfo = payload.sub;

    if (token && contactInfo) {
      // User already logged in → fetch details
      this.agentService.getAgentByContactInfo(contactInfo).subscribe({
        next: (agent: Agent) => {
          this.loggedInAgent = agent;
        },
        error: () => {
          this.message = "Failed to load agent details";
        }
      });
    }
  }

  loginAgent() {
    const contactInfo = this.agentForm.value.contactInfo;
    const password = this.agentForm.value.password;
    this.agentService.loginAgent(contactInfo,password).subscribe({
      next: (res: any) => {
        console.log("Login successful");
        localStorage.setItem('jwt', res.jwt);
        

        this.agentService.getAgentByContactInfo(contactInfo).subscribe({
          next: (agent: Agent) => {
            this.loggedInAgent = agent;
            this.message = "Login successful";
          },
          error: () => {
            this.message = "Failed to fetch agent details";
          }
        });
      },
      error: (error) => {
        console.log("Login failed", error);
        this.message = "Login failed";
      }
    });

    this.agentForm.reset();
  }

  logoutAgent() {
    localStorage.removeItem('jwt');
    // localStorage.removeItem('contactInfo');
    this.lastLoggedOutAgent = this.loggedInAgent; 
    this.loggedInAgent = null;
    this.message = "You have been logged out!";
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem('jwt');
  }

  clearError() {
    this.message = null;
  }
}
