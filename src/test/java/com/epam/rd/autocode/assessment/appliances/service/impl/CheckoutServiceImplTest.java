package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.CartItemDTO;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CheckoutServiceImplTest {

    private final Map<Long, Appliance> appliancesById = new HashMap<>();
    private final Map<Long, CartItemDTO> cart = new LinkedHashMap<>();
    private final List<Orders> createdOrders = new ArrayList<>();
    private final Client client = new Client();

    private CartService cartService;
    private ClientService clientService;
    private OrderService orderService;
    private ApplianceRepository applianceRepository;
    private CheckoutServiceImpl service;

    @BeforeEach
    void setUp() {
        client.setId(1L);
        client.setCard("1234567890123");
        client.setEmail("john@example.com");
        client.setName("John Smith");

        cartService = new CartService() {
            @Override public void addItemToCart(Long applianceId, Long quantity) { throw new UnsupportedOperationException(); }
            @Override public void removeItemFromCart(Long applianceId) { throw new UnsupportedOperationException(); }
            @Override public void updateItemQuantity(Long applianceId, Long quantity) { throw new UnsupportedOperationException(); }
            @Override public Map<Long, CartItemDTO> getCartItems() { return cart; }
            @Override public BigDecimal getCartTotal() { return BigDecimal.ZERO; }
            @Override public Long getTotalItemCount() { return cart.values().stream().map(CartItemDTO::getQuantity).reduce(0L, Long::sum); }
            @Override public void clearCart() { cart.clear(); }
            @Override public boolean isItemInCart(Long applianceId) { return cart.containsKey(applianceId); }
            @Override public Optional<CartItemDTO> getCartItem(Long applianceId) { return Optional.ofNullable(cart.get(applianceId)); }
        };

        clientService = new ClientService() {
            @Override public Client registerClient(Client client) { throw new UnsupportedOperationException(); }
            @Override public Optional<Client> getClientById(Long id) { return Optional.ofNullable(id.equals(client.getId()) ? client : null); }
            @Override public List<Client> getAllClients() { return List.of(client); }
            @Override public Client updateClient(Long id, Client clientUpdates) { throw new UnsupportedOperationException(); }
            @Override public void deleteClient(Long id) { throw new UnsupportedOperationException(); }
            @Override public Optional<Client> getClientByEmail(String email) { return Optional.ofNullable(client.getEmail().equals(email) ? client : null); }
            @Override public Optional<Client> authenticateClient(String email, String password) { throw new UnsupportedOperationException(); }
            @Override public boolean emailExists(String email) { return client.getEmail().equals(email); }
        };

        orderService = new OrderService() {
            @Override public Orders createOrder(Orders order) { createdOrders.add(order); return order; }
            @Override public Optional<Orders> getOrderById(Long id) { return Optional.empty(); }
            @Override public List<Orders> getAllOrders() { return List.of(); }
            @Override public List<Orders> getOrdersByClientId(Long clientId) { return List.of(); }
            @Override public List<Orders> getPendingOrders() { return List.of(); }
            @Override public List<Orders> getPendingOrdersByClient(Long clientId) { return List.of(); }
            @Override public Orders approveOrder(Long orderId, Long employeeId) { throw new UnsupportedOperationException(); }
            @Override public Orders updateOrderStatus(Long orderId, OrderStatus status) { throw new UnsupportedOperationException(); }
            @Override public Orders updateOrder(Long id, Orders orderUpdates) { throw new UnsupportedOperationException(); }
            @Override public void deleteOrder(Long id) { throw new UnsupportedOperationException(); }
            @Override public BigDecimal calculateOrderTotal(Long orderId) { return BigDecimal.ZERO; }
        };

        applianceRepository = proxyApplianceRepository();
        service = new CheckoutServiceImpl(cartService, clientService, orderService, applianceRepository);
        cart.clear();
        appliancesById.clear();
        createdOrders.clear();
    }

    @Test
    void placeOrderCreatesOrderAndClearsCart() {
        CartItemDTO item = new CartItemDTO(10L, "Vacuum", 2L, BigDecimal.valueOf(100), "Nice");
        cart.put(10L, item);
        Appliance appliance = new Appliance();
        appliance.setId(10L);
        appliance.setPrice(BigDecimal.valueOf(100));
        appliancesById.put(10L, appliance);

        Orders created = service.placeOrder("john@example.com");

        assertEquals(1, createdOrders.size());
        assertEquals(1, created.getOrderRowSet().size());
        assertEquals(OrderStatus.PENDING, created.getStatus());
        assertTrue(cart.isEmpty());
    }

    @Test
    void placeOrderRejectsEmptyCart() {
        assertThrows(IllegalStateException.class, () -> service.placeOrder("john@example.com"));
    }

    @Test
    void placeOrderRejectsMissingEmail() {
        assertThrows(IllegalArgumentException.class, () -> service.placeOrder(" "));
    }

    private ApplianceRepository proxyApplianceRepository() {
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            return switch (name) {
                case "findById" -> Optional.ofNullable(appliancesById.get(args[0]));
                case "save" -> {
                    Appliance appliance = (Appliance) args[0];
                    appliancesById.put(appliance.getId(), appliance);
                    yield appliance;
                }
                default -> throw new UnsupportedOperationException("Unsupported method: " + name);
            };
        };
        return (ApplianceRepository) Proxy.newProxyInstance(
                ApplianceRepository.class.getClassLoader(),
                new Class<?>[]{ApplianceRepository.class},
                handler
        );
    }
}
