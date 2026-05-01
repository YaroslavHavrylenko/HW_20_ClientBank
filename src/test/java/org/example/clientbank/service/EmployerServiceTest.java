package org.example.clientbank.service;

import org.example.clientbank.model.Customer;
import org.example.clientbank.model.Employer;
import org.example.clientbank.repositiry.CustomerRepository;
import org.example.clientbank.repositiry.EmployerRepository;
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
class EmployerServiceTest {
    @Mock EmployerRepository employerRepository;
    @Mock CustomerRepository customerRepository;
    @InjectMocks EmployerService employerService;

    @Test void getAllEmployersReturnsList() {
        when(employerRepository.findAll()).thenReturn(List.of(new Employer("Company", "Address")));
        assertEquals(1, employerService.getAllEmployers().size());
    }

    @Test void getEmployerReturnsEmployer() {
        Employer employer = new Employer("Company", "Address");
        when(employerRepository.findById(1L)).thenReturn(Optional.of(employer));
        assertSame(employer, employerService.getEmployer(1L));
    }

    @Test void getEmployerReturnsNullWhenMissing() {
        when(employerRepository.findById(1L)).thenReturn(Optional.empty());
        assertNull(employerService.getEmployer(1L));
    }

    @Test void createEmployerSavesEmployer() {
        Employer employer = new Employer("Company", "Address");
        when(employerRepository.save(employer)).thenReturn(employer);
        assertSame(employer, employerService.createEmployer(employer));
    }

    @Test void updateEmployerUpdatesFields() {
        Employer existing = new Employer("Old", "Old address");
        Employer incoming = new Employer("New", "New address");
        when(employerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employerRepository.save(existing)).thenReturn(existing);
        Employer result = employerService.updateEmployer(1L, incoming);
        assertEquals("New", result.getName());
        assertEquals("New address", result.getAddress());
    }

    @Test void deleteEmployerDeletesById() {
        employerService.deleteEmployer(1L);
        verify(employerRepository).deleteById(1L);
    }

    @Test void addCustomerToEmployerCreatesRelation() {
        Customer customer = new Customer("John", "john@test.com", 25, "p", "+380111111111");
        Employer employer = new Employer("Company", "Address");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(employerRepository.findById(2L)).thenReturn(Optional.of(employer));
        assertTrue(employerService.addCustomerToEmployer(1L, 2L));
        assertTrue(customer.getEmployers().contains(employer));
        verify(customerRepository).save(customer);
    }

    @Test void addCustomerToEmployerReturnsFalseWhenMissing() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());
        when(employerRepository.findById(2L)).thenReturn(Optional.of(new Employer()));
        assertFalse(employerService.addCustomerToEmployer(1L, 2L));
    }

    @Test void removeCustomerFromEmployerRemovesRelation() {
        Customer customer = new Customer("John", "john@test.com", 25, "p", "+380111111111");
        Employer employer = new Employer("Company", "Address");
        customer.addEmployer(employer);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(employerRepository.findById(2L)).thenReturn(Optional.of(employer));
        assertTrue(employerService.removeCustomerFromEmployer(1L, 2L));
        assertFalse(customer.getEmployers().contains(employer));
        verify(customerRepository).save(customer);
    }

    @Test void removeCustomerFromEmployerReturnsFalseWhenMissing() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(new Customer()));
        when(employerRepository.findById(2L)).thenReturn(Optional.empty());
        assertFalse(employerService.removeCustomerFromEmployer(1L, 2L));
    }
}
