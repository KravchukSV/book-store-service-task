package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.model.enums.State;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Locale;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final OrderService orderService;
    private final ClientService clientService;
    private final MessageSource messageSource;

    @GetMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ModelAndView getAllClients(
            @PageableDefault(size = 10, sort = "name") Pageable pageable,
            @RequestParam(required = false) State state) {

        ModelAndView mav = new ModelAndView("clients");

        Page<ClientDTO> clientsPage = clientService.getAllClients(pageable, state);

        mav.addObject("clientsPage", clientsPage);
        mav.addObject("currentState", state);
        mav.addObject("sort", pageable.getSort().toString().toLowerCase().replace(": ", ","));

        return mav;
    }

    @PostMapping("/toggle-status/{email}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ModelAndView toggleStatus(@PathVariable String email,
                                     RedirectAttributes redirectAttributes,
                                     Locale locale) {
        String message;
        try {
            message = messageSource.getMessage("message.status_update", null, locale);
            clientService.toggleClientStatusByEmail(email);
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (IllegalStateException e) {
            message = messageSource.getMessage("message.blocked.fail", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", message);
        }

        return new ModelAndView("redirect:/clients");
    }

    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/profile")
    public ModelAndView showProfile(Principal principal,
                                    @RequestParam(required = false) OrderStatus status,
                                    @PageableDefault(page = 0, size = 10, sort = "status", direction = Sort.Direction.DESC) Pageable pageable) {
        String email = principal.getName();

        Page<OrderDTO> orderPage = orderService.getOrdersByClient(email, pageable, status);


        ClientDTO client = clientService.getClientByEmail(email);

        ModelAndView mav = new ModelAndView("profile");

        String sortString = pageable.getSort().toString()
                .replace(": ", ",")
                .toLowerCase();

        mav.addObject("user", client);
        mav.addObject("currentStatus", status);
        mav.addObject("orderPage", orderPage);
        mav.addObject("currentPage", orderPage.getNumber());
        mav.addObject("totalPages", orderPage.getTotalPages());
        mav.addObject("sort", sortString);


        return mav;
    }

    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/profile/edit")
    public ModelAndView showEditForm(Authentication authentication) {
        ClientDTO client = clientService.getClientByEmail(authentication.getName());
        ModelAndView mav = new ModelAndView("profile-edit");
        mav.addObject("user", client);
        return mav;
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/profile/edit")
    public ModelAndView updateProfile(@Valid @ModelAttribute("user") ClientDTO clientDTO,
                                BindingResult bindingResult,
                                Locale locale,
                                RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return new  ModelAndView("profile-edit");
        }

        clientService.updateClientByEmail(clientDTO.getEmail(), clientDTO);

        String message = messageSource.getMessage("message.profile.updated", null, locale);
        redirectAttributes.addFlashAttribute("successMessage", message);

        return new ModelAndView("redirect:/clients/profile");
    }

    @PostMapping("/registration")
    public ModelAndView registerClient(@Valid @ModelAttribute("client") ClientDTO dto,
                                   BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.client", result);
            redirectAttributes.addFlashAttribute("client", dto);
            redirectAttributes.addFlashAttribute("activeTab", "client");
            return new ModelAndView("redirect:/registration");
        }
        clientService.addClient(dto);
        return new ModelAndView("redirect:/");
    }

    @PostMapping("/delete")
    @PreAuthorize("hasRole('CLIENT')")
    public String deleteAccount(Principal principal,
                                Locale locale,
                                RedirectAttributes redirectAttributes,
                                HttpServletRequest request) {
        try {
            clientService.deleteClientByEmail(principal.getName());

            HttpSession session = request.getSession(false);
            System.out.println("Test: " + session);
            if (session != null) {
                session.invalidate();
            }
            SecurityContextHolder.clearContext();

            return "redirect:/?deleted=true";
        } catch (IllegalStateException e) {
            String message = messageSource.getMessage("message.profile.delete.fail", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", message);
            return "redirect:/clients/profile";
        }
    }
}
