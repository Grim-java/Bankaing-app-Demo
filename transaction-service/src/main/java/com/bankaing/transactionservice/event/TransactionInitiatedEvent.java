package com.bankaing.transactionservice.event;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionInitiatedEvent {
    private String transactionId;
    private String SenderAccountNumber ;
    private String ReceiverAccountNumber;
    private BigDecimal amount;
    private String Description;
}
