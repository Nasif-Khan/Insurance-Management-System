package com.idp.CustomerManagement.controller;


import com.idp.CustomerManagement.dto.ClaimDTO;
import com.idp.CustomerManagement.model.Customer;
import com.idp.CustomerManagement.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    @GetMapping("/health-check")
    public String healthCheck(){
        logger.debug("Health check endpoint called");
        return "Customer Management Service is up and running";
    }

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @PostMapping
    public ResponseEntity<?> createCustomer(@RequestBody Customer customer) {
        //ADDED CHECKS FOR ALL FIELDS REQUIRE AND UNIQUE EMAIL
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            logger.warn("Customer creation failed - Name missing");
            return ResponseEntity.badRequest().body("Name is required");
        }
        if (customer.getEmail() == null || customer.getEmail().trim().isEmpty()) {
            logger.warn("Customer creation failed - Email missing");
            return ResponseEntity.badRequest().body("Email is required");
        }
        if (customer.getPhone() == null || customer.getPhone().trim().isEmpty()) {
            logger.warn("Customer creation failed - Phone missing");
            return ResponseEntity.badRequest().body("Phone is required");
        }
        if (customer.getAddress() == null || customer.getAddress().trim().isEmpty()) {
            logger.warn("Customer creation failed - Address missing");
            return ResponseEntity.badRequest().body("Address is required");
        }

        boolean emailExists = customerService.existsByEmail(customer.getEmail());
        if (emailExists) {
            logger.warn("Customer creation failed - Email {} already exists", customer.getEmail());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email '" + customer.getEmail() + "' is already in use");
        }

        Customer savedCustomer = customerService.saveCustomer(customer);
        logger.info("Customer {} created successfully", savedCustomer.getCustomerId());
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCustomer);
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<?> getCustomerById(@PathVariable int customerId) {

        Customer customer = customerService.getCustomerById(customerId);
        if (customer == null) {
            logger.warn("Customer {} not found", customerId);
            return ResponseEntity //added check for customer id exists or not
                    .status(HttpStatus.NOT_FOUND)
                    .body("Customer with ID " + customerId + " does not exist");
        }
        return ResponseEntity.ok(customer);

    }

    // Update Customer by ID
    @PutMapping("/{customerId}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable int customerId,
            @RequestBody Customer updatedCustomer
    ) {
        //CUSTOMER EXIST CHECK
        Customer existingCustomer = customerService.getCustomerById(customerId);
        if (existingCustomer == null) {
            logger.warn("Update failed - Customer {} not found", customerId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer with ID " + customerId + " does not exist");
        }
        //ALL FIELDS CHECK
        if (updatedCustomer.getName() == null || updatedCustomer.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Name is required");
        }
        if (updatedCustomer.getEmail() == null || updatedCustomer.getEmail().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Email is required");
        }
        if (updatedCustomer.getPhone() == null || updatedCustomer.getPhone().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Phone is required");
        }
        if (updatedCustomer.getAddress() == null || updatedCustomer.getAddress().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Address is required");
        }
        //email check
        if (!existingCustomer.getEmail().equalsIgnoreCase(updatedCustomer.getEmail())
                && customerService.existsByEmail(updatedCustomer.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email '" + updatedCustomer.getEmail() + "' is already in use");
        }

        Customer customer = customerService.updateCustomer(customerId, updatedCustomer);
        logger.info("Customer {} updated successfully", customerId);
        return ResponseEntity.ok(customer);
    }

    // Delete Customer by ID
    @DeleteMapping("/{customerId}")
    public ResponseEntity<String> deleteCustomer(@PathVariable int customerId) {
        //check if customer exists or not
        Customer customer = customerService.getCustomerById(customerId);
        if (customer == null) {
            logger.warn("Delete failed - Customer {} not found", customerId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer with ID " + customerId + " not found.");
        }
        customerService.deleteCustomer(customerId);
        logger.info("Customer {} deleted successfully", customerId);
        return ResponseEntity.ok("Customer with ID " + customerId + " deleted successfully.");

    }


    //    Customer Buys the Policy
    @PostMapping("/{customerId}/policies/{policyId}")
    public ResponseEntity<Customer> buyPolicy(
            @PathVariable int customerId,
            @PathVariable int policyId
    ) {
        Customer customer = customerService.buyPolicy(customerId, policyId);
        return ResponseEntity.ok(customer);
    }

//    List of Policy Ids customer has bought
    @GetMapping("/{customerId}/policies-ids")
    public ResponseEntity<List<Integer>> getPoliciesIdsByCustomerId(@PathVariable int customerId) {
        Customer customer = customerService.getCustomerById(customerId);
        return ResponseEntity.ok(customer.getPolicyIds());
    }


//    Customer claims for the policy
    @PostMapping("/{customerId}/claims/{policyId}")
    public ResponseEntity<?> claimPolicy(
            @PathVariable int customerId,
            @PathVariable int policyId,
            @RequestBody ClaimDTO claimDTO
    ) {
        return customerService.fileClaim(customerId, policyId, claimDTO);

    }

    @GetMapping("/get-all-notifications/{customerId}")
    public ResponseEntity<?> getAllNotifications(@PathVariable int customerId){
        return ResponseEntity.ok(customerService.getAllNotifications(customerId));
    }


    @PostMapping("/{customerId}/notification/{notificationID}")
    public  ResponseEntity<?> setCustomerNotification(@PathVariable int customerId, @PathVariable int notificationID) {
        return ResponseEntity.ok(customerService.setCustomerNotification(customerId,notificationID));
    }

}
