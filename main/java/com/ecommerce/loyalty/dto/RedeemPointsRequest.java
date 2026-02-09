package com.ecommerce.loyalty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RedeemPointsRequest {

    @JsonProperty("orderId")
    @NotBlank(message = "Order ID is required")
    private String orderId;

    @JsonProperty("pointsToRedeem")
    @NotNull(message = "Points to redeem is required")
    @Min(value = 500, message = "Minimum 500 points required for redemption")
    @Max(value = 5000, message = "Maximum 5000 points can be redeemed per transaction")
    private Integer pointsToRedeem;

    @JsonProperty("cartSubtotal")
    @NotNull(message = "Cart subtotal is required")
    @DecimalMin(value = "20.00", message = "Cart subtotal must be at least $20.00")
    private BigDecimal cartSubtotal;
}