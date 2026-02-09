package com.ecommerce.loyalty.service;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.exception.InsufficientPointsException;
import com.ecommerce.loyalty.model.LoyaltyPoints;
import com.ecommerce.loyalty.model.LoyaltyTransaction;
import com.ecommerce.loyalty.repository.LoyaltyPointsRepository;
import com.ecommerce.loyalty.repository.LoyaltyTransactionRepository;
import com.ecommerce.loyalty.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoyaltyServiceTest {

    @Mock
    private LoyaltyPointsRepository loyaltyPointsRepository;

    @Mock
    private LoyaltyTransactionRepository transactionRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private LoyaltyService loyaltyService;

    private String testUserId;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        testUserId = "user-12345";
        now = LocalDateTime.now();
    }

    @Test
    @DisplayName("TC-LR-001: Verify loyalty balance for user with sufficient points")
    void testGetLoyaltyBalance_WithSufficientPoints() {
        // Given
        Integer expectedBalance = 2500;
        when(loyaltyPointsRepository.findActivePointsBalanceByUserId(eq(testUserId), any(LocalDateTime.class)))
                .thenReturn(expectedBalance);
        when(loyaltyPointsRepository.findExpiringPointsByUserId(eq(testUserId), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList());

        // When
        LoyaltyBalanceResponse response = loyaltyService.getLoyaltyBalance(testUserId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getUserId()).isEqualTo(testUserId);
        assertThat(response.getCurrentBalance()).isEqualTo(expectedBalance);
        assertThat(response.getEligibleForRedemption()).isTrue();
        verify(loyaltyPointsRepository).findActivePointsBalanceByUserId(eq(testUserId), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("TC-LR-003: Verify eligibility check fails for users with less than 500 points")
    void testCheckEligibility_InsufficientPoints() {
        // Given
        Integer currentBalance = 250;
        EligibilityCheckRequest request = EligibilityCheckRequest.builder()
                .pointsToRedeem(500)
                .cartSubtotal(new BigDecimal("50.00"))
                .build();
        
        when(loyaltyPointsRepository.findActivePointsBalanceByUserId(eq(testUserId), any(LocalDateTime.class)))
                .thenReturn(currentBalance);

        // When
        EligibilityCheckResponse response = loyaltyService.checkEligibility(testUserId, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getEligible()).isFalse();
        assertThat(response.getValidationMessages()).isNotEmpty();
        assertThat(response.getValidationMessages().get(0).getCode()).isEqualTo("INSUFFICIENT_POINTS");
    }

    @Test
    @DisplayName("TC-LR-007: Verify points redemption is blocked when cart subtotal < $20.00")
    void testCheckEligibility_CartMinimumNotMet() {
        // Given
        Integer currentBalance = 1000;
        EligibilityCheckRequest request = EligibilityCheckRequest.builder()
                .pointsToRedeem(500)
                .cartSubtotal(new BigDecimal("15.00"))
                .build();
        
        when(loyaltyPointsRepository.findActivePointsBalanceByUserId(eq(testUserId), any(LocalDateTime.class)))
                .thenReturn(currentBalance);

        // When
        EligibilityCheckResponse response = loyaltyService.checkEligibility(testUserId, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getEligible()).isFalse();
        assertThat(response.getValidationMessages())
                .anyMatch(msg -> msg.getCode().equals("CART_MINIMUM_NOT_MET"));
    }

    @Test
    @DisplayName("TC-LR-012: Verify conversion rate of 100 points = $1.00")
    void testCalculateConversion_ValidPoints() {
        // Given
        Integer points = 1000;

        // When
        ConversionResponse response = loyaltyService.calculateConversion(points);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getPoints()).isEqualTo(points);
        assertThat(response.getDiscountAmount()).isEqualByComparingTo(new BigDecimal("10.00"));
        assertThat(response.getConversionRate()).isEqualTo(100);
        assertThat(response.getCurrency()).isEqualTo("USD");
    }

    @Test
    @DisplayName("TC-LR-014: Verify maximum redemption of 5,000 points is enforced")
    void testCheckEligibility_MaximumRedemption() {
        // Given
        Integer currentBalance = 10000;
        EligibilityCheckRequest request = EligibilityCheckRequest.builder()
                .pointsToRedeem(5000)
                .cartSubtotal(new BigDecimal("100.00"))
                .build();
        
        when(loyaltyPointsRepository.findActivePointsBalanceByUserId(eq(testUserId), any(LocalDateTime.class)))
                .thenReturn(currentBalance);

        // When
        EligibilityCheckResponse response = loyaltyService.checkEligibility(testUserId, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getEligible()).isTrue();
        assertThat(response.getDiscountAmount()).isEqualByComparingTo(new BigDecimal("50.00"));
    }

    @Test
    @DisplayName("TC-LR-015: Verify system rejects redemption exceeding 5,000 points")
    void testCheckEligibility_ExceedsMaximum() {
        // Given
        Integer currentBalance = 10000;
        EligibilityCheckRequest request = EligibilityCheckRequest.builder()
                .pointsToRedeem(5001)
                .cartSubtotal(new BigDecimal("100.00"))
                .build();
        
        when(loyaltyPointsRepository.findActivePointsBalanceByUserId(eq(testUserId), any(LocalDateTime.class)))
                .thenReturn(currentBalance);

        // When
        EligibilityCheckResponse response = loyaltyService.checkEligibility(testUserId, request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getEligible()).isFalse();
        assertThat(response.getValidationMessages())
                .anyMatch(msg -> msg.getCode().equals("REDEMPTION_LIMIT_EXCEEDED"));
    }

    @Test
    @DisplayName("TC-LR-016: Verify user cannot redeem more points than available balance")
    void testRedeemPoints_InsufficientBalance() {
        // Given
        Integer currentBalance = 800;
        RedeemPointsRequest request = RedeemPointsRequest.builder()
                .orderId("order-123")
                .pointsToRedeem(1000)
                .cartSubtotal(new BigDecimal("50.00"))
                .build();
        
        when(loyaltyPointsRepository.findActivePointsBalanceByUserId(eq(testUserId), any(LocalDateTime.class)))
                .thenReturn(currentBalance);

        // When & Then
        assertThatThrownBy(() -> loyaltyService.redeemPoints(testUserId, request))
                .isInstanceOf(InsufficientPointsException.class)
                .hasMessageContaining("Cannot redeem 1000 points");
    }

    @Test
    @DisplayName("TC-LR-046: Verify expiring points are retrieved correctly")
    void testGetExpiringPoints() {
        // Given
        Integer daysAhead = 30;
        LoyaltyPoints expiringPoint = LoyaltyPoints.builder()
                .userId(testUserId)
                .points(500)
                .earnedDate(now.minusMonths(11))
                .expirationDate(now.plusDays(15))
                .status(LoyaltyPoints.PointStatus.ACTIVE)
                .build();
        
        when(loyaltyPointsRepository.findExpiringPointsByUserId(
                eq(testUserId), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(expiringPoint));

        // When
        ExpiringPointsResponse response = loyaltyService.getExpiringPoints(testUserId, daysAhead);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getUserId()).isEqualTo(testUserId);
        assertThat(response.getTotalExpiringPoints()).isEqualTo(500);
        assertThat(response.getExpiringBatches()).hasSize(1);
        assertThat(response.getExpiringBatches().get(0).getPoints()).isEqualTo(500);
    }

    @Test
    @DisplayName("TC-LR-048: Verify scheduled job marks expired points")
    void testMarkExpiredPoints() {
        // Given
        LoyaltyPoints expiredPoint = LoyaltyPoints.builder()
                .id(1L)
                .userId(testUserId)
                .points(1000)
                .earnedDate(now.minusMonths(13))
                .expirationDate(now.minusDays(1))
                .status(LoyaltyPoints.PointStatus.ACTIVE)
                .build();
        
        when(loyaltyPointsRepository.findExpiredPoints(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(expiredPoint));
        when(loyaltyPointsRepository.save(any(LoyaltyPoints.class)))
                .thenReturn(expiredPoint);
        when(transactionRepository.save(any(LoyaltyTransaction.class)))
                .thenReturn(new LoyaltyTransaction());

        // When
        loyaltyService.markExpiredPoints();

        // Then
        verify(loyaltyPointsRepository).findExpiredPoints(any(LocalDateTime.class));
        verify(loyaltyPointsRepository).save(argThat(lp -> 
            lp.getStatus() == LoyaltyPoints.PointStatus.EXPIRED
        ));
        verify(transactionRepository).save(argThat(txn -> 
            txn.getType() == LoyaltyTransaction.TransactionType.EXPIRED
        ));
    }
}