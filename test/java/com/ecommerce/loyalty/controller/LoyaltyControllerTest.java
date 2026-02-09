package com.ecommerce.loyalty.controller;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.service.LoyaltyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoyaltyController.class)
@AutoConfigureMockMvc(addFilters = false)
class LoyaltyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LoyaltyService loyaltyService;

    private String testUserId;

    @BeforeEach
    void setUp() {
        testUserId = "user-12345";
    }

    @Test
    @DisplayName("TC-LR-005: Verify API endpoint GET /loyalty/balance returns correct balance")
    @WithMockUser(username = "user-12345")
    void testGetLoyaltyBalance_Success() throws Exception {
        // Given
        LoyaltyBalanceResponse response = LoyaltyBalanceResponse.builder()
                .userId(testUserId)
                .currentBalance(1200)
                .eligibleForRedemption(true)
                .expiringPoints(Collections.emptyList())
                .build();
        
        when(loyaltyService.getLoyaltyBalance(anyString())).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/v1/loyalty/balance")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(testUserId))
                .andExpect(jsonPath("$.currentBalance").value(1200))
                .andExpect(jsonPath("$.eligibleForRedemption").value(true));
    }

    @Test
    @DisplayName("TC-LR-008: Verify eligibility check for cart subtotal = $20.00")
    @WithMockUser(username = "user-12345")
    void testCheckEligibility_CartMinimumMet() throws Exception {
        // Given
        EligibilityCheckRequest request = EligibilityCheckRequest.builder()
                .pointsToRedeem(1000)
                .cartSubtotal(new BigDecimal("20.00"))
                .build();
        
        EligibilityCheckResponse response = EligibilityCheckResponse.builder()
                .eligible(true)
                .discountAmount(new BigDecimal("10.00"))
                .remainingBalance(500)
                .validationMessages(Collections.emptyList())
                .build();
        
        when(loyaltyService.checkEligibility(anyString(), any(EligibilityCheckRequest.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(post("/v1/loyalty/eligibility")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(true))
                .andExpect(jsonPath("$.discountAmount").value(10.00));
    }

    @Test
    @DisplayName("TC-LR-020: Verify points redemption returns correct discount")
    @WithMockUser(username = "user-12345")
    void testRedeemPoints_Success() throws Exception {
        // Given
        RedeemPointsRequest request = RedeemPointsRequest.builder()
                .orderId("order-abc123")
                .pointsToRedeem(1500)
                .cartSubtotal(new BigDecimal("60.00"))
                .build();
        
        RedemptionResponse response = RedemptionResponse.builder()
                .redemptionId("redeem-001")
                .orderId("order-abc123")
                .pointsRedeemed(1500)
                .discountAmount(new BigDecimal("15.00"))
                .remainingBalance(new BigDecimal("45.00"))
                .requiresSecondaryPayment(true)
                .acceptedPaymentMethods(Arrays.asList("CREDIT_CARD", "PAYPAL"))
                .newPointsBalance(500)
                .timestamp(LocalDateTime.now())
                .build();
        
        when(loyaltyService.redeemPoints(anyString(), any(RedeemPointsRequest.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(post("/v1/loyalty/redeem")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.redemptionId").value("redeem-001"))
                .andExpect(jsonPath("$.pointsRedeemed").value(1500))
                .andExpect(jsonPath("$.discountAmount").value(15.00))
                .andExpect(jsonPath("$.requiresSecondaryPayment").value(true));
    }

    @Test
    @DisplayName("TC-LR-012: Verify conversion endpoint calculates correctly")
    @WithMockUser(username = "user-12345")
    void testCalculateConversion_Success() throws Exception {
        // Given
        ConversionResponse response = ConversionResponse.builder()
                .points(2500)
                .discountAmount(new BigDecimal("25.00"))
                .conversionRate(100)
                .currency("USD")
                .build();
        
        when(loyaltyService.calculateConversion(anyInt())).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/v1/loyalty/conversion")
                .param("points", "2500")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.points").value(2500))
                .andExpect(jsonPath("$.discountAmount").value(25.00))
                .andExpect(jsonPath("$.conversionRate").value(100));
    }

    @Test
    @DisplayName("TC-LR-046: Verify expiring points endpoint")
    @WithMockUser(username = "user-12345")
    void testGetExpiringPoints_Success() throws Exception {
        // Given
        ExpiringPointsResponse response = ExpiringPointsResponse.builder()
                .userId(testUserId)
                .totalExpiringPoints(1500)
                .expiringBatches(Arrays.asList(
                    ExpiringPointsResponse.ExpiringBatch.builder()
                        .points(500)
                        .earnedDate(LocalDateTime.now().minusMonths(11))
                        .expirationDate(LocalDateTime.now().plusDays(15))
                        .daysUntilExpiration(15)
                        .build()
                ))
                .build();
        
        when(loyaltyService.getExpiringPoints(anyString(), anyInt())).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/v1/loyalty/expiring")
                .param("daysAhead", "30")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(testUserId))
                .andExpect(jsonPath("$.totalExpiringPoints").value(1500))
                .andExpect(jsonPath("$.expiringBatches[0].points").value(500));
    }
}