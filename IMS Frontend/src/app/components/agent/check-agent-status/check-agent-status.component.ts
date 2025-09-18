import { Component } from '@angular/core';
import { AgentService } from '../../../services/agent.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-check-agent-status',
  imports: [CommonModule],
  templateUrl: './check-agent-status.component.html',
  styleUrl: './check-agent-status.component.css'
})
export class CheckAgentStatusComponent {
  message:any;
  constructor(private agentService : AgentService ){
  }

  handlebtn(){
    this.agentService.check().subscribe({
      next:(data)=>{
        this.message = data;
        console.log("agent api working");
      },
      error:(err)=>{
        console.log("agent api not working",err);
      }
    })
  }

}
