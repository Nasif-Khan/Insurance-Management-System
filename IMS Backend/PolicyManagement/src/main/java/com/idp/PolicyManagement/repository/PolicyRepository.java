package com.idp.PolicyManagement.repository;


import com.idp.PolicyManagement.model.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PolicyRepository extends JpaRepository<Policy , Integer> {
}

