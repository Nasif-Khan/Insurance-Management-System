import { Routes } from '@angular/router';

import { AssignAgentPolicyComponent } from './components/agent/assign-agent-policy/assign-agent-policy.component';
import { CreateAgentComponent } from './components/agent/create-agent/create-agent.component';
import { DeleteAgentComponent } from './components/agent/delete-agent/delete-agent.component';
import { GetAgentComponent } from './components/agent/get-agent/get-agent.component';
import { RemoveAgentPolicyComponent } from './components/agent/remove-agent-policy/remove-agent-policy.component';
import { UpdateAgentComponent } from './components/agent/update-agent/update-agent.component';
import { CheckAgentStatusComponent } from './components/agent/check-agent-status/check-agent-status.component';
import {  AllPoliciesList } from './components/policy/all-policies-list/all-policies-list';
import { GetPolicyById } from './components/policy/get-policy-by-id/get-policy-by-id';
// import { Buypolicy } from './components/policy/buypolicy/buypolicy';
import { CreatePolicy } from './components/policy/create-policy/create-policy';
import { UpdatePolicy } from './components/policy/update-policy/update-policy';
import { SingleClaim } from './components/claim/single-claim/single-claim';
import { CustomerClaims } from './components/claim/customer-claims/customer-claims';
import { AllClaims } from './components/claim/all-claims/all-claims';
import { PostClaim } from './components/claim/post-claim/post-claim';
import { UpdateClaim } from './components/claim/update-claim/update-claim';
import { Home } from './components/home/home';
import { Claim } from './components/claim/claim';
import { Notification } from './components/notification/notification';


import { GetAllCustomers } from './components/customer/get-all-customers/get-all-customers.component';
import { AddCustomer } from './components/customer/add-customer/add-customer';
import { DeleteCustomer } from './components/customer/delete-customer/delete-customer';
import { UpdateCustomer } from './components/customer/update-customer/update-customer';
import { BuyPolicy } from './components/customer/buy-policy/buy-policy';
import { FileClaim } from './components/customer/file-claim/file-claim';
import { GetNotification } from './components/customer/get-notification/get-notification';
import { GetCustomerById } from './components/customer/get-customer-by-id/get-customer-by-id';
import { AgentComponent } from './components/agent/agent';
import { CustomerComponent } from './components/customer/customer';
import { DeletePolicy } from './components/policy/delete-policy/delete-policy';
import { PolicyClaims } from './components/policy/policy-claims/policy-claims';
import { PurchasedCustomers } from './components/policy/purchased-customers/purchased-customers';
import { PolicyAssignedAgents } from './components/policy/policy-assigned-agents/policy-assigned-agents';
import { Policy } from './components/policy/policy';
import { AgentUpdateClaimComponent } from './components/agent/agent-update-claim/agent-update-claim.component';
import { Buypolicy } from './components/policy/buypolicy/buypolicy';
import { Login } from './components/auth/login/login';
import { AgentLoginComponent } from './components/agent/agent-login/agent-login.component';


export const routes: Routes = [
  { path: '', component: Home },
  {
    path: 'agents',
    component: AgentComponent, // this will contain navbar + <router-outlet>
    children: [
      { path: '', redirectTo: 'agent-login', pathMatch: 'full' },
      {path:'agent-login',component:AgentLoginComponent},
      { path: 'get-agent', component: GetAgentComponent },
      { path: 'agent-update-claim', component: AgentUpdateClaimComponent },
      { path: 'create-agent', component: CreateAgentComponent },
      { path: 'delete-agent', component: DeleteAgentComponent },
      { path: 'update-agent', component: UpdateAgentComponent },
      { path: 'assign-agent-policy', component: AssignAgentPolicyComponent },
      { path: 'remove-agent-policy', component: RemoveAgentPolicyComponent },
      { path: '**', redirectTo: 'get-agent' }
    ]
  },

  {
    path: 'claims',
    component: Claim, // this contains navbar + outlet
    children: [
      { path: 'track-claim', component: SingleClaim },
      { path: 'track-claim/:id', component: SingleClaim },
      { path: 'all-claims', component: AllClaims },
      { path: 'file-claim', component: PostClaim },
      { path: 'file-claim/:policyId/:customerId', component: PostClaim },
      { path: 'update-claim', component: UpdateClaim },
      { path: 'update-claim/:id', component: UpdateClaim },
      { path: 'customer-claims', component: CustomerClaims },
      { path: 'customer-claims/:id', component: CustomerClaims },
      { path: '', redirectTo: 'customer-claims', pathMatch: 'full' },
    ]
  },
  {
    path: 'customers',
    component: CustomerComponent,
    children: [
      { path: 'get-all-customers', component: GetAllCustomers },
      { path: 'add-customer', component: AddCustomer },
      { path: 'delete-customer', component: DeleteCustomer },
      { path: 'delete-customer/:id', component: DeleteCustomer },
      { path: 'update-customer', component: UpdateCustomer },
      { path: 'update-customer/:id', component: UpdateCustomer },
      { path: 'buy-policy', component: Buypolicy },
      { path: 'file-claim', component: FileClaim },
      { path: 'get-notification', component: GetNotification },
      { path: 'get-customer-by-id', component: GetCustomerById },
      { path: 'get-customer-by-id/:id', component: GetCustomerById },
      { path: '', redirectTo: 'get-customer-by-id', pathMatch: 'full' },
    ]
  },
  { path: 'notifications', component: Notification },
  { path: 'notifications/:id', component: Notification },

  {
    path: 'policies',
    component: Policy,
    children: [
      { path: '', redirectTo: 'all-policies', pathMatch: 'full' },
      { path: 'all-policies', component: AllPoliciesList },
      { path: 'get-policy', component: GetPolicyById },
       { path: 'get-policy/:id', component: GetPolicyById },
      { path: 'buy-policy', component: Buypolicy },
      { path: 'buy-policy/:customerId', component: Buypolicy },
      { path: 'create-policy', component: CreatePolicy },
      { path: 'update-policy', component: UpdatePolicy },
      { path: 'delete-policy', component: DeletePolicy },
      { path: 'create-policy/:id', component: CreatePolicy },
      { path: 'update-policy/:id', component: UpdatePolicy },
      { path: 'delete-policy/:id', component: DeletePolicy },
      {path: ':id/claims', component: PolicyClaims},
      {path: ':id/customers', component: PurchasedCustomers},
      {path: ':id/agents', component: PolicyAssignedAgents},
      // wildcard route
      { path: '**', redirectTo: 'all-policies' }
    ]
  },
  {
    path: 'auth/login' ,component : Login
  }

];
