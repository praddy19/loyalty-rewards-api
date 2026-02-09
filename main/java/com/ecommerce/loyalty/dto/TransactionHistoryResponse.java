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
public class TransactionHistoryResponse {

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("currentBalance")
    private Integer currentBalance;

    @JsonProperty("transactions")
    private List<TransactionDto> transactions;

    @JsonProperty("pagination")
    private PaginationDto pagination;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionDto {
        @JsonProperty("transactionId")
        private String transactionId;

        @JsonProperty("type")
        private String type;

        @JsonProperty("points")
        private Integer points;

        @JsonProperty("description")
        private String description;

        @JsonProperty("orderId")
        private String orderId;

        @JsonProperty("timestamp")
        private LocalDateTime timestamp;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaginationDto {
        @JsonProperty("currentPage")
        private Integer currentPage;

        @JsonProperty("totalPages")
        private Integer totalPages;

        @JsonProperty("totalTransactions")
        private Long totalTransactions;

        @JsonProperty("limit")
        private Integer limit;
    }
}