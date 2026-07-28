package com.bankaing.paymentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CreatePaymentRequest {
    private String razorpayPaymentId ;
    private String razorpayOrderId ;
    private String accountNumber ;
    private BigDecimal amount;
    private String currency;
    private String Description;
}
