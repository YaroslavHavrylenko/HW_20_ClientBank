package org.example.clientbank.facade;

import org.example.clientbank.dto.request.AccountRequest;
import org.example.clientbank.dto.request.CustomerRequest;
import org.example.clientbank.dto.response.AccountResponse;
import org.example.clientbank.dto.response.CustomerResponse;
import org.example.clientbank.dto.response.EmployerResponse;
import org.example.clientbank.model.Account;
import org.example.clientbank.model.Customer;
import org.example.clientbank.model.Employer;
import org.example.clientbank.service.CustomerService;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class CustomerFacade {
    private final CustomerService customerService;
    private final ModelMapper modelMapper;

    public CustomerFacade(CustomerService customerService, ModelMapper modelMapper) {
        this.customerService = customerService;
        this.modelMapper = modelMapper;
    }

    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerService.getCustomerInfo(id);
        return customer == null ? null : toCustomerResponse(customer);
    }

    public Page<CustomerResponse> getAllCustomers(Pageable pageable) {
        return customerService.getAllCustomers(pageable).map(this::toCustomerResponse);
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        Customer customer = modelMapper.map(request, Customer.class);
        return toCustomerResponse(customerService.createCustomer(customer));
    }

    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = modelMapper.map(request, Customer.class);
        return toCustomerResponse(customerService.updateCustomer(id, customer));
    }

    public void deleteCustomer(Long id) {
        customerService.deleteCustomer(id);
    }

    public AccountResponse createAccountForCustomer(Long customerId, AccountRequest request) {
        Account account = customerService.createAccountForCustomer(customerId, request.getCurrency());
        return toAccountResponse(account);
    }

    public boolean deleteAccountForCustomer(Long customerId, Long accountId) {
        return customerService.deleteAccountForCustomer(customerId, accountId);
    }

    private CustomerResponse toCustomerResponse(Customer customer) {
        CustomerResponse response = modelMapper.map(customer, CustomerResponse.class);
        response.setAccounts(customer.getAccounts().stream()
                .map(this::toAccountResponse)
                .collect(Collectors.toList()));
        response.setEmployers(customer.getEmployers().stream()
                .map(this::toEmployerResponse)
                .collect(Collectors.toSet()));
        return response;
    }

    private AccountResponse toAccountResponse(Account account) {
        return modelMapper.map(account, AccountResponse.class);
    }

    private EmployerResponse toEmployerResponse(Employer employer) {
        EmployerResponse response = modelMapper.map(employer, EmployerResponse.class);
        response.setCustomerIds(employer.getCustomers().stream()
                .map(Customer::getId)
                .collect(Collectors.toSet()));
        return response;
    }
}
