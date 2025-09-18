import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Agent } from '../models/agent';
@Injectable({
  providedIn: 'root'
})
export class AgentService {

  baseUri = "http://localhost:8085/agents";

  constructor(private http:HttpClient) { }
  
  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('jwt'); // get token from localStorage
    return new HttpHeaders({ 'Authorization': `Bearer ${token}` });
  }

  check(){
    return this.http.get(`${this.baseUri}`,{responseType : 'text'});
  }

  getAllAgents(){
   
    return this.http.get<Agent[]>(`${this.baseUri}/get-all`,{ headers: this.getAuthHeaders() });
  }

  getAgentById(id : number){
    return this.http.get<Agent>(`${this.baseUri}/get/${id}`,{ headers: this.getAuthHeaders() })
  }

  addAgent(agent: any) {
    return this.http.post(`${this.baseUri}/add`, agent,{ headers: this.getAuthHeaders() });
  }

  deleteAgent(id : number){
    return this.http.delete(`${this.baseUri}/delete/${id}` , {
      responseType : 'text',
      headers: this.getAuthHeaders() 
    });
  }

 updateAgent(updatedAgent: any) {
  const id = updatedAgent.agentId; // get logged-in agent id
  return this.http.put(`${this.baseUri}/update/${id}`, updatedAgent, {
    headers: this.getAuthHeaders()
  });
}

  assignAgentPolicy(agentId : number , policyId : number){
    return this.http.post(`${this.baseUri}/assign-policy/${agentId}/${policyId}`,{},{ headers: this.getAuthHeaders() });
  }

  removeAgentPolicy(agentId : number , policyId : number){
    return this.http.post(`${this.baseUri}/remove-policy/${agentId}/${policyId}`,{},{ headers: this.getAuthHeaders() });
  }

  updateClaimStatus(agentId: number, claimId: number, status: string){
      return this.http.patch(`${this.baseUri}/update-claim-status/${agentId}/${claimId}?status=${status}`, {},
         { responseType: 'text', headers: this.getAuthHeaders()  }
      );
    }

  loginAgent(contactInfo : string , password : string){
    
    
    return this.http.post(`${this.baseUri}/auth/login/${contactInfo}/${password}`,{});
    
  }

  getAgentByContactInfo(contactInfo : string){
    return this.http.get<Agent>(`${this.baseUri}/get-by-contact/${contactInfo}`,{ headers: this.getAuthHeaders() })
  }

  
}
