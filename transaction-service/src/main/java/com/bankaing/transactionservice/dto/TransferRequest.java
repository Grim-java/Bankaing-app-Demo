package com.bankaing.transactionservice.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransferRequest {
    @NotBlank(message = "senderAccountNumber is required")
    private String senderAccountNumber ;
    @NotBlank(message = "receiverAccountNumber is required")
    private String receiverAccountNumber ;
    @Positive(message = "amount must be positive")
    @NotBlank(message = "amount is required")
    private BigDecimal amount;
    private String comment;
}
