package com.bankaing.transactionservice.Service;

import com.bankaing.transactionservice.Entity.Transaction;
import com.bankaing.transactionservice.Entity.TransactionStatus;
import com.bankaing.transactionservice.Repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@Slf4j
public class TransactionEventConsumer {

    private final TransactionalService transactionService;
    private final TransactionRepository transactionRepository;
    private final RedisTemplate<String , String> redisTemplate;
    private final int OTP_EXPIRY_IN_MINUTES = 5;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TRANSACTION_OTP_GENERATED_TOPIC = "transaction.otp.generated";


    public void consumeVerificationRequired(@Payload Map<String,Object> paylaod){
        try{
            String transactionId = (String) paylaod.get("transactionId");
            String accountNumber = (String) paylaod.get("accountNumber");
            String reason = (String) paylaod.get("reason");


            Transaction transaction =  transactionRepository
                    .findById(transactionId).orElseThrow(() -> new RuntimeException("no transaction found")) ;


            if(transaction.getStatus() != TransactionStatus.PROCESSING){
                throw new RuntimeException("transaction status not PROCESSING");
            }

            //generate OTP

            String otp = String.format("%06d" , (int )(Math.random() + 900000) + 100000);

            String otpKey  ="verification:otp" + transactionId;
            redisTemplate.opsForValue().set(otpKey, otp ,  OTP_EXPIRY_IN_MINUTES , TimeUnit.MINUTES);

            transaction.setStatus(TransactionStatus.PENDING_VERIFICATION);

            transactionRepository.save(transaction);

            Map<String,Object> OTPEvent = new HashMap<>();
            OTPEvent.put("transactionID", transactionId);
            OTPEvent.put("accountNumber", accountNumber);
            OTPEvent.put("reason", reason);
            OTPEvent.put("otp", otp);
            OTPEvent.put("amount", paylaod.get("amount"));

            kafkaTemplate.send(TRANSACTION_OTP_GENERATED_TOPIC, transactionId ,OTPEvent);
        }catch(Exception e){
            log.error(e.getMessage());
        }
    }

    @KafkaListener(topics =  "fraud.check.clean")
    public void consumeFraudCheckReasult(@Payload Map<String,Object> paylaod){
        try{
            String transactionId = (String) paylaod.get("transactionId");
            transactionService.processcleanReasult(transactionId) ;
        }catch (Exception e){
            log.error(e.getMessage());
        }
    }
}
