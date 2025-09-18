package com.idp.PolicyManagement.client;

import com.idp.PolicyManagement.dto.AgentDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class AgentClient {

    private final WebClient webClient;

    public AgentClient(WebClient.Builder webClientBuilder){
        this.webClient = webClientBuilder.baseUrl("http://localhost:8083/agents").build();
    }
    public AgentDTO getAgent(int agentId) {
        return webClient.get()
                .uri("/get/{agentId}",agentId)
                .retrieve()
                .onStatus(
                        status-> status.isError(),
                        clientResponse -> clientResponse.bodyToMono(String.class)
                                .flatMap(errorBody -> Mono.error(new RuntimeException(errorBody)))
                )
                .bodyToMono(AgentDTO.class)
                .block();
    }
}
