package com.bankaing.transactionservice.Controller;

import com.bankaing.transactionservice.Service.TransactionalService;
import com.bankaing.transactionservice.dto.TransactionResponse;
import com.bankaing.transactionservice.dto.TransferRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@Slf4j
@RequiredArgsConstructor
@RequestMapping("api/v1/transaction")
public class TransactionController {

    private final TransactionalService transactionalService;


    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> Transfer(
            @Valid @RequestBody TransferRequest request
            ) {
         return ResponseEntity.status(HttpStatus.CREATED).body(transactionalService.transfer(request)) ;
    }

    @PostMapping("/{transactionId}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable String TransactionId){
        return ResponseEntity.ok(transactionalService.getTransaction(TransactionId));
    }

    @PostMapping("/{transactionId}/history")
    public ResponseEntity<List<TransactionResponse>> getTransactionHistory(@PathVariable String AccountNumber){
        return ResponseEntity.ok(transactionalService.getTransactionHistory(AccountNumber));
    }

    @PostMapping("/{transactionId}/verify")
    public ResponseEntity<TransactionResponse> VerifyOTP(@PathVariable String transactionId , @RequestParam String OTP){
        return ResponseEntity.ok(transactionalService.VerifyOTP(transactionId , OTP ));
    }
}
