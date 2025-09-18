package com.idp.CustomerManagement.service;

import com.idp.CustomerManagement.dto.ClaimDTO;
import com.idp.CustomerManagement.model.Customer;
import com.idp.CustomerManagement.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    @Qualifier("policyWebClient")
    private WebClient policyWebClient;

    @Autowired
    @Qualifier("claimWebClient")
    private WebClient claimWebClient;

    @Autowired
    @Qualifier("notificationWebClient")
    private WebClient notificationWebClient;

    private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);

    public List<Customer> getAllCustomers() {
        logger.info("Fetching all customers");
        return customerRepository.findAll();
    }

    public Customer saveCustomer(Customer customer) {
        logger.info("Saving new customer: {}", customer.getEmail());
        return customerRepository.save(customer);
    }

    public boolean existsByEmail(String email) {
        logger.debug("Checking if email exists: {}", email);
        return customerRepository.existsByEmail(email);
    }

    public Customer getCustomerById(int id) {
        logger.info("Fetching customer by ID: {}", id);
        return customerRepository.findById(id).orElse(null);
    }

    public Customer updateCustomer(int customerId, Customer updatedCustomer) {
        logger.info("Updating customer with ID: {}", customerId);
        Customer existingCustomer = getCustomerById(customerId);
        if (existingCustomer == null) {
            logger.error("Customer with ID {} not found", customerId);
            return null;
        }
        existingCustomer.setName(updatedCustomer.getName());
        existingCustomer.setEmail(updatedCustomer.getEmail());
        existingCustomer.setPhone(updatedCustomer.getPhone());
        existingCustomer.setAddress(updatedCustomer.getAddress());
        // update other fields as needed
        return customerRepository.save(existingCustomer);
    }

    public void deleteCustomer(int customerId) {
        logger.warn("Deleted customer by ID: {}", customerId);
        customerRepository.deleteById(customerId);
    }


    public Customer buyPolicy(int customerId, int policyId) {
//        logger.info("Customer {} buying policy {}", customerId, policyId);
//        Customer customer = customerRepository.findById(customerId)
//                .orElseThrow(() -> new RuntimeException("Customer not found"));
//
//        if (customer.getPolicyIds().contains(policyId)) {
//            logger.warn("Customer {} already has policy {}", customerId, policyId);
//            throw new RuntimeException("Customer already has this policy");
//        }
//
////        This will tell the policy serivce that, which customer has purchased that policy
//        policyWebClient.post()
//                .uri("/policies/{policyId}/buy/{customerId}", policyId, customerId)
//                .retrieve()
//                .toBodilessEntity()
//                .block();
//
//        customer.getPolicyIds().add(policyId);
//        logger.info("Policy {} bought successfully for customer {}", policyId, customerId);
//        return customerRepository.save(customer);
        Customer customer = getCustomerById(customerId);
        if (customer == null) {
            throw new RuntimeException("Customer not found with ID " + customerId);
        }

        if (customer.getPolicyIds() == null) {
            customer.setPolicyIds(new ArrayList<>());
        }
        if (customer.getPolicyIds().contains(policyId)) {
            throw new RuntimeException("Customer already purchased this policy");
        }

        customer.getPolicyIds().add(policyId);
        return customerRepository.save(customer);
    }

    public ResponseEntity<?> fileClaim(int customerId, int policyId, ClaimDTO claimDTO) {
        logger.info("Customer {} filing claim for policy {}", customerId, policyId);
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    logger.error("Customer not found with ID {}", customerId);
                    return new RuntimeException("Customer not found");
                });

        if(!customer.getPolicyIds().contains(policyId)){
            logger.error("Customer {} does not own policy {}", customerId, policyId);
            throw new RuntimeException("Customer does not have this policy");
        }

//        Add logic to check if claim is already filed for this policy

        Boolean isClaimExists = claimWebClient.get()
                .uri("/claims/{customerId}/{policyId}/exists",  customerId, policyId)
                .retrieve()
                .bodyToMono(Boolean.class)
                .block();

        if(Boolean.TRUE.equals(isClaimExists)){
            logger.warn("Customer {} already filed a claim for policy {}", customerId, policyId);
            return new ResponseEntity<>("Customer already filed for this policy",HttpStatus.BAD_REQUEST);
        }

        Integer claimId = claimWebClient
                .post()
                .uri(uriBuilder -> uriBuilder
                        .path("/claims/{customerId}/{policyId}")
                        .build(customerId, policyId))
                .bodyValue(claimDTO)  // must be serializable to JSON
                .retrieve()
                .bodyToMono(Integer.class)
                .block();

        customer.getClaimIds().add(claimId);
        customerRepository.save(customer);
        logger.info("Claim {} filed successfully for customer {}", claimId, customerId);

//        return new ResponseEntity<>("Claim filed successfully! Your claim id is: " + claimId, HttpStatus.OK);
        return new ResponseEntity<>(claimId , HttpStatus.OK);
    }

    public List<Integer> getAllNotifications(int customerId) {
        logger.info("Fetching notifications for customer {}", customerId);
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    logger.error("Customer not found with ID {}", customerId);
                    return new RuntimeException("Customer not found");
                });

        return customer.getNotificationIds();
    }

    public Object setCustomerNotification(int customerId, int notificationId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    logger.error("Customer not found with ID {}", customerId);
                    return new RuntimeException("Customer not found");
                });

        customer.getNotificationIds().add(notificationId);
        return customerRepository.save(customer);
    }
}
