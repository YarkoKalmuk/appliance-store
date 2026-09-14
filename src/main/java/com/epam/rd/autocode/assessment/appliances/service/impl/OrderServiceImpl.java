package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.exception.EmployeeNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.OrderNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.OrderStatus;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {
    
    private final OrdersRepository ordersRepository;
    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    
    public OrderServiceImpl(OrdersRepository ordersRepository, EmployeeRepository employeeRepository, ModelMapper modelMapper) {
        this.ordersRepository = ordersRepository;
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
    }
    
    @Override
    public Orders createOrder(Orders order) {
        validateOrder(order);
        if (order.getCreatedAt() == null) {
            order.setCreatedAt(LocalDateTime.now());
        }
        if (order.getStatus() == null) {
            order.setStatus(OrderStatus.PENDING);
        }
        order.setApproved(false);
        log.info("Creating order for clientId={}", order.getClient() != null ? order.getClient().getId() : null);
        return ordersRepository.save(order);
    }
    
    @Override
    public Optional<Orders> getOrderById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Order ID must be valid");
        }
        return ordersRepository.findById(id);
    }
    
    @Override
    public List<Orders> getAllOrders() {
        return ordersRepository.findAll();
    }
    
    @Override
    public List<Orders> getOrdersByClientId(Long clientId) {
        return ordersRepository.findByClientId(clientId);
    }
    
    @Override
    public List<Orders> getPendingOrders() {
        return ordersRepository.findPendingOrders();
    }
    
    @Override
    public List<Orders> getPendingOrdersByClient(Long clientId) {
        return ordersRepository.findPendingOrdersByClient(clientId);
    }
    
    @Override
    public Orders approveOrder(Long orderId, Long employeeId) {
        Orders order = ordersRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        
        if (employeeId == null || employeeId <= 0) {
            throw new IllegalArgumentException("Employee ID must be valid");
        }
        
        order.setApproved(true);
        order.setEmployee(employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId)));
        log.info("Approving order id={} by employeeId={}", orderId, employeeId);
        return ordersRepository.save(order);
    }

    @Override
    public Orders updateOrderStatus(Long orderId, OrderStatus status) {
        Orders order = ordersRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        order.setStatus(status == null ? OrderStatus.PENDING : status);
        if (status == OrderStatus.CANCELLED || status == OrderStatus.PENDING) {
            order.setApproved(false);
            order.setEmployee(null);
        } else {
            order.setApproved(true);
        }
        log.info("Updating order id={} to status={}", orderId, order.getStatus());
        return ordersRepository.save(order);
    }
    
    @Override
    public Orders updateOrder(Long id, Orders orderUpdates) {
        Orders order = ordersRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        
        if (orderUpdates.getClient() != null) {
            order.setClient(orderUpdates.getClient());
        }
        if (orderUpdates.getOrderRowSet() != null) {
            order.setOrderRowSet(orderUpdates.getOrderRowSet());
        }
        return ordersRepository.save(order);
    }
    
    @Override
    public void deleteOrder(Long id) {
        Orders order = ordersRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        if (order.getStatus() != OrderStatus.DONE) {
            throw new IllegalStateException("Only done orders can be deleted");
        }
        log.info("Deleting done order id={}", id);
        ordersRepository.deleteById(id);
    }

    private void validateOrder(Orders order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (order.getClient() == null) {
            throw new IllegalArgumentException("Order must have a client");
        }
        if (order.getOrderRowSet() == null || order.getOrderRowSet().isEmpty()) {
            throw new IllegalArgumentException("Order must have at least one item");
        }
    }
    
    public BigDecimal calculateOrderTotal(Long orderId) {
        Orders order = ordersRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        return order.getAmount();
    }
}
