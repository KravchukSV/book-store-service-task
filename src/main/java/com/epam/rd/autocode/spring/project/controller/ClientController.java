package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Locale;

@Slf4j
@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final OrderService orderService;
    private final ClientService clientService;
    private final MessageSource messageSource;

    @GetMapping("/profile")
    public String showProfile(Principal principal, Model model) {
        String email = principal.getName();

        List<OrderDTO> orders = orderService.getOrdersByClient(email, PageRequest.of(0, 10));
        ClientDTO client = clientService.getClientByEmail(email);

        model.addAttribute("user", client);
        model.addAttribute("orders", orders);
        return "profile";
    }

    @GetMapping("/profile/edit")
    public String showEditForm(Authentication authentication, Model model) {
        ClientDTO client = clientService.getClientByEmail(authentication.getName());
        model.addAttribute("user", client);
        return "profile-edit";
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("user") ClientDTO clientDTO,
                                BindingResult bindingResult,
                                Locale locale,
                                RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            log.warn("Profile update validation failed for user: {}", clientDTO.getEmail());
            return "profile-edit";
        }

        clientService.updateClientByEmail(clientDTO.getEmail(), clientDTO);

        String message = messageSource.getMessage("message.profile.updated", null, locale);
        redirectAttributes.addFlashAttribute("successMessage", message);

        return "redirect:/clients/profile";
    }

    @PostMapping("/registration")
    public String registerEmployee(@Valid @ModelAttribute("client") ClientDTO dto,
                                   BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.client", result);
            redirectAttributes.addFlashAttribute("client", dto);
            redirectAttributes.addFlashAttribute("activeTab", "client");
            return "redirect:/registration";
        }
        clientService.addClient(dto);
        return "redirect:/";
    }
}
