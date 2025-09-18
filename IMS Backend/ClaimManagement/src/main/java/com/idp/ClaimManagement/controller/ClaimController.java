package com.idp.ClaimManagement.controller;

import com.idp.ClaimManagement.exception.ResourceNotFoundException;
import com.idp.ClaimManagement.model.Claim;
import com.idp.ClaimManagement.model.ClaimDTO;
import com.idp.ClaimManagement.service.ClaimService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/claims")
public class ClaimController {

    @Autowired
    private ClaimService claimService;

    @GetMapping("health-check")
    public String healthCheck(){
        return "Claim Management Service is up and running";
    }

    @PostMapping("/{customerId}/{policyId}")
    public ResponseEntity<Integer> fileClaim(@PathVariable int customerId,
                                           @PathVariable int policyId,
                                           @RequestBody ClaimDTO claim) {
        return ResponseEntity.ok(claimService.fileClaim(customerId, policyId,claim));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Claim>> getCustomerClaims(@PathVariable int customerId) {
        return ResponseEntity.ok(claimService.getClaimsByCustomer(customerId));
    }

    @PatchMapping("/update-claim-status/{claimId}")
    public ResponseEntity<?> updateClaimStatus(
            @PathVariable int claimId,
            @RequestParam String status) {
        try{
            return ResponseEntity.ok(claimService.updateClaimStatus(claimId, status));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @GetMapping("/get-all")
    public ResponseEntity<List<Claim>> getAllClaims(){
        return ResponseEntity.ok(claimService.getAllClaims());
    }

    @GetMapping("/get-policy-id/{claimId}")
    public ResponseEntity<?> getPolicyIdByClaimId(@PathVariable int claimId) {
        try{
            return ResponseEntity.ok(claimService.getPolicyIdByClaimId(claimId));
        } catch (ResourceNotFoundException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/get-claim/{claimId}")
    public ResponseEntity<?> getClaimById(@PathVariable int claimId) {
        try{
            return ResponseEntity.ok(claimService.getClaimById(claimId));
        } catch (ResourceNotFoundException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @GetMapping("/get-status/{claimId}")
    public ResponseEntity<String> getStatusByClaimId(@PathVariable int claimId) {
        try{
            return ResponseEntity.ok(claimService.getStatusByClaimId(claimId));
        } catch (ResourceNotFoundException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{customerId}/{policyId}/exists")
    public ResponseEntity<Boolean> checkClaimExists(@PathVariable int customerId,
                                                    @PathVariable int policyId) {
        boolean exists = claimService.checkClaimExists(customerId, policyId);
        return ResponseEntity.ok(exists);
    }
}
