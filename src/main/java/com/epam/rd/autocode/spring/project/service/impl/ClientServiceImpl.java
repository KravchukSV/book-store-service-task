package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.model.enums.State;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<ClientDTO> getAllClients(Pageable pageable, State state) {
        log.debug("Fetching clients with pagination: page={}, size={}, state={}",
                pageable.getPageNumber(), pageable.getPageSize(), state);

        Page<Client> clients;

        if (state != null) {
            clients = clientRepository.findAllByState(pageable, state);
        } else {
            clients = clientRepository.findAll(pageable);
        }

        Page<ClientDTO> dtoList = clients.map(client -> {
            ClientDTO dto = modelMapper.map(client, ClientDTO.class);
            dto.setPassword(null);
            return dto;
        });

        log.info("Successfully retrieved {} clients for state: {}", dtoList.getTotalElements(), state);
        return dtoList;
    }

    @Override
    @Transactional
    public void toggleClientStatusByEmail(String email) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(NotFoundException::new);

        if (client.getState() == State.ACTIVE) {
            boolean hasActiveOrders = orderRepository.existsByClientEmailAndStatusIn(
                    email,
                    List.of(OrderStatus.NEW, OrderStatus.IN_PROGRESS)
            );

            if (hasActiveOrders) {
                throw new IllegalStateException("Cannot block client with active orders!");
            }

            client.setState(State.BLOCKED);
            log.info("Client {} blocked", email);
        } else {
            client.setState(State.ACTIVE);
            log.info("Client {} unblocked", email);
        }
    }

    @Override
    public ClientDTO getClientByEmail(String email) {
        log.debug("Searching for client by email: {}", email);

        ClientDTO clientDTO = modelMapper
                .map(clientRepository.findByEmail(email).orElseThrow(() -> {
                    log.warn("Client with email {} not found", email);
                    return new NotFoundException();
                }), ClientDTO.class);

        clientDTO.setPassword(null);
        return clientDTO;
    }

    @Override
    @Transactional
    public ClientDTO updateClientByEmail(String email, ClientDTO client) {
        log.info("Request to update client with email: {}", email);

        if (!email.equals(client.getEmail())) {
            if (clientRepository.findByEmail(client.getEmail()).isPresent()) {
                log.warn("Update conflict: Email {} already exists", client.getEmail());
                throw new AlreadyExistException();
            }
        }

        return clientRepository.findByEmail(email)
                .map(existingClient -> {
                    Client updateClient = modelMapper.map(client, Client.class);
                    if (client.getPassword() != null) {
                        log.debug("Security: Encoding new password for client {}", email);
                        updateClient.setPassword(passwordEncoder.encode(client.getPassword()));
                    }
                    updateClient.setId(existingClient.getId());

                    Client savedClient = clientRepository.save(updateClient);
                    log.info("Client with email {} successfully updated", email);

                    ClientDTO dto = modelMapper.map(savedClient, ClientDTO.class);
                    dto.setPassword(null);
                    return dto;
                })
                .orElseThrow(() -> {
                    log.error("Update failed: Client with email {} not found", email);
                    return new NotFoundException();
                });
    }

    @Override
    @Transactional
    public void deleteClientByEmail(String email) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(NotFoundException::new);

        if (orderRepository.existsByClientEmailAndStatusIn(email, List.of(OrderStatus.NEW, OrderStatus.IN_PROGRESS))) {
            throw new IllegalStateException("Cannot delete account with active orders.");
        }

        List<Order> orders = orderRepository.findAllByClientEmail(email);
        for (Order order : orders) {
            order.setClient(null);
        }
        orderRepository.saveAll(orders);

        clientRepository.delete(client);
        log.info("Client {} successfully deleted", email);
    }

    @Override
    @Transactional
    public ClientDTO addClient(ClientDTO client) {
        log.info("Registering new client with email: {}", client.getEmail());

        if (clientRepository.findByEmail(client.getEmail()).isPresent()) {
            log.warn("Registration failed: Client with email {} already exists", client.getEmail());
            throw new AlreadyExistException();
        }

        Client clientEntity = modelMapper.map(client, Client.class);
        log.debug("Security: Encoding password for new registration");
        clientEntity.setPassword(passwordEncoder.encode(client.getPassword()));

        Client saved = clientRepository.save(clientEntity);
        log.info("New client saved with ID: {}", saved.getId());

        ClientDTO dto = modelMapper.map(saved, ClientDTO.class);
        dto.setPassword(null);

        return dto;
    }
}
