package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RegistrationController.class)
@AutoConfigureMockMvc(addFilters = false)
class RegistrationControllerTest extends AbstractControllerTest{

    @Autowired
    private MockMvc mockMvc;

    @Test
    void showRegistrationPage_ShouldAddAttributesAndReturnView() throws Exception {
        mockMvc.perform(get("/registration"))
                .andExpect(status().isOk())
                .andExpect(view().name("registration"))
                .andExpect(model().attributeExists("client"))
                .andExpect(model().attributeExists("employee"))
                .andExpect(model().attribute("client", org.hamcrest.Matchers.instanceOf(ClientDTO.class)))
                .andExpect(model().attribute("employee", org.hamcrest.Matchers.instanceOf(EmployeeDTO.class)));
    }

    @Test
    void showRegistrationPage_WhenAttributesAlreadyPresent_ShouldNotOverwrite() throws Exception {
        ClientDTO existingClient = new ClientDTO();
        existingClient.setEmail("existing@test.com");

        mockMvc.perform(get("/registration")
                        .flashAttr("client", existingClient))
                .andExpect(status().isOk())
                .andExpect(model().attribute("client", existingClient))
                .andExpect(model().attributeExists("employee"));
    }

    @Test
    void showRegistrationPage_WhenAttributesAlreadyExist_ShouldNotOverwriteThem() throws Exception {
        ClientDTO existingClient = new ClientDTO();
        existingClient.setEmail("test@example.com");

        EmployeeDTO existingEmployee = new EmployeeDTO();
        existingEmployee.setName("Employee");

        mockMvc.perform(get("/registration")
                        .flashAttr("client", existingClient)
                        .flashAttr("employee", existingEmployee))
                .andExpect(status().isOk())
                .andExpect(model().attribute("client", existingClient))
                .andExpect(model().attribute("employee", existingEmployee))
                .andExpect(model().attribute("client", org.hamcrest.Matchers.hasProperty("email", org.hamcrest.Matchers.is("test@example.com"))));
    }
}