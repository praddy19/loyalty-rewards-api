package com.ecommerce.loyalty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCancellationRequest {

    @JsonProperty("reason")
    @NotBlank(message = "Cancellation reason is required")
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;

    @JsonProperty("cancellationType")
    @NotBlank(message = "Cancellation type is required")
    @Pattern(regexp = "USER_INITIATED|ADMIN_INITIATED|SYSTEM_INITIATED", 
             message = "Invalid cancellation type")
    private String cancellationType;
}