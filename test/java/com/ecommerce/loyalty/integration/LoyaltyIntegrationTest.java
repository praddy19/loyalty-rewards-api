package com.ecommerce.loyalty.integration;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.model.LoyaltyPoints;
import com.ecommerce.loyalty.model.Order;
import com.ecommerce.loyalty.repository.LoyaltyPointsRepository;
import com.ecommerce.loyalty.repository.OrderRepository;
import com.ecommerce.loyalty.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoyaltyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LoyaltyPointsRepository loyaltyPointsRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String testUserId;
    private String authToken;

    @BeforeEach
    void setUp() {
        testUserId = "user-integration-test";
        authToken = jwtTokenProvider.generateToken(testUserId);
        
        // Clean up test data
        loyaltyPointsRepository.deleteAll();
        orderRepository.deleteAll();
    }

    @Test
    @DisplayName("TC-LR-054: End-to-End Test - Full redemption flow with partial payment")
    void testFullRedemptionFlow() throws Exception {
        // Step 1: Create loyalty points for user
        LoyaltyPoints points = LoyaltyPoints.builder()
                .userId(testUserId)
                .points(2500)
                .earnedDate(LocalDateTime.now())
                .expirationDate(LocalDateTime.now().plusMonths(12))
                .status(LoyaltyPoints.PointStatus.ACTIVE)
                .build();
        loyaltyPointsRepository.save(points);

        // Step 2: Check balance
        mockMvc.perform(get("/v1/loyalty/balance")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentBalance").value(2500))
                .andExpect(jsonPath("$.eligibleForRedemption").value(true));

        // Step 3: Check eligibility
        EligibilityCheckRequest eligibilityRequest = EligibilityCheckRequest.builder()
                .pointsToRedeem(2000)
                .cartSubtotal(new BigDecimal("75.00"))
                .build();

        mockMvc.perform(post("/v1/loyalty/eligibility")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(eligibilityRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(true))
                .andExpect(jsonPath("$.discountAmount").value(20.00));

        // Step 4: Redeem points
        RedeemPointsRequest redeemRequest = RedeemPointsRequest.builder()
                .orderId("order-integration-001")
                .pointsToRedeem(2000)
                .cartSubtotal(new BigDecimal("75.00"))
                .build();

        mockMvc.perform(post("/v1/loyalty/redeem")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(redeemRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pointsRedeemed").value(2000))
                .andExpect(jsonPath("$.discountAmount").value(20.00))
                .andExpect(jsonPath("$.requiresSecondaryPayment").value(true))
                .andExpect(jsonPath("$.newPointsBalance").value(500));

        // Step 5: Verify balance after redemption
        mockMvc.perform(get("/v1/loyalty/balance")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentBalance").value(500));

        // Verify database state
        Integer finalBalance = loyaltyPointsRepository.findActivePointsBalanceByUserId(
            testUserId, LocalDateTime.now());
        assertThat(finalBalance).isEqualTo(500);
    }

    @Test
    @DisplayName("TC-LR-056: End-to-End Test - Order cancellation and points refund")
    void testOrderCancellationAndRefund() throws Exception {
        // Step 1: Create order with points redeemed
        Order order = Order.builder()
                .orderId("order-cancel-001")
                .userId(testUserId)
                .subtotal(new BigDecimal("50.00"))
                .total(new BigDecimal("50.00"))
                .pointsRedeemed(3000)
                .pointsDiscount(new BigDecimal("30.00"))
                .status(Order.OrderStatus.COMPLETED)
                .pointsEarnedEligible(false)
                .build();
        orderRepository.save(order);

        // Step 2: Create initial points balance
        LoyaltyPoints initialPoints = LoyaltyPoints.builder()
                .userId(testUserId)
                .points(1000)
                .earnedDate(LocalDateTime.now())
                .expirationDate(LocalDateTime.now().plusMonths(12))
                .status(LoyaltyPoints.PointStatus.ACTIVE)
                .build();
        loyaltyPointsRepository.save(initialPoints);

        // Step 3: Cancel order
        OrderCancellationRequest cancelRequest = OrderCancellationRequest.builder()
                .reason("Changed mind")
                .cancellationType("USER_INITIATED")
                .build();

        mockMvc.perform(post("/v1/orders/order-cancel-001/cancel")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(cancelRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value("order-cancel-001"))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.pointsRefunded").value(3000))
                .andExpect(jsonPath("$.newPointsBalance").value(4000));

        // Step 4: Verify balance after refund
        Integer finalBalance = loyaltyPointsRepository.findActivePointsBalanceByUserId(
            testUserId, LocalDateTime.now());
        assertThat(finalBalance).isEqualTo(4000);

        // Verify order status
        Order cancelledOrder = orderRepository.findByOrderId("order-cancel-001").orElseThrow();
        assertThat(cancelledOrder.getStatus()).isEqualTo(Order.OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("TC-LR-057: Security Test - Verify unauthorized access is blocked")
    void testUnauthorizedAccess() throws Exception {
        mockMvc.perform(get("/v1/loyalty/balance")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("TC-LR-041: Verify points discount only reduces product subtotal")
    void testPointsDiscountCalculation() throws Exception {
        // Create points
        LoyaltyPoints points = LoyaltyPoints.builder()
                .userId(testUserId)
                .points(3000)
                .earnedDate(LocalDateTime.now())
                .expirationDate(LocalDateTime.now().plusMonths(12))
                .status(LoyaltyPoints.PointStatus.ACTIVE)
                .build();
        loyaltyPointsRepository.save(points);

        // Redeem points
        RedeemPointsRequest request = RedeemPointsRequest.builder()
                .orderId("order-discount-001")
                .pointsToRedeem(2000)
                .cartSubtotal(new BigDecimal("50.00"))
                .build();

        mockMvc.perform(post("/v1/loyalty/redeem")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountAmount").value(20.00))
                .andExpect(jsonPath("$.remainingBalance").value(30.00));
    }
}