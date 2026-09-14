package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.exception.DuplicateEmailException;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.OrderStatus;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class ClientServiceImplTest {

    private ClientRepository clientRepository;
    private OrdersRepository ordersRepository;
    private PasswordEncoder passwordEncoder;
    private ClientServiceImpl service;

    private final Map<Long, Client> clientsById = new HashMap<>();
    private final Map<String, Client> clientsByEmail = new HashMap<>();
    private final Map<Long, List<Orders>> ordersByClientId = new HashMap<>();
    private final AtomicLong clientIdSeq = new AtomicLong(1);

    @BeforeEach
    void setUp() {
        clientRepository = proxyClientRepository();
        ordersRepository = proxyOrdersRepository();
        passwordEncoder = new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return "encoded-" + rawPassword;
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return encodedPassword.equals(encode(rawPassword));
            }
        };
        service = new ClientServiceImpl(clientRepository, ordersRepository, passwordEncoder);
    }

    @Test
    void registerClientEncodesPasswordAndSavesClient() {
        Client client = new Client(null, "John Smith", "john@example.com", "Secret123", "1234567890123");

        Client saved = service.registerClient(client);

        assertEquals("John Smith", saved.getName());
        assertEquals("john@example.com", saved.getEmail());
        assertEquals("encoded-Secret123", saved.getPassword());
        assertEquals("1234567890123", saved.getCard());
        assertNotNull(saved.getId());
    }

    @Test
    void registerClientRejectsDuplicateEmail() {
        Client existing = new Client(1L, "John Smith", "john@example.com", "encoded-Secret123", "1234567890123");
        clientsById.put(1L, existing);
        clientsByEmail.put(existing.getEmail(), existing);

        Client client = new Client(null, "John Smith", "john@example.com", "Secret123", "1234567890123");

        assertThrows(DuplicateEmailException.class, () -> service.registerClient(client));
    }

    @Test
    void authenticateClientMatchesEncodedPassword() {
        Client client = new Client(1L, "John Smith", "john@example.com", "encoded-Secret123", "1234567890123");
        clientsById.put(1L, client);
        clientsByEmail.put(client.getEmail(), client);

        assertTrue(service.authenticateClient("john@example.com", "Secret123").isPresent());
    }

    @Test
    void updateClientCanChangeCardWithoutReencodingPassword() {
        Client existing = new Client(1L, "John Smith", "john@example.com", "encoded-Secret123", "1234567890123");
        clientsById.put(1L, existing);
        clientsByEmail.put(existing.getEmail(), existing);

        Client updates = new Client();
        updates.setCard("9876543210987");

        Client updated = service.updateClient(1L, updates);

        assertEquals("9876543210987", updated.getCard());
        assertEquals("encoded-Secret123", updated.getPassword());
    }

    @Test
    void deleteClientBlockedWhenClientHasOpenOrders() {
        Client existing = new Client(1L, "John Smith", "john@example.com", "encoded-Secret123", "1234567890123");
        clientsById.put(1L, existing);
        clientsByEmail.put(existing.getEmail(), existing);

        Orders order = new Orders();
        order.setStatus(OrderStatus.PENDING);
        ordersByClientId.put(1L, List.of(order));

        assertThrows(IllegalStateException.class, () -> service.deleteClient(1L));
    }

    @Test
    void deleteClientAllowsDoneOrders() {
        Client existing = new Client(1L, "John Smith", "john@example.com", "encoded-Secret123", "1234567890123");
        clientsById.put(1L, existing);
        clientsByEmail.put(existing.getEmail(), existing);

        Orders order = new Orders();
        order.setStatus(OrderStatus.DONE);
        order.setClient(existing);
        ordersByClientId.put(1L, new ArrayList<>(List.of(order)));

        service.deleteClient(1L);

        assertFalse(clientsById.containsKey(1L));
        assertNull(order.getClient());
    }

    private ClientRepository proxyClientRepository() {
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            return switch (name) {
                case "findByEmail" -> Optional.ofNullable(clientsByEmail.get(args[0]));
                case "findById" -> Optional.ofNullable(clientsById.get(args[0]));
                case "existsById" -> clientsById.containsKey(args[0]);
                case "findAll" -> new ArrayList<>(clientsById.values());
                case "save" -> {
                    Client client = (Client) args[0];
                    if (client.getId() == null) {
                        client.setId(clientIdSeq.getAndIncrement());
                    }
                    clientsById.put(client.getId(), client);
                    clientsByEmail.put(client.getEmail(), client);
                    yield client;
                }
                case "deleteById" -> {
                    Client removed = clientsById.remove(args[0]);
                    if (removed != null) {
                        clientsByEmail.remove(removed.getEmail());
                    }
                    yield null;
                }
                default -> throw new UnsupportedOperationException("Unsupported method: " + name);
            };
        };
        return (ClientRepository) Proxy.newProxyInstance(
                ClientRepository.class.getClassLoader(),
                new Class<?>[]{ClientRepository.class},
                handler
        );
    }

    private OrdersRepository proxyOrdersRepository() {
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            return switch (name) {
                case "findByClientId" -> ordersByClientId.getOrDefault(args[0], List.of());
                case "findPendingOrders" -> ordersByClientId.values().stream()
                        .flatMap(Collection::stream)
                        .filter(order -> order.getStatus() == OrderStatus.PENDING)
                        .toList();
                case "findPendingOrdersByClient" -> ordersByClientId.getOrDefault(args[0], List.of()).stream()
                        .filter(order -> order.getStatus() == OrderStatus.PENDING)
                        .toList();
                case "saveAll" -> {
                    @SuppressWarnings("unchecked")
                    List<Orders> orders = (List<Orders>) args[0];
                    orders.forEach(order -> {
                        if (order.getClient() != null) {
                            ordersByClientId.computeIfAbsent(order.getClient().getId(), key -> new ArrayList<>()).add(order);
                        }
                    });
                    yield orders;
                }
                default -> throw new UnsupportedOperationException("Unsupported method: " + name);
            };
        };
        return (OrdersRepository) Proxy.newProxyInstance(
                OrdersRepository.class.getClassLoader(),
                new Class<?>[]{OrdersRepository.class},
                handler
        );
    }
}
