package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.model.Client;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RegistrationController.class)
class GlobalControllerAdviceTest extends AbstractControllerTest {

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
}