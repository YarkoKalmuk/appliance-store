package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ClientServiceImpl implements ClientService {
    
    private final ClientRepository clientRepository;
    
    public ClientServiceImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }
    
    @Override
    public Client registerClient(Client client) {
        return clientRepository.save(client);
    }
    
    @Override
    public Optional<Client> getClientById(Long id) {
        return clientRepository.findById(id);
    }
    
    @Override
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }
    
    @Override
    public Client updateClient(Long id, Client clientUpdates) {
        return clientRepository.findById(id)
                .map(client -> {
                    if (clientUpdates.getName() != null) {
                        client.setName(clientUpdates.getName());
                    }
                    if (clientUpdates.getEmail() != null) {
                        client.setEmail(clientUpdates.getEmail());
                    }
                    if (clientUpdates.getPassword() != null) {
                        client.setPassword(clientUpdates.getPassword());
                    }
                    if (clientUpdates.getCard() != null) {
                        client.setCard(clientUpdates.getCard());
                    }
                    return clientRepository.save(client);
                })
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + id));
    }
    
    @Override
    public void deleteClient(Long id) {
        clientRepository.deleteById(id);
    }
    
    @Override
    public Optional<Client> authenticateClient(String email, String password) {
        return clientRepository.findByEmailAndPassword(email, password);
    }
    
    @Override
    public boolean emailExists(String email) {
        return clientRepository.findByEmail(email).isPresent();
    }
}
