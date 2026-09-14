package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import java.util.List;
import java.util.Optional;

public interface ClientService {

    Client registerClient(Client client);

    Optional<Client> getClientById(Long id);

    List<Client> getAllClients();

    Client updateClient(Long id, Client clientUpdates);

    void deleteClient(Long id);

    Optional<Client> getClientByEmail(String email);

    Optional<Client> authenticateClient(String email, String password);

    boolean emailExists(String email);
}
