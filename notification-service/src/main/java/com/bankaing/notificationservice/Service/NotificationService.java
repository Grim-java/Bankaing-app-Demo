package com.bankaing.notificationservice.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private static final String PAYMENT_COMPLETED_CONFIG = "payment.Completed" ;
    private static final String PAYMENT_FAILED = "payment.failed" ;

    @KafkaListener(topics = "transaction.otp.generated")
    public void consumeOtpGenerated(
            @Payload Map<String , Object> payload
    ){
        try{
            String accountNumber = (String) payload.get("accountNumber");
            String transactionId = (String) payload.get("transactionId");
            String Otp = (String) payload.get("otp");
            String amount = (String) payload.get("amount");
            String reason = (String) payload.get("reason");

            SendAlert(accountNumber , "TRANSACTION VERIFICATION REQUIRED",
                    String.format(
                            "Suspicious activity detected. "
                                    + "Reason: " + reason + ". "
                                    + "For security purposes, we are sending an OTP, which is: " + Otp
                    )
            );


        } catch (Exception e) {
            log.error("Exception occured while processing OTP transaction event", e);
        }
    }

    @KafkaListener(topics = "fraud.detected")
    public void consumeFraudDetected(@Payload Map<String , Object> payload) {
        try{
            String accountNumber = (String) payload.get("accountNumber") ;
            String reason = (String) payload.get("reason") ;

            SendAlert(accountNumber, "Suspisious activity Detected" , reason);
        } catch (Exception e) {
            log.error("error consuming fraud detection") ;
        }
    }

    @KafkaListener(topics = "transaction.refunded")
    private void ConsumeTransactionRefunded(@Payload Map<String , Object> payload) {
        try{
            String senderAccount = (String) payload.get("senderAccount");
            String amount = (String) payload.get("amount");
            String reason = (String) payload.get("reason");
            SendAlert(senderAccount, "Your transaction of amount " + amount +  " is being refunded", reason);
        }catch (Exception e){
            log.error("error consuming transaction refunded") ;
        }
    }

    @KafkaListener(topics = "payment.Completed")
    public void consumeTransactionCompleted(@Payload Map<String , Object> payload) {
        try{
            String accountNumber = (String) payload.get("accountNumber") ;
            String amount = (String) payload.get("amount");

            SendAlert(accountNumber , "Payment successful " ,  String.format("Payment of %s is completed", amount ));
        }catch (Exception e){
            log.error("error consuming transaction completed") ;
        }
    }


    @KafkaListener(topics = "payment.failed")
    public void consumePaymentFailed(@Payload Map<String , Object> payload) {
        try{
            String accountNumber = (String) payload.get("accountNumber") ;
            String amount = (String) payload.get("amount");

            SendAlert(accountNumber , "Payment failed " ,  String.format("Payment of amount %s is failed", amount ));

        }catch (Exception e){
            log.error("error consuming payment failed") ;
        }
    }

    private void SendAlert(String accountNumber , String Subject , String message){
        log.info("----------------------------------");
        log.info(" Alert for account {} " , accountNumber);
        log.info("Subject {}" , Subject);
        log.info("Message {}" , message);
        log.info("-----------------------------------");

    }
}
