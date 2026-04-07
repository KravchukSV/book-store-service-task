package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Locale;

@Slf4j
@Controller
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final OrderService orderService;
    private final MessageSource messageSource;

    @GetMapping("/profile")
    public String showProfile(Principal principal, Model model) {
        String email = principal.getName();

        List<OrderDTO> orders = orderService.getOrdersByEmployee(email, PageRequest.of(0, 10));
        EmployeeDTO employee = employeeService.getEmployeeByEmail(email);

        model.addAttribute("user", employee);
        model.addAttribute("orders", orders);
        return "profile";
    }

    @GetMapping("/profile/edit")
    public String showEditForm(Model model, Authentication authentication) {
        EmployeeDTO employee = employeeService.getEmployeeByEmail(authentication.getName());
        model.addAttribute("user", employee);
        return "profile-edit";
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("user") EmployeeDTO employeeDTO,
                                BindingResult bindingResult,
                                Locale locale,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            log.warn("Employee profile update failed for: {}", employeeDTO.getEmail());
            return "profile-edit";
        }

        employeeService.updateEmployeeByEmail(employeeDTO.getEmail(), employeeDTO);

        String message = messageSource.getMessage("message.profile.updated", null, locale);
        redirectAttributes.addFlashAttribute("successMessage", message);

        return "redirect:/employees/profile";
    }

    @PostMapping("/orders/confirm/{id}")
    public String confirmOrder(@PathVariable Long id,
                               Authentication authentication,
                               Locale locale,
                               RedirectAttributes redirectAttributes) {

        orderService.assignOrderToEmployee(id, authentication.getName());

        String message = messageSource.getMessage("message.order.confirmed", new Object[]{id}, locale);
        redirectAttributes.addFlashAttribute("successMessage", message);

        return "redirect:/orders";
    }

    @PostMapping("/registration")
    public String registerEmployee(@Valid @ModelAttribute("employee") EmployeeDTO dto,
                                   BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.employee", result);
            redirectAttributes.addFlashAttribute("employee", dto);
            redirectAttributes.addFlashAttribute("activeTab", "employee");
            return "redirect:/registration";
        }
        employeeService.addEmployee(dto);
        return "redirect:/";
    }
}
