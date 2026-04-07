package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/registration")
public class RegistrationController {
    @GetMapping
    public String showRegistrationPage(Model model) {
        if (!model.containsAttribute("client")) model.addAttribute("client", new ClientDTO());
        if (!model.containsAttribute("employee")) model.addAttribute("employee", new EmployeeDTO());
        return "registration";
    }
}
