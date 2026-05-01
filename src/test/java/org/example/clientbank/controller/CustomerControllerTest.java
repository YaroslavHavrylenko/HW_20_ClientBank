package org.example.clientbank.controller;

import org.example.clientbank.dto.request.AccountRequest;
import org.example.clientbank.dto.request.CustomerRequest;
import org.example.clientbank.dto.response.AccountResponse;
import org.example.clientbank.dto.response.CustomerResponse;
import org.example.clientbank.facade.CustomerFacade;
import org.example.clientbank.model.Currency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerControllerTest {
    @Mock CustomerFacade customerFacade;
    @InjectMocks CustomerController customerController;

    @Test void getCustomerByIdReturnsOk() {
        CustomerResponse response = new CustomerResponse();
        response.setId(1L);
        when(customerFacade.getCustomerById(1L)).thenReturn(response);
        ResponseEntity<CustomerResponse> result = customerController.getCustomerById(1L);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertSame(response, result.getBody());
    }

    @Test void getCustomerByIdReturnsNotFound() {
        when(customerFacade.getCustomerById(1L)).thenReturn(null);
        assertEquals(HttpStatus.NOT_FOUND, customerController.getCustomerById(1L).getStatusCode());
    }

    @Test void getAllCustomersReturnsPage() {
        Page<CustomerResponse> page = new PageImpl<>(List.of(new CustomerResponse()));
        when(customerFacade.getAllCustomers(any())).thenReturn(page);
        ResponseEntity<Page<CustomerResponse>> result = customerController.getAllCustomers(0, 10);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(1, result.getBody().getTotalElements());
    }

    @Test void createCustomerReturnsCreated() {
        CustomerRequest request = new CustomerRequest();
        CustomerResponse response = new CustomerResponse();
        when(customerFacade.createCustomer(request)).thenReturn(response);
        ResponseEntity<CustomerResponse> result = customerController.createCustomer(request);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
    }

    @Test void updateCustomerReturnsOk() {
        CustomerRequest request = new CustomerRequest();
        CustomerResponse response = new CustomerResponse();
        when(customerFacade.updateCustomer(1L, request)).thenReturn(response);
        assertEquals(HttpStatus.OK, customerController.updateCustomer(1L, request).getStatusCode());
    }

    @Test void deleteCustomerReturnsNoContent() {
        assertEquals(HttpStatus.NO_CONTENT, customerController.deleteCustomer(1L).getStatusCode());
        verify(customerFacade).deleteCustomer(1L);
    }

    @Test void createAccountForCustomerReturnsCreated() {
        AccountRequest request = new AccountRequest();
        request.setCurrency(Currency.UAH);
        when(customerFacade.createAccountForCustomer(1L, request)).thenReturn(new AccountResponse());
        assertEquals(HttpStatus.CREATED, customerController.createAccountForCustomer(1L, request).getStatusCode());
    }

    @Test void deleteCustomerAccountReturnsNoContentWhenDeleted() {
        when(customerFacade.deleteAccountForCustomer(1L, 2L)).thenReturn(true);
        assertEquals(HttpStatus.NO_CONTENT, customerController.deleteCustomerAccount(1L, 2L).getStatusCode());
    }

    @Test void deleteCustomerAccountReturnsBadRequestWhenNotDeleted() {
        when(customerFacade.deleteAccountForCustomer(1L, 2L)).thenReturn(false);
        assertEquals(HttpStatus.BAD_REQUEST, customerController.deleteCustomerAccount(1L, 2L).getStatusCode());
    }
}
