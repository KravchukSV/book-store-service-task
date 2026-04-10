package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import com.epam.rd.autocode.spring.project.service.OrderService;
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
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Locale;

@Slf4j
@Controller
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final OrderService orderService;
    private final MessageSource messageSource;

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/profile")
    public ModelAndView showProfile(Principal principal,
                                    @RequestParam(required = false) OrderStatus status,
                                    @PageableDefault(page = 0, size = 10, sort = "orderDate", direction = Sort.Direction.DESC) Pageable pageable) {
        String email = principal.getName();

        Page<OrderDTO> orderPage = orderService.getOrdersByEmployee(email, pageable, status);

        EmployeeDTO employee = employeeService.getEmployeeByEmail(email);

        ModelAndView mav = new ModelAndView("profile");

        String sortString = pageable.getSort().toString()
                .replace(": ", ",")
                .toLowerCase();
        mav.addObject("sort", sortString);
        mav.addObject("user", employee);
        mav.addObject("orderPage", orderPage);
        mav.addObject("currentStatus", status);

        return mav;
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/profile/edit")
    public ModelAndView showEditForm(Authentication authentication) {
        EmployeeDTO employee = employeeService.getEmployeeByEmail(authentication.getName());
        ModelAndView mav = new ModelAndView("profile-edit");
        mav.addObject("user", employee);
        return mav;
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/profile/edit")
    public ModelAndView updateProfile(@Valid @ModelAttribute("user") EmployeeDTO employeeDTO,
                                BindingResult bindingResult,
                                Locale locale,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            log.warn("Employee profile update failed for: {}", employeeDTO.getEmail());
            return new ModelAndView("profile-edit");
        }

        employeeService.updateEmployeeByEmail(employeeDTO.getEmail(), employeeDTO);

        String message = messageSource.getMessage("message.profile.updated", null, locale);
        redirectAttributes.addFlashAttribute("successMessage", message);

        return new ModelAndView("redirect:/employees/profile");
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/orders/confirm/{id}")
    public ModelAndView confirmOrder(@PathVariable Long id,
                               Authentication authentication,
                               Locale locale,
                               RedirectAttributes redirectAttributes) {

        orderService.assignOrderToEmployee(id, authentication.getName());

        String message = messageSource.getMessage("message.order.confirmed", new Object[]{id}, locale);
        redirectAttributes.addFlashAttribute("successMessage", message);

        return new ModelAndView("redirect:/orders");
    }

    @PostMapping("/registration")
    public ModelAndView registerEmployee(@Valid @ModelAttribute("employee") EmployeeDTO dto,
                                   BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.employee", result);
            redirectAttributes.addFlashAttribute("employee", dto);
            redirectAttributes.addFlashAttribute("activeTab", "employee");
            return new  ModelAndView("redirect:/registration");
        }
        employeeService.addEmployee(dto);
        return new ModelAndView("redirect:/");
    }
}
