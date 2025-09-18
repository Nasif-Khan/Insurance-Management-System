package com.idp.AgentManagement.dto;


import lombok.Data;
import lombok.ToString;


@Data
@ToString
public class PolicyDTO {
    private int policyId;

    private String policyName;
    private Double premiumAmount;
    private String coverageDetails;
    private int validityPeriod;

}
