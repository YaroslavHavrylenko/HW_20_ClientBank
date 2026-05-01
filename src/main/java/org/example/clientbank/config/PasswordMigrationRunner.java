package org.example.clientbank.config;

import org.example.clientbank.model.Customer;
import org.example.clientbank.repositiry.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordMigrationRunner implements CommandLineRunner {
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordMigrationRunner(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        for (Customer customer : customerRepository.findAll()) {
            String password = customer.getPassword();
            if (password != null && !password.startsWith("$2a$") && !password.startsWith("$2b$") && !password.startsWith("$2y$")) {
                customer.setPassword(passwordEncoder.encode(password));
                customerRepository.save(customer);
            }
        }
    }
}
