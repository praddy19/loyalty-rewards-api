package com.ecommerce.loyalty.service;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.exception.*;
import com.ecommerce.loyalty.model.LoyaltyPoints;
import com.ecommerce.loyalty.model.LoyaltyTransaction;
import com.ecommerce.loyalty.model.Order;
import com.ecommerce.loyalty.repository.LoyaltyPointsRepository;
import com.ecommerce.loyalty.repository.LoyaltyTransactionRepository;
import com.ecommerce.loyalty.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoyaltyService {

    private final LoyaltyPointsRepository loyaltyPointsRepository;
    private final LoyaltyTransactionRepository transactionRepository;
    private final OrderRepository orderRepository;

    private static final int POINTS_PER_DOLLAR = 100;
    private static final int MIN_POINTS_FOR_REDEMPTION = 500;
    private static final int MAX_POINTS_PER_TRANSACTION = 5000;
    private static final BigDecimal CART_MINIMUM = new BigDecimal("20.00");
    private static final int POINTS_EXPIRATION_MONTHS = 12;

    /**
     * Get loyalty points balance for a user
     */
    public LoyaltyBalanceResponse getLoyaltyBalance(String userId) {
        log.info("Fetching loyalty balance for user: {}", userId);
        
        LocalDateTime now = LocalDateTime.now();
        Integer currentBalance = loyaltyPointsRepository.findActivePointsBalanceByUserId(userId, now);
        
        // Get points expiring in next 30 days
        LocalDateTime futureDate = now.plusDays(30);
        List<LoyaltyPoints> expiringPoints = loyaltyPointsRepository
            .findExpiringPointsByUserId(userId, now, futureDate);
        
        List<LoyaltyBalanceResponse.ExpiringPointsBatch> expiringBatches = expiringPoints.stream()
            .map(lp -> LoyaltyBalanceResponse.ExpiringPointsBatch.builder()
                .points(lp.getPoints())
                .expirationDate(lp.getExpirationDate())
                .build())
            .collect(Collectors.toList());
        
        return LoyaltyBalanceResponse.builder()
            .userId(userId)
            .currentBalance(currentBalance != null ? currentBalance : 0)
            .eligibleForRedemption(currentBalance != null && currentBalance >= MIN_POINTS_FOR_REDEMPTION)
            .expiringPoints(expiringBatches)
            .build();
    }

    /**
     * Check eligibility for points redemption
     */
    public EligibilityCheckResponse checkEligibility(String userId, EligibilityCheckRequest request) {
        log.info("Checking eligibility for user: {} with {} points", userId, request.getPointsToRedeem());
        
        List<EligibilityCheckResponse.ValidationMessage> validationMessages = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        Integer currentBalance = loyaltyPointsRepository.findActivePointsBalanceByUserId(userId, now);
        
        if (currentBalance == null) {
            currentBalance = 0;
        }
        
        boolean eligible = true;
        
        // Check minimum points requirement
        if (currentBalance < MIN_POINTS_FOR_REDEMPTION) {
            eligible = false;
            validationMessages.add(EligibilityCheckResponse.ValidationMessage.builder()
                .code("INSUFFICIENT_POINTS")
                .message("Minimum 500 points required for redemption")
                .build());
        }
        
        // Check cart minimum
        if (request.getCartSubtotal().compareTo(CART_MINIMUM) < 0) {
            eligible = false;
            validationMessages.add(EligibilityCheckResponse.ValidationMessage.builder()
                .code("CART_MINIMUM_NOT_MET")
                .message("Cart subtotal must be at least $20.00 to redeem points")
                .build());
        }
        
        // Check if user has enough points
        if (request.getPointsToRedeem() > currentBalance) {
            eligible = false;
            validationMessages.add(EligibilityCheckResponse.ValidationMessage.builder()
                .code("INSUFFICIENT_BALANCE")
                .message(String.format("Cannot redeem %d points. Current balance: %d points", 
                    request.getPointsToRedeem(), currentBalance))
                .build());
        }
        
        // Check maximum redemption limit
        if (request.getPointsToRedeem() > MAX_POINTS_PER_TRANSACTION) {
            eligible = false;
            validationMessages.add(EligibilityCheckResponse.ValidationMessage.builder()
                .code("REDEMPTION_LIMIT_EXCEEDED")
                .message("Maximum 5,000 points ($50.00) can be redeemed per transaction")
                .build());
        }
        
        BigDecimal discountAmount = eligible ? convertPointsToDollars(request.getPointsToRedeem()) : BigDecimal.ZERO;
        Integer remainingBalance = currentBalance - (eligible ? request.getPointsToRedeem() : 0);
        
        return EligibilityCheckResponse.builder()
            .eligible(eligible)
            .discountAmount(discountAmount)
            .remainingBalance(remainingBalance)
            .validationMessages(validationMessages)
            .build();
    }

    /**
     * Redeem loyalty points
     */
    @Transactional
    public RedemptionResponse redeemPoints(String userId, RedeemPointsRequest request) {
        log.info("Redeeming {} points for user: {} on order: {}", 
            request.getPointsToRedeem(), userId, request.getOrderId());
        
        // Validate eligibility
        EligibilityCheckRequest eligibilityRequest = EligibilityCheckRequest.builder()
            .pointsToRedeem(request.getPointsToRedeem())
            .cartSubtotal(request.getCartSubtotal())
            .build();
        
        EligibilityCheckResponse eligibility = checkEligibility(userId, eligibilityRequest);
        
        if (!eligibility.getEligible()) {
            String errorMessage = eligibility.getValidationMessages().stream()
                .map(EligibilityCheckResponse.ValidationMessage::getMessage)
                .collect(Collectors.joining(", "));
            throw new InsufficientPointsException(errorMessage);
        }
        
        // Calculate discount
        BigDecimal discountAmount = convertPointsToDollars(request.getPointsToRedeem());
        BigDecimal remainingBalance = request.getCartSubtotal().subtract(discountAmount);
        
        if (remainingBalance.compareTo(BigDecimal.ZERO) < 0) {
            remainingBalance = BigDecimal.ZERO;
        }
        
        // Deduct points using FIFO (First In First Out)
        deductPoints(userId, request.getPointsToRedeem());
        
        // Create redemption transaction
        String redemptionId = "redeem-" + UUID.randomUUID().toString();
        LoyaltyTransaction transaction = LoyaltyTransaction.builder()
            .transactionId("txn-" + UUID.randomUUID().toString())
            .userId(userId)
            .type(LoyaltyTransaction.TransactionType.REDEEMED)
            .points(-request.getPointsToRedeem())
            .description("Points redeemed for order " + request.getOrderId())
            .orderId(request.getOrderId())
            .redemptionId(redemptionId)
            .timestamp(LocalDateTime.now())
            .build();
        transactionRepository.save(transaction);
        
        // Get new balance
        Integer newBalance = loyaltyPointsRepository.findActivePointsBalanceByUserId(userId, LocalDateTime.now());
        
        boolean requiresSecondaryPayment = remainingBalance.compareTo(BigDecimal.ZERO) > 0;
        
        return RedemptionResponse.builder()
            .redemptionId(redemptionId)
            .orderId(request.getOrderId())
            .pointsRedeemed(request.getPointsToRedeem())
            .discountAmount(discountAmount)
            .remainingBalance(remainingBalance)
            .requiresSecondaryPayment(requiresSecondaryPayment)
            .acceptedPaymentMethods(requiresSecondaryPayment ? 
                Arrays.asList("CREDIT_CARD", "PAYPAL") : null)
            .newPointsBalance(newBalance != null ? newBalance : 0)
            .timestamp(LocalDateTime.now())
            .build();
    }

    /**
     * Calculate points to dollar conversion
     */
    public ConversionResponse calculateConversion(Integer points) {
        if (points < 0 || points > MAX_POINTS_PER_TRANSACTION) {
            throw new InvalidPointsAmountException(
                "Points must be between 0 and " + MAX_POINTS_PER_TRANSACTION);
        }
        
        BigDecimal discountAmount = convertPointsToDollars(points);
        
        return ConversionResponse.builder()
            .points(points)
            .discountAmount(discountAmount)
            .conversionRate(POINTS_PER_DOLLAR)
            .currency("USD")
            .build();
    }

    /**
     * Get expiring points
     */
    public ExpiringPointsResponse getExpiringPoints(String userId, Integer daysAhead) {
        log.info("Fetching expiring points for user: {} in next {} days", userId, daysAhead);
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime futureDate = now.plusDays(daysAhead);
        
        List<LoyaltyPoints> expiringPoints = loyaltyPointsRepository
            .findExpiringPointsByUserId(userId, now, futureDate);
        
        Integer totalExpiringPoints = expiringPoints.stream()
            .mapToInt(LoyaltyPoints::getPoints)
            .sum();
        
        List<ExpiringPointsResponse.ExpiringBatch> batches = expiringPoints.stream()
            .map(lp -> {
                long daysUntil = ChronoUnit.DAYS.between(now, lp.getExpirationDate());
                return ExpiringPointsResponse.ExpiringBatch.builder()
                    .points(lp.getPoints())
                    .earnedDate(lp.getEarnedDate())
                    .expirationDate(lp.getExpirationDate())
                    .daysUntilExpiration((int) daysUntil)
                    .build();
            })
            .collect(Collectors.toList());
        
        return ExpiringPointsResponse.builder()
            .userId(userId)
            .totalExpiringPoints(totalExpiringPoints)
            .expiringBatches(batches)
            .build();
    }

    /**
     * Get transaction history
     */
    public TransactionHistoryResponse getTransactionHistory(
            String userId, 
            LocalDateTime startDate, 
            LocalDateTime endDate,
            LoyaltyTransaction.TransactionType type,
            Integer page, 
            Integer limit) {
        
        log.info("Fetching transaction history for user: {}", userId);
        
        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<LoyaltyTransaction> transactionPage;
        
        if (startDate != null && endDate != null) {
            transactionPage = transactionRepository.findByUserIdAndDateRange(
                userId, startDate, endDate, pageable);
        } else if (type != null) {
            transactionPage = transactionRepository.findByUserIdAndType(userId, type, pageable);
        } else {
            transactionPage = transactionRepository.findByUserIdOrderByTimestampDesc(userId, pageable);
        }
        
        List<TransactionHistoryResponse.TransactionDto> transactions = transactionPage.getContent()
            .stream()
            .map(t -> TransactionHistoryResponse.TransactionDto.builder()
                .transactionId(t.getTransactionId())
                .type(t.getType().name())
                .points(t.getPoints())
                .description(t.getDescription())
                .orderId(t.getOrderId())
                .timestamp(t.getTimestamp())
                .build())
            .collect(Collectors.toList());
        
        Integer currentBalance = loyaltyPointsRepository
            .findActivePointsBalanceByUserId(userId, LocalDateTime.now());
        
        return TransactionHistoryResponse.builder()
            .userId(userId)
            .currentBalance(currentBalance != null ? currentBalance : 0)
            .transactions(transactions)
            .pagination(TransactionHistoryResponse.PaginationDto.builder()
                .currentPage(page)
                .totalPages(transactionPage.getTotalPages())
                .totalTransactions(transactionPage.getTotalElements())
                .limit(limit)
                .build())
            .build();
    }

    /**
     * Cancel order and refund points
     */
    @Transactional
    public CancellationResponse cancelOrderAndRefund(String userId, String orderId, 
                                                     OrderCancellationRequest request) {
        log.info("Cancelling order: {} for user: {}", orderId, userId);
        
        Order order = orderRepository.findByOrderIdAndUserId(orderId, userId)
            .orElseThrow(() -> new OrderNotFoundException("Order with ID '" + orderId + "' not found"));
        
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new OrderAlreadyCancelledException("Order has already been cancelled");
        }
        
        if (order.getStatus() == Order.OrderStatus.COMPLETED && order.getPointsRedeemed() == null) {
            throw new CancellationNotAllowedException(
                "Order has already been shipped and cannot be cancelled");
        }
        
        Integer pointsToRefund = order.getPointsRedeemed() != null ? order.getPointsRedeemed() : 0;
        
        // Update order status
        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);
        
        // Refund points if applicable
        if (pointsToRefund > 0) {
            refundPoints(userId, pointsToRefund, orderId);
        }
        
        Integer newBalance = loyaltyPointsRepository
            .findActivePointsBalanceByUserId(userId, LocalDateTime.now());
        
        return CancellationResponse.builder()
            .orderId(orderId)
            .status("CANCELLED")
            .pointsRefunded(pointsToRefund)
            .refundStatus(pointsToRefund > 0 ? "PENDING" : "NOT_APPLICABLE")
            .estimatedRefundTime(pointsToRefund > 0 ? LocalDateTime.now().plusHours(24) : null)
            .newPointsBalance(newBalance != null ? newBalance : 0)
            .timestamp(LocalDateTime.now())
            .build();
    }

    /**
     * Process secondary payment
     */
    @Transactional
    public PaymentResponse processSecondaryPayment(String userId, String orderId, 
                                                   SecondaryPaymentRequest request) {
        log.info("Processing secondary payment for order: {}", orderId);
        
        Order order = orderRepository.findByOrderIdAndUserId(orderId, userId)
            .orElseThrow(() -> new OrderNotFoundException("Order with ID '" + orderId + "' not found"));
        
        // Simulate payment processing (in real scenario, integrate with Stripe/PayPal)
        boolean paymentSuccess = processPaymentGateway(request);
        
        if (!paymentSuccess) {
            throw new PaymentFailedException("Payment was declined by the issuer");
        }
        
        // Update order
        order.setSecondaryPaymentMethod(Order.PaymentMethod.valueOf(request.getPaymentMethod()));
        order.setSecondaryPaymentAmount(request.getAmount());
        order.setStatus(Order.OrderStatus.COMPLETED);
        orderRepository.save(order);
        
        String transactionId = "txn-" + UUID.randomUUID().toString();
        
        return PaymentResponse.builder()
            .transactionId(transactionId)
            .orderId(orderId)
            .totalAmount(order.getTotal())
            .pointsDiscount(order.getPointsDiscount())
            .secondaryPaymentAmount(request.getAmount())
            .paymentMethod(request.getPaymentMethod())
            .status("COMPLETED")
            .timestamp(LocalDateTime.now())
            .build();
    }

    /**
     * Mark expired points (scheduled job)
     */
    @Transactional
    public void markExpiredPoints() {
        log.info("Running scheduled job to mark expired points");
        
        LocalDateTime now = LocalDateTime.now();
        List<LoyaltyPoints> expiredPoints = loyaltyPointsRepository.findExpiredPoints(now);
        
        for (LoyaltyPoints points : expiredPoints) {
            points.setStatus(LoyaltyPoints.PointStatus.EXPIRED);
            loyaltyPointsRepository.save(points);
            
            // Create expiration transaction
            LoyaltyTransaction transaction = LoyaltyTransaction.builder()
                .transactionId("txn-" + UUID.randomUUID().toString())
                .userId(points.getUserId())
                .type(LoyaltyTransaction.TransactionType.EXPIRED)
                .points(-points.getPoints())
                .description("Points expired after 12 months")
                .timestamp(LocalDateTime.now())
                .build();
            transactionRepository.save(transaction);
        }
        
        log.info("Marked {} point batches as expired", expiredPoints.size());
    }

    // Helper methods

    private BigDecimal convertPointsToDollars(Integer points) {
        return new BigDecimal(points)
            .divide(new BigDecimal(POINTS_PER_DOLLAR), 2, RoundingMode.HALF_UP);
    }

    private void deductPoints(String userId, Integer pointsToDeduct) {
        LocalDateTime now = LocalDateTime.now();
        List<LoyaltyPoints> activePoints = loyaltyPointsRepository
            .findActivePointsByUserId(userId, now);
        
        int remaining = pointsToDeduct;
        
        for (LoyaltyPoints points : activePoints) {
            if (remaining <= 0) break;
            
            if (points.getPoints() <= remaining) {
                remaining -= points.getPoints();
                points.setStatus(LoyaltyPoints.PointStatus.REDEEMED);
            } else {
                // Split the points batch
                int deducted = remaining;
                points.setPoints(points.getPoints() - deducted);
                remaining = 0;
            }
            loyaltyPointsRepository.save(points);
        }
    }

    private void refundPoints(String userId, Integer pointsToRefund, String orderId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expirationDate = now.plusMonths(POINTS_EXPIRATION_MONTHS);
        
        LoyaltyPoints refundedPoints = LoyaltyPoints.builder()
            .userId(userId)
            .points(pointsToRefund)
            .earnedDate(now)
            .expirationDate(expirationDate)
            .status(LoyaltyPoints.PointStatus.ACTIVE)
            .orderId(orderId)
            .description("Points refunded for cancelled order " + orderId)
            .build();
        loyaltyPointsRepository.save(refundedPoints);
        
        // Create refund transaction
        LoyaltyTransaction transaction = LoyaltyTransaction.builder()
            .transactionId("txn-" + UUID.randomUUID().toString())
            .userId(userId)
            .type(LoyaltyTransaction.TransactionType.REFUNDED)
            .points(pointsToRefund)
            .description("Points refunded for cancelled order " + orderId)
            .orderId(orderId)
            .timestamp(now)
            .build();
        transactionRepository.save(transaction);
    }

    private boolean processPaymentGateway(SecondaryPaymentRequest request) {
        // Simulate payment gateway integration
        // In real implementation, integrate with Stripe, PayPal, etc.
        log.info("Processing payment via {}", request.getPaymentMethod());
        return true; // Simulate success
    }
}