package com.bankaing.accountservice.Controller;

import com.bankaing.accountservice.Service.AccountService;
import com.bankaing.accountservice.dto.CreateAccountRequest;
import com.bankaing.accountservice.dto.CreateAccountResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("api/v1/accounts")
@Slf4j
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<CreateAccountResponse> createAccount
            (@Valid @RequestBody CreateAccountRequest createAccountRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(createAccountRequest));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<CreateAccountResponse> getAccount(
            @PathVariable String AccountNumber
    ){
        return ResponseEntity.ok(accountService.getAccountByAccountNumber(AccountNumber)) ;
    }

    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BigDecimal> getBalance(
            @PathVariable String AccountNumber
    ){
        return ResponseEntity.ok(accountService.getBalance(AccountNumber)) ;
    }

    @PutMapping("/{accountNumber}/Block")
    public ResponseEntity<String> blockAccount(
            @PathVariable String AccountNumber
    ){
        accountService.blockAccount(AccountNumber) ;
        return ResponseEntity.ok("Account Blocked Successfully ") ;
    }

    @PutMapping("/{accountNumber}/unBlock")
    public ResponseEntity<String> unblockAccount(@PathVariable String AccountNumber){
        accountService.unblockAccount(AccountNumber) ;
        return ResponseEntity.ok("Account Unblocked Successfully ") ;
    }

    @PutMapping("/{accountNumber}/deduct")
    public ResponseEntity<String> deductBalance(
            @PathVariable String accountNumber ,
            @RequestParam BigDecimal amount
    ){
        accountService.deductBalance(accountNumber ,amount) ;
        return ResponseEntity.ok("Account Deducted Successfully ") ;
    }

    @PutMapping("/{accountNumber}/credit")
    public ResponseEntity<String> creditBalance(
            @PathVariable String accountNumber,
            @RequestParam BigDecimal amount
    ){
        accountService.creditBalance(accountNumber , amount) ;
        return ResponseEntity.ok("Account Credit Successfully ") ;
    }

}
