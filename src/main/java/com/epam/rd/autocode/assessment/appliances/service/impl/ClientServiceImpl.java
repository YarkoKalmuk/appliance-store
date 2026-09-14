package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.exception.ClientNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateEmailException;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.OrderStatus;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class ClientServiceImpl implements ClientService {
    
    private final ClientRepository clientRepository;
    private final OrdersRepository ordersRepository;
    private final PasswordEncoder passwordEncoder;
    
    public ClientServiceImpl(ClientRepository clientRepository, OrdersRepository ordersRepository, PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.ordersRepository = ordersRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public Client registerClient(Client client) {
        validateClient(client);
        String email = client.getEmail().trim();
        if (emailExists(email)) {
            throw new DuplicateEmailException(email);
        }
        log.info("Registering client email='{}'", email);
        client.setName(client.getName().trim());
        client.setEmail(email);
        client.setPassword(passwordEncoder.encode(client.getPassword().trim()));
        if (client.getCard() != null) {
            client.setCard(client.getCard().trim());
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

        log.info("Updating client id={}", id);
        if (clientUpdates.getName() != null && !clientUpdates.getName().trim().isEmpty()) {
            client.setName(clientUpdates.getName());
        }
        if (clientUpdates.getEmail() != null && !clientUpdates.getEmail().trim().isEmpty()) {
            String updatedEmail = clientUpdates.getEmail().trim();
            if (!client.getEmail().equals(updatedEmail) && emailExists(updatedEmail)) {
                throw new DuplicateEmailException(updatedEmail);
            }
            client.setEmail(updatedEmail);
        }
        if (clientUpdates.getPassword() != null && !clientUpdates.getPassword().trim().isEmpty()) {
            client.setPassword(passwordEncoder.encode(clientUpdates.getPassword().trim()));
        }
        if (clientUpdates.getCard() != null && !clientUpdates.getCard().trim().isEmpty()) {
            client.setCard(clientUpdates.getCard().trim());
        }
        return clientRepository.save(client);
    }
    
    @Override
    @Transactional
    public void deleteClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ClientNotFoundException(id);
        }
        var clientOrders = ordersRepository.findByClientId(id);
        boolean hasNonDoneOrders = clientOrders.stream()
                .anyMatch(order -> order.getStatus() != OrderStatus.DONE);
        if (hasNonDoneOrders) {
            throw new IllegalStateException("client.has.open.orders");
        }
        clientOrders.stream()
                .filter(order -> order.getStatus() == OrderStatus.DONE)
                .forEach(order -> order.setClient(null));
        ordersRepository.saveAll(clientOrders.stream()
                .filter(order -> order.getStatus() == OrderStatus.DONE)
                .toList());
        log.info("Deleting client id={}", id);
        clientRepository.deleteById(id);
    }

    @Override
    public Optional<Client> getClientByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("validation.required");
        }
        log.debug("Loading client by email='{}'", email.trim());
        return clientRepository.findByEmail(email.trim());
    }

    @Override
    public Optional<Client> authenticateClient(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("validation.required");
        }
        log.debug("Authenticating client email='{}'", email.trim());
        return clientRepository.findByEmail(email.trim())
                .filter(client -> passwordEncoder.matches(password.trim(), client.getPassword()));
    }
    
    @Override
    public boolean emailExists(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("validation.required");
        }
        log.debug("Checking client email existence for '{}'", email.trim());
        return clientRepository.findByEmail(email.trim()).isPresent();
    }
    
    private void validateClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("validation.required");
        }
        if (client.getName() == null || client.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("user.name.is.mandatory");
        }
        if (!client.getName().trim().matches("^[a-zA-Zа-яА-ЯіІїЇєЄ\\s]+$")) {
            throw new IllegalArgumentException("validation.name.letters");
        }
        if (client.getEmail() == null || client.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("user.email.is.blank");
        }
        if (!isValidEmail(client.getEmail())) {
            throw new IllegalArgumentException("user.email.is.correctly");
        }
        if (client.getPassword() == null || client.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("validation.required");
        }
        if (client.getPassword().trim().length() < 8) {
            throw new IllegalArgumentException("user.password.is.correctly");
        }
        if (!client.getPassword().matches(".*[A-Za-zА-Яа-яІіЇїЄє].*")) {
            throw new IllegalArgumentException("validation.password.letter");
        }
        if (client.getCard() != null && !client.getCard().trim().isEmpty()
                && !client.getCard().trim().matches("^[0-9]{13,19}$")) {
            throw new IllegalArgumentException("validation.card.length");
        }
    }
    
    private boolean isValidEmail(String email) {
        return email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }
}
