package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.enums.State;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.securityContext;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RegistrationController.class)
class GlobalControllerAdviceTest extends AbstractControllerTest {
    @Autowired
    private GlobalControllerAdvice globalControllerAdvice;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "user@test.com")
    void addUserAttributes_WhenUserIsAuthenticated_ShouldAddBalanceToModel() throws Exception {
        String email = "user@test.com";
        Client mockClient = new Client();
        mockClient.setBalance(new BigDecimal("500.00"));

        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(mockClient));

        when(cartItemService.getCartItems(email)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/registration"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("userBalance", new BigDecimal("500.00")))
                .andExpect(model().attribute("cartItemCount", 0));
    }


    @Test
    @WithMockUser(username = "error@test.com")
    void getCartItemCount_WhenServiceThrowsException_ShouldReturnZero() throws Exception {
        when(clientRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(cartItemService.getCartItems("error@test.com")).thenThrow(new RuntimeException("DB Error"));

        mockMvc.perform(get("/registration"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("cartItemCount", 0));
    }

    @Test
    void checkUserStatus_ShouldNotInvalidateSession_WhenSessionIsNull() throws IOException {
        Principal principal = mock(Principal.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        String email = "blocked@test.com";
        Client blockedClient = new Client();
        blockedClient.setEmail(email);
        blockedClient.setState(State.BLOCKED);

        when(principal.getName()).thenReturn(email);
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(blockedClient));

        when(request.getSession(false)).thenReturn(null);

        globalControllerAdvice.checkUserStatus(principal, response, request);

        verify(response).sendRedirect("/?blocked=true");
        verify(request).getSession(false);
    }

    @Test
    void checkUserStatus_ShouldLogErrorMessage_WhenIOExceptionOccurs() throws IOException {
        // Arrange
        Principal principal = mock(Principal.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        String email = "blocked@test.com";
        Client blockedClient = new Client();
        blockedClient.setEmail(email);
        blockedClient.setState(State.BLOCKED);

        when(principal.getName()).thenReturn(email);
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(blockedClient));

        doThrow(new IOException("Test exception")).when(response).sendRedirect("/?blocked=true");

        GlobalControllerAdvice manualAdvice = new GlobalControllerAdvice(clientRepository, cartItemService);

        manualAdvice.checkUserStatus(principal, response, request);

        verify(response).sendRedirect("/?blocked=true");
    }


    @Test
    void checkUserStatus_ShouldInvalidateSession_WhenSessionExists() throws IOException {
        Principal principal = mock(Principal.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class); // Мокаємо саму сесію

        String email = "blocked@test.com";
        Client blockedClient = new Client();
        blockedClient.setEmail(email);
        blockedClient.setState(State.BLOCKED);

        when(principal.getName()).thenReturn(email);
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(blockedClient));
        when(request.getSession(false)).thenReturn(session);

        GlobalControllerAdvice manualAdvice = new GlobalControllerAdvice(clientRepository, cartItemService);

        manualAdvice.checkUserStatus(principal, response, request);

        verify(session, times(1)).invalidate();
        verify(response).sendRedirect("/?blocked=true");
    }
}