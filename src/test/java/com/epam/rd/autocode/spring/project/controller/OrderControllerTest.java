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
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Locale;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.CoreMatchers.containsString;

@WebMvcTest(OrderController.class)
@Import(SecurityConfig.class)
class OrderControllerTest extends AbstractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;
    @MockBean
    private MessageSource messageSource;
    @MockBean
    private EmployeeService employeeService;

    @Test
    @WithMockUser(username = "worker@test.com", roles = "EMPLOYEE")
    void getAllOrders_ShouldReturnEmployeeOrdersView() throws Exception {
        var orderPage = new PageImpl<>(List.of(new OrderDTO()));

        // Оновлено: тепер очікуємо виклик з двома аргументами (pageable та null status)
        when(orderService.getAllOrders(any(Pageable.class), isNull())).thenReturn(orderPage);
        when(employeeService.getEmployeeByEmail("worker@test.com")).thenReturn(new EmployeeDTO());

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee-orders"))
                .andExpect(model().attributeExists("orderPage", "totalPages", "sort", "user"));

        verify(orderService).getAllOrders(any(Pageable.class), isNull());
    }

    @Test
    @WithMockUser(username = "worker@test.com", roles = "EMPLOYEE")
    void getAllOrders_WithStatus_ShouldReturnFilteredOrdersPage() throws Exception {
        OrderStatus targetStatus = OrderStatus.COMPLETED;
        var orderPage = new PageImpl<>(List.of(new OrderDTO()));

        // Оновлено: сервіс викликається з конкретним статусом
        when(orderService.getAllOrders(any(Pageable.class), eq(targetStatus))).thenReturn(orderPage);
        when(employeeService.getEmployeeByEmail("worker@test.com")).thenReturn(new EmployeeDTO());

        mockMvc.perform(get("/orders")
                        .param("status", targetStatus.name()))
                .andExpect(status().isOk())
                .andExpect(view().name("employee-orders"))
                .andExpect(model().attribute("currentStatus", targetStatus))
                .andExpect(model().attributeExists("orderPage", "sort"));

        verify(orderService).getAllOrders(any(Pageable.class), eq(targetStatus));
    }

    @Test
    @WithMockUser(username = "employee@test.com", roles = "EMPLOYEE")
    void checkout_ShouldRedirectToProfile() throws Exception {
        when(messageSource.getMessage(eq("message.order.success"), any(), any()))
                .thenReturn("Order success");

        mockMvc.perform(post("/orders/checkout")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients/profile"))
                .andExpect(flash().attribute("successMessage", "Order success"));
    }

    @Test
    @WithMockUser(username = "client@test.com", roles = "CLIENT")
    void cancelOrder_AsClient_ShouldRedirect() throws Exception {
        Long orderId = 1L;
        when(messageSource.getMessage(eq("message.order.cancel"), any(), any()))
                .thenReturn("Order cancelled");

        mockMvc.perform(post("/orders/cancel/" + orderId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients/profile"))
                .andExpect(flash().attribute("successMessage", "Order cancelled"));
    }

    @Test
    @WithMockUser(username = "worker@test.com", roles = "EMPLOYEE")
    void performOrder_AsEmployee_ShouldRedirectToEmployeeProfile() throws Exception {
        Long orderId = 1L;
        String successMsg = "Order performed!";
        // Використовуємо locale для точності
        when(messageSource.getMessage(eq("message.order.perform"), any(), any(Locale.class)))
                .thenReturn(successMsg);

        mockMvc.perform(post("/orders/perform/" + orderId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees/profile"))
                .andExpect(flash().attribute("successMessage", successMsg));

        verify(orderService).performOrder("worker@test.com", orderId);
    }

    @Test
    @WithMockUser(username = "client@test.com", roles = "CLIENT")
    void performOrder_AsClient_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(post("/orders/perform/1")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void performOrder_Anonymous_ShouldRedirectToLogin() throws Exception {
        // CSRF потрібен навіть для анонімів у POST, щоб дійти до фільтра авторизації
        mockMvc.perform(post("/orders/perform/1")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("/login")));
    }
}