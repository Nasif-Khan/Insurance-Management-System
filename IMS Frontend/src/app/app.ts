import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Claim } from "./components/claim/claim";
import { CommonModule, NgClass } from '@angular/common';
import { Notification } from "./components/notification/notification";
import {  AgentComponent } from './components/agent/agent';
import { CustomerComponent } from "./components/customer/customer";
import { Home } from './components/home/home';
import { Header } from './components/home/header/header';
import { Footer } from './components/home/footer/footer';
import { PolicyNavbar } from "./components/policy/policy-navbar/policy-navbar";

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Header, Footer, Home, AgentComponent, Claim, Notification, CustomerComponent, PolicyNavbar],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('IMS');
}
