package org.example.clientbank.controller;

import org.example.clientbank.model.Currency;
import org.example.clientbank.model.Customer;
import org.example.clientbank.model.Employer;
import org.example.clientbank.service.CustomerService;
import org.example.clientbank.service.EmployerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.ui.Model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PageControllerTest {
    @Mock CustomerService customerService;
    @Mock EmployerService employerService;
    @Mock Model model;
    @InjectMocks PageController pageController;

    @Test void customersReturnsCustomersTemplate() {
        when(customerService.getAllCustomers(any())).thenReturn(new PageImpl<>(List.of(new Customer())));
        when(employerService.getAllEmployers()).thenReturn(List.of(new Employer()));
        assertEquals("customers", pageController.customers(model));
        verify(model).addAttribute(eq("customers"), any());
        verify(model).addAttribute(eq("employers"), any());
    }

    @Test void createCustomerRedirects() {
        assertEquals("redirect:/ui/customers", pageController.createCustomer("John", "john@test.com", 25, "p", "+380111111111"));
        verify(customerService).createCustomer(any(Customer.class));
    }

    @Test void customerReturnsCustomerTemplate() {
        when(customerService.getCustomerInfo(1L)).thenReturn(new Customer());
        assertEquals("customer", pageController.customer(1L, model));
        verify(model).addAttribute(eq("customer"), any());
        verify(model).addAttribute("currencies", Currency.values());
    }

    @Test void createAccountRedirectsToCustomer() {
        assertEquals("redirect:/ui/customers/1", pageController.createAccount(1L, Currency.UAH));
        verify(customerService).createAccountForCustomer(1L, Currency.UAH);
    }

    @Test void deleteAccountRedirectsToCustomer() {
        assertEquals("redirect:/ui/customers/1", pageController.deleteAccount(1L, 2L));
        verify(customerService).deleteAccountForCustomer(1L, 2L);
    }
}
