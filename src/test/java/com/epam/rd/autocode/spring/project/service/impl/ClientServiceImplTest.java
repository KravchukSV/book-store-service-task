package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ClientServiceImpl clientService;

    private final String email = "user@test.com";
    private Client client;
    private ClientDTO clientDTO;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setId(1L);
        client.setEmail(email);
        client.setPassword("encoded_pass");

        clientDTO = new ClientDTO();
        clientDTO.setEmail(email);
        clientDTO.setPassword("raw_pass");
    }

    //test getAllClients
    @Test
    void getAllClients() {
        Page<Client> page = new PageImpl<>(List.of(client));
        when(clientRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(any(), eq(ClientDTO.class))).thenReturn(clientDTO);

        List<ClientDTO> result = clientService.getAllClients(PageRequest.of(0, 10));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPassword()).isNull();
     }

    //test getClientByEmail
    @Test
    void getClientByEmailSuccess() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(modelMapper.map(any(), eq(ClientDTO.class))).thenReturn(clientDTO);

        ClientDTO result = clientService.getClientByEmail(email);

        assertThat(result).isEqualTo(clientDTO);
        assertThat(result.getPassword()).isNull();
        verify(clientRepository).findByEmail(email);
    }
    @Test
    void getClientByEmailNotFound() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.getClientByEmail(email))
                .isInstanceOf(NotFoundException.class);
        verify(clientRepository).findByEmail(anyString());
    }


    //test updateClientByEmail
    @Test
    void updateClientByEmailUpdatePasswordSuccess() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(modelMapper.map(any(), eq(Client.class))).thenReturn(client);
        when(passwordEncoder.encode(anyString())).thenReturn("new_encoded_pass");
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(modelMapper.map(any(), eq(ClientDTO.class))).thenReturn(clientDTO);

        ClientDTO result = clientService.updateClientByEmail(email, clientDTO);

        verify(passwordEncoder).encode("raw_pass");
        verify(clientRepository).save(any());
        assertThat(result.getPassword()).isNull();
    }

    @Test
    void updateClientByEmailPasswordNullSuccess() {
        clientDTO.setPassword(null);

        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(modelMapper.map(any(), eq(Client.class))).thenReturn(client);
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(modelMapper.map(any(), eq(ClientDTO.class))).thenReturn(clientDTO);

        ClientDTO result = clientService.updateClientByEmail(email, clientDTO);

        verify(clientRepository).save(any());
        assertThat(result.getPassword()).isNull();
    }

    @Test
    void updateClientByEmailAlreadyExistException() {
        String oldEmail = "old@test.com";
        String newEmail = "busy@test.com";

        ClientDTO updateDto = new ClientDTO();
        updateDto.setEmail(newEmail);

        when(clientRepository.findByEmail(newEmail)).thenReturn(Optional.of(new Client()));

        assertThatThrownBy(() -> clientService.updateClientByEmail(oldEmail, updateDto))
                .isInstanceOf(AlreadyExistException.class);

        verify(clientRepository, never()).save(any());
    }

    @Test
    void updateClientByEmailEmailChangedAndAvailable() {
        String oldEmail = "old@test.com";
        String newEmail = "new_and_free@test.com";
        clientDTO.setEmail(newEmail);

        when(clientRepository.findByEmail(newEmail)).thenReturn(Optional.empty());
        when(clientRepository.findByEmail(oldEmail)).thenReturn(Optional.of(client));
        when(modelMapper.map(any(), eq(Client.class))).thenReturn(client);
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(modelMapper.map(any(), eq(ClientDTO.class))).thenReturn(clientDTO);

        ClientDTO result = clientService.updateClientByEmail(oldEmail, clientDTO);

        assertThat(result).isNotNull();
        verify(clientRepository).findByEmail(newEmail);
        verify(clientRepository).save(any());
    }

    @Test
    void updateClientNotFound() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.updateClientByEmail(email, clientDTO))
                .isInstanceOf(NotFoundException.class);

        verify(clientRepository, never()).save(any());
    }

    //test deleteClientByEmail
    @Test
    void deleteClientByEmailSuccess() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));

        clientService.deleteClientByEmail(email);

        verify(clientRepository).delete(client);
        verify(clientRepository, times(1)).delete(any());
    }

    @Test
    void deleteClientByEmailNotFound() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.deleteClientByEmail(email))
                .isInstanceOf(NotFoundException.class);

        verify(clientRepository, never()).delete(any());
    }

    //test addClient
    @Test
    void addClientSuccess() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(modelMapper.map(any(), eq(Client.class))).thenReturn(client);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded_pass");
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(modelMapper.map(any(), eq(ClientDTO.class))).thenReturn(clientDTO);

        ClientDTO result = clientService.addClient(clientDTO);

        assertThat(result).isNotNull();
        assertThat(result.getPassword()).isNull();
        verify(passwordEncoder).encode(anyString());
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void addClientAlreadyExistException() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));

        assertThatThrownBy(() -> clientService.addClient(clientDTO))
                .isInstanceOf(AlreadyExistException.class);

        verify(passwordEncoder, never()).encode(anyString());
        verify(clientRepository, never()).save(any());
    }
}