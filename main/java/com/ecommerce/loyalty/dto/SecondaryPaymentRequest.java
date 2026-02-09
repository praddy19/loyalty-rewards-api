package com.ecommerce.loyalty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecondaryPaymentRequest {

    @JsonProperty("paymentMethod")
    @NotBlank(message = "Payment method is required")
    @Pattern(regexp = "CREDIT_CARD|PAYPAL", message = "Payment method must be CREDIT_CARD or PAYPAL")
    private String paymentMethod;

    @JsonProperty("amount")
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @JsonProperty("paymentDetails")
    @NotNull(message = "Payment details are required")
    private Map<String, Object> paymentDetails;
}