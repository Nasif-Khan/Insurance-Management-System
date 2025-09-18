package com.idp.PolicyManagement.service;

import com.idp.PolicyManagement.client.AgentClient;
import com.idp.PolicyManagement.dto.AgentDTO;
import com.idp.PolicyManagement.dto.CustomerDTO;
import com.idp.PolicyManagement.exception.DuplicateAssignmentException;
import com.idp.PolicyManagement.exception.ResourceNotFoundException;
import com.idp.PolicyManagement.model.Policy;
import com.idp.PolicyManagement.repository.PolicyRepository;

import com.idp.PolicyManagement.utils.JwtUtils;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;


@Service
@Transactional
public class PolicyService {

    private static final Logger logger = LoggerFactory.getLogger(PolicyService.class);

    private static final String POLICY_NOT_FOUND = "Policy ID %d does not exist";
    private static final String ALREADY_CONNECTED = "Agent ID %d is already assigned to Policy ID %d";
    private static final String NOT_CONNECTED = "Agent ID %d is not assigned to Policy ID %d";


    @Autowired
    PolicyRepository policyRepository;

    @Autowired
    AgentClient agentClient;

    @Autowired
    WebClient notificationWebClient;

    @Autowired
    WebClient customerWebClient;

    @Autowired
    WebClient agentWebClient;
    @Autowired
    private WebClient claimWebClient;

    public Policy assignAgentPolicy(int policyId, int agentId) throws Exception {
        logger.info("Assigning Agent ID {} to Policy ID {}", agentId, policyId);

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(()-> {
                    logger.error("Policy ID {} not found", policyId);
                    return new ResourceNotFoundException(String.format(POLICY_NOT_FOUND, policyId));
                });


        AgentDTO agentDTO = agentClient.getAgent(agentId);
        if (policy.getAssignedAgentIds().contains(agentId)) {
            logger.warn("Agent ID {} is already assigned to Policy ID {}", agentId, policyId);
            throw new DuplicateAssignmentException(String.format(ALREADY_CONNECTED, agentId, policyId));
        }
        policy.getAssignedAgentIds().add(agentId);
        Policy saved = policyRepository.save(policy);

        logger.info("Successfully assigned Agent ID {} to Policy ID {}", agentId, policyId);
        return saved;
    }

    public Policy removeAgentPolicy(int policyId, int agentId) throws Exception {
        logger.info("Removing Agent ID {} from Policy ID {}", agentId, policyId);

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(()-> {
                    logger.error("Policy ID {} not found", policyId);
                    return new ResourceNotFoundException(String.format(POLICY_NOT_FOUND, policyId));
                });


        AgentDTO agentDTO = agentClient.getAgent(agentId);
        if (!policy.getAssignedAgentIds().contains(agentId)) {
            logger.warn("Agent ID {} is not assigned to Policy ID {}", agentId, policyId);
            throw new ResourceNotFoundException(String.format(NOT_CONNECTED, agentId, policyId));
        }

        policy.getAssignedAgentIds().remove(Integer.valueOf(agentId));
        Policy saved = policyRepository.save(policy);

        logger.info("Successfully removed Agent ID {} from Policy ID {}", agentId, policyId);
        return saved;
    }



    public List<Policy> getAllPolicies() {
        logger.debug("Fetching all policies");
        return policyRepository.findAll();
    }

