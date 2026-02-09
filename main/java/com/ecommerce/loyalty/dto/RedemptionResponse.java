package com.ecommerce.loyalty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RedemptionResponse {

    @JsonProperty("redemptionId")
    private String redemptionId;

    @JsonProperty("orderId")
    private String orderId;

    @JsonProperty("pointsRedeemed")
    private Integer pointsRedeemed;

    @JsonProperty("discountAmount")
    private BigDecimal discountAmount;

    @JsonProperty("remainingBalance")
    private BigDecimal remainingBalance;

    @JsonProperty("requiresSecondaryPayment")
    private Boolean requiresSecondaryPayment;

    @JsonProperty("acceptedPaymentMethods")
    private List<String> acceptedPaymentMethods;

    @JsonProperty("newPointsBalance")
    private Integer newPointsBalance;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
}