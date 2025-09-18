package com.idp.ClaimManagement.model;

import com.idp.ClaimManagement.enums.Status;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int claimId;

    private Double claimAmount;
    private String description;

    @Enumerated(EnumType.STRING)
    private Status status;

    private int customerId;
    private int policyId;





}
