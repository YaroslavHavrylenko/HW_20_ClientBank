package org.example.clientbank.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.clientbank.model.Currency;

import java.time.LocalDateTime;

@Getter
@Setter
public class AccountResponse {
    private Long id;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
    private String number;
    private double balance;
    private Currency currency;
}
