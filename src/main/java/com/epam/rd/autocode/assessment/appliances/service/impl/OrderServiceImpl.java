package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {
    
    private final OrdersRepository ordersRepository;
    private final EmployeeRepository employeeRepository;
    
    public OrderServiceImpl(OrdersRepository ordersRepository, EmployeeRepository employeeRepository) {
        this.ordersRepository = ordersRepository;
        this.employeeRepository = employeeRepository;
    }
    
    @Override
    public Orders createOrder(Orders order) {
        order.setApproved(false);
        return ordersRepository.save(order);
    }
    
    @Override
    public Optional<Orders> getOrderById(Long id) {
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
    public List<Orders> getApprovedOrders() {
        return ordersRepository.findApprovedOrders();
    }
    
    @Override
    public List<Orders> getPendingOrdersByClient(Long clientId) {
        return ordersRepository.findPendingOrdersByClient(clientId);
    }
    
    @Override
    public Orders approveOrder(Long orderId, Long employeeId) {
        return ordersRepository.findById(orderId)
                .map(order -> {
                    order.setApproved(true);
                    order.setEmployee(employeeRepository.findById(employeeId)
                            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeId)));
                    return ordersRepository.save(order);
                })
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }
    
    @Override
    public Orders updateOrder(Long id, Orders orderUpdates) {
        return ordersRepository.findById(id)
                .map(order -> {
                    if (orderUpdates.getClient() != null) {
                        order.setClient(orderUpdates.getClient());
                    }
                    if (orderUpdates.getOrderRowSet() != null) {
                        order.setOrderRowSet(orderUpdates.getOrderRowSet());
                    }
                    return ordersRepository.save(order);
                })
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }
    
    @Override
    public void deleteOrder(Long id) {
        ordersRepository.deleteById(id);
    }
}
