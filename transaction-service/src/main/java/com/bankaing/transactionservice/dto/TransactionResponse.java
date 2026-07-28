package com.bankaing.transactionservice.dto;

import com.bankaing.transactionservice.Entity.TransactionStatus;
import com.bankaing.transactionservice.Entity.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionResponse {
    private String transactionId;
    private String senderAccountNumber ;
    private String receiverAccountNumber ;
    private BigDecimal amount;
    private TransactionStatus status;
    private TransactionType transactionType;
    private String comment;
    private String failureReason;
    private LocalDateTime transactionDate;
    private LocalDateTime transactionCompletedTime;
}
