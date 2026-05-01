package org.example.clientbank.facade;

import org.example.clientbank.dto.response.AccountResponse;
import org.example.clientbank.model.Account;
import org.example.clientbank.service.AccountService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class AccountFacade {
    private final AccountService accountService;
    private final ModelMapper modelMapper;

    public AccountFacade(AccountService accountService, ModelMapper modelMapper) {
        this.accountService = accountService;
        this.modelMapper = modelMapper;
    }

    public AccountResponse getAccountInfo(Long id) {
        Account account = accountService.getAccountInfo(id);
        return account == null ? null : modelMapper.map(account, AccountResponse.class);
    }

    public boolean rechargeAccount(String number, Double amount) {
        return accountService.rechargeAccount(number, amount);
    }

    public boolean withdrawal(String number, double amount) {
        return accountService.withdrawal(number, amount);
    }

    public boolean transferMoney(String fromAccountNumber, String toAccountNumber, double amount) {
        return accountService.transferMoney(fromAccountNumber, toAccountNumber, amount);
    }
}
