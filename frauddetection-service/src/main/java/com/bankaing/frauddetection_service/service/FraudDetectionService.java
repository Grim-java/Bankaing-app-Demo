package com.bankaing.frauddetection_service.service;

import com.bankaing.frauddetection_service.model.FraudCheckResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@RequiredArgsConstructor
public class FraudDetectionService {

    private static final String VERIFICATION_REQUIRED_TOPIC = "verification.required";
    private static final String VERIFICATION_CLEAN_RESULT_TOPIC = "fraud.check.clean";
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RedisTemplate<String, String> redisTemplate;
    private final AccountServiceClient accountServiceClient;

    @Value("${fraud.max-transactions-per-minute")
    private int maxTransactionsPerMinute ;
    @Value("${fraud.suspicious-amount-multiplier")
    private double suspiciousAmountMultiplier ;
    @Value("${fraud.max-balance-percentage")
    private Double maxBalancePercentage ;

    public void checkForFraud(Map<String, Object> payload) {
        String transactionId = (String) payload.get("transactionId");
        String accountNumber = (String) payload.get("accountNumber");
        BigDecimal amount = new BigDecimal (payload.get("amount").toString());

        BigDecimal sendersBalance = accountServiceClient.getBalance(accountNumber);

        FraudCheckResult result = performFraudCheck(accountNumber , amount ,sendersBalance) ;
        if(result.isFraud()){
            log.info("Suspicious activity Detected ");
            Map<String, Object> verificationEvent = new HashMap<>();
            verificationEvent.put("TransactionId", transactionId);
            verificationEvent.put("AccountNumber", accountNumber);
            verificationEvent.put("Amount", amount);
            verificationEvent.put("reason" , result.getReason());
            kafkaTemplate.send(VERIFICATION_REQUIRED_TOPIC, transactionId , verificationEvent);
        }else {
            Map<String, Object> transactionCleanEvent = new HashMap<>();
            transactionCleanEvent.put("TransactionId", transactionId);
            transactionCleanEvent.put("isFraud" , false) ;
            transactionCleanEvent.put("reason", null);

            kafkaTemplate.send(VERIFICATION_CLEAN_RESULT_TOPIC, transactionId , transactionCleanEvent);
        }

    }

    private FraudCheckResult performFraudCheck(
            String accountNumber,
            BigDecimal amount,
            BigDecimal sendersBalance
    ) {

        if(isVelocityExceeded(accountNumber)){
            return FraudCheckResult.builder()
                    .fraud(true)
                    .Reason("Velocity Exceeded")
                    .build();
        }


        if(isAmountSuspicious(accountNumber , amount)){
            return FraudCheckResult.builder()
                    .fraud(true)
                    .Reason("unusual transaction amount")
                    .build();
        }


        if (sendersBalance.compareTo(BigDecimal.ZERO) > 0
                && isBalanceCheckedFailed(sendersBalance, amount)) {

            return FraudCheckResult.builder()
                    .fraud(true)
                    .Reason("Balance not enough")
                    .build();
        }

        return FraudCheckResult.builder()
                .fraud(false)
                .build();
    }

    private boolean isBalanceCheckedFailed(BigDecimal sendersBalance, BigDecimal amount) {
        BigDecimal maxAllowed = sendersBalance.multiply(BigDecimal.valueOf(maxBalancePercentage));
        return amount.compareTo(maxAllowed) > 0;
    }

    private boolean isVelocityExceeded(String accountNumber) {
         String key = "fraud:velocity" + accountNumber ;
         Long counter = redisTemplate.opsForValue().increment(key) ;
         if(counter != null && counter ==1 ){
             redisTemplate.expire(key, 60 , TimeUnit.SECONDS) ;
         }

         return counter != null && counter == maxTransactionsPerMinute ;
    }

    private boolean isAmountSuspicious(String accountNumber, BigDecimal amount) {
        String avgKey = "fraud:amount" + accountNumber ;
        String avgStr = redisTemplate.opsForValue().get(avgKey) ;

        if(avgStr == null){
            redisTemplate.opsForValue().set(avgKey, amount.toString());
            return false ;
        }

        BigDecimal avg = new BigDecimal(avgStr) ;
        BigDecimal threshold = avg.multiply(
                BigDecimal.valueOf(suspiciousAmountMultiplier)
        );

        BigDecimal newAvg = avg.add(amount).divide(BigDecimal.valueOf(2), RoundingMode.HALF_UP) ;
        redisTemplate.opsForValue().set(avgKey, newAvg.toString()) ;
        return amount.compareTo(threshold) > 0 ;
    }
}
