package org.example.clientbank.service;

import org.example.clientbank.model.Account;
import org.example.clientbank.model.Currency;
import org.example.clientbank.repositiry.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {
    @Mock AccountRepository accountRepository;
    @Mock AccountNotificationService accountNotificationService;
    @InjectMocks AccountService accountService;

    @Test void getAccountInfoReturnsAccount() {
        Account account = new Account("UA00000000000001", 100, Currency.UAH, null);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertSame(account, accountService.getAccountInfo(1L));
    }

    @Test void getAccountInfoReturnsNullWhenMissing() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());
        assertNull(accountService.getAccountInfo(1L));
    }

    @Test void getAllAccountsInfoReturnsList() {
        when(accountRepository.findAll()).thenReturn(List.of(new Account()));
        assertEquals(1, accountService.getAllAccountsInfo().size());
    }

    @Test void rechargeAccountUpdatesBalance() {
        Account account = new Account("UA1", 10, Currency.UAH, null);
        when(accountRepository.findByNumber("UA1")).thenReturn(Optional.of(account));
        assertTrue(accountService.rechargeAccount("UA1", 250.0));
        assertEquals(250.0, account.getBalance());
        verify(accountRepository).save(account);
    }

    @Test void rechargeAccountReturnsFalseWhenMissing() {
        when(accountRepository.findByNumber("missing")).thenReturn(Optional.empty());
        assertFalse(accountService.rechargeAccount("missing", 100.0));
    }

    @Test void withdrawalSubtractsAmount() {
        Account account = new Account("UA1", 100, Currency.UAH, null);
        when(accountRepository.findByNumber("UA1")).thenReturn(Optional.of(account));
        assertTrue(accountService.withdrawal("UA1", 40));
        assertEquals(60, account.getBalance());
        verify(accountRepository).save(account);
    }

    @Test void withdrawalReturnsFalseWhenInsufficientFunds() {
        Account account = new Account("UA1", 10, Currency.UAH, null);
        when(accountRepository.findByNumber("UA1")).thenReturn(Optional.of(account));
        assertFalse(accountService.withdrawal("UA1", 40));
    }

    @Test void transferMoneyMovesAmountBetweenAccounts() {
        Account from = new Account("UA1", 100, Currency.UAH, null);
        Account to = new Account("US1", 20, Currency.USD, null);
        when(accountRepository.findByNumber("UA1")).thenReturn(Optional.of(from));
        when(accountRepository.findByNumber("US1")).thenReturn(Optional.of(to));
        assertTrue(accountService.transferMoney("UA1", "US1", 30));
        assertEquals(70, from.getBalance());
        assertEquals(50, to.getBalance());
        verify(accountRepository).save(from);
        verify(accountRepository).save(to);
    }

    @Test void transferMoneyReturnsFalseWhenAccountMissing() {
        when(accountRepository.findByNumber("UA1")).thenReturn(Optional.empty());
        when(accountRepository.findByNumber("US1")).thenReturn(Optional.of(new Account()));
        assertFalse(accountService.transferMoney("UA1", "US1", 30));
    }
}
