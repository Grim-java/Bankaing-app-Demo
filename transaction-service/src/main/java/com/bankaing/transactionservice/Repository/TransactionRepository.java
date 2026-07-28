package com.bankaing.transactionservice.Repository;

import com.bankaing.transactionservice.Entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    List<Transaction> findBySenderAccountNumberOrderByTransactionDateDesc(String senderAccountNumber);
}
