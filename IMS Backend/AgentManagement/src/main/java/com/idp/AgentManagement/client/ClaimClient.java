package com.idp.AgentManagement.client;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Objects;

@Service
public class ClaimClient {

    private final WebClient webClient;
    public ClaimClient(WebClient.Builder claimWebClient){
        this.webClient = claimWebClient.baseUrl("http://localhost:8082/claims").build();
    }

    public int getPolicyIdFromClaimId(int claimId){
        Integer policyId =  webClient.get()
                            .uri("/get-policy-id/{claimId}",claimId)
                            .retrieve()
                            .bodyToMono(Integer.class)
                            .block();
        return Objects.requireNonNull(policyId ,
                String.format("PolicyId not retrieved from ClaimId %d",claimId));

    }

    public void updateClaimStatus(int claimId , String status){

        webClient.patch()
                .uri(
                        uriBuilder -> uriBuilder
                                    .path("/update-claim-status/{claimId}")
                                    .queryParam("status", status) // query param here
                                    .build(claimId)
                )
                .retrieve()
                .bodyToMono(Void.class)
                .block();

    }
}
