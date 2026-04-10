package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.conf.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest extends  AbstractControllerTest{

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginPage_ShouldReturnLoginView() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeDoesNotExist("loginError", "logoutMessage"));
    }

    @Test
    void loginPage_WithErrorParam_ShouldAddErrorAttribute() throws Exception {
        mockMvc.perform(get("/login").param("error", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attribute("loginError", true))
                .andExpect(model().attributeDoesNotExist("logoutMessage"));
    }

    @Test
    void loginPage_WithLogoutParam_ShouldAddLogoutAttribute() throws Exception {
        mockMvc.perform(get("/login").param("logout", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attribute("logoutMessage", true))
                .andExpect(model().attributeDoesNotExist("loginError"));
    }

    @Test
    void loginPage_WithBothParams_ShouldAddBothAttributes() throws Exception {
        mockMvc.perform(get("/login")
                        .param("error", "any")
                        .param("logout", "any"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attribute("loginError", true))
                .andExpect(model().attribute("logoutMessage", true));
    }
}