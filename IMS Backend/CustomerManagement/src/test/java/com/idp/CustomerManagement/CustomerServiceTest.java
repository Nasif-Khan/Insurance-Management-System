package com.idp.CustomerManagement;

import com.idp.CustomerManagement.dto.ClaimDTO;
import com.idp.CustomerManagement.model.Customer;
import com.idp.CustomerManagement.repository.CustomerRepository;
import com.idp.CustomerManagement.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private WebClient policyWebClient;

    @Mock
    private WebClient claimWebClient;

    @Mock
    private WebClient notificationWebClient;

    // Needed for mocking chained WebClient calls
    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        customer = new Customer();
        customer.setCustomerId(1);
        customer.setName("John Doe");
        customer.setEmail("john@example.com");
        customer.setPhone("1234567890");
        customer.setAddress("123 Street");
        customer.setPolicyIds(new ArrayList<>());
        customer.setClaimIds(new ArrayList<>());
        customer.setNotificationIds(new ArrayList<>());
    }

    @Test
    void testGetAllCustomers() {
        when(customerRepository.findAll()).thenReturn(List.of(customer));

        List<Customer> customers = customerService.getAllCustomers();

        assertEquals(1, customers.size());
        assertEquals("John Doe", customers.get(0).getName());
        verify(customerRepository, times(1)).findAll();
    }

    @Test
    void testSaveCustomer() {
        when(customerRepository.save(customer)).thenReturn(customer);

        Customer saved = customerService.saveCustomer(customer);

        assertNotNull(saved);
        assertEquals("john@example.com", saved.getEmail());
        verify(customerRepository, times(1)).save(customer);
    }

    @Test
    void testExistsByEmail() {
        when(customerRepository.existsByEmail("john@example.com")).thenReturn(true);

        boolean exists = customerService.existsByEmail("john@example.com");

        assertTrue(exists);
        verify(customerRepository).existsByEmail("john@example.com");
    }

    @Test
    void testGetCustomerById() {
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));

        Customer result = customerService.getCustomerById(1);

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
    }

    @Test
    void testUpdateCustomer_Success() {
        Customer updated = new Customer();
        updated.setName("Jane");
        updated.setEmail("jane@example.com");
        updated.setPhone("9876543210");
        updated.setAddress("456 Avenue");

        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        Customer result = customerService.updateCustomer(1, updated);

        assertEquals("Jane", result.getName());
        assertEquals("jane@example.com", result.getEmail());
        verify(customerRepository).save(customer);
    }

    @Test
    void testDeleteCustomer() {
        doNothing().when(customerRepository).deleteById(1);

        customerService.deleteCustomer(1);

        verify(customerRepository, times(1)).deleteById(1);
    }

    @Test
    void testBuyPolicy_Success() {
        when(customerRepository.findById(1)).thenReturn(Optional.of(customer));

        // Mock WebClient post
        when(policyWebClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString(), anyInt(), anyInt())).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(Mono.empty());

        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        Customer result = customerService.buyPolicy(1, 101);

        assertTrue(result.getPolicyIds().contains(101));
        verify(policyWebClient).post();
        verify(customerRepository).save(customer);
    }

}
