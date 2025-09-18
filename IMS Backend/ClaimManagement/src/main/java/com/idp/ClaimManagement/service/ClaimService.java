package com.idp.ClaimManagement.service;

import com.idp.ClaimManagement.enums.Status;
import com.idp.ClaimManagement.exception.ResourceNotFoundException;
import com.idp.ClaimManagement.model.Claim;
import com.idp.ClaimManagement.model.ClaimDTO;
import com.idp.ClaimManagement.repository.ClaimRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
public class ClaimService {

    private static final Logger log = LoggerFactory.getLogger(ClaimService.class);

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    @Qualifier("notificationWebClient")
    private WebClient notificationWebClient;

    @Autowired
    @Qualifier("customerWebClient")
    private WebClient customerWebClient;

    @Autowired
    @Qualifier("policyWebClient")
    private WebClient policyWebClient;

    @Transactional
    public Integer fileClaim(int customerId, int policyId, ClaimDTO claim) {

        log.info("Filing for claim. Customer id: {} Policy id: {}", customerId, policyId);

        Claim claimObj = new Claim();
        claimObj.setCustomerId(customerId);
        claimObj.setPolicyId(policyId);
        claimObj.setStatus(Status.FILED);
        claimObj.setClaimAmount(claim.getClaimAmount());
        claimObj.setDescription(claim.getDescription());

        Claim savedClaim = claimRepository.save(claimObj);

        policyWebClient.post()
                .uri("/policies/{policyId}/assign-claim/{claimId}",policyId,savedClaim.getClaimId())
                .retrieve()
                .toBodilessEntity()
                .block();

        log.info("Claim filed successfully! Customer id: {} Policy id: {} Claim id: {}", customerId, policyId, savedClaim.getClaimId());
        return savedClaim.getClaimId();
    }

    public List<Claim> getClaimsByCustomer(int customerId) {
        log.info("Fetching claims for customer id: {}", customerId);
        return claimRepository.findByCustomerId(customerId);
    }

    @Transactional
    public Claim updateClaimStatus(int claimId, String status) throws ResourceNotFoundException {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> {
                    log.error("Claim Id: {} not found", claimId);
                    return new ResourceNotFoundException(String.format("Claim id %d not found ", claimId));
                });

        Status statusEnum = Status.valueOf(status);
        claim.setStatus(statusEnum);
        claimRepository.save(claim);

//        Notification
//        Call notification endpoint to send customer id
        try{
            int customerId = claim.getCustomerId();
            Integer notificationID = notificationWebClient.post()
                    .uri("/notifications/claim-status-update")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(customerId)
                    .retrieve()
                    .bodyToMono(Integer.class)
                    .block();

                    customerWebClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/customers/{customerId}/notification/{notificationID}")
                            .build(customerId, notificationID))
                    .retrieve()
                    .toBodilessEntity()
                    .block();

        } catch (Exception e){
            log.error("Error while sending notification to customer", e);
        }
        log.info("Claim status updated successfully! Customer id: {} Policy id: {} Claim id: {}", claim.getCustomerId(), claim.getPolicyId(), claimId);
        return claim;
    }

    public List<Claim> getAllClaims() {
        log.info("Fetching all claims");
        return claimRepository.findAll();
    }

    public Integer getPolicyIdByClaimId(int claimId) throws ResourceNotFoundException {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> {
                    log.error("Claim Id: {} not found", claimId);
                    return new ResourceNotFoundException(String.format("Claim id %d not found ", claimId));
                });

        log.info("Policy id fetched successfully! Customer id: {} Policy id: {}", claim.getCustomerId(), claim.getPolicyId());
        return claim.getPolicyId();
    }

    public Claim getClaimById(int claimId) throws ResourceNotFoundException {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> {
                    log.error("Claim Id: {} not found", claimId);
                    return new ResourceNotFoundException(String.format("Claim id %d not found ", claimId));
                });

        log.info("Claim fetched successfully! Customer id: {} Policy id: {} Claim id: {}", claim.getCustomerId(), claim.getPolicyId(), claimId);
        return claim;
    }

    public String getStatusByClaimId(int claimId) throws ResourceNotFoundException {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> {
                    log.error("Claim Id: {} not found", claimId);
                    return new ResourceNotFoundException(String.format("Claim id %d not found ", claimId));
                });
        Status status = claim.getStatus();
        log.info("Status fetched successfully! Customer id: {} Policy id: {} Claim id: {} Status: {}", claim.getCustomerId(), claim.getPolicyId(), claimId, status);
        return status.name();
    }

    public boolean checkClaimExists(int customerId, int policyId) {
        return claimRepository.existsByCustomerIdAndPolicyIdAndStatusIn(
                customerId,
                policyId,
                List.of(Status.FILED, Status.UNDER_REVIEW)
        );
    }
}
