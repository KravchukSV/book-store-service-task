package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.model.enums.State;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.CartItemService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.io.IOException;
import java.security.Principal;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalControllerAdvice {

    private final ClientRepository clientRepository;
    private final CartItemService cartItemService;

    @ModelAttribute
    public void addUserAttributes(Model model, Principal principal) {
        if (principal != null) {
            clientRepository.findByEmail(principal.getName()).ifPresent(client -> {
                model.addAttribute("userBalance", client.getBalance());
            });
        }
    }

    @ModelAttribute("cartItemCount")
    public int getCartItemCount(Principal principal) {
        if (principal == null) {
            return 0;
        }
        try {
            return cartItemService.getCartItems(principal.getName()).size();
        } catch (Exception e) {
            log.error("Error retrieving cart count for user: {}", principal.getName(), e);
            return 0;
        }
    }

    @ModelAttribute
    public void checkUserStatus(Principal principal, HttpServletResponse response, HttpServletRequest request) throws IOException {
        if (principal != null) {
            String email = principal.getName();

            clientRepository.findByEmail(email).ifPresent(client -> {
                if (client.getState() == State.BLOCKED) {
                    SecurityContextHolder.clearContext();
                    HttpSession session = request.getSession(false);
                    if (session != null) {
                        session.invalidate();
                    }

                    try {
                        response.sendRedirect("/?blocked=true");
                    } catch (IOException e) {
                        log.error("Error redirecting blocked user", e);
                    }
                }
            });
        }
    }
}
