package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.CartItemDTO;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceImplTest {

    @Mock
    private CartService cartService;

    @Mock
    private ClientService clientService;

    @Mock
    private OrderService orderService;

    @Mock
    private ApplianceRepository applianceRepository;

    private CheckoutServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CheckoutServiceImpl(cartService, clientService, orderService, applianceRepository);
    }

    @Test
    void placeOrderCreatesOrderAndClearsCart() {
        CartItemDTO item = new CartItemDTO(10L, "Vacuum", 2L, BigDecimal.valueOf(100), "Nice");
        Map<Long, CartItemDTO> cart = new LinkedHashMap<>();
        cart.put(10L, item);

        Client client = new Client();
        client.setId(1L);
        client.setCard("1234567890123");
        client.setEmail("john@example.com");
        Appliance appliance = new Appliance();
        appliance.setId(10L);
        appliance.setPrice(BigDecimal.valueOf(100));

        when(cartService.getCartItems()).thenReturn(cart);
        when(clientService.getClientByEmail("john@example.com")).thenReturn(Optional.of(client));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(appliance));
        when(orderService.createOrder(any(Orders.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Orders created = service.placeOrder("john@example.com");

        ArgumentCaptor<Orders> captor = ArgumentCaptor.forClass(Orders.class);
        verify(orderService).createOrder(captor.capture());
        assertEquals(1, captor.getValue().getOrderRowSet().size());
        assertEquals(OrderStatus.PENDING, created.getStatus());
        verify(cartService).clearCart();
    }

    @Test
    void placeOrderRejectsEmptyCart() {
        when(cartService.getCartItems()).thenReturn(Map.of());

        assertThrows(IllegalStateException.class, () -> service.placeOrder("john@example.com"));
    }

    @Test
    void placeOrderRejectsMissingEmail() {
        assertThrows(IllegalArgumentException.class, () -> service.placeOrder(" "));
    }
}
