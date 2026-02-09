package com.ecommerce.loyalty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EligibilityCheckResponse {

    @JsonProperty("eligible")
    private Boolean eligible;

    @JsonProperty("discountAmount")
    private BigDecimal discountAmount;

    @JsonProperty("remainingBalance")
    private Integer remainingBalance;

    @JsonProperty("validationMessages")
    private List<ValidationMessage> validationMessages;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationMessage {
        @JsonProperty("code")
        private String code;

        @JsonProperty("message")
        private String message;
    }
}