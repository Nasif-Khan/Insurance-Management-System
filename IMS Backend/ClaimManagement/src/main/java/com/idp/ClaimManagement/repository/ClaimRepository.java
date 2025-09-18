package com.idp.ClaimManagement.repository;


import com.idp.ClaimManagement.enums.Status;
import com.idp.ClaimManagement.model.Claim;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Integer> {
    List<Claim> findByCustomerId(int customerId);


    boolean existsByCustomerIdAndPolicyIdAndStatusIn(int customerId, int policyId, List<Status> filed);
}
