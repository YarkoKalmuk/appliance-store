package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.exception.DuplicateEmailException;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private OrdersRepository ordersRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private ClientServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ClientServiceImpl(clientRepository, ordersRepository, passwordEncoder);
    }

    @Test
    void registerClientEncodesPasswordAndSavesClient() {
        Client client = new Client(null, "John Smith", "john@example.com", "Secret123", "1234567890123");
        when(clientRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Secret123")).thenReturn("encoded");
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client saved = service.registerClient(client);

        assertEquals("John Smith", saved.getName());
        assertEquals("john@example.com", saved.getEmail());
        assertEquals("encoded", saved.getPassword());
        assertEquals("1234567890123", saved.getCard());
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void registerClientRejectsDuplicateEmail() {
        Client client = new Client(null, "John Smith", "john@example.com", "Secret123", "1234567890123");
        when(clientRepository.findByEmail("john@example.com")).thenReturn(Optional.of(new Client()));

        assertThrows(DuplicateEmailException.class, () -> service.registerClient(client));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void authenticateClientMatchesEncodedPassword() {
        Client client = new Client();
        client.setPassword("encoded");
        when(clientRepository.findByEmail("john@example.com")).thenReturn(Optional.of(client));
        when(passwordEncoder.matches("Secret123", "encoded")).thenReturn(true);

        assertTrue(service.authenticateClient("john@example.com", "Secret123").isPresent());
    }

    @Test
    void updateClientCanChangeCardWithoutReencodingPassword() {
        Client existing = new Client(1L, "John Smith", "john@example.com", "encoded", "1234567890123");
        Client updates = new Client();
        updates.setCard("9876543210987");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client updated = service.updateClient(1L, updates);

        assertEquals("9876543210987", updated.getCard());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void deleteClientBlockedWhenClientHasOrders() {
        when(clientRepository.existsById(1L)).thenReturn(true);
        when(ordersRepository.findByClientId(1L)).thenReturn(java.util.List.of(new com.epam.rd.autocode.assessment.appliances.model.Orders()));

        assertThrows(IllegalStateException.class, () -> service.deleteClient(1L));
        verify(clientRepository, never()).deleteById(anyLong());
    }
}
