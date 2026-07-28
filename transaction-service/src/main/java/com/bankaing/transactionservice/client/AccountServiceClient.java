package com.bankaing.transactionservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;


@FeignClient(name = "account-service" , url = "${account.service.url}")
@Component
public interface AccountServiceClient {

    @PutMapping("api/v1/{accountNumber}/deduct")
    String deductBalance(
            @PathVariable String accountNumber ,
            @RequestParam BigDecimal amount
    ) ;

    @PutMapping("api/v1/{accountNumber}/credit")
    String creditBalance(
            @PathVariable String accountNumber,
            @RequestParam BigDecimal amount
    );
}
