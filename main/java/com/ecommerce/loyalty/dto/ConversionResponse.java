package com.ecommerce.loyalty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversionResponse {

    @JsonProperty("points")
    private Integer points;

    @JsonProperty("discountAmount")
    private BigDecimal discountAmount;

    @JsonProperty("conversionRate")
    private Integer conversionRate;

    @JsonProperty("currency")
    private String currency;
}