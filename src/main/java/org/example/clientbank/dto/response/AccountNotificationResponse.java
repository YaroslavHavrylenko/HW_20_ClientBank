package org.example.clientbank.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.clientbank.model.Currency;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountNotificationResponse {
    private Long accountId;
    private String number;
    private double balance;
    private Currency currency;
    private Long customerId;
    private String operation;
}