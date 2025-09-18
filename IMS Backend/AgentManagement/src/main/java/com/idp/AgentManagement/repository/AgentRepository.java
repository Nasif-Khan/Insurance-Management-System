package com.idp.AgentManagement.repository;

import com.idp.AgentManagement.model.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgentRepository extends JpaRepository<Agent , Integer> {
    boolean existsByContactInfo(String contactInfo);
    Agent findByContactInfo(String contactInfo);
}
