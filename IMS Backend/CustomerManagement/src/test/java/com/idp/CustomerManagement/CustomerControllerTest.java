package com.idp.CustomerManagement;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.idp.CustomerManagement.controller.CustomerController;
import com.idp.CustomerManagement.dto.ClaimDTO;
import com.idp.CustomerManagement.model.Customer;
import com.idp.CustomerManagement.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)  // Load only the controller layer
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Autowired
    private ObjectMapper objectMapper;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer(1, "John Doe", "john@example.com", "1234567890", "NY",
                Arrays.asList(101, 102), Arrays.asList(201), Arrays.asList(301));
    }

    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/customers/health-check"))
                .andExpect(status().isOk())
                .andExpect(content().string("Customer Management Service is up and running"));
    }

    @Test
    void testGetAllCustomers() throws Exception {
        Mockito.when(customerService.getAllCustomers()).thenReturn(List.of(customer));

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John Doe"));
    }

    @Test
    void testCreateCustomer_Success() throws Exception {
        Mockito.when(customerService.existsByEmail("john@example.com")).thenReturn(false);
        Mockito.when(customerService.saveCustomer(any(Customer.class))).thenReturn(customer);

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customer)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    void testCreateCustomer_EmailConflict() throws Exception {
        Mockito.when(customerService.existsByEmail("john@example.com")).thenReturn(true);

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customer)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Email 'john@example.com' is already in use"));
    }

    @Test
    void testGetCustomerById_Found() throws Exception {
        Mockito.when(customerService.getCustomerById(1)).thenReturn(customer);

        mockMvc.perform(get("/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    void testGetCustomerById_NotFound() throws Exception {
        Mockito.when(customerService.getCustomerById(1)).thenReturn(null);

        mockMvc.perform(get("/customers/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Customer with ID 1 does not exist"));
    }

    @Test
    void testDeleteCustomer_Success() throws Exception {
        Mockito.when(customerService.getCustomerById(1)).thenReturn(customer);

        mockMvc.perform(delete("/customers/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Customer with ID 1 deleted successfully."));
    }

    @Test
    void testBuyPolicy() throws Exception {
        Mockito.when(customerService.buyPolicy(1, 101)).thenReturn(customer);

        mockMvc.perform(post("/customers/1/policies/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.policyIds[0]").value(101));
    }

//    @Test
//    void testClaimPolicy() throws Exception {
//        ClaimDTO claimDTO = new ClaimDTO(); // populate if needed
//        Mockito.when(customerService.fileClaim(eq(1), eq(101), any(ClaimDTO.class)))
//                .thenReturn(ResponseEntity.ok("Claim filed successfully"));
//
//        mockMvc.perform(post("/customers/1/claims/101")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(claimDTO)))
//                .andExpect(status().isOk())
//                .andExpect(content().string("Claim filed successfully"));
//    }

    @Test
    void testGetAllNotifications() throws Exception {
        Mockito.when(customerService.getAllNotifications(1)).thenReturn(Arrays.asList(301, 302));

        mockMvc.perform(get("/customers/get-all-notifications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(301));
    }
}
