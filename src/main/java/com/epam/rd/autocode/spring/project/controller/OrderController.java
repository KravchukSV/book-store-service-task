package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Locale;

@Slf4j
@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final MessageSource messageSource;
    private final EmployeeService employeeService;

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping
    public ModelAndView getAllOrders(@RequestParam(required = false) OrderStatus status,
                                     @PageableDefault(page = 0, size = 9, sort = "status", direction = Sort.Direction.DESC) Pageable pageable,
                                     Principal principal) {
        Page<OrderDTO> orderPage = orderService.getAllOrders(pageable, status);

        ModelAndView mav = new ModelAndView("employee-orders");

        mav.addObject("currentStatus", status);
        mav.addObject("orderPage", orderPage);
        mav.addObject("currentPage", orderPage.getNumber());
        mav.addObject("totalPages", orderPage.getTotalPages());

        String sortString = pageable.getSort().toString()
                .replace(": ", ",")
                .toLowerCase();
        mav.addObject("sort", sortString);
        mav.addObject("user", employeeService.getEmployeeByEmail(principal.getName()));

        return mav;
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/checkout")
    public ModelAndView checkout(Principal principal,
                           Locale locale,
                           RedirectAttributes redirectAttributes) {

        log.info("Processing checkout for user: {}", principal.getName());

        orderService.processCheckout(principal.getName());

        String message = messageSource.getMessage("message.order.success", null, locale);
        redirectAttributes.addFlashAttribute("successMessage", message);

        return new ModelAndView("redirect:/clients/profile");
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/cancel/{id}")
    public ModelAndView cancel(@PathVariable Long id,
                         Principal principal,
                         Locale locale,
                         RedirectAttributes redirectAttributes) {
        log.info("Processing cancel for user: {}", principal.getName());

        orderService.cancelOrder(principal.getName(), id);

        String message = messageSource.getMessage("message.order.cancel", null, locale);
        redirectAttributes.addFlashAttribute("successMessage", message);

        return new ModelAndView("redirect:/clients/profile");
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/perform/{id}")
    public ModelAndView perform(@PathVariable Long id,
                         Principal principal,
                         Locale locale,
                         RedirectAttributes redirectAttributes) {
        log.info("Processing perform for user: {}", principal.getName());

        orderService.performOrder(principal.getName(), id);

        String message = messageSource.getMessage("message.order.perform", null, locale);
        redirectAttributes.addFlashAttribute("successMessage", message);

        return new ModelAndView("redirect:/employees/profile");
    }

}
