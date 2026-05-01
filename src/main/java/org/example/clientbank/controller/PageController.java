package org.example.clientbank.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.clientbank.model.Currency;
import org.example.clientbank.model.Customer;
import org.example.clientbank.service.AccountService;
import org.example.clientbank.service.CustomerService;
import org.example.clientbank.service.EmployerService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Slf4j
@Controller
public class PageController {
    private final CustomerService customerService;
    private final EmployerService employerService;
    private final AccountService accountService;

    public PageController(CustomerService customerService, EmployerService employerService, AccountService accountService) {
        this.customerService = customerService;
        this.employerService = employerService;
        this.accountService = accountService;
    }

    @GetMapping({"/", "/ui/customers"})
    public String customers(Model model) {
        log.info("Request to open customers UI page");
        model.addAttribute("customers", customerService.getAllCustomers(PageRequest.of(0, 100)).getContent());
        model.addAttribute("employers", employerService.getAllEmployers());
        return "customers";
    }

    @PostMapping("/ui/customers")
    public String createCustomer(@RequestParam String name,
                                 @RequestParam String email,
                                 @RequestParam int age,
                                 @RequestParam String password,
                                 @RequestParam String phone) {
        log.info("Request from UI to create customer email={}", email);
        customerService.createCustomer(new Customer(name, email, age, password, phone));
        return "redirect:/ui/customers";
    }

    @GetMapping("/ui/customers/{id}")
    public String customer(@PathVariable Long id, Model model) {
        log.info("Request to open customer UI page id={}", id);
        model.addAttribute("customer", customerService.getCustomerInfo(id));
        model.addAttribute("currencies", Currency.values());
        return "customer";
    }

    @PostMapping("/ui/customers/{id}/accounts")
    public String createAccount(@PathVariable Long id, @RequestParam Currency currency) {
        log.info("Request from UI to create account for customer id={}, currency={}", id, currency);
        customerService.createAccountForCustomer(id, currency);
        return "redirect:/ui/customers/" + id;
    }

    @PostMapping("/ui/customers/{customerId}/accounts/{accountId}/delete")
    public String deleteAccount(@PathVariable Long customerId, @PathVariable Long accountId) {
        log.info("Request from UI to delete account id={} for customer id={}", accountId, customerId);
        customerService.deleteAccountForCustomer(customerId, accountId);
        return "redirect:/ui/customers/" + customerId;
    }

    @PostMapping("/ui/accounts/transfer")
    public String transferMoney(@RequestParam String fromAccountNumber,
                                @RequestParam String toAccountNumber,
                                @RequestParam double amount) {
        accountService.transferMoney(fromAccountNumber, toAccountNumber, amount);
        return "redirect:/ui/customers";
    }
}
