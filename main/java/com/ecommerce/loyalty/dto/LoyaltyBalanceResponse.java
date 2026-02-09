package com.ecommerce.loyalty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoyaltyBalanceResponse {

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("currentBalance")
    private Integer currentBalance;

    @JsonProperty("eligibleForRedemption")
    private Boolean eligibleForRedemption;

    @JsonProperty("expiringPoints")
    private List<ExpiringPointsBatch> expiringPoints;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExpiringPointsBatch {
        @JsonProperty("points")
        private Integer points;

        @JsonProperty("expirationDate")
        private LocalDateTime expirationDate;
    }
}