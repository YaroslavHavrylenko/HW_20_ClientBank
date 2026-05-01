package org.example.clientbank.service;

import org.example.clientbank.model.Account;
import org.example.clientbank.model.Currency;
import org.example.clientbank.model.Customer;
import org.example.clientbank.repositiry.AccountRepository;
import org.example.clientbank.repositiry.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountNotificationService accountNotificationService;

    public CustomerService(CustomerRepository customerRepository,
                           AccountRepository accountRepository,
                           PasswordEncoder passwordEncoder,
                           AccountNotificationService accountNotificationService) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountNotificationService = accountNotificationService;
    }

    public Customer getCustomerInfo(Long id) {
        return customerRepository.findById(id).orElse(null);
    }

    public Page<Customer> getAllCustomers(Pageable pageable) {
        return customerRepository.findAll(pageable);
    }

    public Customer createCustomer(Customer customer) {
        customer.setPassword(passwordEncoder.encode(customer.getPassword()));
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(long id, Customer customer) {
        Customer updatedCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        updatedCustomer.setAge(customer.getAge());
        updatedCustomer.setName(customer.getName());
        updatedCustomer.setEmail(customer.getEmail());
        updatedCustomer.setPassword(passwordEncoder.encode(customer.getPassword()));
        updatedCustomer.setPhone(customer.getPhone());

        return customerRepository.save(updatedCustomer);
    }

    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }

    @Transactional
    public Account createAccountForCustomer(Long id, Currency currency) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Account account = new Account(currency, customer);
        Account savedAccount = accountRepository.saveAndFlush(account);
        savedAccount.setNumber(generateAccountNumber(currency, savedAccount.getId()));
        Account accountWithNumber = accountRepository.save(savedAccount);
        accountNotificationService.notifyAccountChanged(accountWithNumber, "CREATED");
        return accountWithNumber;
    }

    private String generateAccountNumber(Currency currency, Long accountId) {
        String prefix = switch (currency) {
            case EUR -> "EU";
            case USD -> "US";
            case GBP -> "GB";
            case CHF -> "CH";
            case UAH -> "UA";
        };

        return prefix + String.format("%014d", accountId);
    }

    public boolean deleteAccountForCustomer(Long customerId, Long accountId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        Optional<Account> accountOpt = customer.getAccounts().stream()
                .filter(a -> a.getId().equals(accountId))
                .findFirst();
        if (accountOpt.isPresent()) {
            Account account = accountOpt.get();
            accountNotificationService.notifyAccountChanged(account, "DELETED");
            customer.removeAccount(account);
            customerRepository.save(customer);
            return true;
        }

        return false;
    }
}
