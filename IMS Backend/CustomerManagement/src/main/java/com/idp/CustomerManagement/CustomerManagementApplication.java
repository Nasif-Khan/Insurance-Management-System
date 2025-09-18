package com.idp.CustomerManagement;


import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
public class CustomerManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(CustomerManagementApplication.class, args);
	}

	@Bean
	@Qualifier("policyWebClient")
	public WebClient policyWebClient() {
		return WebClient.builder().baseUrl("http://localhost:8081").build(); // policy service
	}

	@Bean
	@Qualifier("claimWebClient")
	public WebClient claimWebClient() {
		return WebClient.builder().baseUrl("http://localhost:8082").build(); // claim service
	}

	@Bean
	@Qualifier("notificationWebClient")
	public WebClient notificationWebClient() {
		return WebClient.builder().baseUrl("http://localhost:8084").build(); // notification service
	}
}
