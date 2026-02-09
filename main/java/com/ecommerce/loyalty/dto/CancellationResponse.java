package com.ecommerce.loyalty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancellationResponse {

    @JsonProperty("orderId")
    private String orderId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("pointsRefunded")
    private Integer pointsRefunded;

    @JsonProperty("refundStatus")
    private String refundStatus;

    @JsonProperty("estimatedRefundTime")
    private LocalDateTime estimatedRefundTime;

    @JsonProperty("newPointsBalance")
    private Integer newPointsBalance;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
}