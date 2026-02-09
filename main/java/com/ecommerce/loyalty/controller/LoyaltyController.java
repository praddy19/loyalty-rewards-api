package com.ecommerce.loyalty.controller;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.model.LoyaltyTransaction;
import com.ecommerce.loyalty.service.LoyaltyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Tag(name = "Loyalty Rewards API", description = "API endpoints for loyalty points management")
@SecurityRequirement(name = "BearerAuth")
public class LoyaltyController {

    private final LoyaltyService loyaltyService;

    @GetMapping("/loyalty/balance")
    @Operation(summary = "Get user's loyalty points balance", 
               description = "Retrieves the current loyalty points balance for the authenticated user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved loyalty points balance",
                    content = @Content(schema = @Schema(implementation = LoyaltyBalanceResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LoyaltyBalanceResponse> getLoyaltyBalance(Authentication authentication) {
        String userId = authentication.getName();
        LoyaltyBalanceResponse response = loyaltyService.getLoyaltyBalance(userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/loyalty/eligibility")
    @Operation(summary = "Check redemption eligibility", 
               description = "Validates if the user is eligible to redeem points")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Eligibility check completed",
                    content = @Content(schema = @Schema(implementation = EligibilityCheckResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<EligibilityCheckResponse> checkEligibility(
            Authentication authentication,
            @Valid @RequestBody EligibilityCheckRequest request) {
        String userId = authentication.getName();
        EligibilityCheckResponse response = loyaltyService.checkEligibility(userId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/loyalty/redeem")
    @Operation(summary = "Redeem loyalty points", 
               description = "Applies loyalty points as a discount to the current cart/order")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Points successfully redeemed",
                    content = @Content(schema = @Schema(implementation = RedemptionResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<RedemptionResponse> redeemPoints(
            Authentication authentication,
            @Valid @RequestBody RedeemPointsRequest request) {
        String userId = authentication.getName();
        RedemptionResponse response = loyaltyService.redeemPoints(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/loyalty/conversion")
    @Operation(summary = "Calculate points-to-dollar conversion", 
               description = "Calculates the dollar discount for a given number of points")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Conversion calculated successfully",
                    content = @Content(schema = @Schema(implementation = ConversionResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid points value",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ConversionResponse> calculateConversion(
            @Parameter(description = "Number of points to convert", example = "2500")
            @RequestParam @Min(0) @Max(5000) Integer points) {
        ConversionResponse response = loyaltyService.calculateConversion(points);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/orders/{orderId}/payment")
    @Operation(summary = "Complete payment with secondary method", 
               description = "Processes the remaining balance after points redemption")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Payment completed successfully",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))),
        @ApiResponse(responseCode = "402", description = "Payment failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Order not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PaymentResponse> completeSecondaryPayment(
            Authentication authentication,
            @PathVariable String orderId,
            @Valid @RequestBody SecondaryPaymentRequest request) {
        String userId = authentication.getName();
        PaymentResponse response = loyaltyService.processSecondaryPayment(userId, orderId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/orders/{orderId}/cancel")
    @Operation(summary = "Cancel order and refund points", 
               description = "Cancels an order and automatically refunds loyalty points")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order cancelled and points refund initiated",
                    content = @Content(schema = @Schema(implementation = CancellationResponse.class))),
        @ApiResponse(responseCode = "404", description = "Order not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Order cannot be cancelled",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CancellationResponse> cancelOrderAndRefund(
            Authentication authentication,
            @PathVariable String orderId,
            @Valid @RequestBody OrderCancellationRequest request) {
        String userId = authentication.getName();
        CancellationResponse response = loyaltyService.cancelOrderAndRefund(userId, orderId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/loyalty/transactions")
    @Operation(summary = "Get points transaction history", 
               description = "Retrieves the transaction history for the authenticated user's loyalty points")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transaction history retrieved successfully",
                    content = @Content(schema = @Schema(implementation = TransactionHistoryResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<TransactionHistoryResponse> getTransactionHistory(
            Authentication authentication,
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate,
            @RequestParam(required = false) LoyaltyTransaction.TransactionType transactionType,
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) Integer limit) {
        String userId = authentication.getName();
        TransactionHistoryResponse response = loyaltyService.getTransactionHistory(
            userId, startDate, endDate, transactionType, page, limit);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/loyalty/expiring")
    @Operation(summary = "Get expiring points", 
               description = "Retrieves points that are expiring within the specified number of days")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Expiring points retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ExpiringPointsResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ExpiringPointsResponse> getExpiringPoints(
            Authentication authentication,
            @Parameter(description = "Number of days to look ahead", example = "30")
            @RequestParam(defaultValue = "30") @Min(1) @Max(365) Integer daysAhead) {
        String userId = authentication.getName();
        ExpiringPointsResponse response = loyaltyService.getExpiringPoints(userId, daysAhead);
        return ResponseEntity.ok(response);
    }
}