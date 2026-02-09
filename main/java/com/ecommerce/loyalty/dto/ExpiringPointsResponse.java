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
public class ExpiringPointsResponse {

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("totalExpiringPoints")
    private Integer totalExpiringPoints;

    @JsonProperty("expiringBatches")
    private List<ExpiringBatch> expiringBatches;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExpiringBatch {
        @JsonProperty("points")
        private Integer points;

        @JsonProperty("earnedDate")
        private LocalDateTime earnedDate;

        @JsonProperty("expirationDate")
        private LocalDateTime expirationDate;

        @JsonProperty("daysUntilExpiration")
        private Integer daysUntilExpiration;
    }
}