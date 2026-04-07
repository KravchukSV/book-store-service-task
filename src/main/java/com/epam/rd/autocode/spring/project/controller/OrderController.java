package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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

    @GetMapping
    public String getAllOrders(@PageableDefault(page = 0, size = 9, sort = "orderDate") Pageable pageable,
                               Model model) {
        Page<OrderDTO> orderPage = orderService.getAllOrders(pageable);
        model.addAttribute("orderPage", orderPage);
        model.addAttribute("currentPage", orderPage.getNumber());
        model.addAttribute("totalPages", orderPage.getTotalPages());

        return "employee-orders";
    }

    @PostMapping("/checkout")
    public String checkout(Principal principal,
                           Locale locale,
                           RedirectAttributes redirectAttributes) {

        log.info("Processing checkout for user: {}", principal.getName());

        orderService.processCheckout(principal.getName());

        String message = messageSource.getMessage("message.order.success", null, locale);
        redirectAttributes.addFlashAttribute("successMessage", message);

        return "redirect:/clients/profile";
    }
}
