package com.idp.ClaimManagement.service;

import com.idp.ClaimManagement.enums.Status;
import com.idp.ClaimManagement.exception.ResourceNotFoundException;
import com.idp.ClaimManagement.model.Claim;
import com.idp.ClaimManagement.model.ClaimDTO;
import com.idp.ClaimManagement.repository.ClaimRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private WebClient policyWebClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private ClaimService claimService;

    @Test
    void fileClaim() {
        int customerId = 101;
        int policyId = 201;
        ClaimDTO claimDTO = new ClaimDTO();
        claimDTO.setClaimAmount(1000.0);
        claimDTO.setDescription("Test Claim");

        Claim savedClaim = new Claim();

        savedClaim.setClaimId(1);
        savedClaim.setCustomerId(customerId);
        savedClaim.setPolicyId(policyId);
        savedClaim.setStatus(Status.FILED);
        savedClaim.setClaimAmount(claimDTO.getClaimAmount());
        savedClaim.setDescription(claimDTO.getDescription());

        when(claimRepository.save(Mockito.<Claim>any())).thenReturn(savedClaim);

        when(policyWebClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString(), anyInt(), anyInt())).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(Mono.empty());

        int result = claimService.fileClaim(customerId, policyId, claimDTO);

        assertEquals(savedClaim.getClaimId(), result);

        // Verify WebClient call
        verify(policyWebClient, times(1)).post();
        verify(requestBodyUriSpec, times(1)).uri(anyString(), eq(policyId), eq(savedClaim.getClaimId()));
        verify(requestBodyUriSpec, times(1)).retrieve();
        verify(responseSpec, times(1)).toBodilessEntity();
    }


    @Test
    void getClaimById_ValidId() throws ResourceNotFoundException {
        int claimId = 1;
        Claim claim = new Claim();
        claim.setClaimId(claimId);
        claim.setCustomerId(101);
        claim.setPolicyId(201);
        claim.setStatus(Status.UNDER_REVIEW);
        claim.setClaimAmount(1000.0);
        claim.setDescription("Test Claim");

        when(claimRepository.findById(anyInt())).thenReturn(Optional.of(claim));

        claimService.getClaimById(claimId);

        verify(claimRepository, times(1)).findById(anyInt());
    }

    @Test
    void testGetClaimById_invalidId() {
        int invalidClaimId = 999;

        when(claimRepository.findById(invalidClaimId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> claimService.getClaimById(invalidClaimId));

        verify(claimRepository, times(1)).findById(invalidClaimId);
    }

    @Test
    void updateClaimStatus_validId() throws ResourceNotFoundException {
        int claimId = 1;
        Claim claim = new Claim();
        claim.setClaimId(claimId);
        claim.setCustomerId(101);
        claim.setPolicyId(201);
        claim.setStatus(Status.UNDER_REVIEW);
        claim.setClaimAmount(1000.0);
        claim.setDescription("Test Claim");

        when(claimRepository.findById(anyInt())).thenReturn(Optional.of(claim));
        when(claimRepository.save(Mockito.<Claim>any())).thenAnswer(i -> i.getArguments()[0]);


        Claim saved = claimService.updateClaimStatus(claimId, "REJECTED");

        assertNotNull(saved);
        assertEquals(Status.REJECTED, saved.getStatus());

        verify(claimRepository, times(1)).findById(claimId);
        verify(claimRepository, times(1)).save(claim);
    }

    @Test
    void testUpdateClaimStatus_notFound() {
        int claimId = 99;
        when(claimRepository.findById(claimId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> claimService.updateClaimStatus(claimId, "APPROVED"));

        verify(claimRepository, times(1)).findById(claimId);
        verify(claimRepository, times(0)).save(any(Claim.class) );
    }
}