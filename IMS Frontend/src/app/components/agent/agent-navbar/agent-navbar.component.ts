import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { RouterLink, RouterModule, RouterOutlet } from '@angular/router';


@Component({
  selector: 'app-agent-navbar',
  imports: [RouterLink, RouterOutlet, RouterModule, CommonModule],
  templateUrl: './agent-navbar.component.html',
  styleUrl: './agent-navbar.component.css'
})
export class AgentNavbarComponent {
  loggedin():boolean{
    return !!localStorage.getItem('jwt');
  }
}
