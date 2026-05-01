package org.example.clientbank.controller;

import org.example.clientbank.dto.request.EmployerRequest;
import org.example.clientbank.dto.response.EmployerResponse;
import org.example.clientbank.facade.EmployerFacade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployerControllerTest {
    @Mock EmployerFacade employerFacade;
    @InjectMocks EmployerController employerController;

    @Test void getAllEmployersReturnsOk() {
        when(employerFacade.getAllEmployers()).thenReturn(List.of(new EmployerResponse()));
        assertEquals(HttpStatus.OK, employerController.getAllEmployers().getStatusCode());
    }

    @Test void getEmployerReturnsOk() {
        when(employerFacade.getEmployer(1L)).thenReturn(new EmployerResponse());
        assertEquals(HttpStatus.OK, employerController.getEmployer(1L).getStatusCode());
    }

    @Test void getEmployerReturnsNotFound() {
        when(employerFacade.getEmployer(1L)).thenReturn(null);
        assertEquals(HttpStatus.NOT_FOUND, employerController.getEmployer(1L).getStatusCode());
    }

    @Test void createEmployerReturnsCreated() {
        EmployerRequest request = new EmployerRequest();
        when(employerFacade.createEmployer(request)).thenReturn(new EmployerResponse());
        assertEquals(HttpStatus.CREATED, employerController.createEmployer(request).getStatusCode());
    }

    @Test void updateEmployerReturnsOk() {
        EmployerRequest request = new EmployerRequest();
        when(employerFacade.updateEmployer(1L, request)).thenReturn(new EmployerResponse());
        assertEquals(HttpStatus.OK, employerController.updateEmployer(1L, request).getStatusCode());
    }

    @Test void deleteEmployerReturnsNoContent() {
        assertEquals(HttpStatus.NO_CONTENT, employerController.deleteEmployer(1L).getStatusCode());
        verify(employerFacade).deleteEmployer(1L);
    }

    @Test void addCustomerToEmployerReturnsNoContent() {
        when(employerFacade.addCustomerToEmployer(2L, 1L)).thenReturn(true);
        assertEquals(HttpStatus.NO_CONTENT, employerController.addCustomerToEmployer(1L, 2L).getStatusCode());
    }

    @Test void addCustomerToEmployerReturnsNotFound() {
        when(employerFacade.addCustomerToEmployer(2L, 1L)).thenReturn(false);
        assertEquals(HttpStatus.NOT_FOUND, employerController.addCustomerToEmployer(1L, 2L).getStatusCode());
    }

    @Test void removeCustomerFromEmployerReturnsNoContent() {
        when(employerFacade.removeCustomerFromEmployer(2L, 1L)).thenReturn(true);
        assertEquals(HttpStatus.NO_CONTENT, employerController.removeCustomerFromEmployer(1L, 2L).getStatusCode());
    }

    @Test void removeCustomerFromEmployerReturnsNotFound() {
        when(employerFacade.removeCustomerFromEmployer(2L, 1L)).thenReturn(false);
        assertEquals(HttpStatus.NOT_FOUND, employerController.removeCustomerFromEmployer(1L, 2L).getStatusCode());
    }
}
