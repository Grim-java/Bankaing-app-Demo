package com.bankaing.paymentservice.service;

import com.bankaing.paymentservice.Repo.PaymentRepo;
import com.bankaing.paymentservice.dto.CreatePaymentRequest;
import com.bankaing.paymentservice.dto.PaymentOrderResponse;
import com.bankaing.paymentservice.entity.Payment;
import com.bankaing.paymentservice.entity.PaymentStatus;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final String PAYMENT_COMPLETED_CONFIG = "payment.Completed" ;
    private static final String PAYMENT_FAILED = "payment.failed" ;
    private final KafkaTemplate<String  ,Object> kafkaTemplate;
    private final PaymentRepo paymentRepo ;
    private String keyId ;
    @Value("${razorpay.key-id}")
    private String keySecret ;

    public PaymentOrderResponse createPayment(@Valid CreatePaymentRequest request) throws RazorpayException {
        RazorpayClient razorpayClient = new RazorpayClient(keyId , keySecret) ;
        int coveredAmount = request.getAmount().multiply(BigDecimal.valueOf(100)).intValue() ;

        JSONObject paymentRequest = new JSONObject() ;
        paymentRequest.put("amount" , coveredAmount) ;
        paymentRequest.put("currency" , "USD/NPR") ;
        paymentRequest.put("receipt" , "rcpt_id " + System.currentTimeMillis()+  UUID.randomUUID().toString()
                .replace("-" , "").substring(0 , 10 )) ;

        Order razorPayOrder = razorpayClient.orders.create(paymentRequest) ;

        log.info("order Created Successfully");

        Payment payment = new Payment() ;
        payment.setPaymentStatus(PaymentStatus.CREATED);
        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setAmount(request.getAmount());
        payment.setCurrency("USD/NPR") ;
        payment.setAccountNumber(request.getAccountNumber());
        payment.setDescription(request.getDescription());

        Payment saved = paymentRepo.save(payment) ;
        return PaymentOrderResponse.builder()
                .paymentId(payment.getId())
                .paymentAmount(request.getAmount())
                .Status(PaymentStatus.CREATED)
                .currency("USD/NPR")
                .razorpayOrderId(razorPayOrder.get("id").toString())
                .razorPayKeyId(keyId)
                .build();
    }

    public void handleWebHook(Map<String, Object> payload) {
        log.info("Received Webhook Payload");

        String event = (String) payload.get("event");
        if("payment.captured".equals(event)) {
            handlePaymentSuccess(payload) ;
        }else if("payment.failed".equals(event)) {
            handlePaymentFailed(payload);
        }
    }

    private void handlePaymentFailed(Map<String, Object> payload) {

        try{
            Map<String , Object> paymentData = extractPaymentData(payload) ;
            String orderId = (String) paymentData.get("order_id");
            String paymentId = (String) paymentData.get("payment_id");

            Payment payment = paymentRepo.findByRazorPayOrderId(orderId).orElseThrow(() -> new RuntimeException(
                    "Payment Not Found for order :  "+ orderId
            )) ;

            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailureReason("payment failed through razor pay");
            paymentRepo.save(payment) ;

            Map<String , Object> event = new HashMap<>();
            event.put("paymentId", paymentId);
            event.put("accountNumber", payment.getAccountNumber());
            event.put("amount", payment.getAmount());
            event.put("reason", payment.getRazorpayPaymentId());

            kafkaTemplate.send(PAYMENT_FAILED, payment.getId() , event) ;

            log.info("Payment Failed ");
        }catch(Exception ex){
            log.info("Payment Failed {} " , ex.getMessage()) ;
        }

    }

    private void handlePaymentSuccess(Map<String, Object> payload) {
        try{
            Map<String , Object> paymentData = extractPaymentData(payload) ;
            String orderId = (String) paymentData.get("order_id");
            String paymentId = (String) paymentData.get("payment_id");

            Payment payment = paymentRepo.findByRazorPayOrderId(orderId).orElseThrow(() -> new RuntimeException(
                    "Payment Not Found for order :  "+ orderId
            )) ;

            payment.setRazorpayPaymentId(paymentId);
            payment.setPaymentStatus(PaymentStatus.COMPLETED);
            paymentRepo.save(payment) ;

            Map<String , Object> event = new HashMap<>();
            event.put("paymentId", paymentId);
            event.put("accountNumber", payment.getAccountNumber());
            event.put("amount", payment.getAmount());
            event.put("razorPayPaymentId", "payment failed through razor pay");

            kafkaTemplate.send(PAYMENT_COMPLETED_CONFIG, payment.getId() , event) ;
        } catch (Exception e) {
            log.error("Error occurred while sending Payment Response to Kafka");
        }
    }

    private Map<String, Object> extractPaymentData(Map<String, Object> payload) {
        Map<String, Object> event = (Map<String , Object>) payload.get("payload");
        Map<String, Object> paymentWrapper = (Map<String, Object>) event.get("payment");
        return (Map<String, Object>) paymentWrapper.get("entity");
    }
}
