
package com.idp.AgentManagement.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Agent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int agentId;


    @Column(nullable = false)
    private String name;


    @Column(nullable = false)
    private String contactInfo;


    @ElementCollection
    private List<Integer> assignedPolicies;

}

