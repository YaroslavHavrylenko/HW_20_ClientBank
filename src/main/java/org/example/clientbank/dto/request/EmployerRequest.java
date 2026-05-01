package org.example.clientbank.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployerRequest {
    @NotBlank(message = "Company name is required")
    @Size(min = 3, message = "Company name must contain at least 3 characters")
    private String name;

    @NotBlank(message = "Address is required")
    @Size(min = 3, message = "Address must contain at least 3 characters")
    private String address;
}
