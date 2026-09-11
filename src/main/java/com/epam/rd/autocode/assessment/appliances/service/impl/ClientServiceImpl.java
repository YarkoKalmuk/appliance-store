package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.exception.ClientNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateEmailException;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ClientServiceImpl implements ClientService {
    
    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;
    
    public ClientServiceImpl(ClientRepository clientRepository, ModelMapper modelMapper) {
        this.clientRepository = clientRepository;
        this.modelMapper = modelMapper;
    }
    
    @Override
    public Client registerClient(Client client) {
        validateClient(client);
        if (emailExists(client.getEmail())) {
            throw new DuplicateEmailException(client.getEmail());
        }
        return clientRepository.save(client);
    }
    
    @Override
    public Optional<Client> getClientById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Client ID must be valid");
        }
        return clientRepository.findById(id);
    }
    
    @Override
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }
    
    @Override
    public Client updateClient(Long id, Client clientUpdates) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id));
        
        if (clientUpdates.getName() != null && !clientUpdates.getName().trim().isEmpty()) {
            client.setName(clientUpdates.getName());
        }
        if (clientUpdates.getEmail() != null && !clientUpdates.getEmail().trim().isEmpty()) {
            if (!client.getEmail().equals(clientUpdates.getEmail()) && emailExists(clientUpdates.getEmail())) {
                throw new DuplicateEmailException(clientUpdates.getEmail());
            }
            client.setEmail(clientUpdates.getEmail());
        }
        if (clientUpdates.getPassword() != null && !clientUpdates.getPassword().trim().isEmpty()) {
            client.setPassword(clientUpdates.getPassword());
        }
        if (clientUpdates.getCard() != null && !clientUpdates.getCard().trim().isEmpty()) {
            client.setCard(clientUpdates.getCard());
        }
        return clientRepository.save(client);
    }
    
    @Override
    public void deleteClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ClientNotFoundException(id);
        }
        clientRepository.deleteById(id);
    }
    
    @Override
    public Optional<Client> authenticateClient(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Email and password cannot be empty");
        }
        return clientRepository.findByEmailAndPassword(email, password);
    }
    
    @Override
    public boolean emailExists(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        return clientRepository.findByEmail(email).isPresent();
    }
    
    private void validateClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null");
        }
        if (client.getName() == null || client.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Client name cannot be empty");
        }
        if (client.getEmail() == null || client.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Client email cannot be empty");
        }
        if (!isValidEmail(client.getEmail())) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if (client.getPassword() == null || client.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Client password cannot be empty");
        }
    }
    
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}
