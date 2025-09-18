package com.idp.AgentManagement.controller;

import com.idp.AgentManagement.model.Agent;
import com.idp.AgentManagement.service.AgentService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/agents")
public class AgentController {

    private static final Logger logger = LoggerFactory.getLogger(AgentController.class);
    @Autowired
    AgentService agentService;

    @GetMapping
    public String message(){
        return "Agent Management Service is up and running";
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAllAgents() {
        try {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(agentService.getAllAgents());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/get-by-contact/{contactInfo}")
    public ResponseEntity<?> getByContact(@PathVariable("contactInfo") String contactInfo){
        try{
            return  ResponseEntity.status(HttpStatus.OK).body(agentService.getByContact(contactInfo));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error",e.getMessage()));
        }
    }

    @GetMapping("/get/{agentId}")
    public ResponseEntity<?> getById(@PathVariable int agentId){
        try{
            return  ResponseEntity.status(HttpStatus.OK).body(agentService.getById(agentId));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error",e.getMessage()));
        }
    }

    @PostMapping("/add")
    public ResponseEntity<?> add(@RequestBody Agent agent){
        try{

            if (agent.getName() == null || agent.getName().trim().isEmpty()) {
                logger.warn("Agent creation failed - Name missing");
                return ResponseEntity.badRequest().body("Name is required");
            }

            if (agent.getContactInfo() == null || agent.getContactInfo().trim().isEmpty()) {
                logger.warn("Agent creation failed - Contact info missing");
                return ResponseEntity.badRequest().body("Contact info is required");
            }

            boolean contactInfoExists = agentService.existsByContactInfo(agent.getContactInfo());
            if (contactInfoExists) {
                logger.warn("Agent creation failed - ContactInfo {} already exists", agent.getContactInfo());
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("ContactInfo '" + agent.getContactInfo() + "' is already in use");
            }

            return  ResponseEntity.status(HttpStatus.CREATED).body(agentService.add(agent));

        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error",e.getMessage()));
        }

    }

    // Update Agent details
    @PutMapping("/update/{agentId}")
    public ResponseEntity<?> updateAgent(@PathVariable int agentId, @RequestBody Agent updatedAgent) {
        try {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(agentService.updateAgent(agentId, updatedAgent));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/delete/{agentId}")
    public ResponseEntity<?> deleteById(@PathVariable int agentId){
        try{
            return ResponseEntity.status(HttpStatus.OK)
                    .body(agentService.deleteById(agentId));

        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error",e.getMessage()));
        }
    }

    @PutMapping("/update-policy/{agentId}/{policyId}")
    public ResponseEntity<?> updateAgentPolicyDetails(
            @PathVariable int agentId,
            @PathVariable int policyId,
            @RequestBody Object updatedPolicy) {
        try {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(agentService.updateAgentPolicyDetails(agentId, policyId, updatedPolicy));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/assign-policy/{agentId}/{policyId}")
    public ResponseEntity<?> assignAgentPolicy(@PathVariable int agentId , @PathVariable int policyId){
        try{
            return ResponseEntity.status(HttpStatus.OK)
                    .body(agentService.assignAgentPolicy(agentId,policyId));
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error",e.getMessage()));
        }
    }

    @PatchMapping("/update-claim-status/{agentId}/{claimId}")
    public ResponseEntity<?> updateClaimStatus(@PathVariable int agentId ,
                                               @PathVariable int claimId ,
                                               @RequestParam String status){
        try{
            return ResponseEntity.status(HttpStatus.OK)
                    .body(agentService.updateClaimStatus(agentId , claimId ,status));

        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error",e.getMessage()));
        }
    }

    @PostMapping("/remove-policy/{agentId}/{policyId}")
    public ResponseEntity<?> removeAgentPolicy(@PathVariable int agentId , @PathVariable int policyId){
        try{
            return ResponseEntity.status(HttpStatus.OK)
                    .body(agentService.removeAgentPolicy(agentId,policyId));

        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error",e.getMessage()));
        }
    }
}
