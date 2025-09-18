package com.idp.PolicyManagement;

import com.idp.PolicyManagement.client.AgentClient;
import com.idp.PolicyManagement.dto.AgentDTO;
import com.idp.PolicyManagement.exception.DuplicateAssignmentException;
import com.idp.PolicyManagement.exception.ResourceNotFoundException;
import com.idp.PolicyManagement.model.Policy;
import com.idp.PolicyManagement.repository.PolicyRepository;
import com.idp.PolicyManagement.service.PolicyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class PolicyServiceTests {

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private AgentClient agentClient;

    @Mock
    private AgentDTO agentDTO;

    @InjectMocks
    PolicyService policyService;

    private Policy policy;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        policy = new Policy();
        policy.setPolicyId(1);
        policy.setPolicyName("Health Insurance");
        policy.setCoverageDetails("Coverage Details");
        policy.setPremiumAmount(5000.00);
        policy.setValidityPeriod(2);
        policy.setClaimIds(new ArrayList<>());
        policy.setAssignedAgentIds(new  ArrayList<>());
        policy.setCustomerIds(new  ArrayList<>());

    }

    @Test
    void testAssignAgentPolicy_Success() throws Exception {
        int policyId = 1;
        int agentId = 100;

        when(policyRepository.findById(policyId)).thenReturn(Optional.of(policy));
        when(agentClient.getAgent(agentId)).thenReturn(agentDTO);
        when(policyRepository.save(policy)).thenReturn(policy);

        Policy result = policyService.assignAgentPolicy(policyId, agentId);

        assertNotNull(result);
        assertTrue(result.getAssignedAgentIds().contains(agentId));
        verify(policyRepository, times(1)).save(policy);
    }

    @Test
    void testAssignAgentPolicy_DuplicateAssignment() {
        int policyId = 1;
        int agentId = 100;
        policy.getAssignedAgentIds().add(agentId);  //agent is already assigned to the policy

        when(policyRepository.findById(policyId)).thenReturn(Optional.of(policy));
        when(agentClient.getAgent(agentId)).thenReturn(agentDTO);

        assertThrows(DuplicateAssignmentException.class,
                () -> policyService.assignAgentPolicy(policyId, agentId));
    }

    @Test
    void testAssignAgentPolicy_PolicyNotFound() {
        when(policyRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> policyService.assignAgentPolicy(1, 100));
    }

    @Test
    void testRemoveAgentPolicy_Success() throws Exception {
        int policyId = 1;
        int agentId = 200;
        policy.getAssignedAgentIds().add(agentId);

        when(policyRepository.findById(policyId)).thenReturn(Optional.of(policy));
        when(agentClient.getAgent(agentId)).thenReturn(agentDTO);
        when(policyRepository.save(policy)).thenReturn(policy);

        Policy result = policyService.removeAgentPolicy(policyId, agentId);

        assertFalse(result.getAssignedAgentIds().contains(agentId));
        verify(policyRepository).save(policy);
    }

    @Test
    void testRemoveAgentPolicy_AgentNotAssigned() {
        int policyId = 1;
        int agentId = 200;

        when(policyRepository.findById(policyId)).thenReturn(Optional.of(policy));
        when(agentClient.getAgent(agentId)).thenReturn(new  AgentDTO());

        assertThrows(ResourceNotFoundException.class,
                () -> policyService.removeAgentPolicy(policyId, agentId));
    }

    @Test
    void testGetAllPolicies() {
        when(policyRepository.findAll()).thenReturn(Arrays.asList(policy));
        assertEquals(1,policyService.getAllPolicies().size());
    }

    @Test
    void testGetPolicyById_Success() throws ResourceNotFoundException {
        when(policyRepository.findById(1)).thenReturn(Optional.of(policy));
        Policy p =  policyService.getPolicyById(1);
        assertNotNull(p);
        assertEquals(1,p.getPolicyId());
    }

    @Test
    void testGetPolicyById_NotFound()  {
        when(policyRepository.findById(1)).thenReturn(Optional.empty());
       assertThrows(ResourceNotFoundException.class, () -> {
           policyService.getPolicyById(1);
        });
    }

    @Test
    void testUpdatePolicy_Success() throws ResourceNotFoundException {
        Policy updatedPolicy = new Policy();
        updatedPolicy.setPolicyName("Updated Policy");

        when(policyRepository.findById(1)).thenReturn(Optional.of(policy));
        when(policyRepository.save(any(Policy.class))).thenReturn(updatedPolicy);

        Policy returnedPolicy = policyService.updatePolicy(1, updatedPolicy);
        assertEquals("Updated Policy",returnedPolicy.getPolicyName());
    }

    @Test
    void testUpdatePolicy_NotFound()  {
        when(policyRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> {
            policyService.updatePolicy(1, policy);
        });
    }


    @Test
    void testDeletePolicy_Success() throws Exception {
        when(policyRepository.existsById(1)).thenReturn(true);

        policyService.deletePolicy(1);

        verify(policyRepository, times(1)).deleteById(1);
    }

    @Test
    void testDeletePolicy_NotFound() {
        when(policyRepository.existsById(1)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () ->
                policyService.deletePolicy(1));
    }

    @Test
    void testBuyPolicy_Success() throws ResourceNotFoundException {
        int customerId = 100;

        when(policyRepository.findById(1)).thenReturn(Optional.of(policy));
        when(policyRepository.save(any(Policy.class))).thenReturn(policy);

        Policy result = policyService.buyPolicy(1, customerId);
        assertTrue(result.getCustomerIds().contains(customerId));
    }

    @Test
    void testBuyPolicy_NotFound() {
        when(policyRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
                policyService.buyPolicy(1, 100));
    }

    @Test
    void testAssignClaimPolicy_Success() throws Exception {
        int claimId = 200;

        when(policyRepository.findById(1)).thenReturn(Optional.of(policy));
        when(policyRepository.save(any(Policy.class))).thenReturn(policy);

        Policy result = policyService.assignClaimPolicy(1, claimId);

        assertTrue(result.getClaimIds().contains(claimId));
    }

    @Test
    void testAssignClaimPolicy_NotFound() {
        when(policyRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
                policyService.assignClaimPolicy(1, 100));
    }
}