    public Policy getPolicyById(int id) throws ResourceNotFoundException {
        logger.debug("Fetching Policy ID {}", id);
        return policyRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Policy ID {} not found", id);
                    return new ResourceNotFoundException(String.format(POLICY_NOT_FOUND, id));
                });
    }

    public Policy savePolicy(Policy policy) throws DuplicateAssignmentException {
        logger.info("Saving new policy: {}", policy.getPolicyName());
        //check if the policy with the same name already exists
        for (Policy p : policyRepository.findAll()) {
            if (p.getPolicyName().equalsIgnoreCase(policy.getPolicyName())) {
                throw new DuplicateAssignmentException("Policy with policy name : " + policy.getPolicyName() + " already exists");
            }
        }
        return policyRepository.save(policy);
    }

    public Policy updatePolicy(int id, Policy updatedPolicy) throws ResourceNotFoundException {
        logger.info("Updating Policy ID {}", id);

        Policy existing = policyRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Policy ID {} not found", id);
                    return new ResourceNotFoundException(String.format(POLICY_NOT_FOUND, id));
                });

        if(updatedPolicy.getPolicyName()!=null) existing.setPolicyName(updatedPolicy.getPolicyName());
        if(updatedPolicy.getPremiumAmount() !=null) existing.setPremiumAmount(updatedPolicy.getPremiumAmount());
        if(updatedPolicy.getCoverageDetails() !=null) existing.setCoverageDetails(updatedPolicy.getCoverageDetails());
        if(updatedPolicy.getValidityPeriod() != null) existing.setValidityPeriod(updatedPolicy.getValidityPeriod());

        Policy savedPolicy = policyRepository.save(existing);
        logger.info("Updated Policy ID {} successfully", id);

        if (savedPolicy.getCustomerIds() != null) {
            logger.debug("Sending policy update notifications to {} customers", savedPolicy.getCustomerIds().size());
            notifyCustomers(savedPolicy.getCustomerIds(), id);
        }

        return savedPolicy;

    }

    private void notifyCustomers(List<Integer> customerIds, int policyId){
        for(Integer customerId : customerIds) {
            try {
                logger.debug("Sending notification for Policy ID {} to customer with ID {}", policyId,customerId);
                Integer notificationID = notificationWebClient.post()
                        .uri("/notifications/policy-update/{policyId}", policyId)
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
                logger.info("Successfully sent notification for Policy ID {} to customer with ID {}", policyId, customerId);
            }catch (Exception e){
                logger.error("Failed to send notification to Customer ID {} for Policy ID {}: {}",
                        customerId, policyId, e.getMessage());
            }
        }
    }

    public void deletePolicy(int id) throws ResourceNotFoundException {
        logger.info("Deleting Policy ID {}", id);

        if (!policyRepository.existsById(id)) {
            logger.error("Policy ID {} not found", id);
            throw new ResourceNotFoundException(String.format(POLICY_NOT_FOUND, id));
        }

        policyRepository.deleteById(id);
        logger.info("Policy ID {} deleted successfully", id);
    }

    public Object buyPolicy(int policyId, int customerId) throws ResourceNotFoundException, DuplicateAssignmentException {
        logger.info("Customer ID {} buying Policy ID {}", customerId, policyId);

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> {
                    logger.error("Policy ID {} not found", policyId);
                    try {
                        throw new ResourceNotFoundException(String.format(POLICY_NOT_FOUND, policyId));
                    } catch (ResourceNotFoundException e) {
                        throw new RuntimeException(e);
                    }
                });
        //check customer exists with customer id in customer microservice
        CustomerDTO customer = null;
        try {
            customer = customerWebClient.get()
                    .uri("/customers/{id}", customerId)
                    .retrieve()
                    .bodyToMono(CustomerDTO.class)
                    .block();
        } catch (WebClientResponseException.NotFound ex) {
            logger.error("Customer ID {} not found in Customer Microservice", customerId);
            throw new ResourceNotFoundException("Customer with ID " + customerId + " not found");
        }

        if(policy.getCustomerIds()!= null && policy.getCustomerIds().contains(customerId)){
            throw new DuplicateAssignmentException("Policy is already purchased by the Customer");
        }
        if(policy.getCustomerIds() == null){
            policy.setCustomerIds(new ArrayList<>());
        }
        policy.getCustomerIds().add(customerId);
        Policy saved = policyRepository.save(policy);

        logger.info("Customer ID {} successfully bought Policy ID {}", customerId, policyId);

        // 🔄 Update CustomerService
        try {
            customerWebClient.post()
                    .uri("/customers/{customerId}/policies/{policyId}", customerId, policyId)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            logger.info("Updated CustomerService with Policy ID {} for Customer ID {}", policyId, customerId);
        } catch (Exception e) {
            logger.error("Failed to update CustomerService for Policy ID {} and Customer ID {}: {}",
                    policyId, customerId, e.getMessage());
        }

        //notification for policy purchase

        try {
            logger.debug("Sending Policy purchase notification for Policy ID {} to customer with ID {}", policyId,customerId);
            Integer notificationID = notificationWebClient.post()
                    .uri("/notifications/policy-purchase/{policyId}", policyId)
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

            logger.info("Successfully sent Policy purchase notification for Policy ID {} to customer with ID {}", policyId, customerId);
        }catch (Exception e){
            logger.error("Failed to send Policy purchase notification to Customer ID {} for Policy ID {}: {}",
                    customerId, policyId, e.getMessage());
        }
        return saved;
    }


    public Policy assignClaimPolicy(int policyId, int claimId) throws ResourceNotFoundException {

        logger.info("Assigning Claim ID {} to Policy ID {}", claimId, policyId);

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> {
                    logger.error("Policy ID {} not found", policyId);
                    try {
                        throw  new ResourceNotFoundException(String.format(POLICY_NOT_FOUND, policyId));
                    } catch (ResourceNotFoundException e) {
                        throw new RuntimeException(e);
                    }
                });

        if (policy.getClaimIds() == null) {
            policy.setClaimIds(new ArrayList<>());
        }

        policy.getClaimIds().add(claimId);
        Policy saved = policyRepository.save(policy);

        logger.info("Successfully assigned Claim ID {} to Policy ID {}", claimId, policyId);
        return saved;
    }

    public Object getAssignedAgents(int policyId) throws ResourceNotFoundException {
        Policy p = getPolicyById(policyId);
        if(p == null){
            logger.error("Policy ID {} not found", policyId);
            throw new ResourceNotFoundException(String.format(POLICY_NOT_FOUND, policyId));
        }

        //no assigned agents
        if(p.getAssignedAgentIds() == null){
            logger.error("Assigned Agents {} not found", (Object) null);
            return "No Assigned Agents for the Policy " + p.getPolicyId();
        }
        String jwt = JwtUtils.getJwtFromRequest();

        logger.info("Getting Assigned Agents for Policy ID {}", policyId);
        List<Integer> assignedAgentIds = p.getAssignedAgentIds();
        //if assigned agents are present -> get agent details from agent microservice(/agents/get/{agentId}
        List<Object> agents = assignedAgentIds.stream().map(agentId ->
            agentWebClient.get()
                    .uri("/agents/get/{agentId}",agentId)
                    .header("Authorization", "Bearer " + jwt)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block())
            .toList();
        logger.info("Successfully getting Assigned Agents for Policy ID {}", policyId);
        return agents;

    }

    public Object getAssignedCustomers(int policyId) throws ResourceNotFoundException {
        Policy p = getPolicyById(policyId);
        if(p == null){
            logger.error("Policy ID {} not found", policyId);
            throw new ResourceNotFoundException(String.format(POLICY_NOT_FOUND, policyId));
        }

        if(p.getCustomerIds() == null){
            logger.error("Customer IDs {} not found", (Object) null);
            return "No Assigned Customers for the Policy " + p.getPolicyId();
        }

        logger.info("Getting Assigned Customers for Policy ID {}", policyId);
        List<Integer> assignedCustomerIds = p.getCustomerIds();
        List<Object> customers = assignedCustomerIds.stream().map(customerId ->
            customerWebClient.get()
                    .uri("/customers/{customerId}",customerId)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block()).toList();
        logger.info("Successfully getting Assigned Customers for Policy ID {}", policyId);
        return customers;
    }


    public Object getPolicyClaims(int policyId) throws ResourceNotFoundException {
        Policy p = getPolicyById(policyId);
        if(p == null){
            logger.error("Policy ID {} not found", policyId);
            throw new ResourceNotFoundException(String.format(POLICY_NOT_FOUND, policyId));
        }
        if(p.getClaimIds() == null){
            logger.error("Claim IDs {} not found", (Object) null);
            return "No Assigned Claims for the Policy " + p.getPolicyId();
        }

        logger.info("Getting Assigned Claims for Policy ID {}", policyId);
        List<Integer> claimIds = p.getClaimIds();
        List<Object> claims = claimIds.stream().map(claimId ->
            claimWebClient.get()
                    .uri("/claims/get-claim/{claimId}",claimId)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block()).toList();
        logger.info("Successfully getting Assigned Claims for Policy ID {}", policyId);
        return claims;
    }
}

