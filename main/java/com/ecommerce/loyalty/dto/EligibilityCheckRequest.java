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
public class EligibilityCheckRequest {

    @JsonProperty("pointsToRedeem")
    @NotNull(message = "Points to redeem is required")
    @Min(value = 500, message = "Minimum 500 points required for redemption")
    @Max(value = 5000, message = "Maximum 5000 points can be redeemed per transaction")
    private Integer pointsToRedeem;

    @JsonProperty("cartSubtotal")
    @NotNull(message = "Cart subtotal is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Cart subtotal must be greater than 0")
    private BigDecimal cartSubtotal;
}