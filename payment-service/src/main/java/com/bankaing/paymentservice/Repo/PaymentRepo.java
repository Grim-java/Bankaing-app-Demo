package com.bankaing.paymentservice.Repo;

import com.bankaing.paymentservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepo extends JpaRepository<Payment, String> {

    Optional<Payment> findByRazorPayOrderId(String orderId);
}
