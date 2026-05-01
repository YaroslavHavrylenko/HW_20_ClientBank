package org.example.clientbank.facade;

import org.example.clientbank.dto.request.EmployerRequest;
import org.example.clientbank.dto.response.EmployerResponse;
import org.example.clientbank.model.Customer;
import org.example.clientbank.model.Employer;
import org.example.clientbank.service.EmployerService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class EmployerFacade {
    private final EmployerService employerService;
    private final ModelMapper modelMapper;

    public EmployerFacade(EmployerService employerService, ModelMapper modelMapper) {
        this.employerService = employerService;
        this.modelMapper = modelMapper;
    }

    public List<EmployerResponse> getAllEmployers() {
        return employerService.getAllEmployers().stream()
                .map(this::toEmployerResponse)
                .collect(Collectors.toList());
    }

    public EmployerResponse getEmployer(Long id) {
        Employer employer = employerService.getEmployer(id);
        return employer == null ? null : toEmployerResponse(employer);
    }

    public EmployerResponse createEmployer(EmployerRequest request) {
        Employer employer = modelMapper.map(request, Employer.class);
        return toEmployerResponse(employerService.createEmployer(employer));
    }

    public EmployerResponse updateEmployer(Long id, EmployerRequest request) {
        Employer employer = modelMapper.map(request, Employer.class);
        return toEmployerResponse(employerService.updateEmployer(id, employer));
    }

    public void deleteEmployer(Long id) {
        employerService.deleteEmployer(id);
    }

    public boolean addCustomerToEmployer(Long customerId, Long employerId) {
        return employerService.addCustomerToEmployer(customerId, employerId);
    }

    public boolean removeCustomerFromEmployer(Long customerId, Long employerId) {
        return employerService.removeCustomerFromEmployer(customerId, employerId);
    }

    private EmployerResponse toEmployerResponse(Employer employer) {
        EmployerResponse response = modelMapper.map(employer, EmployerResponse.class);
        response.setCustomerIds(employer.getCustomers().stream()
                .map(Customer::getId)
                .collect(Collectors.toSet()));
        return response;
    }
}
