package org.example.clientbank.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.clientbank.service.EmployerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@Controller
@RequestMapping("/ui/employers")
public class EmployerUiController {

    private final EmployerService employerService;

    public EmployerUiController(EmployerService employerService) {
        this.employerService = employerService;
    }

    @GetMapping
    public String getEmployers(Model model) {
        log.info("Request to open employers UI page");
        model.addAttribute("employers", employerService.getAllEmployers());
        return "employers";
    }
}
