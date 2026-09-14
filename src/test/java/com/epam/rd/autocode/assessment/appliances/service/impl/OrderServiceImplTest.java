package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.exception.EmployeeNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.OrderNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceImplTest {

    private final Map<Long, Orders> ordersById = new HashMap<>();
    private final Map<Long, Employee> employeesById = new HashMap<>();
    private OrdersRepository ordersRepository;
    private EmployeeRepository employeeRepository;
    private OrderServiceImpl service;

    @BeforeEach
    void setUp() {
        ordersRepository = proxyOrdersRepository();
        employeeRepository = proxyEmployeeRepository();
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

        Orders created = service.createOrder(order);

        assertEquals(OrderStatus.PENDING, created.getStatus());
        assertFalse(created.getApproved());
        assertNotNull(created.getCreatedAt());
        assertNotNull(created.getId());
    }

    @Test
    void updateOrderStatusMarksCancelledOrderUnapproved() {
        Orders order = new Orders();
        order.setId(1L);
        order.setApproved(true);
        order.setEmployee(new Employee());
        ordersById.put(1L, order);

        Orders updated = service.updateOrderStatus(1L, OrderStatus.CANCELLED);

        assertEquals(OrderStatus.CANCELLED, updated.getStatus());
        assertFalse(updated.getApproved());
        assertNull(updated.getEmployee());
    }

    @Test
    void approveOrderRequiresExistingEmployee() {
        Orders order = new Orders();
        order.setId(1L);
        ordersById.put(1L, order);

        assertThrows(EmployeeNotFoundException.class, () -> service.approveOrder(1L, 2L));
    }

    @Test
    void calculateOrderTotalReturnsOrderAmount() {
        Orders order = new Orders();
        OrderRow row = new OrderRow();
        row.setAmount(BigDecimal.valueOf(25));
        order.setOrderRowSet(Set.of(row));
        ordersById.put(1L, order);

        assertEquals(BigDecimal.valueOf(25), service.calculateOrderTotal(1L));
    }

    @Test
    void deleteOrderRejectsMissingOrder() {
        assertThrows(OrderNotFoundException.class, () -> service.deleteOrder(1L));
    }

    @Test
    void deleteOrderAllowsCompletedOrders() {
        Orders order = new Orders();
        order.setId(1L);
        order.setStatus(OrderStatus.DONE);
        ordersById.put(1L, order);

        service.deleteOrder(1L);

        assertFalse(ordersById.containsKey(1L));
    }

    @Test
    void deleteOrderRejectsIncompleteOrders() {
        Orders order = new Orders();
        order.setId(1L);
        order.setStatus(OrderStatus.PENDING);
        ordersById.put(1L, order);

        assertThrows(IllegalStateException.class, () -> service.deleteOrder(1L));
        assertTrue(ordersById.containsKey(1L));
    }

    private OrdersRepository proxyOrdersRepository() {
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            return switch (name) {
                case "save" -> {
                    Orders order = (Orders) args[0];
                    if (order.getId() == null) {
                        order.setId((long) (ordersById.size() + 1));
                    }
                    ordersById.put(order.getId(), order);
                    yield order;
                }
                case "findById" -> Optional.ofNullable(ordersById.get(args[0]));
                case "existsById" -> ordersById.containsKey(args[0]);
                case "findAll" -> new ArrayList<>(ordersById.values());
                case "findByClientId" -> ordersById.values().stream()
                        .filter(order -> order.getClient() != null && Objects.equals(order.getClient().getId(), args[0]))
                        .toList();
                case "findByEmployeeId" -> ordersById.values().stream()
                        .filter(order -> order.getEmployee() != null && Objects.equals(order.getEmployee().getId(), args[0]))
                        .toList();
                case "findByApproved" -> ordersById.values().stream()
                        .filter(order -> Objects.equals(order.getApproved(), args[0]))
                        .toList();
                case "findByStatusOrderByCreatedAtDesc" -> ordersById.values().stream()
                        .filter(order -> order.getStatus() == args[0])
                        .sorted(Comparator.comparing(Orders::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                        .toList();
                case "findPendingOrders" -> ordersById.values().stream()
                        .filter(order -> order.getStatus() == OrderStatus.PENDING)
                        .toList();
                case "findCancelledOrders" -> ordersById.values().stream()
                        .filter(order -> order.getStatus() == OrderStatus.CANCELLED)
                        .toList();
                case "findPendingOrdersByClient" -> ordersById.values().stream()
                        .filter(order -> order.getClient() != null && Objects.equals(order.getClient().getId(), args[0]) && order.getStatus() == OrderStatus.PENDING)
                        .toList();
                case "deleteById" -> {
                    ordersById.remove(args[0]);
                    yield null;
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

    private EmployeeRepository proxyEmployeeRepository() {
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            return switch (name) {
                case "findById" -> Optional.ofNullable(employeesById.get(args[0]));
                case "save" -> {
                    Employee employee = (Employee) args[0];
                    if (employee.getId() == null) {
                        employee.setId((long) (employeesById.size() + 1));
                    }
                    employeesById.put(employee.getId(), employee);
                    yield employee;
                }
                default -> throw new UnsupportedOperationException("Unsupported method: " + name);
            };
        };
        return (EmployeeRepository) Proxy.newProxyInstance(
                EmployeeRepository.class.getClassLoader(),
                new Class<?>[]{EmployeeRepository.class},
                handler
        );
    }
}
