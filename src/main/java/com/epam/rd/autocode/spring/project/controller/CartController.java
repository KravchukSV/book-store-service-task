package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.CartItemDTO;
import com.epam.rd.autocode.spring.project.service.CartItemService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.Locale;

@Slf4j
@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartItemService cartItemService;
    private final MessageSource messageSource;

    @GetMapping
    public String showCart(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }

        List<CartItemDTO> cartItems = cartItemService.getCartItems(principal.getName());

        BigDecimal totalSum = cartItems.stream()
                .map(CartItemDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalSum", totalSum);

        return "cart";
    }

    @PostMapping("/add/{bookName}")
    public String addToCart(@PathVariable String bookName,
                            Principal principal,
                            HttpServletRequest request,
                            Locale locale,
                            RedirectAttributes redirectAttributes) {

        cartItemService.addToCart(principal.getName(), bookName);

        String message = messageSource.getMessage("message.cart.added", new Object[]{bookName}, locale);
        redirectAttributes.addFlashAttribute("successMessage", message);

        String referer = request.getHeader("Referer");
        return "redirect:" + ((referer != null) ? referer : "/books");
    }

    @PostMapping("/remove/{bookName}")
    public String removeFromCart(@PathVariable String bookName,
                                 Principal principal,
                                 HttpServletRequest request) {

        cartItemService.removeFromCart(principal.getName(), bookName);

        String referer = request.getHeader("Referer");
        return "redirect:" + ((referer != null) ? referer : "/cart");
    }

    @PostMapping("/update")
    public String updateCart(@RequestParam String bookName,
                             @RequestParam Integer quantity,
                             Principal principal,
                             HttpServletRequest request) {

        cartItemService.updateQuantity(principal.getName(), bookName, quantity);

        String referer = request.getHeader("Referer");
        return "redirect:" + ((referer != null) ? referer : "/cart");
    }
}
