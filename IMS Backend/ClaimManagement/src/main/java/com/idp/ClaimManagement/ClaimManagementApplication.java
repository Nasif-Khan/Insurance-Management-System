package com.idp.ClaimManagement;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
@EnableTransactionManagement
public class ClaimManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClaimManagementApplication.class, args);
	}

	@Bean
	public WebClient webClient(){
		return WebClient.builder().build();
	}

	@Bean
	@Qualifier("notificationWebClient")
	public WebClient notificationWebClient() {
		return WebClient.builder().baseUrl("http://localhost:8084").build(); // claim service
	}

    @Bean
    @Qualifier("customerWebClient")
    public WebClient customerWebClient() {
        return WebClient.builder().baseUrl("http://localhost:8080").build(); // claim service
    }

    @Bean
    @Qualifier("policyWebClient")
    public WebClient policyWebClient() {
        return WebClient.builder().baseUrl("http://localhost:8081").build(); // policy service
    }

}
