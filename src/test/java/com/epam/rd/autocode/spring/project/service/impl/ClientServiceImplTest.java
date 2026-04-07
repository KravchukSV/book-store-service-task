package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ClientServiceImplTest {

    @Autowired
    private ClientService clientService;

    @Autowired
    private ClientRepository clientRepository;

    @Test
    void addClient_success() {
        ClientDTO dto = new ClientDTO();
        dto.setEmail("test@mail.com");
        dto.setPassword("1234");

        ClientDTO saved = clientService.addClient(dto);

        assertNotNull(saved);
        assertEquals("test@mail.com", saved.getEmail());
        assertNull(saved.getPassword());

        Client client = clientRepository.findByEmail("test@mail.com").get();
        assertNotEquals("1234", client.getPassword()); // пароль закодований
    }

    @Test
    void getClient_notFound() {
        assertThrows(NotFoundException.class,
                () -> clientService.getClientByEmail("none@mail.com"));
    }
}
