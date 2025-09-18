import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CustomerService } from '../../../services/customer.service';

@Component({
  selector: 'app-file-claim',
  imports: [FormsModule, CommonModule],
  templateUrl: './file-claim.html',
  styleUrl: './file-claim.css'
})
export class FileClaim {

  claimCustomerId: number | null = null;
  claimPolicyId: number | null = null;
  claimData: any = { description: '', amount: 0 };

  
  constructor(private customerService: CustomerService) {}
  
    claimPolicy(): void {
      if (!this.claimCustomerId || !this.claimPolicyId) return alert('Enter IDs');
      this.customerService.claimPolicy(this.claimCustomerId, this.claimPolicyId, this.claimData)
        .subscribe({
          next: (res) => console.log('Claim filed', res),
          error: (err) => console.error('Error filing claim', err)
        });
    }
  
}
