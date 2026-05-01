package org.example.clientbank.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.clientbank.dto.request.AccountRequest;
import org.example.clientbank.dto.request.CustomerRequest;
import org.example.clientbank.dto.response.AccountResponse;
import org.example.clientbank.dto.response.CustomerResponse;
import org.example.clientbank.facade.CustomerFacade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerFacade customerFacade;

    private final String REQUESTED_PAGE = "0";
    private final String NUMBER_CUSTOMERS_PER_PAGE = "10";

    public CustomerController(CustomerFacade customerFacade) {
        this.customerFacade = customerFacade;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        log.info("Request to get customer by id={}", id);
        CustomerResponse customer = customerFacade.getCustomerById(id);
        return customer == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(customer);
    }

    @GetMapping
    public ResponseEntity<Page<CustomerResponse>> getAllCustomers(
            @RequestParam(defaultValue = REQUESTED_PAGE) int page,
            @RequestParam(defaultValue = NUMBER_CUSTOMERS_PER_PAGE) int size) {
        log.info("Request to get customers page={}, size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(customerFacade.getAllCustomers(pageable));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest body) {
        log.info("Request to create customer with email={}", body.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(customerFacade.createCustomer(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable Long id,
                                                           @Valid @RequestBody CustomerRequest body) {
        log.info("Request to update customer id={}", id);
        return ResponseEntity.ok(customerFacade.updateCustomer(id, body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        log.info("Request to delete customer id={}", id);
        customerFacade.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/accounts")
    public ResponseEntity<AccountResponse> createAccountForCustomer(@PathVariable Long id,
                                                                    @Valid @RequestBody AccountRequest body) {
        log.info("Request to create account for customer id={}, currency={}", id, body.getCurrency());
        return ResponseEntity.status(HttpStatus.CREATED).body(customerFacade.createAccountForCustomer(id, body));
    }

    @DeleteMapping("/{customerId}/account/{accountId}")
    public ResponseEntity<Void> deleteCustomerAccount(@PathVariable long customerId,
                                                      @PathVariable long accountId) {
        log.info("Request to delete account id={} for customer id={}", accountId, customerId);
        return customerFacade.deleteAccountForCustomer(customerId, accountId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.badRequest().build();
    }
}
