package com.idp.PolicyManagement.model;


import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int policyId;

    private String policyName;
    private Double premiumAmount;
    private String coverageDetails;
    private Integer validityPeriod;

    @ElementCollection
    private List<Integer> assignedAgentIds;

    @ElementCollection
    private List<Integer> customerIds;

    @ElementCollection
    private List<Integer> claimIds;
}

