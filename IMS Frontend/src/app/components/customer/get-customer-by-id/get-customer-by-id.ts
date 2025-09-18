import { Component, OnInit } from '@angular/core';
import { CustomerService } from '../../../services/customer.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { PolicyService } from '../../../services/policy.service';
import { Router } from '@angular/router';
import { ClaimService } from '../../../services/claim.service';

@Component({
  selector: 'app-get-customer-by-id',
  imports: [FormsModule, CommonModule],
  templateUrl: './get-customer-by-id.html',
  styleUrl: './get-customer-by-id.css'
})
export class GetCustomerById implements OnInit {

  searchCustomerId: number = 0;
  selectedCustomer: any;
  errorMessage: string = "";
  policies: any[] = [];
  claims: any[] = []; 
  notifications: any[] = [];

  

  constructor(private customerService:CustomerService, private policyService: PolicyService,private claimService: ClaimService, private route: ActivatedRoute,  private router: Router) {}

  // This one auto loads previous data on clicking back
  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = Number(params.get('id'));
      this.searchCustomerId = id;

      if (id) {
        this.fetchCustomerDetails(id);
      }
    });
  }

  getCustomerDetails() {
    if (!this.searchCustomerId) return;
    this.router.navigate(['/customers/get-customer-by-id', this.searchCustomerId]);
  }

  fetchCustomerDetails(id:number) {
    this.errorMessage = "";
    this.selectedCustomer = null;
    this.policies = [];
    this.claims = [];
    this.notifications = [];

    this.customerService.getCustomerById(this.searchCustomerId).subscribe(
      (data) => {
        this.selectedCustomer = data;
        console.log("Customer details fetched successfully", data);
        console.log("Purchased Policy IDs:", this.selectedCustomer.policyIds);
        console.log("Associated Claim IDs:", this.selectedCustomer.claimIds);
        for(const pid of this.selectedCustomer.policyIds) {
          this.policyService.getPolicyById(pid).subscribe(
            (policy) => {
              this.policies.push(policy);
            },
            (err) => {
              console.error("Error fetching policy", err);
            }
          );
        }
        for(const claimId of this.selectedCustomer.claimIds) {
          this.claimService.getClaimById(claimId).subscribe(
            (claim) => {
              this.claims.push(claim);
            },
            (err) => {
              console.error("Error fetching claim", err);
            }
          );
        }
        this.notifications = this.selectedCustomer.notificationIds;
        console.log("Notifications:", this.notifications);
      },
      (error) => {
        console.error("Error fetching customer details", error);
        if (error.status === 404) {
          this.errorMessage = "Customer not found!";
        } else {
          this.errorMessage = "Something went wrong. Please try again.";
        }
      }
    );
  }

  // This ngOnInit() and getCustomerDetails() does not get auto load the previous data if getting back from Policy or Claim
  // ngOnInit(): void {
  //   // this.updateClaim.claimId = Number(this.route.snapshot.paramMap.get('id'));
  //   this.searchCustomerId = Number(this.route.snapshot.paramMap.get('id'));
  //   if (this.searchCustomerId) {
  //     this.getCustomerDetails();  // <-- auto-load on navigation
  //   }
  // }
  // getCustomerDetails() {
  //   this.errorMessage = "";
  //   this.selectedCustomer = null;

  //   this.customerService.getCustomerById(this.searchCustomerId).subscribe(
  //     (data) => {
  //       this.selectedCustomer = data;
  //       console.log("Customer details fetched successfully", data);
  //       console.log("Purchased Policy IDs:", this.selectedCustomer.policyIds);
  //       for (const pid of this.selectedCustomer.policyIds) {
  //         this.policyService.getPolicyById(pid).subscribe(
  //           (policy) => {
  //             this.policies.push(policy);
  //           },
  //           (err) => {
  //             console.error("Error fetching policy", err);
  //           }
  //         );
  //       }
  //       for(const claimId of this.selectedCustomer.claimIds) {
  //         this.claimService.getClaimById(claimId).subscribe(
  //           (claim) => {
  //             this.claims.push(claim);
  //           },
  //           (err) => {
  //             console.error("Error fetching claim", err);
  //           }
  //         );
  //       }
  //       console.log("Associated policies:", this.policies);
  //     },
  //     (error) => {
  //       console.error("Error fetching customer details", error);
  //       if (error.status === 404) {
  //         this.errorMessage = "Customer not found!";
  //       } else {
  //         this.errorMessage = "Something went wrong. Please try again.";
  //       }
  //     }
  //   );
  // }

  goToFileClaim(policyId: number, customerId: number) {
    // Navigate to file-claim component and optionally pass policyId
    this.router.navigate(['/claims/file-claim'], { queryParams: { policyId, customerId } });
  }

  viewPolicy(policyId: number) {
    // Navigate to view-policy component and pass policyId
    this.router.navigate(['/policies/get-policy', policyId]);
  }

  goToTrackClaim(claimId: string) {
    this.router.navigate(['/claims/track-claim', claimId]);
  }

  goToNotifications(customerId: number) {
    this.router.navigate(['/notifications',  customerId ]);
  }

  goToAllClaims(customerId: number) {
    this.router.navigate(['/claims/customer-claims', customerId ]);
  }

  goToUpdateCustomer(customerId: number) {
    this.router.navigate(['/customers/update-customer', customerId ]);
  }

  goToDeleteCustomer(customerId: number) {
    this.router.navigate(['/customers/delete-customer', customerId ]);
  }

  goToBuyPolicy(customerId: number) {
    this.router.navigate(['/policies/buy-policy', customerId ]);
  }

}
