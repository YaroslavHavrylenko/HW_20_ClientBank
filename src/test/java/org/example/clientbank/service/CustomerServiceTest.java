package org.example.clientbank.service;

import org.example.clientbank.model.Account;
import org.example.clientbank.model.Currency;
import org.example.clientbank.model.Customer;
import org.example.clientbank.repositiry.AccountRepository;
import org.example.clientbank.repositiry.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    @Mock CustomerRepository customerRepository;
    @Mock AccountRepository accountRepository;
    @Mock AccountNotificationService accountNotificationService;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks CustomerService customerService;

    @Test void getCustomerInfoReturnsCustomer() {
        Customer customer = new Customer("John", "john@test.com", 25, "p", "+380111111111");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        assertSame(customer, customerService.getCustomerInfo(1L));
    }

    @Test void getCustomerInfoReturnsNullWhenMissing() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());
        assertNull(customerService.getCustomerInfo(1L));
    }

    @Test void getAllCustomersReturnsPage() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(customerRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(new Customer())));
        assertEquals(1, customerService.getAllCustomers(pageable).getTotalElements());
    }

    @Test void createCustomerEncodesPassword() {
        Customer customer = new Customer("John", "john@test.com", 25, "raw", "+380111111111");
        when(passwordEncoder.encode("raw")).thenReturn("encoded");
        when(customerRepository.save(customer)).thenReturn(customer);
        Customer saved = customerService.createCustomer(customer);
        assertEquals("encoded", saved.getPassword());
        verify(customerRepository).save(customer);
    }

    @Test void updateCustomerUpdatesFieldsAndEncodesPassword() {
        Customer existing = new Customer("Old", "old@test.com", 30, "old", "+380111111111");
        Customer incoming = new Customer("New", "new@test.com", 35, "raw", "+380222222222");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("raw")).thenReturn("encoded");
        when(customerRepository.save(existing)).thenReturn(existing);
        Customer result = customerService.updateCustomer(1L, incoming);
        assertEquals("New", result.getName());
        assertEquals("encoded", result.getPassword());
    }

    @Test void deleteCustomerDeletesById() {
        customerService.deleteCustomer(1L);
        verify(customerRepository).deleteById(1L);
    }

    @Test void createAccountForCustomerCreatesNumber() {
        Customer customer = new Customer("John", "john@test.com", 25, "p", "+380111111111");
        Account accountWithId = new Account(Currency.GBP, customer);
        accountWithId.setId(4L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(accountRepository.saveAndFlush(any(Account.class))).thenReturn(accountWithId);
        when(accountRepository.save(accountWithId)).thenReturn(accountWithId);
        Account result = customerService.createAccountForCustomer(1L, Currency.GBP);
        assertEquals("GB00000000000004", result.getNumber());
    }

    @Test void deleteAccountForCustomerRemovesExistingAccount() {
        Customer customer = new Customer("John", "john@test.com", 25, "p", "+380111111111");
        Account account = new Account("UA1", 10, Currency.UAH, customer);
        account.setId(5L);
        customer.addAccount(account);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        assertTrue(customerService.deleteAccountForCustomer(1L, 5L));
        verify(customerRepository).save(customer);
    }

    @Test void deleteAccountForCustomerReturnsFalseWhenMissing() {
        Customer customer = new Customer("John", "john@test.com", 25, "p", "+380111111111");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        assertFalse(customerService.deleteAccountForCustomer(1L, 5L));
    }
}
