package com.bankaing.frauddetection_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FraudCheckResult {
    private boolean fraud ;
    private String Reason ;
}
