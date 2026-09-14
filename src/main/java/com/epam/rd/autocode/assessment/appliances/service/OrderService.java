package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.model.OrderStatus;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderService {
    Orders createOrder(Orders order);

    Optional<Orders> getOrderById(Long id);

    List<Orders> getAllOrders();

    List<Orders> getOrdersByClientId(Long clientId);

    List<Orders> getPendingOrders();

    List<Orders> getPendingOrdersByClient(Long clientId);

    Orders approveOrder(Long orderId, Long employeeId);

    Orders updateOrderStatus(Long orderId, OrderStatus status);

    Orders updateOrder(Long id, Orders orderUpdates);

    void deleteOrder(Long id);
    
    BigDecimal calculateOrderTotal(Long orderId);
}
