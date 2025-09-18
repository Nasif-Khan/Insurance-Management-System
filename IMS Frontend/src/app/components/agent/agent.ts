import { Component } from '@angular/core';
import { AgentService } from '../../services/agent.service';
import { GetAgentComponent } from "./get-agent/get-agent.component";
import { CreateAgentComponent } from "./create-agent/create-agent.component";
import { DeleteAgentComponent } from "./delete-agent/delete-agent.component";
import { UpdateAgentComponent } from "./update-agent/update-agent.component";
import { AssignAgentPolicyComponent } from "./assign-agent-policy/assign-agent-policy.component";
import { RemoveAgentPolicyComponent } from "./remove-agent-policy/remove-agent-policy.component";

import { RouterLink, RouterOutlet } from '@angular/router';
import { AgentNavbarComponent } from "./agent-navbar/agent-navbar.component";


@Component({
  selector: 'app-agent',
  imports: [RouterOutlet, GetAgentComponent, CreateAgentComponent, DeleteAgentComponent, UpdateAgentComponent, AssignAgentPolicyComponent, RemoveAgentPolicyComponent,  AgentNavbarComponent],
  templateUrl: './agent.html',
  styleUrl: './agent.css',
})
export class AgentComponent {
  
  
}
