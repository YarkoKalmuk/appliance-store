package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.OrderStatus;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrdersRepository extends JpaRepository<Orders, Long> {

    List<Orders> findByClientId(Long clientId);
    List<Orders> findByEmployeeId(Long employeeId);
    List<Orders> findByApproved(Boolean approved);
    List<Orders> findByStatusOrderByCreatedAtDesc(OrderStatus status);

    @Query("SELECT o FROM Orders o WHERE o.status = com.epam.rd.autocode.assessment.appliances.model.OrderStatus.PENDING")
    List<Orders> findPendingOrders();

    @Query("SELECT o FROM Orders o WHERE o.status = com.epam.rd.autocode.assessment.appliances.model.OrderStatus.CANCELLED")
    List<Orders> findCancelledOrders();

    @Query("SELECT o FROM Orders o WHERE o.client.id = :clientId AND o.status = com.epam.rd.autocode.assessment.appliances.model.OrderStatus.PENDING")
    List<Orders> findPendingOrdersByClient(@Param("clientId") Long clientId);
}
