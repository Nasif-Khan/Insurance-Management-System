package com.idp.AgentManagement.service;


import com.idp.AgentManagement.client.ClaimClient;
import com.idp.AgentManagement.client.PolicyClient;
import com.idp.AgentManagement.dto.PolicyDTO;
import com.idp.AgentManagement.model.Agent;
import com.idp.AgentManagement.repository.AgentRepository;
import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;


@Service
public class AgentService {

    @Autowired
    AgentRepository agentRepository;


    @Autowired
    PolicyClient policyClient;

    @Autowired
    ClaimClient claimClient;

    private static final Logger logger = LoggerFactory.getLogger(AgentService.class);


    public List<Agent> getAllAgents() {
        logger.info("Get All Agents");
        return agentRepository.findAll();
    }

    public boolean existsByContactInfo(String contactInfo) {
        logger.debug("Checking if contactInfo exists: {}", contactInfo);
        return agentRepository.existsByContactInfo(contactInfo);
    }

    @Transactional
    public Agent add(Agent agent) throws Exception {
        logger.info("New agent is created");
        return agentRepository.save(agent);
    }
    @Transactional
    public Agent getById(int agentId) throws Exception {
        logger.info("Find agent with the help of agentId {}",agentId);
        return agentRepository.findById(agentId)
                .orElseThrow(() -> {
                    logger.error("No agent with agentId {} ",agentId);
                    return new Exception(String.format("agentId %d does not exist", agentId));
                });
    }

    @Transactional
    public Agent getByContact(String contactInfo) throws Exception {
        logger.info("Find agent with the help of contactInfo {}",contactInfo);
        Agent agent = agentRepository.findByContactInfo(contactInfo);
        if(agent == null){
            logger.error("No agent with agentId {} ",contactInfo);
            throw new Exception(String.format("contactInfo {} does not exist", contactInfo));
        }
        return agent;
    }

    @Transactional
    public String deleteById(int agentId) throws Exception {
        logger.info("Trying to delete with agentId {}",agentId);
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(()-> {
                    logger.error("No agent with agentId {} ",agentId);
                    return new Exception(String.format("agentId %d does not exist", agentId));
                });


        for(Integer p : agent.getAssignedPolicies()){
            policyClient.removeAgentToPolicy(p,agentId);
        }
        agent.getAssignedPolicies().clear();
        agentRepository.deleteById(agentId);

        logger.info("agent with agentId {} is deleted",agentId);
        return String.format("agentId %d is deleted", agentId);

    }

    @Transactional
    public Agent updateAgent(int agentId, Agent updatedAgent) {
        logger.info("trying to update agent with agentId {}",agentId);
        Agent existingAgent = agentRepository.findById(agentId)
                .orElseThrow(() -> {
                        logger.error("No agent with agentId {} ",agentId);
                        return new RuntimeException("Agent id does not exist");
            });

        if (updatedAgent.getName() != null)
            existingAgent.setName(updatedAgent.getName());
        if (updatedAgent.getContactInfo() != null)
            existingAgent.setContactInfo(updatedAgent.getContactInfo());

        logger.info("agent with agentId {} is updated",agentId);
        return agentRepository.save(existingAgent);
    }

    @Transactional
    public Agent assignAgentPolicy(int agentId, int policyId) throws Exception {

        logger.info("Trying to assign agent with agentId {} to policy with policyId {}",agentId,policyId);

        PolicyDTO policyDTO = policyClient.getPolicy(policyId);
        if (policyDTO.getPolicyName() == null) {
            logger.error("No policy with policyId {} ",policyId);
            throw new Exception(String.format("policyId %d does not exist", policyId));
        }

        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() ->{
                    logger.error("No agent with agentId {} ",agentId);
                    return new Exception(String.format("agentId %d does not exist", agentId));
                });
        if (!agent.getAssignedPolicies().contains(policyId)) {
            agent.getAssignedPolicies().add(policyDTO.getPolicyId());
            logger.info("agent with agentId {} is assigned to policy with policyId {} in agent microservice database",agentId,policyId);
            agentRepository.save(agent);
        } else {
            throw new Exception(String.format("Already agentId %d is assigned to policyId %d", agentId, policyId));
        }

