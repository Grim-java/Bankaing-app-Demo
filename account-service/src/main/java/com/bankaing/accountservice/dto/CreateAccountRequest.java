package com.bankaing.accountservice.dto;

import com.bankaing.accountservice.Entity.AccountType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateAccountRequest {

    @NotBlank(message = "accountHolderName is required")
    private String accountHolderName ;

    @NotBlank(message = "email is required")
    @Email(message = "invalid email format")
    private String email ;

    @NotBlank(message = "phoneNumber is required")
    @Pattern(
            regexp = "\\d{10}",
            message = "Phone number must contain exactly 10 digits"
    )
    private String phoneNumber;

    @NotNull(message = "accountType is required")
    private AccountType accountType ;

    @NotBlank(message = "initialDeposit is required")
    @Positive
    private BigDecimal initialDeposit;
}
