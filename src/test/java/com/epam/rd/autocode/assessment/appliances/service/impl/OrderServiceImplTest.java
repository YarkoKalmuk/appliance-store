package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.exception.EmployeeNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.OrderNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrdersRepository ordersRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    private OrderServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new OrderServiceImpl(ordersRepository, employeeRepository, new ModelMapper());
    }

    @Test
    void createOrderAppliesDefaults() {
        Client client = new Client();
        client.setId(1L);
        OrderRow row = new OrderRow();
        row.setAmount(BigDecimal.valueOf(50));
        Orders order = new Orders();
        order.setClient(client);
        order.setOrderRowSet(Set.of(row));
        when(ordersRepository.save(any(Orders.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Orders created = service.createOrder(order);

        assertEquals(OrderStatus.PENDING, created.getStatus());
        assertFalse(created.getApproved());
        assertNotNull(created.getCreatedAt());
    }

    @Test
    void updateOrderStatusMarksCancelledOrderUnapproved() {
        Orders order = new Orders();
        order.setApproved(true);
        order.setEmployee(new Employee());
        when(ordersRepository.findById(1L)).thenReturn(Optional.of(order));
        when(ordersRepository.save(any(Orders.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Orders updated = service.updateOrderStatus(1L, OrderStatus.CANCELLED);

        assertEquals(OrderStatus.CANCELLED, updated.getStatus());
        assertFalse(updated.getApproved());
        assertNull(updated.getEmployee());
    }

    @Test
    void approveOrderRequiresExistingEmployee() {
        Orders order = new Orders();
        when(ordersRepository.findById(1L)).thenReturn(Optional.of(order));
        when(employeeRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> service.approveOrder(1L, 2L));
    }

    @Test
    void calculateOrderTotalReturnsOrderAmount() {
        Orders order = new Orders();
        OrderRow row = new OrderRow();
        row.setAmount(BigDecimal.valueOf(25));
        order.setOrderRowSet(Set.of(row));
        when(ordersRepository.findById(1L)).thenReturn(Optional.of(order));

        assertEquals(BigDecimal.valueOf(25), service.calculateOrderTotal(1L));
    }

    @Test
    void deleteOrderRejectsMissingOrder() {
        when(ordersRepository.existsById(1L)).thenReturn(false);

        assertThrows(OrderNotFoundException.class, () -> service.deleteOrder(1L));
    }
}
