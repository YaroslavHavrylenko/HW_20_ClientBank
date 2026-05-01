package org.example.clientbank.controller;

import org.example.clientbank.model.Employer;
import org.example.clientbank.service.EmployerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployerUiControllerTest {
    @Mock EmployerService employerService;
    @Mock Model model;
    @InjectMocks EmployerUiController employerUiController;

    @Test void getEmployersReturnsTemplate() {
        when(employerService.getAllEmployers()).thenReturn(List.of(new Employer()));
        assertEquals("employers", employerUiController.getEmployers(model));
        verify(model).addAttribute(eq("employers"), any());
    }
}
