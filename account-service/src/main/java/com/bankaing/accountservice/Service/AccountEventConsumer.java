package com.bankaing.accountservice.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountEventConsumer {

    private final AccountService accountService;

    @KafkaListener(topics = "transaction.completed")
    public void consumeTransactionCompleted(@Payload Map<String , Object> payload) {
        try{
                String receiverAccount = (String) payload.get("receiverAccountnumber");
                BigDecimal amount = new BigDecimal (payload.get("amount").toString());
                accountService.creditBalance(receiverAccount, amount);
        }catch(Exception e){
            log.error("Error consuming transaction completed", e);
        }
    }


    @KafkaListener(topics = "fraud.detected")
    public void consumeFraudDetected
            (@Payload Map<String , Object> payload)
    {
        try{
            String receiverAccount = (String) payload.get("accountNumber");
            log.info("Fraud detected blocking account {}", receiverAccount);
        }catch(Exception e){}

    }

}
