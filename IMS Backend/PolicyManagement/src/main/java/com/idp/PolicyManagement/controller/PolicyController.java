package com.idp.PolicyManagement.controller;

import com.idp.PolicyManagement.exception.DuplicateAssignmentException;
import com.idp.PolicyManagement.exception.ResourceNotFoundException;
import com.idp.PolicyManagement.model.Policy;
import com.idp.PolicyManagement.service.PolicyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import java.util.List;


@RestController
@RequestMapping("/policies")
public class PolicyController {

    @Autowired
    PolicyService policyService;


    @GetMapping("/health-check")
    public String healthCheck(){
        return "Policy Management Service is up and running";
    }


    @PostMapping("/{policyId}/assign-agent/{agentId}")
    public ResponseEntity<?> assignAgentPolicy(@PathVariable int policyId , @PathVariable int agentId){
        try{
            return  ResponseEntity.status(HttpStatus.CREATED).body(
                    policyService.assignAgentPolicy(policyId , agentId)
            );
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error",e.getMessage()));
        }
    }

    @PostMapping("/{policyId}/remove-agent/{agentId}")
    public ResponseEntity<?> removeAgentPolicy(@PathVariable int policyId , @PathVariable int agentId){
        try{
            return  ResponseEntity.status(HttpStatus.CREATED).body(
                    policyService.removeAgentPolicy(policyId , agentId)
            );
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error",e.getMessage()));
        }
    }


    @GetMapping
    public ResponseEntity<List<Policy>> getAllPolicies() {
        return ResponseEntity.ok(policyService.getAllPolicies());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Policy> getPolicyById(@PathVariable int id) throws ResourceNotFoundException {
        return ResponseEntity.ok(policyService.getPolicyById(id));
    }

    @PostMapping
    public ResponseEntity<Policy> createPolicy(@RequestBody Policy policy) throws DuplicateAssignmentException {
        Policy savedPolicy = policyService.savePolicy(policy);
        return ResponseEntity.ok(savedPolicy);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Policy> updatePolicy(@PathVariable int id, @RequestBody Policy updatedPolicy) throws ResourceNotFoundException {
        Policy policy = policyService.updatePolicy(id, updatedPolicy);
        return policy != null ? ResponseEntity.ok(policy) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePolicy(@PathVariable int id) throws ResourceNotFoundException {
        policyService.deletePolicy(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{policyId}/buy/{customerId}")
    public ResponseEntity<Policy> buyPolicy(@PathVariable int policyId, @PathVariable int customerId) throws ResourceNotFoundException, DuplicateAssignmentException {
        Policy policy = (Policy) policyService.buyPolicy(policyId, customerId);
        return ResponseEntity.ok(policy);
    }

    //assign claims to the policy
    @PostMapping("/{policyId}/assign-claim/{claimId}")
    public ResponseEntity<Policy> assignClaimPolicy(@PathVariable int policyId, @PathVariable int claimId) throws ResourceNotFoundException {
        Policy policy = policyService.assignClaimPolicy(policyId, claimId);
        return ResponseEntity.ok(policy);
    }

    @GetMapping("/{policyId}/agents")
    public ResponseEntity<?> getAssignedAgents(@PathVariable int policyId) throws ResourceNotFoundException {
        return ResponseEntity.ok(policyService.getAssignedAgents(policyId));
    }

    @GetMapping("/{policyId}/customers")
    public ResponseEntity<?> getPurchasedCustomers(@PathVariable int policyId) throws ResourceNotFoundException {
        return ResponseEntity.ok(policyService.getAssignedCustomers(policyId));
    }

    @GetMapping("/{policyId}/claims")
    public ResponseEntity<?> getAssignedClaims(@PathVariable int policyId) throws ResourceNotFoundException {
        return ResponseEntity.ok(policyService.getPolicyClaims(policyId));
    }


}
