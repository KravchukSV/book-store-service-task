package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    public ClientServiceImpl(ClientRepository clientRepository, ModelMapper modelMapper, PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<ClientDTO> getAllClients(Pageable pageable) {
        log.debug("Fetching clients with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());

        List<ClientDTO> dtoList = clientRepository.findAll(pageable)
                .stream().map(client -> modelMapper.map(client, ClientDTO.class))
                .toList();

        dtoList.forEach(dto -> dto.setPassword(null));

        log.info("Successfully retrieved {} clients", dtoList.size());
        return dtoList;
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
        log.info("Attempting to delete client: {}", email);

        Optional<Client> clientOptional = clientRepository.findByEmail(email);
        Client client = clientOptional.orElseThrow(() -> {
            log.warn("Deletion failed: Client {} not found", email);
            return new NotFoundException();
        });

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
