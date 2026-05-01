package org.example.clientbank.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class CustomerResponse {
    private Long id;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
    private String name;
    private String email;
    private int age;
    private String phone;
    private List<AccountResponse> accounts;
    private Set<EmployerResponse> employers;
}
