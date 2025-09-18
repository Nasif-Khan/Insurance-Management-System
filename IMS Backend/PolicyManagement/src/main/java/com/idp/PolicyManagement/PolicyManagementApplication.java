package com.idp.PolicyManagement;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
public class PolicyManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(PolicyManagementApplication.class, args);
	}

	@Bean
	public WebClient webClient() {
		return WebClient.builder().build();
	}

    @Bean
    @Qualifier("notificationWebClient")
    public WebClient notificationWebClient() {
        return WebClient.builder().baseUrl("http://localhost:8084").build();
    }

    @Bean
    @Qualifier("customerWebClient")
    public WebClient customerWebClient() {
        return WebClient.builder().baseUrl("http://localhost:8080").build();
    }

    @Bean
    @Qualifier("agentWebClient")
    public WebClient agentWebClient() {
        return WebClient.builder().baseUrl("http://localhost:8083").build();
    }

    @Bean
    @Qualifier("claimWebClient")
    public WebClient claimWebClient() {
        return WebClient.builder().baseUrl("http://localhost:8082").build();
    }

}
