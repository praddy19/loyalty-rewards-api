package com.ecommerce.loyalty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    @JsonProperty("transactionId")
    private String transactionId;

    @JsonProperty("orderId")
    private String orderId;

    @JsonProperty("totalAmount")
    private BigDecimal totalAmount;

    @JsonProperty("pointsDiscount")
    private BigDecimal pointsDiscount;

    @JsonProperty("secondaryPaymentAmount")
    private BigDecimal secondaryPaymentAmount;

    @JsonProperty("paymentMethod")
    private String paymentMethod;

    @JsonProperty("status")
    private String status;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
}