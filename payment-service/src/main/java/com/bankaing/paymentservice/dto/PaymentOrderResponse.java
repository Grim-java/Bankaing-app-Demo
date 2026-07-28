package com.bankaing.paymentservice.dto;

import com.bankaing.paymentservice.entity.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentOrderResponse {
    private String paymentId;
    private String razorpayOrderId ;
    private BigDecimal paymentAmount ;
    private String currency ;
    private PaymentStatus Status ;
    private String razorPayKeyId ;
}
