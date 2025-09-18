import { Component } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { AgentService } from '../../../services/agent.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-create-agent',
  imports: [CommonModule,ReactiveFormsModule],
  templateUrl: './create-agent.component.html',
  styleUrl: './create-agent.component.css'
})
export class CreateAgentComponent {

  agentForm:FormGroup;
  message:any;

  constructor(private fb: FormBuilder, private agentService : AgentService ){
    this.agentForm = fb.group({
                      name:['',Validators.required],
                      contactInfo:['',[Validators.required , Validators.email]]
                    });

    
  }


  addAgent(){
  
    this.agentService.addAgent(this.agentForm.value).subscribe({
      next:(data)=>{
        this.message = "agent added successfully";
        console.log("agent added successfully");
        console.log(data);
      },
      error:(error)=>{
        this.message = error.error?.error || "Something went wrong";
        console.log("agent not added");
        console.log(error);
      }
    });

    this.agentForm.reset();

  }

  clearError(){
    this.message=null;
  }

  isLoggedIn(): boolean {
      return !!localStorage.getItem('jwt'); // true if JWT exists
    }
}
