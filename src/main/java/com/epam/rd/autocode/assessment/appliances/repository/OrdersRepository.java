package com.epam.rd.autocode.assessment.appliances.repository;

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

    @Query("SELECT o FROM Orders o WHERE o.approved = false OR o.approved IS NULL")
    List<Orders> findPendingOrders();

    @Query("SELECT o FROM Orders o WHERE o.approved = true")
    List<Orders> findApprovedOrders();

    @Query("SELECT o FROM Orders o WHERE o.client.id = :clientId AND (o.approved = false OR o.approved IS NULL)")
    List<Orders> findPendingOrdersByClient(@Param("clientId") Long clientId);
}