        policyClient.assignAgentToPolicy(policyId, agentId);
        logger.info("agent with agentId {} is assigned to policy with policyId {} in policy microservice database",agentId,policyId);
        return agent;

    }

    @Transactional
    public String updateAgentPolicyDetails(int agentId, int policyId, Object updatedPolicy) throws Exception {
        logger.info("Trying to update policy with policyId {} using agentId {}",policyId , agentId);
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> {
                    logger.error("No agent with agentId {} ",agentId);
                    return new Exception(String.format("No agent with agentId %d ",agentId));
                });

        if (!agent.getAssignedPolicies().contains(policyId)) {
            logger.error("AgentId {} is not assigned to policyId {}", agentId, policyId);
            throw new RuntimeException(String.format("Agent id %d is not assigned to policy id %d", agentId, policyId));
        }

        policyClient.updatePolicy(policyId , updatedPolicy);
        logger.info("Updated policy with policyId {} using agentId {}",policyId , agentId);
        return String.format("Policy %d updated successfully via Agent %d", policyId, agentId);
    }
    @Transactional
    public Agent removeAgentPolicy(int agentId, int policyId) throws Exception {
        logger.info("Trying to disconnect agent with agentId {} and policy with policyId {}",agentId,policyId);
        PolicyDTO policyDTO = policyClient.getPolicy(policyId);
        if (policyDTO.getPolicyName() == null) {
            logger.error("No policy with policyId {} ",policyId);
            throw new Exception(String.format("policyId %d does not exist", policyId));
        }

        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> {
                    logger.error("No agent with agentId {} ",agentId);
                    return new Exception(String.format("agentId %d does not exist", agentId));
                });
        if (agent.getAssignedPolicies().contains(policyId)) {
            agent.getAssignedPolicies().remove(Integer.valueOf(policyId));
            logger.info("Disconnect agent with agentId {} and policy with policyId {} in agent microservice database",agentId,policyId);
            agentRepository.save(agent);
        } else {
            logger.error("Already agentId {} and policyId {} are disconnected", agentId, policyId);
            throw new Exception(String.format("Already agentId %d and policyId %d are disconnected", agentId, policyId));
        }

        policyClient.removeAgentToPolicy(policyId, agentId);
        logger.info("Disconnect agent with agentId {} and policy with policyId {} in policy microservice database",agentId,policyId);
        return agent;
    }

    @Transactional
    public String updateClaimStatus(int agentId , int claimId, String status) throws Exception{
          logger.info("Trying to update claim status with claimId {} using agent with agentId {} to status {}",claimId,agentId,status);
//        agentId and claimId will be passed in url as path variable, Status as request param
            Agent agent = agentRepository.findById(agentId)
                            .orElseThrow(()->{
                                logger.error("No agent with agentId {} ",agentId);
                                return new Exception(
                                        String.format("agentID %d does not exist",agentId)
                                );
                            });


//        get list of policyId agent is assigned to

            List<Integer> policyList = agent.getAssignedPolicies();

//        send a get request to claim service with claim id to get the policy id
            logger.info("Trying to get claim with claimId {} using endpoint",claimId);
            int policyId = claimClient.getPolicyIdFromClaimId(claimId);

//        check if the assigned policy is present in the list
            boolean flag = false;

            for(Integer agentPolicy : agent.getAssignedPolicies()){
                if(agentPolicy == policyId){
                    flag = true;
                    break;
                }
            }

//        if yes -> proceed to update claim
//        else throw exception -> agent is not assigned to this policy

            if(flag){
                claimClient.updateClaimStatus(claimId,status);
            }
            else{
                logger.error("agentId {} cannot update this claimId {}",agentId ,claimId);
                throw new Exception(
                        String.format("agentId %d cannot update this claimId %d",agentId ,claimId)
                );
            }
            logger.info("Status with claimId {} is updated to {}",claimId,status);
        return "Claim status updated to " + status;
    }

}
