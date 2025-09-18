export interface Policy {
    policyId?: number;
    policyName: string;
    premiumAmount: number;
    coverageDetails: string;
    validityPeriod: number;
    assignedAgentIds?: number[];
    customerIds?: number[];
    claimIds?: number[];
}