package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.CartItemDTO;
import com.epam.rd.autocode.spring.project.service.CartItemService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartItemService cartItemService;

    public CartController(CartItemService cartItemService) {
        this.cartItemService = cartItemService;
    }

    @GetMapping
    public ModelAndView showCart(Principal principal) {
        if (principal == null) {
            return new ModelAndView("redirect:/login");
        }

        ModelAndView mav = new ModelAndView("cart");
        List<CartItemDTO> cartItems = cartItemService.getCartItems(principal.getName());

        BigDecimal totalSum = cartItems.stream()
                .map(CartItemDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        mav.addObject("cartItems", cartItems);
        mav.addObject("totalSum", totalSum);

        return mav;
    }

    @PostMapping("/add/{bookName}")
    public ModelAndView addToCart(@PathVariable String bookName,
                                  Principal principal,
                                  HttpServletRequest request) {

        cartItemService.addToCart(principal.getName(), bookName);
        String referer = request.getHeader("Referer");

        return new ModelAndView("redirect:" + ((referer != null) ? referer : "/books"));
    }

    @DeleteMapping("/remove/{bookName}")
    public ModelAndView removeFromCart(@PathVariable String bookName, Principal principal, HttpServletRequest request) {

        cartItemService.removeFromCart(principal.getName(), bookName);
        String referer = request.getHeader("Referer");

        return new ModelAndView("redirect:" + ((referer != null) ? referer : "/books"));
    }

    @PostMapping("/update")
    public ModelAndView updateCart(@RequestParam String bookName,
                                   @RequestParam Integer quantity,
                                   Principal principal,
                                   HttpServletRequest request) {

        cartItemService.updateQuantity(principal.getName(), bookName, quantity);
        String referer = request.getHeader("Referer");

        return new ModelAndView("redirect:" + ((referer != null) ? referer : "/cart"));
    }

}
