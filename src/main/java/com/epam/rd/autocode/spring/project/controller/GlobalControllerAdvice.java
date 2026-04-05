package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice
public class GlobalControllerAdvice {
    private final ClientRepository clientRepository;

    public GlobalControllerAdvice(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @ModelAttribute
    public void addAttributes(Model model, Principal principal) {
        if (principal != null) {
            clientRepository.findByEmail(principal.getName()).ifPresent(client -> {
                model.addAttribute("userBalance", client.getBalance());
            });
        }
    }

}
