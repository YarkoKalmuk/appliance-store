package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.CartItemDTO;
import com.epam.rd.autocode.assessment.appliances.exception.ProductNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.CheckoutService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
public class CheckoutServiceImpl implements CheckoutService {

    private final CartService cartService;
    private final ClientService clientService;
    private final OrderService orderService;
    private final ApplianceRepository applianceRepository;

    public CheckoutServiceImpl(
            CartService cartService,
            ClientService clientService,
            OrderService orderService,
            ApplianceRepository applianceRepository
    ) {
        this.cartService = cartService;
        this.clientService = clientService;
        this.orderService = orderService;
        this.applianceRepository = applianceRepository;
    }

    @Override
    @Transactional
    public Orders placeOrder(String customerEmail) {
        if (customerEmail == null || customerEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("validation.required");
        }

        Map<Long, CartItemDTO> cartItems = cartService.getCartItems();
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalStateException("checkout.cart.empty");
        }

        log.info("Placing order for customer='{}' with {} cart items", customerEmail.trim(), cartItems.size());
        Client client = clientService.getClientByEmail(customerEmail.trim())
                .orElseGet(() -> {
                    log.warn("Client '{}' missing during checkout, creating fallback profile", customerEmail.trim());
                    Client fallbackClient = new Client();
                    fallbackClient.setName("Store Customer");
                    fallbackClient.setEmail(customerEmail.trim());
                    fallbackClient.setPassword("Client12345");
                    return clientService.registerClient(fallbackClient);
                });

        if (client.getCard() == null || client.getCard().trim().isEmpty()) {
            throw new IllegalStateException("checkout.card.required");
        }

        Set<OrderRow> orderRows = new LinkedHashSet<>();
        for (CartItemDTO item : cartItems.values()) {
            if (item == null || item.getApplianceId() == null) {
                throw new IllegalArgumentException("validation.required");
            }

            Appliance appliance = applianceRepository.findById(item.getApplianceId())
                    .orElseThrow(() -> new ProductNotFoundException(item.getApplianceId()));

            BigDecimal price = item.getPrice() != null ? item.getPrice() : appliance.getPrice();
            BigDecimal lineAmount = price.multiply(BigDecimal.valueOf(item.getQuantity()));
            OrderRow orderRow = new OrderRow();
            orderRow.setAppliance(appliance);
            orderRow.setNumber(item.getQuantity());
            orderRow.setAmount(lineAmount);
            orderRows.add(orderRow);
        }

        Orders order = new Orders();
        order.setClient(client);
        order.setOrderRowSet(orderRows);
        order.setApproved(false);

        Orders savedOrder = orderService.createOrder(order);
        cartService.clearCart();
        log.info("Checkout completed for customer='{}' orderId={}", customerEmail.trim(), savedOrder.getId());
        return savedOrder;
    }
}
