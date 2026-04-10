package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.conf.SecurityConfig;
import com.epam.rd.autocode.spring.project.dto.CartItemDTO;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.CartItemService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
@Import(SecurityConfig.class)
class CartControllerTest extends AbstractControllerTest{

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    protected MessageSource messageSource;

    private final String USER_EMAIL = "user@test.com";

    @Test
    @WithMockUser(username = USER_EMAIL, roles = "CLIENT")
    void showCart_Authorized_ShouldReturnMavWithItemsAndTotal() throws Exception {
        CartItemDTO item = new CartItemDTO();
        item.setSubtotal(new BigDecimal("100.00"));
        when(cartItemService.getCartItems(USER_EMAIL)).thenReturn(List.of(item));

        mockMvc.perform(get("/cart"))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"))
                .andExpect(model().attribute("cartItems", List.of(item)))
                .andExpect(model().attribute("totalSum", new BigDecimal("100.00")));
    }

    @Test
    @WithMockUser(username = USER_EMAIL, roles = "CLIENT")
    void showCart_EmptyCart_ShouldReturnZeroTotal() throws Exception {
        when(cartItemService.getCartItems(USER_EMAIL)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/cart"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("totalSum", BigDecimal.ZERO));
    }

    @Test
    @WithMockUser(username = USER_EMAIL, roles = "CLIENT")
    void addToCart_WithReferer_ShouldRedirectToReferer() throws Exception {
        String bookName = "Clean Code";
        String referer = "/books/details/Clean-Code";
        when(messageSource.getMessage(eq("message.cart.added"), any(), any(Locale.class)))
                .thenReturn("Added");

        mockMvc.perform(post("/cart/add/{bookName}", bookName)
                        .header("Referer", referer)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(referer))
                .andExpect(flash().attribute("successMessage", "Added"));

        verify(cartItemService).addToCart(USER_EMAIL, bookName);
    }

    @Test
    @WithMockUser(username = USER_EMAIL, roles = "CLIENT")
    void addToCart_NoReferer_ShouldRedirectToBooks() throws Exception {
        mockMvc.perform(post("/cart/add/CleanCode")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));
    }

    @Test
    @WithMockUser(username = USER_EMAIL, roles = "CLIENT")
    void removeFromCart_WithReferer_ShouldRedirectToReferer() throws Exception {
        mockMvc.perform(post("/cart/remove/CleanCode")
                        .header("Referer", "/any-page")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/any-page"));

        verify(cartItemService).removeFromCart(USER_EMAIL, "CleanCode");
    }

    @Test
    @WithMockUser(username = USER_EMAIL, roles = "CLIENT")
    void removeFromCart_NoReferer_ShouldRedirectToCart() throws Exception {
        mockMvc.perform(post("/cart/remove/CleanCode")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));
    }

    @Test
    @WithMockUser(username = USER_EMAIL, roles = "CLIENT")
    void updateCart_ShouldInvokeServiceAndRedirect() throws Exception {
        mockMvc.perform(post("/cart/update")
                        .param("bookName", "CleanCode")
                        .param("quantity", "5")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        verify(cartItemService).updateQuantity(USER_EMAIL, "CleanCode", 5);
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void anyMethod_AsEmployee_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/cart")).andExpect(status().isForbidden());
        mockMvc.perform(post("/cart/add/test").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    void anyMethod_Anonymous_ShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/cart"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void showCart_Anonymous_ShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/cart"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void updateCart_WithReferer_ShouldRedirectToReferer() throws Exception {
        String refererUrl = "/books/details/some-book";

        mockMvc.perform(post("/cart/update")
                        .param("bookName", "TestBook")
                        .param("quantity", "1")
                        .header("Referer", refererUrl)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:" + refererUrl));
    }
}