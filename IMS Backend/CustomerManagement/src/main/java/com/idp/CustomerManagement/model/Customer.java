package com.idp.CustomerManagement.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int customerId;
    private String name;
    private String email;
    private String phone;
    private String address;

    @ElementCollection
    private List<Integer> policyIds;

    @ElementCollection
    private List<Integer> claimIds;

    @ElementCollection
    private List<Integer> notificationIds;

}
