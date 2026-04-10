package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.conf.SecurityConfig;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;

import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
@Import(SecurityConfig.class)
class ClientControllerTest extends  AbstractControllerTest{

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientService clientService;

    @MockBean
    private OrderService orderService;

    @MockBean
    private MessageSource messageSource;

    private final String CLIENT_EMAIL = "client@test.com";

    @Test
    @WithMockUser(username = CLIENT_EMAIL, roles = "CLIENT")
    void showProfile_ShouldReturnProfileView() throws Exception {
        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setStatus(OrderStatus.COMPLETED);

        var page = new PageImpl<>(List.of(orderDTO), PageRequest.of(0, 10), 1);

        when(orderService.getOrdersByClient(eq(CLIENT_EMAIL), any(), any())).thenReturn(page);
        when(clientService.getClientByEmail(CLIENT_EMAIL)).thenReturn(new ClientDTO());

        mockMvc.perform(get("/clients/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attributeExists("user", "orderPage"));
    }

    @Test
    @WithMockUser(username = CLIENT_EMAIL, roles = "CLIENT")
    void showEditForm_ShouldReturnEditView() throws Exception {
        when(clientService.getClientByEmail(CLIENT_EMAIL)).thenReturn(new ClientDTO());

        mockMvc.perform(get("/clients/profile/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile-edit"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    @WithMockUser(username = CLIENT_EMAIL, roles = "CLIENT")
    void updateProfile_Success_ShouldRedirect() throws Exception {
        when(messageSource.getMessage(any(), any(), any())).thenReturn("Updated");

        mockMvc.perform(post("/clients/profile/edit")
                        .param("email", CLIENT_EMAIL)
                        .param("name", "John")
                        .param("password", "securePassword123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients/profile"))
                .andExpect(flash().attribute("successMessage", "Updated"));

        verify(clientService).updateClientByEmail(eq(CLIENT_EMAIL), any());
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void updateProfile_ValidationErrors_ShouldReturnForm() throws Exception {
        mockMvc.perform(post("/clients/profile/edit")
                        .param("email", "")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile-edit"));

        verify(clientService, never()).updateClientByEmail(any(), any());
    }

    @Test
    void registerClient_Success_ShouldRedirectToRoot() throws Exception {
        mockMvc.perform(post("/clients/registration")
                        .param("email", "new@test.com")
                        .param("name", "Serhii")
                        .param("password", "password123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(clientService).addClient(any());
    }

    @Test
    void registerClient_WithErrors_ShouldRedirectToRegistration() throws Exception {
        mockMvc.perform(post("/clients/registration")
                        .param("email", "invalid")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/registration"))
                .andExpect(flash().attributeExists("activeTab"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void profileMethods_AsClient_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/clients/profile")).andExpect(status().isForbidden());
    }
}