package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.conf.SecurityConfig;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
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

@WebMvcTest(EmployeeController.class)
@Import(SecurityConfig.class)
class EmployeeControllerTest extends AbstractControllerTest{

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;
    @MockBean
    private OrderService orderService;
    @MockBean
    private MessageSource messageSource;


    private final String EMPLOYEE_EMAIL = "emp@test.com";

    @Test
    @WithMockUser(username = EMPLOYEE_EMAIL, roles = "EMPLOYEE")
    void showProfile_ShouldReturnProfileView() throws Exception {
        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setStatus(OrderStatus.COMPLETED);

        var page = new PageImpl<>(List.of(orderDTO), PageRequest.of(0, 10), 1);

        when(orderService.getOrdersByEmployee(eq(EMPLOYEE_EMAIL), any(), any())).thenReturn(page);
        when(employeeService.getEmployeeByEmail(EMPLOYEE_EMAIL)).thenReturn(new EmployeeDTO());

        mockMvc.perform(get("/employees/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attributeExists("user", "orderPage"));
    }

    @Test
    @WithMockUser(username = EMPLOYEE_EMAIL, roles = "EMPLOYEE")
    void showEditForm_ShouldReturnEditView() throws Exception {
        when(employeeService.getEmployeeByEmail(EMPLOYEE_EMAIL)).thenReturn(new EmployeeDTO());

        mockMvc.perform(get("/employees/profile/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile-edit"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    @WithMockUser(username = EMPLOYEE_EMAIL, roles = "EMPLOYEE")
    void updateProfile_Success_ShouldRedirect() throws Exception {
        when(messageSource.getMessage(any(), any(), any())).thenReturn("Updated");

        mockMvc.perform(post("/employees/profile/edit")
                        .param("email", EMPLOYEE_EMAIL)
                        .param("name", "John")
                        .param("phone", "0123456789")
                        .param("password", "securePass123")
                        .param("birthDate", "1995-05-15")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees/profile"))
                .andExpect(flash().attribute("successMessage", "Updated"));

        verify(employeeService).updateEmployeeByEmail(eq(EMPLOYEE_EMAIL), any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateProfile_ValidationErrors_ShouldReturnForm() throws Exception {
        mockMvc.perform(post("/employees/profile/edit")
                        .param("email", "")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile-edit"));

        verify(employeeService, never()).updateEmployeeByEmail(any(), any());
    }

    @Test
    @WithMockUser(username = EMPLOYEE_EMAIL, roles = "EMPLOYEE")
    void confirmOrder_ShouldRedirectToOrders() throws Exception {
        when(messageSource.getMessage(any(), any(), any())).thenReturn("Confirmed");

        mockMvc.perform(post("/employees/orders/confirm/1")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attribute("successMessage", "Confirmed"));

        verify(orderService).assignOrderToEmployee(1L, EMPLOYEE_EMAIL);
    }

    @Test
    void registerEmployee_Success_ShouldRedirectToRoot() throws Exception {
        mockMvc.perform(post("/employees/registration")
                        .param("email", "new@test.com")
                        .param("name", "Serhii")
                        .param("password", "password123")
                        .param("phone", "+380991234567")
                        .param("birthDate", "2000-01-01")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(employeeService).addEmployee(any());
    }

    @Test
    void registerEmployee_WithErrors_ShouldRedirectToRegistration() throws Exception {
        mockMvc.perform(post("/employees/registration")
                        .param("email", "invalid")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/registration"))
                .andExpect(flash().attributeExists("activeTab"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void profileMethods_AsClient_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/employees/profile")).andExpect(status().isForbidden());
    }
}