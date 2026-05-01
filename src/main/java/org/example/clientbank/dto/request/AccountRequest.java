package org.example.clientbank.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.example.clientbank.model.Currency;

@Getter
@Setter
public class AccountRequest {
    private String number;

    private double balance;

    @NotNull(message = "Currency is required")
    private Currency currency;
}
