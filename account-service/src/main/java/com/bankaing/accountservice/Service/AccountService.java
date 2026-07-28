package com.bankaing.accountservice.Service;

import com.bankaing.accountservice.Entity.Account;
import com.bankaing.accountservice.Entity.AccountStatus;
import com.bankaing.accountservice.Entity.AccountType;
import com.bankaing.accountservice.Exception.AccountBlockedException;
import com.bankaing.accountservice.Exception.AccountNotFoundException;
import com.bankaing.accountservice.Exception.EmailAlreadyExistsException;
import com.bankaing.accountservice.Exception.InsufficientBalanceException;
import com.bankaing.accountservice.Repository.AccountRepository;
import com.bankaing.accountservice.dto.CreateAccountRequest;
import com.bankaing.accountservice.dto.CreateAccountResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private static final SecureRandom secureRandom = new SecureRandom();

    public CreateAccountResponse createAccount(@Valid CreateAccountRequest createAccountRequest) {
        if (accountRepository.existsByEmail(createAccountRequest.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }
        Account account = Account.builder()
                .email(createAccountRequest.getEmail())
                .accountStatus(AccountStatus.ACTIVE)
                .balance(createAccountRequest.getInitialDeposit())
                .accountHolderName(createAccountRequest.getAccountHolderName())
                .phoneNumber(createAccountRequest.getPhoneNumber())
                .accountType(createAccountRequest.getAccountType())
                .TransactionLimit(createAccountRequest.getAccountType() == AccountType.SAVINGS
                        ? new BigDecimal("100000.00")
                        : new BigDecimal("200000.00")
                )
                .accountNumber(GenerateAccountNumber())
                .build() ;
        accountRepository.save(account);
        return mapToResponse(account) ;
    }
    public CreateAccountResponse getAccountByAccountNumber(String accountNumber) {

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));

        return mapToResponse(account);
    }

    public BigDecimal getBalance(String accountNumber) {
        return getAccount(accountNumber).getBalance();
    }

    public void blockAccount(String accountNumber) {
        Account account = getAccount(accountNumber);
        account.setAccountStatus(AccountStatus.BLOCKED);

        accountRepository.save(account);
    }

    public void unblockAccount(String accountNumber) {
        Account account = getAccount(accountNumber);

        if (account.getAccountStatus() == AccountStatus.BLOCKED) {
            account.setAccountStatus(AccountStatus.ACTIVE);
            accountRepository.save(account);
        }
    }


    private CreateAccountResponse mapToResponse(Account account ){
        return CreateAccountResponse.builder()
                .accountHolderName(account.getAccountHolderName())
                .email(account.getEmail())
                .phoneNumber(account.getPhoneNumber())
                .accountType(account.getAccountType())
                .accountNumber(account.getAccountNumber())
                .Id(account.getId())
                .TransactionLimit(account.getTransactionLimit())
                .accountStatus(account.getAccountStatus())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .balance(account.getBalance())
                .build() ;
    }

    private String GenerateAccountNumber() {
        String accountNumber ;
        do{
            long number = secureRandom.nextLong(1000000000000L);
            accountNumber = String.format("%012d" , number) ;
        }while(accountRepository.existsByAccountNumber(accountNumber)) ;
        return accountNumber;
    }

    private Account getAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }


    public void deductBalance(String accountNumber, BigDecimal amount) {
        Account account = getAccount(accountNumber);
        if(account.getAccountStatus() == AccountStatus.BLOCKED){
            throw new AccountBlockedException(accountNumber);
        }

        if(account.getBalance().compareTo(amount) <= 0){
            throw new InsufficientBalanceException(accountNumber ,account.getBalance());
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);
    }

    public void creditBalance(String accountNumber, BigDecimal amount) {
        Account account = getAccount(accountNumber) ;
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
    }
}
