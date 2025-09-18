package com.idp.AgentManagement.service;


import com.idp.AgentManagement.client.ClaimClient;
import com.idp.AgentManagement.client.PolicyClient;
import com.idp.AgentManagement.dto.PolicyDTO;
import com.idp.AgentManagement.model.Agent;
import com.idp.AgentManagement.repository.AgentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class AgentServiceTest {

    @Mock
    AgentRepository agentRepository;

    @Mock
    PolicyClient policyClient;

    @Mock
    ClaimClient claimClient;

    @InjectMocks
    AgentService agentService;

    private Agent agent;

    @BeforeEach
    void setup(){
        agent = new Agent();
        agent.setAgentId(1);
        agent.setName("abc");
        agent.setContactInfo("abc@test.com");
        agent.setAssignedPolicies(new ArrayList<>());
    }

    @Test
    public void test_getAllAgents(){
        ArrayList<Agent> arr = new ArrayList<>();
        arr.add(agent);
        when(agentRepository.findAll()).thenReturn(arr);

        List<Agent> resultList = agentService.getAllAgents();

        assertEquals(arr , resultList);

    }

    @Test
    public void test_existsByContactInfo(){
        String contactInfo = agent.getContactInfo();
        when(agentRepository.existsByContactInfo(contactInfo)).thenReturn(false);

        boolean result = agentService.existsByContactInfo(contactInfo);
        assertFalse(result);
    }

    @Test
    public void test_add() throws Exception{
        when(agentRepository.save(agent)).thenReturn(agent);

        Agent resultAgent = agentService.add(agent);
        assertEquals(agent , resultAgent);
    }

    @Test
    public void test_getById() throws Exception{
        int agentId = 1;
        when(agentRepository.findById(agentId)).thenReturn(Optional.of(agent));

        Agent resultAgent = agentService.getById(agentId);
        assertEquals(agent , resultAgent);
    }

    @Test
    public void test_deleteById() throws Exception{
        int agentId = 1;
        List<Integer> list = agent.getAssignedPolicies();
        list.add(101);
        list.add(102);
        agent.setAssignedPolicies(list);

        when(agentRepository.findById(agentId)).thenReturn(Optional.of(agent));

        String result = agentService.deleteById(agentId);

        assertEquals("agentId 1 is deleted",result);

        verify(policyClient , times(1)).removeAgentToPolicy(101,agentId);
        verify(policyClient,times(1)).removeAgentToPolicy(102,agentId);
        verify(agentRepository,times(1)).deleteById(agentId);


    }

    @Test
    public void test_updateAgent(){
        int agentId = 1;
        when(agentRepository.findById(agentId)).thenReturn(Optional.of(agent));
        Agent updatedAgent = new Agent(2,"def","def@test.com", Arrays.asList(101,102));
        when(agentRepository.save(agent)).thenReturn(updatedAgent);
        Agent resultAgent = agentService.updateAgent(agentId , updatedAgent);
        assertEquals(updatedAgent , resultAgent);
    }

    @Test
    public void test_assignAgentPolicy() throws Exception {
        int agentId = 1;
        int policyId = 101;


        PolicyDTO policyDTO = new PolicyDTO();
        policyDTO.setPolicyId(policyId);
        policyDTO.setPolicyName("Health Policy");
        policyDTO.setPremiumAmount(2000.0);
        policyDTO.setCoverageDetails("Medical expenses");
        policyDTO.setValidityPeriod(12);


        when(policyClient.getPolicy(policyId)).thenReturn(policyDTO);
        when(agentRepository.findById(agentId)).thenReturn(Optional.of(agent));
        when(agentRepository.save(any(Agent.class))).thenAnswer(result-> result.getArgument(0));

        Agent result = agentService.assignAgentPolicy(agentId, policyId);

        assertNotNull(result);
        assertTrue(result.getAssignedPolicies().contains(policyId));


        verify(policyClient, times(1)).getPolicy(policyId);
        verify(agentRepository, times(1)).findById(agentId);
        verify(agentRepository, times(1)).save(agent);
        verify(policyClient, times(1)).assignAgentToPolicy(policyId, agentId);

    }

    @Test
    public void test_updateAgentPolicyDetails() throws Exception {
        int agentId = 1;
        int policyId = 101;
        List<Integer> list = agent.getAssignedPolicies();
        list.add(policyId);
        Object updatedPolicy = new Object();

        when(agentRepository.findById(agentId)).thenReturn(Optional.of(agent));

        String result = agentService.updateAgentPolicyDetails(agentId, policyId, updatedPolicy);

        assertEquals("Policy 101 updated successfully via Agent 1", result);


        verify(policyClient, times(1)).updatePolicy(policyId, updatedPolicy);
        verify(agentRepository, times(1)).findById(agentId);
    }

    @Test
    public void test_removeAgentPolicy() throws Exception {
        int agentId = 1;
        int policyId = 101;
        List<Integer> list = agent.getAssignedPolicies();
        list.add(policyId);
        agent.setAssignedPolicies(list);
        PolicyDTO policyDTO = new PolicyDTO();
        policyDTO.setPolicyId(policyId);
        policyDTO.setPolicyName("Health Policy");
        policyDTO.setPremiumAmount(2000.0);
        policyDTO.setCoverageDetails("Medical expenses");
        policyDTO.setValidityPeriod(12);

        when(agentRepository.findById(agentId)).thenReturn(Optional.of(agent));
        when(policyClient.getPolicy(policyId)).thenReturn(policyDTO);
        when(agentRepository.save(any(Agent.class))).thenAnswer(result -> result.getArgument(0));

        Agent result = agentService.removeAgentPolicy(agentId, policyId);

        assertFalse(result.getAssignedPolicies().contains(policyId));
        verify(agentRepository, times(1)).save(agent);
        verify(policyClient, times(1)).removeAgentToPolicy(policyId, agentId);
    }

    @Test
    public void test_updateClaimStatus() throws Exception {
        int agentId = 1;
        int claimId = 201;
        int policyId = 101;
        List<Integer> list = agent.getAssignedPolicies();
        list.add(policyId);
        String status = "APPROVED";

        when(agentRepository.findById(agentId)).thenReturn(Optional.of(agent));
        when(claimClient.getPolicyIdFromClaimId(claimId)).thenReturn(policyId);

        String result = agentService.updateClaimStatus(agentId, claimId, status);

        assertEquals("Claim status updated to APPROVED", result);
        verify(claimClient, times(1)).updateClaimStatus(claimId, status);
    }
}
