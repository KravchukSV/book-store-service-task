package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
    public List<ClientDTO> getAllClients() {

        List<ClientDTO> dtoList = clientRepository.findAll()
                .stream().map(client -> modelMapper.map(client, ClientDTO.class))
                .toList();

        dtoList.forEach(dto -> dto.setPassword(null));

        return dtoList;
    }

    @Override
    public ClientDTO getClientByEmail(String email) {

        ClientDTO clientDTO = modelMapper
                .map(clientRepository.findByEmail(email).orElseThrow(NotFoundException::new), ClientDTO.class);

        clientDTO.setPassword(null);
        return clientDTO;
    }

    @Override
    @Transactional
    public ClientDTO updateClientByEmail(String email, ClientDTO client) {
        if (!email.equals(client.getEmail())) {
            if (clientRepository.findByEmail(client.getEmail()).isPresent()) {
                throw new AlreadyExistException();
            }
        }
        return clientRepository.findByEmail(email)
                .map(existingClient -> {

                    Client updateClient = modelMapper.map(client, Client.class);
                    if (client.getPassword() != null) {
                        updateClient.setPassword(passwordEncoder.encode(client.getPassword()));
                    }
                    updateClient.setId(existingClient.getId());

                    ClientDTO dto =  modelMapper.map(clientRepository.save(updateClient), ClientDTO.class);
                    dto.setPassword(null);
                    return dto;
                })
                .orElseThrow(NotFoundException::new);
    }

    @Override
    @Transactional
    public void deleteClientByEmail(String email) {
        Optional<Client> clientOptional = clientRepository.findByEmail(email);
        clientOptional.orElseThrow(NotFoundException::new);
        clientRepository.delete(clientOptional.get());
    }

    @Override
    @Transactional
    public ClientDTO addClient(ClientDTO client) {
        if (clientRepository.findByEmail(client.getEmail()).isPresent()) {
            throw new AlreadyExistException();
        }

        Client clientEntity = (modelMapper.map(client, Client.class));
        clientEntity.setPassword(passwordEncoder.encode(client.getPassword()));

        return modelMapper.map(clientRepository.save(clientEntity), ClientDTO.class);
    }
}
