package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.enums.State;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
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
    @Mock
    private OrderRepository orderRepository;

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
        Pageable pageable = PageRequest.of(0, 10);
        State state = State.ACTIVE;
        Page<Client> clientPage = new PageImpl<>(List.of(client));

        when(clientRepository.findAllByState(any(Pageable.class), eq(state))).thenReturn(clientPage);
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(clientDTO);

        Page<ClientDTO> result = clientService.getAllClients(pageable, state);

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0).getEmail()).isEqualTo(clientDTO.getEmail());
        assertThat(result.getContent().get(0).getPassword()).isNull();

        verify(clientRepository).findAllByState(pageable, state);
     }

    @Test
    void getAllClientsShouldReturnAllClientsWhenStateIsNull() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        State state = null;
        Page<Client> clientPage = new PageImpl<>(List.of(client));

        when(clientRepository.findAll(any(Pageable.class))).thenReturn(clientPage);
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(clientDTO);

        Page<ClientDTO> result = clientService.getAllClients(pageable, state);

        assertThat(result).hasSize(1);
        assertThat(result.getContent().get(0).getEmail()).isEqualTo(clientDTO.getEmail());

        verify(clientRepository).findAll(pageable);
        verify(clientRepository, never()).findAllByState(any(), any());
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

    @Test
    void deleteClientByEmailShouldThrowExceptionWhenClientHasActiveOrders() {
        String email = "busy_user@test.com";
        Client client = new Client();
        client.setEmail(email);

        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));

        when(orderRepository.existsByClientEmailAndStatusIn(eq(email), anyList()))
                .thenReturn(true);

        assertThatThrownBy(() -> clientService.deleteClientByEmail(email))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot delete account with active orders.");

        verify(clientRepository, never()).delete(any());
        verify(orderRepository, never()).findAllByClientEmail(anyString());
    }

    @Test
    void deleteClientByEmail_ShouldSetClientNullInOrdersAndDeleted_WhenOrdersExist() {
        String email = "user@test.com";
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));

        when(orderRepository.existsByClientEmailAndStatusIn(eq(email), anyList())).thenReturn(false);

        Order order1 = new Order();
        order1.setId(101L);
        order1.setClient(client);

        Order order2 = new Order();
        order2.setId(102L);
        order2.setClient(client);

        List<Order> orders = List.of(order1, order2);
        when(orderRepository.findAllByClientEmail(email)).thenReturn(orders);

        clientService.deleteClientByEmail(email);

        assertThat(order1.getClient()).isNull();
        assertThat(order2.getClient()).isNull();

        verify(orderRepository).saveAll(orders);
        verify(clientRepository).delete(client);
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

    // test toggleClientStatusByEmail
    @Test
    void toggleClientStatusByEmailShouldBlockActiveClientWhenNoActiveOrders() {
        // Arrange
        client.setState(State.ACTIVE);
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(orderRepository.existsByClientEmailAndStatusIn(eq(email), anyList())).thenReturn(false);

        clientService.toggleClientStatusByEmail(email);

        assertThat(client.getState()).isEqualTo(State.BLOCKED);
        verify(clientRepository).findByEmail(email);
        verify(orderRepository).existsByClientEmailAndStatusIn(eq(email), anyList());
    }

    @Test
    void toggleClientStatusByEmailShouldThrowExceptionWhenClientHasActiveOrders() {
        client.setState(State.ACTIVE);
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(orderRepository.existsByClientEmailAndStatusIn(eq(email), anyList())).thenReturn(true);

        assertThatThrownBy(() -> clientService.toggleClientStatusByEmail(email))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot block client with active orders!");

        assertThat(client.getState()).isEqualTo(State.ACTIVE); // Стан не змінився
    }

    @Test
    void toggleClientStatusByEmailShouldUnblockBlockedClient() {
        client.setState(State.BLOCKED);
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));

        clientService.toggleClientStatusByEmail(email);

        assertThat(client.getState()).isEqualTo(State.ACTIVE);
        verify(orderRepository, never()).existsByClientEmailAndStatusIn(anyString(), anyList());
    }

    @Test
    void toggleClientStatusByEmailNotFound() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.toggleClientStatusByEmail(email))
                .isInstanceOf(NotFoundException.class);
    }
}