package com.idp.AgentManagement.client;

import com.idp.AgentManagement.dto.PolicyDTO;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;


@Service
public class PolicyClient {
    private final WebClient webClient;

    public PolicyClient(WebClient.Builder webClientBuilder){
        this.webClient = webClientBuilder.baseUrl("http://localhost:8081/policies").build();
    }

    public PolicyDTO getPolicy(int id){
        return webClient.get()
                .uri("/{id}",id)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        clientResponse -> clientResponse.bodyToMono(String.class)
                                .flatMap(errorBody -> Mono.error(
                                        new RuntimeException(
                                                String.format("PolicyId %d not retrieved",id)
                                        ))
                                )
                )
                .bodyToMono(PolicyDTO.class)
                .block();

    }




    public void assignAgentToPolicy(int policyId, int agentId) {
        webClient.post()
                .uri("/{policyId}/assign-agent/{agentId}", policyId, agentId)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        clientResponse -> clientResponse.bodyToMono(String.class)
                                .flatMap(errorBody -> Mono.error(new RuntimeException(errorBody)))
                )
                .bodyToMono(Void.class)
                .block();
    }

    public void removeAgentToPolicy(int policyId, int agentId) {
        webClient.post()
                .uri("/{policyId}/remove-agent/{agentId}", policyId, agentId)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        clientResponse -> clientResponse.bodyToMono(String.class)
                                .flatMap(errorBody -> Mono.error(new RuntimeException(errorBody)))
                )
                .bodyToMono(Void.class)
                .block();
    }

    public void updatePolicy(int policyId, Object updatedPolicy){

        webClient.put()
                .uri("/{policyId}",policyId)
                .bodyValue(updatedPolicy)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        clientResponse -> clientResponse.bodyToMono(String.class)
                                .flatMap(errorBody -> Mono.error(new RuntimeException(errorBody)))
                )
                .bodyToMono(Void.class)
                .block();
    }
}
