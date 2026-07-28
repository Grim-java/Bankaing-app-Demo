package com.bankaing.accountservice.dto;

import com.bankaing.accountservice.Entity.AccountStatus;
import com.bankaing.accountservice.Entity.AccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateAccountResponse {
    private String Id ;
    private String accountNumber;
    private String accountHolderName ;
    private String email ;
    private String phoneNumber;
    private AccountType accountType ;
    private AccountStatus accountStatus ;
    private BigDecimal balance;
    private BigDecimal TransactionLimit;
    private LocalDateTime createdAt ;
    private LocalDateTime updatedAt ;
}
