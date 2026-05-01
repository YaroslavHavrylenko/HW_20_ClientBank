package org.example.clientbank.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.clientbank.dto.request.EmployerRequest;
import org.example.clientbank.dto.response.EmployerResponse;
import org.example.clientbank.facade.EmployerFacade;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/employers")
public class EmployerController {
    private final EmployerFacade employerFacade;

    public EmployerController(EmployerFacade employerFacade) {
        this.employerFacade = employerFacade;
    }

    @GetMapping
    public ResponseEntity<List<EmployerResponse>> getAllEmployers() {
        log.info("Request to get all employers");
        return ResponseEntity.ok(employerFacade.getAllEmployers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployerResponse> getEmployer(@PathVariable Long id) {
        log.info("Request to get employer id={}", id);
        EmployerResponse employer = employerFacade.getEmployer(id);
        return employer == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(employer);
    }

    @PostMapping
    public ResponseEntity<EmployerResponse> createEmployer(@Valid @RequestBody EmployerRequest body) {
        log.info("Request to create employer name={}", body.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(employerFacade.createEmployer(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployerResponse> updateEmployer(@PathVariable Long id,
                                                           @Valid @RequestBody EmployerRequest body) {
        log.info("Request to update employer id={}", id);
        return ResponseEntity.ok(employerFacade.updateEmployer(id, body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployer(@PathVariable Long id) {
        log.info("Request to delete employer id={}", id);
        employerFacade.deleteEmployer(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{employerId}/customers/{customerId}")
    public ResponseEntity<Void> addCustomerToEmployer(@PathVariable Long employerId, @PathVariable Long customerId) {
        log.info("Request to add customer id={} to employer id={}", customerId, employerId);
        return employerFacade.addCustomerToEmployer(customerId, employerId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{employerId}/customers/{customerId}")
    public ResponseEntity<Void> removeCustomerFromEmployer(@PathVariable Long employerId, @PathVariable Long customerId) {
        log.info("Request to remove customer id={} from employer id={}", customerId, employerId);
        return employerFacade.removeCustomerFromEmployer(customerId, employerId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
