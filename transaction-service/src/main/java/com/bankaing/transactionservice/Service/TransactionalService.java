package com.bankaing.transactionservice.Service;

import com.bankaing.transactionservice.Entity.Transaction;
import com.bankaing.transactionservice.Entity.TransactionStatus;
import com.bankaing.transactionservice.Entity.TransactionType;
import com.bankaing.transactionservice.Repository.TransactionRepository;
import com.bankaing.transactionservice.client.AccountServiceClient;
import com.bankaing.transactionservice.dto.TransactionResponse;
import com.bankaing.transactionservice.dto.TransferRequest;
import com.bankaing.transactionservice.event.TransactionCompletedEvent;
import com.bankaing.transactionservice.event.TransactionInitiatedEvent;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionalService {

    private final RedisTemplate<String, String> redisTemplate;
    private final TransactionRepository transactionRepository;
    private final AccountServiceClient accountServiceClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TRANSACTION_INITIATED_TOPIC = "transaction.initiated";
    private static final String TRANSACTION_COMPLETED_TOPIC = "transaction.completed";
    private static final String TRANSACTION_REFUNDED_TOPIC = "transaction.refunded";
    public static final String FRAUD_DETECTED_TOPIC = "fraud.detected" ;

    public TransactionResponse transfer(@Valid TransferRequest request) {
        accountServiceClient.deductBalance(request.getSenderAccountNumber() , request.getAmount()) ;
        Transaction t1 = Transaction.builder()
                .senderAccountNumber(request.getSenderAccountNumber())
                .amount(request.getAmount())
                .receiverAccountNumber(request.getReceiverAccountNumber())
                .comment(request.getComment())
                .transactionType(TransactionType.TRANSFER)
                .status(TransactionStatus.PROCESSING)
                .build();
        Transaction saved = transactionRepository.save(t1);
        log.info("saved transaction with id {}", saved.getTransactionId());

        TransactionInitiatedEvent event = TransactionInitiatedEvent.builder()
                .transactionId(saved.getTransactionId())
                .ReceiverAccountNumber(request.getReceiverAccountNumber())
                .amount(request.getAmount())
                .SenderAccountNumber(request.getSenderAccountNumber())
                .Description(request.getComment())
                .build();

        kafkaTemplate.send(TRANSACTION_INITIATED_TOPIC,saved.getTransactionId() , event);
        log.info("saved transaction with id {}", saved.getTransactionId());
        return mapToResponse(saved) ;
    }

    public TransactionResponse getTransaction(String transactionId) {
        return mapToResponse(transactionRepository.findById(transactionId).orElseThrow(
                () -> new RuntimeException("Transaction with id " + transactionId + " not found"))) ;
    }

    public List<TransactionResponse> getTransactionHistory(String accountNumber) {
        return transactionRepository
                .findBySenderAccountNumberOrderByTransactionDateDesc(accountNumber)
                .stream()
                .map(this::mapToResponse).toList() ;

    }

    public TransactionResponse VerifyOTP(String transactionId, String otp) {
        Transaction transaction = transactionRepository.findById(transactionId).orElseThrow(() -> new RuntimeException("Transaction with id " + transactionId + " not found"));
        String otpKey  ="verification:otp" + transactionId;
        String storedOtp = redisTemplate.opsForValue().get(otpKey);
        if(storedOtp.equals(null)){
            log.warn("otp expired");
            compensateTransaction(transaction , transaction.getFailureReason()) ;
            return mapToResponse(transaction) ;
        }

        if(!storedOtp.equals(otp)){
            log.warn("otp not matched");
            redisTemplate.delete(otpKey);
            blockAccountAndCompensate(transaction , transaction.getFailureReason()) ;
            return mapToResponse(transaction) ;
        }

        redisTemplate.delete(otpKey);
        completeTransaction(transaction) ;
        return mapToResponse(transaction) ;
    }

    private void completeTransaction(Transaction transaction) {
        TransactionStatus status = TransactionStatus.COMPLETED ;
        transaction.setTransactionCompletedTime(LocalDateTime.now());
        TransactionCompletedEvent completedEvent = TransactionCompletedEvent.builder()
                .transactionId(transaction.getTransactionId())
                .senderAccountNumber(transaction.getSenderAccountNumber())
                .amount(transaction.getAmount())
                .Description(transaction.getComment())
                .receiverAccountNumber(transaction.getReceiverAccountNumber())
                .build();

        kafkaTemplate.send(TRANSACTION_COMPLETED_TOPIC, transaction.getTransactionId() , completedEvent);
    }

    private void blockAccountAndCompensate(Transaction transaction, String failureReason) {
        Map<String,Object> FraudEvent = new HashMap<>();
        FraudEvent.put("transactionId", transaction.getTransactionId());
        FraudEvent.put("transactionFailureReason", failureReason);
        FraudEvent.put("accountNumber", transaction.getSenderAccountNumber());

        kafkaTemplate.send(FRAUD_DETECTED_TOPIC , transaction.getSenderAccountNumber() , FraudEvent) ;

    }

    private void compensateTransaction(Transaction transaction, String failureReason) {

        accountServiceClient.creditBalance(transaction.getSenderAccountNumber() , transaction.getAmount()) ;
        transaction.setStatus(TransactionStatus.FLAGGED );
        transaction.setFailureReason(failureReason);

        transactionRepository.save(transaction);

        Map<String , Object> map = new HashMap<>();
        map.put("transactionId", transaction.getTransactionId());
        map.put("transactionStatus", TransactionStatus.COMPLETED);
        map.put("transactionFailureReason", failureReason);
        map.put("transactionType", TransactionType.TRANSFER);
        map.put("accountNumber", transaction.getSenderAccountNumber());

        kafkaTemplate.send(TRANSACTION_REFUNDED_TOPIC,transaction.getTransactionId() , map);

    }



    private TransactionResponse mapToResponse(Transaction saved) {
        return TransactionResponse.builder()
                .senderAccountNumber(saved.getSenderAccountNumber())
                .amount(saved.getAmount())
                .receiverAccountNumber(saved.getReceiverAccountNumber())
                .comment(saved.getComment())
                .transactionType(saved.getTransactionType())
                .status(saved.getStatus())
                .transactionDate(saved.getTransactionDate())
                .transactionId(saved.getTransactionId())
                .failureReason(saved.getFailureReason())
                .transactionCompletedTime(saved.getTransactionCompletedTime())
                .transactionId(saved.getTransactionId())
                .build();
    }

    public void processcleanReasult(String transactionId) {
        Transaction t1 = transactionRepository.findById(transactionId).orElseThrow(
                () -> new RuntimeException("Transaction with id " + transactionId + " not found")) ;
        completeTransaction(t1) ;
    }
}
